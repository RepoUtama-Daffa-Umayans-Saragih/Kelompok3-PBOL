package arenaforge.service;

import arenaforge.model.AturanEliminasi;
import arenaforge.model.BarisKlasemen;
import arenaforge.model.FaseTurnamen;
import arenaforge.model.Hasil;
import arenaforge.model.HasilPesertaMatch;
import arenaforge.model.ModeKunciJuara;
import arenaforge.model.ModeReseed;
import arenaforge.model.Pertandingan;
import arenaforge.model.PesertaTurnamen;
import arenaforge.model.StatusPeserta;
import arenaforge.model.TipeFase;
import arenaforge.model.TipeSkor;
import arenaforge.model.Turnamen;
import arenaforge.model.skor.SkorBattleRoyale;
import arenaforge.model.skor.SkorSoloLobby;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Menghitung klasemen seluruh engine fase dengan dukungan penuh tie-breaker resmi:
 * - Buchholz, Buchholz Cut-1, Sonneborn-Berger (SB / OSB)
 * - Direct Encounter / H2H-First (FIFAe World Cup & MPL)
 * - Arena Timed Win-Streak Flame Multiplier & Berserk
 * - Point Rush Headstart & Eligible Kunci Juara (Champion Rush / Smash Rule / Checkmate)
 */
public class StandingsService {

    public Map<String, List<BarisKlasemen>> hitungKlasemenFase(
            Turnamen turnamen,
            FaseTurnamen fase,
            List<PesertaTurnamen> semuaPeserta,
            List<Pertandingan> matchesFase) {

        Map<Integer, PesertaTurnamen> pesertaMap = new LinkedHashMap<>();
        for (PesertaTurnamen p : semuaPeserta) {
            pesertaMap.put(p.getId(), p);
        }

        Map<Integer, PesertaTurnamen> terlibat = new LinkedHashMap<>();
        for (Pertandingan m : matchesFase) {
            for (HasilPesertaMatch h : m.getDaftarHasil()) {
                if (h.getPesertaId() != null) {
                    PesertaTurnamen p = pesertaMap.get(h.getPesertaId());
                    if (p == null) {
                        p = new PesertaTurnamen(h.getPesertaId(), turnamen != null ? turnamen.getId() : 0,
                                null, null, h.getNamaTampilan());
                    }
                    terlibat.putIfAbsent(p.getId(), p);
                }
            }
        }
        if (terlibat.isEmpty()) {
            for (PesertaTurnamen p : semuaPeserta) {
                terlibat.put(p.getId(), p);
            }
        }

        boolean pisahPerKelompok = harusPisahKelompok(fase, matchesFase);
        Map<String, Map<Integer, BarisKlasemen>> buckets = new LinkedHashMap<>();

        if (pisahPerKelompok) {
            for (Pertandingan m : matchesFase) {
                String g = m.getKodeGrupAtauLobby() == null || m.getKodeGrupAtauLobby().isBlank()
                        ? "Grup A" : m.getKodeGrupAtauLobby();
                Map<Integer, BarisKlasemen> mapGrup = buckets.computeIfAbsent(g, k -> new LinkedHashMap<>());
                for (HasilPesertaMatch h : m.getDaftarHasil()) {
                    if (h.getPesertaId() != null && !mapGrup.containsKey(h.getPesertaId())) {
                        PesertaTurnamen p = terlibat.get(h.getPesertaId());
                        if (p != null) {
                            mapGrup.put(p.getId(), new BarisKlasemen(p, g));
                        }
                    }
                }
            }
        } else {
            String key = "Klasemen Utama";
            Map<Integer, BarisKlasemen> map = buckets.computeIfAbsent(key, k -> new LinkedHashMap<>());
            for (PesertaTurnamen p : terlibat.values()) {
                map.put(p.getId(), new BarisKlasemen(p, key));
            }
        }

        // Urutkan match berdasarkan ronde/urutan agar streak Arena dihitung kronologis
        List<Pertandingan> sortedMatches = new ArrayList<>(matchesFase);
        sortedMatches.sort(Comparator.comparingInt(Pertandingan::getRondeKe)
                .thenComparingInt(Pertandingan::getSlotUrutan)
                .thenComparingInt(Pertandingan::getId));

        for (Pertandingan m : sortedMatches) {
            if (!m.isSelesai()) {
                continue;
            }
            String gKey = pisahPerKelompok
                    ? (m.getKodeGrupAtauLobby() == null || m.getKodeGrupAtauLobby().isBlank() ? "Grup A" : m.getKodeGrupAtauLobby())
                    : "Klasemen Utama";
            Map<Integer, BarisKlasemen> mapGrup = buckets.get(gKey);
            if (mapGrup == null) {
                continue;
            }
            for (HasilPesertaMatch h : m.getDaftarHasil()) {
                if (h.getPesertaId() == null) {
                    continue;
                }
                BarisKlasemen baris = mapGrup.get(h.getPesertaId());
                if (baris != null) {
                    int streakSebelum = baris.getWinStreak();
                    baris.catatMatch(h);

                    // Bonus Win Streak Flame pada SKOR_ARENA_STREAK (setelah >= 2 kemenangan berturut-turut)
                    if (fase.getTipeSkor() == TipeSkor.SKOR_ARENA_STREAK && streakSebelum >= 2) {
                        if (h.getStatusHasil() == Hasil.MENANG) {
                            baris.tambahTotalPoin(2.0); // 2 + 2 = 4 (atau +Berserk jadi 5)
                        } else if (h.getStatusHasil() == Hasil.SERI) {
                            baris.tambahTotalPoin(1.0); // 1 + 1 = 2
                        }
                    }

                    if (h.getPeringkatLobby() != null) {
                        double pp = fase.getTipeSkor() == TipeSkor.SKOR_SOLO_LOBBY
                                ? SkorSoloLobby.hitungPoinDefault(fase, h.getPeringkatLobby())
                                : SkorBattleRoyale.hitungPlacementDefault(fase, h.getPeringkatLobby());
                        baris.tambahPoinPlacement(pp);
                    }
                }
            }
        }

        // Hitung Buchholz, Buchholz Cut-1, Sonneborn-Berger (SB / Olympiad Cut-1), & Head-to-Head Map per kelompok
        Map<String, Map<Long, Integer>> h2hByBucket = new HashMap<>();
        Map<String, Set<Long>> playedByBucket = new HashMap<>();
        for (Map.Entry<String, Map<Integer, BarisKlasemen>> entry : buckets.entrySet()) {
            String gKey = entry.getKey();
            Map<Integer, BarisKlasemen> rowsMap = entry.getValue();
            Map<Integer, List<Double>> oppScores = new HashMap<>();
            Map<Integer, List<double[]>> olympiadEncounters = new HashMap<>();
            Map<Long, Integer> h2h = new HashMap<>();
            Set<Long> played = new HashSet<>();

            for (Pertandingan m : sortedMatches) {
                if (!m.isSelesai() || m.getDaftarHasil().size() != 2) {
                    continue;
                }
                if (pisahPerKelompok) {
                    String mg = m.getKodeGrupAtauLobby() == null || m.getKodeGrupAtauLobby().isBlank() ? "Grup A" : m.getKodeGrupAtauLobby();
                    if (!mg.equals(gKey)) continue;
                }
                HasilPesertaMatch s1 = m.getSlot(1);
                HasilPesertaMatch s2 = m.getSlot(2);
                if (s1 == null || s2 == null || s1.getPesertaId() == null || s2.getPesertaId() == null) {
                    continue;
                }
                BarisKlasemen b1 = rowsMap.get(s1.getPesertaId());
                BarisKlasemen b2 = rowsMap.get(s2.getPesertaId());
                if (b1 == null || b2 == null) {
                    continue;
                }
                double pts1 = b1.getTotalPoin();
                double pts2 = b2.getTotalPoin();
                oppScores.computeIfAbsent(s1.getPesertaId(), k -> new ArrayList<>()).add(pts2);
                oppScores.computeIfAbsent(s2.getPesertaId(), k -> new ArrayList<>()).add(pts1);
                played.add(pairKey(s1.getPesertaId(), s2.getPesertaId()));
                played.add(pairKey(s2.getPesertaId(), s1.getPesertaId()));

                if (fase.getTipeSkor() == TipeSkor.SKOR_TEAM_BOARD) {
                    olympiadEncounters.computeIfAbsent(s1.getPesertaId(), k -> new ArrayList<>())
                            .add(new double[] {pts2, s1.getSkorUtama()});
                    olympiadEncounters.computeIfAbsent(s2.getPesertaId(), k -> new ArrayList<>())
                            .add(new double[] {pts1, s2.getSkorUtama()});
                }

                // Sonneborn-Berger standar & catatan H2H
                if (s1.getStatusHasil() == Hasil.MENANG) {
                    if (fase.getTipeSkor() != TipeSkor.SKOR_TEAM_BOARD) {
                        b1.setSonnebornBerger(b1.getSonnebornBerger() + pts2);
                    }
                    h2h.merge(pairKey(s1.getPesertaId(), s2.getPesertaId()), 1, Integer::sum);
                } else if (s1.getStatusHasil() == Hasil.SERI) {
                    if (fase.getTipeSkor() != TipeSkor.SKOR_TEAM_BOARD) {
                        b1.setSonnebornBerger(b1.getSonnebornBerger() + 0.5 * pts2);
                        b2.setSonnebornBerger(b2.getSonnebornBerger() + 0.5 * pts1);
                    }
                } else if (s2.getStatusHasil() == Hasil.MENANG) {
                    if (fase.getTipeSkor() != TipeSkor.SKOR_TEAM_BOARD) {
                        b2.setSonnebornBerger(b2.getSonnebornBerger() + pts1);
                    }
                    h2h.merge(pairKey(s2.getPesertaId(), s1.getPesertaId()), 1, Integer::sum);
                }
            }

            for (Map.Entry<Integer, BarisKlasemen> rEntry : rowsMap.entrySet()) {
                List<Double> opps = oppScores.getOrDefault(rEntry.getKey(), List.of());
                double sum = 0.0;
                double min = opps.isEmpty() ? 0.0 : Double.MAX_VALUE;
                for (double v : opps) {
                    sum += v;
                    if (v < min) min = v;
                }
                BarisKlasemen bk = rEntry.getValue();
                bk.setBuchholz(sum);
                bk.setBuchholzCut1(opps.size() > 1 ? sum - min : sum);

                if (fase.getTipeSkor() == TipeSkor.SKOR_TEAM_BOARD) {
                    List<double[]> encs = olympiadEncounters.getOrDefault(rEntry.getKey(), List.of());
                    double osbTotal = 0.0;
                    int dropIdx = -1;
                    if (encs.size() > 1) {
                        double minOppMp = Double.MAX_VALUE;
                        double minProd = Double.MAX_VALUE;
                        for (int idx = 0; idx < encs.size(); idx++) {
                            double omp = encs.get(idx)[0];
                            double prod = omp * encs.get(idx)[1];
                            if (omp < minOppMp - 1e-6 || (Math.abs(omp - minOppMp) <= 1e-6 && prod < minProd)) {
                                minOppMp = omp;
                                minProd = prod;
                                dropIdx = idx;
                            }
                        }
                    }
                    for (int idx = 0; idx < encs.size(); idx++) {
                        if (idx != dropIdx) {
                            osbTotal += encs.get(idx)[0] * encs.get(idx)[1];
                        }
                    }
                    bk.setSonnebornBerger(osbTotal);
                }
            }
            h2hByBucket.put(gKey, h2h);
            playedByBucket.put(gKey, played);
        }

        // Hitung status Eligible Kunci Juara (Champion Rush / Smash Rule / Checkmate)
        double ambang = fase.getAmbangKunciJuara();
        if (fase.isMatchPointMode() && ambang > 0) {
            for (Map<Integer, BarisKlasemen> bucket : buckets.values()) {
                for (BarisKlasemen b : bucket.values()) {
                    b.setEligibleKunciJuara(b.getTotalPoin() >= ambang);
                }
            }
        }

        Comparator<BarisKlasemen> baseComp = fase.getAturanSkor().komparatorKlasemen(fase);
        int groupCount = Math.max(1, buckets.size());
        int cutoffPerBucket = Math.max(1, (int) Math.ceil((double) fase.getBatasLolos() / groupCount));

        Map<String, List<BarisKlasemen>> hasil = new LinkedHashMap<>();
        for (Map.Entry<String, Map<Integer, BarisKlasemen>> entry : buckets.entrySet()) {
            List<BarisKlasemen> list = new ArrayList<>(entry.getValue().values());
            Map<Long, Integer> h2h = h2hByBucket.getOrDefault(entry.getKey(), Map.of());
            Set<Long> played = playedByBucket.getOrDefault(entry.getKey(), Set.of());
            boolean h2hFirst = fase.hasAturanTambahan("TIEBREAK_FIFAE_H2H_FIRST");
            boolean swissDirectEncounter = fase.getTipeSkor() == TipeSkor.SKOR_SWISS_CATUR;
            boolean boGrupH2hAfterNgw = fase.getTipeSkor() == TipeSkor.SKOR_BO && fase.getTipeFase() != TipeFase.SWISS;

            Map<Integer, Integer> h2hPoinNet = (h2hFirst || swissDirectEncounter)
                    ? hitungSkorMiniH2H(list, h2h, played, swissDirectEncounter, false)
                    : Map.of();
            Map<Integer, Integer> h2hNgwNet = boGrupH2hAfterNgw
                    ? hitungSkorMiniH2H(list, h2h, played, false, true)
                    : Map.of();

            list.sort((a, b) -> {
                if (h2hFirst || swissDirectEncounter) {
                    int cmpPts = Double.compare(b.getTotalPoin(), a.getTotalPoin());
                    if (cmpPts != 0) return cmpPts;
                    int ha = h2hPoinNet.getOrDefault(a.getPeserta().getId(), 0);
                    int hb = h2hPoinNet.getOrDefault(b.getPeserta().getId(), 0);
                    if (ha != hb) return Integer.compare(hb, ha);
                }
                if (boGrupH2hAfterNgw) {
                    int cmpPts = Double.compare(b.getTotalPoin(), a.getTotalPoin());
                    if (cmpPts != 0) return cmpPts;
                    int cmpNgw = Integer.compare(b.getSelisih(), a.getSelisih());
                    if (cmpNgw != 0) return cmpNgw;
                    int ha = h2hNgwNet.getOrDefault(a.getPeserta().getId(), 0);
                    int hb = h2hNgwNet.getOrDefault(b.getPeserta().getId(), 0);
                    if (ha != hb) return Integer.compare(hb, ha);
                    int cmpGw = Integer.compare(b.getGolMasuk(), a.getGolMasuk());
                    if (cmpGw != 0) return cmpGw;
                }
                int cmp = baseComp.compare(a, b);
                if (cmp != 0) return cmp;
                return compareH2H(a, b, h2h);
            });

            for (int i = 0; i < list.size(); i++) {
                BarisKlasemen b = list.get(i);
                b.setPeringkatAkhir(i + 1);
                if (fase.getAturanEliminasi() == AturanEliminasi.SWISS_3W_3L) {
                    int tw = fase.getTargetMenangLolos() > 0 ? fase.getTargetMenangLolos() : 3;
                    b.setLolos(b.getMenang() >= tw);
                } else {
                    b.setLolos(i < cutoffPerBucket);
                }
            }
            hasil.put(entry.getKey(), list);
        }
        return hasil;
    }

    public List<BarisKlasemen> hitungKlasemenKeseluruhan(
            FaseTurnamen fase,
            List<PesertaTurnamen> semuaPeserta,
            List<Pertandingan> matchesFase) {
        Map<String, List<BarisKlasemen>> map = hitungKlasemenFase(null, fase, semuaPeserta, matchesFase);
        List<BarisKlasemen> semua = new ArrayList<>();
        for (List<BarisKlasemen> l : map.values()) {
            semua.addAll(l);
        }
        if (map.size() > 1) {
            semua.sort(fase.getAturanSkor().komparatorKlasemen(fase));
            for (int i = 0; i < semua.size(); i++) {
                semua.get(i).setPeringkatAkhir(i + 1);
                semua.get(i).setLolos(i < fase.getBatasLolos());
            }
        }
        return semua;
    }

    public List<PesertaTurnamen> pilihPesertaLolos(
            Turnamen turnamen,
            FaseTurnamen fase,
            List<PesertaTurnamen> pesertaFase,
            List<Pertandingan> matchesFase) {

        if (fase.getTipeFase() == TipeFase.GSL_GROUP) {
            List<PesertaTurnamen> lolosGsl = new ArrayList<>();
            Map<Integer, PesertaTurnamen> byId = new HashMap<>();
            for (PesertaTurnamen p : pesertaFase) byId.put(p.getId(), p);
            for (Pertandingan m : matchesFase) {
                String km = m.getKodeMatch().toUpperCase();
                if (m.isSelesai() && (km.endsWith("-WIN") || km.endsWith("-DEC"))) {
                    HasilPesertaMatch w = m.getPemenang();
                    if (w != null && w.getPesertaId() != null && byId.containsKey(w.getPesertaId())) {
                        lolosGsl.add(byId.get(w.getPesertaId()));
                    }
                }
            }
            return lolosGsl;
        }

        if (fase.getTipeFase() == TipeFase.KNOCKOUT || fase.getTipeFase() == TipeFase.GAUNTLET) {
            int target = Math.max(1, fase.getBatasLolos());
            List<PesertaTurnamen> kandidat = new ArrayList<>();
            for (PesertaTurnamen p : pesertaFase) {
                if (p.getStatusPeserta() == StatusPeserta.LOLOS || p.getStatusPeserta() == StatusPeserta.JUARA) {
                    kandidat.add(p);
                }
            }
            for (PesertaTurnamen p : pesertaFase) {
                if (!kandidat.contains(p) && (p.getStatusPeserta() == StatusPeserta.AKTIF
                        || p.getStatusPeserta() == StatusPeserta.UPPER
                        || p.getStatusPeserta() == StatusPeserta.LOWER)) {
                    kandidat.add(p);
                }
            }
            if (kandidat.size() < target) {
                List<BarisKlasemen> fallback = hitungKlasemenKeseluruhan(fase, pesertaFase, matchesFase);
                for (BarisKlasemen b : fallback) {
                    if (kandidat.size() >= target) {
                        break;
                    }
                    if (!kandidat.contains(b.getPeserta())) {
                        kandidat.add(b.getPeserta());
                    }
                }
            }
            return kandidat.size() > target ? new ArrayList<>(kandidat.subList(0, target)) : kandidat;
        }

        if (fase.getAturanEliminasi() == AturanEliminasi.SWISS_3W_3L) {
            int tw = fase.getTargetMenangLolos() > 0 ? fase.getTargetMenangLolos() : 3;
            List<BarisKlasemen> rows = hitungKlasemenKeseluruhan(fase, pesertaFase, matchesFase);
            List<PesertaTurnamen> lolos = new ArrayList<>();
            for (BarisKlasemen b : rows) {
                if (b.getMenang() >= tw) {
                    lolos.add(b.getPeserta());
                }
            }
            if (!lolos.isEmpty()) {
                return lolos;
            }
        }

        Map<String, List<BarisKlasemen>> perGrup = hitungKlasemenFase(turnamen, fase, pesertaFase, matchesFase);
        int target = fase.getBatasLolos();
        List<PesertaTurnamen> lolos = new ArrayList<>();
        if (perGrup.size() == 1) {
            List<BarisKlasemen> rows = perGrup.values().iterator().next();
            for (int i = 0; i < Math.min(target, rows.size()); i++) {
                lolos.add(rows.get(i).getPeserta());
            }
            return lolos;
        }
        int maxRows = perGrup.values().stream().mapToInt(List::size).max().orElse(0);
        for (int rankIdx = 0; rankIdx < maxRows && lolos.size() < target; rankIdx++) {
            for (List<BarisKlasemen> groupRows : perGrup.values()) {
                if (rankIdx < groupRows.size() && lolos.size() < target) {
                    lolos.add(groupRows.get(rankIdx).getPeserta());
                }
            }
        }
        return lolos;
    }

    private Map<Integer, Integer> hitungSkorMiniH2H(
            List<BarisKlasemen> list,
            Map<Long, Integer> h2h,
            Set<Long> played,
            boolean wajibSemuaBertemu,
            boolean ikutSertakanSelisih) {
        Map<String, List<BarisKlasemen>> kelompokSeri = new HashMap<>();
        for (BarisKlasemen b : list) {
            String key = Math.round(b.getTotalPoin() * 100.0) + (ikutSertakanSelisih ? ("|" + b.getSelisih()) : "");
            kelompokSeri.computeIfAbsent(key, k -> new ArrayList<>()).add(b);
        }
        Map<Integer, Integer> skorNet = new HashMap<>();
        for (List<BarisKlasemen> peers : kelompokSeri.values()) {
            if (peers.size() < 2) {
                continue;
            }
            if (wajibSemuaBertemu) {
                boolean allMet = true;
                for (int i = 0; i < peers.size() && allMet; i++) {
                    int id1 = peers.get(i).getPeserta().getId();
                    for (int j = i + 1; j < peers.size(); j++) {
                        int id2 = peers.get(j).getPeserta().getId();
                        if (!played.contains(pairKey(id1, id2))) {
                            allMet = false;
                            break;
                        }
                    }
                }
                if (!allMet) {
                    continue;
                }
            }
            for (int i = 0; i < peers.size(); i++) {
                int id1 = peers.get(i).getPeserta().getId();
                int net = 0;
                for (int j = 0; j < peers.size(); j++) {
                    if (i == j) continue;
                    int id2 = peers.get(j).getPeserta().getId();
                    net += h2h.getOrDefault(pairKey(id1, id2), 0);
                    net -= h2h.getOrDefault(pairKey(id2, id1), 0);
                }
                skorNet.put(id1, net);
            }
        }
        return skorNet;
    }

    private int compareH2H(BarisKlasemen a, BarisKlasemen b, Map<Long, Integer> h2h) {
        int aBeatB = h2h.getOrDefault(pairKey(a.getPeserta().getId(), b.getPeserta().getId()), 0);
        int bBeatA = h2h.getOrDefault(pairKey(b.getPeserta().getId(), a.getPeserta().getId()), 0);
        return Integer.compare(bBeatA, aBeatB);
    }

    private long pairKey(int winnerId, int loserId) {
        return (((long) winnerId) << 32) ^ (loserId & 0xffffffffL);
    }

    private boolean harusPisahKelompok(FaseTurnamen fase, List<Pertandingan> matchesFase) {
        if (fase.getTipeFase() == TipeFase.GROUP_ROBIN || fase.getTipeFase() == TipeFase.TEAM_MATCH_SERIES) {
            return fase.getJumlahGrupAtauPot() > 1;
        }
        if (fase.getTipeFase() == TipeFase.LOBBY_POINTS && fase.getJumlahGrupAtauPot() > 1) {
            if (fase.getModeReseed() == ModeReseed.SNAKE_RESEED || fase.getModeReseed() == ModeReseed.ROTASI_GRUP) {
                return false;
            }
            Map<Integer, String> firstLobbyByPeserta = new HashMap<>();
            for (Pertandingan m : matchesFase) {
                String lobby = m.getKodeGrupAtauLobby();
                for (HasilPesertaMatch h : m.getDaftarHasil()) {
                    if (h.getPesertaId() != null) {
                        String prev = firstLobbyByPeserta.putIfAbsent(h.getPesertaId(), lobby);
                        if (prev != null && !prev.equals(lobby)) {
                            return false;
                        }
                    }
                }
            }
            return true;
        }
        return false;
    }
}

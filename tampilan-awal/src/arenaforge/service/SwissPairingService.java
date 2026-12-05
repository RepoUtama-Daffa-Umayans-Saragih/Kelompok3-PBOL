package arenaforge.service;

import arenaforge.model.AturanEliminasi;
import arenaforge.model.AturanTurnamenException;
import arenaforge.model.BarisKlasemen;
import arenaforge.model.FaseTurnamen;
import arenaforge.model.Hasil;
import arenaforge.model.HasilPesertaMatch;
import arenaforge.model.Pertandingan;
import arenaforge.model.PesertaTurnamen;
import arenaforge.model.StatusMatch;
import arenaforge.model.StatusPeserta;
import arenaforge.model.TipeFase;
import arenaforge.model.TipeSkor;
import arenaforge.model.Turnamen;
import arenaforge.model.skor.SkorBO;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Engine SWISS serbaguna:
 * - Catur FIDE Dutch: split-half S1/S2 di Ronde 1, score-bracket anti-rematch, keseimbangan Putih/Hitam, Bye +1.0, Buchholz.
 * - MLBB / Esports Swiss 3-Win / 3-Loss: hanya memasangkan tim aktif di pool W-L sama dengan eskalasi BO1 -> BO3 otomatis.
 */
public class SwissPairingService implements StageEngine {

    @Override
    public TipeFase getTipeFase() {
        return TipeFase.SWISS;
    }

    @Override
    public List<Pertandingan> generateMatches(
            Turnamen turnamen,
            FaseTurnamen fase,
            List<PesertaTurnamen> peserta,
            LocalDateTime waktuMulai) throws AturanTurnamenException {
        if (peserta == null || peserta.size() < 2) {
            throw new AturanTurnamenException("Swiss System membutuhkan minimal 2 peserta.");
        }
        return pairRound(turnamen.getId(), fase, peserta, List.of(), 1,
                waktuMulai != null ? waktuMulai : LocalDateTime.now().plusHours(2));
    }

    public List<Pertandingan> generateNextRound(
            Turnamen turnamen,
            FaseTurnamen fase,
            List<PesertaTurnamen> peserta,
            List<Pertandingan> existingMatches) throws AturanTurnamenException {
        int maxRonde = Math.max(1, fase.getJumlahRonde());
        int currentRound = existingMatches.stream().mapToInt(Pertandingan::getRondeKe).max().orElse(0);
        if (currentRound >= maxRonde) {
            throw new AturanTurnamenException("Seluruh " + maxRonde + " ronde Swiss telah selesai.");
        }
        for (Pertandingan m : existingMatches) {
            if (m.getRondeKe() == currentRound && !m.isSelesai()) {
                throw new AturanTurnamenException("Selesaikan seluruh laga pada Ronde " + currentRound
                        + " terlebih dahulu sebelum generate Ronde " + (currentRound + 1) + ".");
            }
        }
        List<Pertandingan> next = pairRound(turnamen.getId(), fase, peserta, existingMatches, currentRound + 1,
                LocalDateTime.now().plusHours(1));
        if (next.isEmpty()) {
            throw new AturanTurnamenException("Seluruh peserta Swiss sudah mencapai batas Lolos / Gugur.");
        }
        return next;
    }

    @Override
    public List<Pertandingan> generatePreviewMatches(FaseTurnamen fase) {
        int cap = Math.max(4, Math.min(16, fase.getKapasitasFase()));
        boolean esports = fase.getAturanEliminasi() == AturanEliminasi.SWISS_3W_3L;
        List<PesertaTurnamen> dummy = new ArrayList<>();
        for (int i = 1; i <= cap; i++) {
            dummy.add(new PesertaTurnamen(-i, 0, null, null, (esports ? "Tim #" : "Pecatur #") + i));
        }
        Turnamen t = new Turnamen();
        t.setId(1);
        List<Pertandingan> r1 = pairRound(1, fase, dummy, List.of(), 1, LocalDateTime.now());
        for (int i = 0; i < r1.size(); i++) {
            Pertandingan m = r1.get(i);
            HasilPesertaMatch a = m.getSlot(1);
            HasilPesertaMatch b = m.getSlot(2);
            if (a != null && b != null && b.getPesertaId() != null) {
                if (fase.getTipeSkor() == TipeSkor.SKOR_BO) {
                    int targetWin = SkorBO.parseBatasMaksSkor(m, fase);
                    a.setSkorUtama(targetWin);
                    a.setPoinDiperoleh(fase.getPoinMenangGrup());
                    a.setStatusHasil(Hasil.MENANG);
                    b.setSkorUtama(i % 2 == 0 ? 0.0 : Math.max(0, targetWin - 1));
                    b.setPoinDiperoleh(0.0);
                    b.setStatusHasil(Hasil.KALAH);
                    m.setCatatanHasil(SkorBO.resolusiFormatMatch(m, fase));
                } else if (fase.getTipeSkor() == TipeSkor.SKOR_GOL) {
                    if (i % 2 == 0) {
                        a.setSkorUtama(2.0); a.setPoinDiperoleh(fase.getPoinMenangGrup()); a.setStatusHasil(Hasil.MENANG);
                        b.setSkorUtama(1.0); b.setPoinDiperoleh(0.0); b.setStatusHasil(Hasil.KALAH);
                        m.setCatatanHasil("2 - 1");
                    } else {
                        a.setSkorUtama(1.0); a.setPoinDiperoleh(1.0); a.setStatusHasil(Hasil.SERI);
                        b.setSkorUtama(1.0); b.setPoinDiperoleh(1.0); b.setStatusHasil(Hasil.SERI);
                        m.setCatatanHasil("1 - 1");
                    }
                } else if (esports || i % 2 == 0) {
                    a.setSkorUtama(1.0); a.setPoinDiperoleh(fase.getPoinMenangGrup()); a.setStatusHasil(Hasil.MENANG);
                    b.setSkorUtama(0.0); b.setPoinDiperoleh(0.0); b.setStatusHasil(Hasil.KALAH);
                    m.setCatatanHasil(esports ? "1 - 0 (BO1)" : "1 - 0");
                } else {
                    a.setSkorUtama(0.5); a.setPoinDiperoleh(0.5); a.setStatusHasil(Hasil.SERI);
                    b.setSkorUtama(0.5); b.setPoinDiperoleh(0.5); b.setStatusHasil(Hasil.SERI);
                    m.setCatatanHasil("0.5 - 0.5");
                }
                m.setStatusMatch(StatusMatch.SELESAI);
            }
        }
        List<Pertandingan> all = new ArrayList<>(r1);
        if (fase.getJumlahRonde() > 1) {
            all.addAll(pairRound(1, fase, dummy, r1, 2, LocalDateTime.now().plusHours(3)));
        }
        return all;
    }

    private List<Pertandingan> pairRound(
            int turnamenId,
            FaseTurnamen fase,
            List<PesertaTurnamen> peserta,
            List<Pertandingan> history,
            int roundNum,
            LocalDateTime start) {

        boolean mode3W3L = fase.getAturanEliminasi() == AturanEliminasi.SWISS_3W_3L;
        int targetW = fase.getTargetMenangLolos() > 0 ? fase.getTargetMenangLolos() : 3;
        int batasL = fase.getBatasKalahGugur() > 0 ? fase.getBatasKalahGugur() : 3;

        Map<Integer, Set<Integer>> pernahKetemu = new HashMap<>();
        Map<Integer, Integer> jumlahPutih = new HashMap<>();
        Map<Integer, Integer> winCount = new HashMap<>();
        Map<Integer, Integer> lossCount = new HashMap<>();
        Set<Integer> pernahBye = new HashSet<>();
        for (PesertaTurnamen p : peserta) {
            pernahKetemu.put(p.getId(), new HashSet<>());
            jumlahPutih.put(p.getId(), 0);
            winCount.put(p.getId(), 0);
            lossCount.put(p.getId(), 0);
        }
        for (Pertandingan m : history) {
            HasilPesertaMatch s1 = m.getSlot(1);
            HasilPesertaMatch s2 = m.getSlot(2);
            boolean isBye = (m.getKodeMatch() != null && m.getKodeMatch().toUpperCase().contains("BYE"))
                    || (s1 != null && s1.getPesertaId() != null && (s2 == null || s2.getPesertaId() == null));
            if (isBye && s1 != null && s1.getPesertaId() != null) {
                pernahBye.add(s1.getPesertaId());
            }
            if (s1 != null && s1.getPesertaId() != null) {
                if (!isBye) {
                    jumlahPutih.merge(s1.getPesertaId(), 1, Integer::sum);
                }
                if (s1.getStatusHasil() == Hasil.MENANG) winCount.merge(s1.getPesertaId(), 1, Integer::sum);
                if (s1.getStatusHasil() == Hasil.KALAH) lossCount.merge(s1.getPesertaId(), 1, Integer::sum);
                if (s2 != null && s2.getPesertaId() != null) {
                    pernahKetemu.computeIfAbsent(s1.getPesertaId(), k -> new HashSet<>()).add(s2.getPesertaId());
                    pernahKetemu.computeIfAbsent(s2.getPesertaId(), k -> new HashSet<>()).add(s1.getPesertaId());
                    if (s2.getStatusHasil() == Hasil.MENANG) winCount.merge(s2.getPesertaId(), 1, Integer::sum);
                    if (s2.getStatusHasil() == Hasil.KALAH) lossCount.merge(s2.getPesertaId(), 1, Integer::sum);
                }
            }
        }

        List<PesertaTurnamen> ordered;
        if (roundNum == 1) {
            ordered = new ArrayList<>(peserta);
        } else {
            List<BarisKlasemen> standings = new StandingsService()
                    .hitungKlasemenKeseluruhan(fase, peserta, history);
            ordered = new ArrayList<>(standings.size());
            for (BarisKlasemen b : standings) {
                PesertaTurnamen p = b.getPeserta();
                if (mode3W3L) {
                    int w = winCount.getOrDefault(p.getId(), 0);
                    int l = lossCount.getOrDefault(p.getId(), 0);
                    if (w >= targetW || l >= batasL || p.getStatusPeserta() == StatusPeserta.GUGUR
                            || p.getStatusPeserta() == StatusPeserta.LOLOS) {
                        continue;
                    }
                }
                ordered.add(p);
            }
        }

        // FIDE Pairing-Allocated BYE: tentukan SEBELUM pairing kepada pemain terbawah yang belum pernah mendapat BYE
        PesertaTurnamen preByePlayer = null;
        if (ordered.size() % 2 == 1) {
            int byeIdx = -1;
            for (int i = ordered.size() - 1; i >= 0; i--) {
                if (!pernahBye.contains(ordered.get(i).getId())) {
                    byeIdx = i;
                    break;
                }
            }
            if (byeIdx == -1) {
                byeIdx = ordered.size() - 1;
            }
            preByePlayer = ordered.remove(byeIdx);
        }

        List<Pertandingan> roundMatches = new ArrayList<>();
        boolean[] paired = new boolean[ordered.size()];
        int tempId = -1;
        int meja = 1;

        if (roundNum == 1) {
            int half = ordered.size() / 2;
            for (int i = 0; i < half; i++) {
                paired[i] = true;
                paired[i + half] = true;
                PesertaTurnamen p1 = ordered.get(i);
                PesertaTurnamen p2 = ordered.get(i + half);
                String grupLabel = labelGrupSwiss(fase, mode3W3L, roundNum, 0, 0, targetW, batasL);
                roundMatches.add(buatMeja(tempId--, turnamenId, fase.getId(), roundNum, meja++, start, grupLabel, p1, p2));
            }
        } else {
            for (int i = 0; i < ordered.size(); i++) {
                if (paired[i]) {
                    continue;
                }
                PesertaTurnamen p1 = ordered.get(i);
                int partnerIdx = -1;
                for (int j = i + 1; j < ordered.size(); j++) {
                    if (!paired[j] && !pernahKetemu.getOrDefault(p1.getId(), Set.of()).contains(ordered.get(j).getId())) {
                        partnerIdx = j;
                        break;
                    }
                }
                if (partnerIdx == -1) {
                    for (int j = i + 1; j < ordered.size(); j++) {
                        if (!paired[j]) {
                            partnerIdx = j;
                            break;
                        }
                    }
                }
                if (partnerIdx != -1) {
                    paired[i] = true;
                    paired[partnerIdx] = true;
                    PesertaTurnamen p2 = ordered.get(partnerIdx);
                    boolean p1Putih = jumlahPutih.getOrDefault(p1.getId(), 0) <= jumlahPutih.getOrDefault(p2.getId(), 0);
                    int w = winCount.getOrDefault(p1.getId(), 0);
                    int l = lossCount.getOrDefault(p1.getId(), 0);
                    String grupLabel = labelGrupSwiss(fase, mode3W3L, roundNum, w, l, targetW, batasL);
                    roundMatches.add(buatMeja(tempId--, turnamenId, fase.getId(), roundNum, meja++,
                            start, grupLabel, p1Putih ? p1 : p2, p1Putih ? p2 : p1));
                }
            }
        }

        // BYE 1 poin penuh untuk peserta ganjil (maksimal 1x per peserta selama masih ada yang belum BYE)
        if (preByePlayer != null) {
            Pertandingan byeMatch = new Pertandingan();
            byeMatch.setId(tempId--);
            byeMatch.setTurnamenId(turnamenId);
            byeMatch.setFaseSistemId(fase.getId());
            byeMatch.setKodeMatch("R" + roundNum + "-BYE");
            byeMatch.setKodeGrupAtauLobby("Ronde " + roundNum);
            byeMatch.setRondeKe(roundNum);
            byeMatch.setSlotUrutan(meja);
            byeMatch.setJadwalWaktu(start);
            byeMatch.setStatusMatch(StatusMatch.SELESAI);
            double byePts = fase.getTipeSkor() == TipeSkor.SKOR_SWISS_CATUR ? 1.0 : fase.getPoinMenangGrup();
            byeMatch.setCatatanHasil("BYE (+" + Pertandingan.formatAngka(byePts) + ")");
            HasilPesertaMatch h = new HasilPesertaMatch();
            h.setSlotKe(1);
            h.setPesertaId(preByePlayer.getId());
            h.setNamaPeserta(preByePlayer.getNamaTampilan());
            h.setPlaceholderTeks("BYE");
            h.setSkorUtama(1.0);
            h.setPoinDiperoleh(byePts);
            h.setStatusHasil(Hasil.MENANG);
            byeMatch.getDaftarHasil().add(h);
            roundMatches.add(byeMatch);
        }
        return roundMatches;
    }

    private String labelGrupSwiss(
            FaseTurnamen fase, boolean mode3W3L, int roundNum, int w, int l, int targetW, int batasL) {
        if (!mode3W3L) {
            return "Ronde " + roundNum;
        }
        boolean matchPenentuan = (w == targetW - 1) || (l == batasL - 1);
        boolean escalateBo = fase.hasAturanTambahan("SWISS_BO1_TO_BO3")
                || (fase.getFormatBoAtauRonde() != null && fase.getFormatBoAtauRonde().toUpperCase().contains("BO1/BO3"));
        String bo = escalateBo
                ? (matchPenentuan ? "BO3" : "BO1")
                : fase.getFormatBoAtauRonde();
        return "R" + roundNum + " • Pool " + w + "-" + l + " (" + bo + ")";
    }

    private Pertandingan buatMeja(
            int id, int turnamenId, int faseId, int roundNum, int meja, LocalDateTime waktu,
            String grupLabel, PesertaTurnamen putih, PesertaTurnamen hitam) {
        Pertandingan m = new Pertandingan();
        m.setId(id);
        m.setTurnamenId(turnamenId);
        m.setFaseSistemId(faseId);
        m.setKodeMatch("R" + roundNum + "-M" + meja);
        m.setKodeGrupAtauLobby(grupLabel);
        m.setRondeKe(roundNum);
        m.setSlotUrutan(meja);
        m.setJadwalWaktu(waktu.plusMinutes((meja - 1L) * 15L));
        m.setStatusMatch(StatusMatch.SIAP);

        HasilPesertaMatch s1 = new HasilPesertaMatch();
        s1.setSlotKe(1);
        s1.setPesertaId(putih.getId());
        s1.setNamaPeserta(putih.getNamaTampilan());
        s1.setPlaceholderTeks("Putih");
        s1.setStatusHasil(Hasil.MENUNGGU);

        HasilPesertaMatch s2 = new HasilPesertaMatch();
        s2.setSlotKe(2);
        s2.setPesertaId(hitam.getId());
        s2.setNamaPeserta(hitam.getNamaTampilan());
        s2.setPlaceholderTeks("Hitam");
        s2.setStatusHasil(Hasil.MENUNGGU);

        m.getDaftarHasil().add(s1);
        m.getDaftarHasil().add(s2);
        return m;
    }
}

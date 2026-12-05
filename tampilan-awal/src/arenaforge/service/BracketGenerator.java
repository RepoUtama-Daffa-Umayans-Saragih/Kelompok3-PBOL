package arenaforge.service;

import arenaforge.model.AturanEliminasi;
import arenaforge.model.AturanTurnamenException;
import arenaforge.model.FaseTurnamen;
import arenaforge.model.Hasil;
import arenaforge.model.HasilPesertaMatch;
import arenaforge.model.Pertandingan;
import arenaforge.model.PesertaTurnamen;
import arenaforge.model.StatusMatch;
import arenaforge.model.TipeFase;
import arenaforge.model.Turnamen;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Engine KNOCKOUT untuk:
 * - Single Elimination (GUGUR_1X)
 * - Double Elimination (GUGUR_2X)
 * - Double Elimination + Bracket Reset GF Set 2 (GUGUR_2X_RESET)
 * - Hybrid Playoff 6 Tim (HYBRID_PLAYOFF: Play-In 1x -> Semifinal DE Upper/Lower)
 */
public class BracketGenerator implements StageEngine {

    @Override
    public TipeFase getTipeFase() {
        return TipeFase.KNOCKOUT;
    }

    @Override
    public List<Pertandingan> generateMatches(
            Turnamen turnamen,
            FaseTurnamen fase,
            List<PesertaTurnamen> peserta,
            LocalDateTime waktuMulai) throws AturanTurnamenException {
        if (peserta == null || peserta.size() < 2) {
            throw new AturanTurnamenException("Fase Knockout membutuhkan minimal 2 peserta.");
        }
        LocalDateTime start = waktuMulai != null ? waktuMulai : LocalDateTime.now().plusHours(2);
        AturanEliminasi elim = fase.getAturanEliminasi();
        if (elim == AturanEliminasi.HYBRID_PLAYOFF) {
            if (peserta.size() < 6) {
                throw new AturanTurnamenException(
                        "Hybrid Playoff membutuhkan minimal 6 peserta (saat ini " + peserta.size() + ").");
            }
            return generateHybridPlayoff6(turnamen.getId(), fase.getId(), peserta, start);
        }
        if (elim == AturanEliminasi.GUGUR_2X || elim == AturanEliminasi.GUGUR_2X_RESET) {
            return generateDoubleElimination(turnamen.getId(), fase.getId(), peserta, start,
                    elim == AturanEliminasi.GUGUR_2X_RESET);
        }
        return generateSingleElimination(turnamen.getId(), fase.getId(), peserta, start);
    }

    @Override
    public List<Pertandingan> generatePreviewMatches(FaseTurnamen fase) {
        int jumlah = Math.max(2, Math.min(16, fase.getKapasitasFase()));
        int targetSize = fase.getAturanEliminasi() == AturanEliminasi.HYBRID_PLAYOFF ? 6 : nextPowerOfTwo(jumlah);
        List<PesertaTurnamen> dummy = new ArrayList<>();
        for (int i = 1; i <= targetSize; i++) {
            PesertaTurnamen p = new PesertaTurnamen(-i, 0, null, null, "Tim Unggulan #" + i);
            p.setSeedNomor(i);
            dummy.add(p);
        }
        AturanEliminasi elim = fase.getAturanEliminasi();
        List<Pertandingan> preview;
        if (elim == AturanEliminasi.HYBRID_PLAYOFF) {
            preview = generateHybridPlayoff6(0, fase.getId(), dummy, LocalDateTime.now().plusDays(1));
        } else if (elim == AturanEliminasi.GUGUR_2X || elim == AturanEliminasi.GUGUR_2X_RESET) {
            preview = generateDoubleElimination(0, fase.getId(), dummy, LocalDateTime.now().plusDays(1),
                    elim == AturanEliminasi.GUGUR_2X_RESET);
        } else {
            preview = generateSingleElimination(0, fase.getId(), dummy, LocalDateTime.now().plusDays(1));
        }
        for (Pertandingan m : preview) {
            if (m.getRondeKe() == 1 && ("UPPER".equals(m.getKodeGrupAtauLobby()) || "PLAY_IN".equals(m.getKodeGrupAtauLobby()))
                    && m.getSlotUrutan() == 1) {
                HasilPesertaMatch a = m.getSlot(1);
                HasilPesertaMatch b = m.getSlot(2);
                if (a != null && b != null) {
                    a.setSkorUtama(2);
                    b.setSkorUtama(1);
                    a.setStatusHasil(Hasil.MENANG);
                    b.setStatusHasil(Hasil.KALAH);
                    m.setStatusMatch(StatusMatch.SELESAI);
                    for (Pertandingan target : preview) {
                        if (m.getNextWinMatchId() != null && target.getId() == m.getNextWinMatchId()) {
                            HasilPesertaMatch slot = target.getSlot(m.getNextWinSlot());
                            if (slot != null) {
                                slot.setPesertaId(a.getPesertaId());
                                slot.setNamaPeserta(a.getNamaTampilan());
                            }
                        }
                        if (m.getNextLoseMatchId() != null && target.getId() == m.getNextLoseMatchId()) {
                            HasilPesertaMatch slot = target.getSlot(m.getNextLoseSlot());
                            if (slot != null) {
                                slot.setPesertaId(b.getPesertaId());
                                slot.setNamaPeserta(b.getNamaTampilan());
                            }
                        }
                    }
                }
            }
        }
        return preview;
    }

    private List<Pertandingan> generateSingleElimination(
            int turnamenId, int faseId, List<PesertaTurnamen> peserta, LocalDateTime start) {
        int bracketSize = nextPowerOfTwo(Math.min(16, Math.max(2, peserta.size())));
        int totalRounds = Integer.numberOfTrailingZeros(bracketSize);
        int tempId = -1;
        List<List<Pertandingan>> rounds = new ArrayList<>();
        List<Pertandingan> all = new ArrayList<>();

        int matchesInRound = bracketSize / 2;
        for (int r = 1; r <= totalRounds; r++) {
            List<Pertandingan> roundList = new ArrayList<>();
            String prefix = labelPrefix(matchesInRound);
            for (int i = 0; i < matchesInRound; i++) {
                Pertandingan m = new Pertandingan();
                m.setId(tempId--);
                m.setTurnamenId(turnamenId);
                m.setFaseSistemId(faseId);
                m.setKodeMatch(matchesInRound == 1 ? "FINAL" : prefix + (i + 1));
                m.setKodeGrupAtauLobby("UPPER");
                m.setRondeKe(r);
                m.setSlotUrutan(i + 1);
                m.setJadwalWaktu(start.plusDays(r - 1L).withHour(13 + (i % 3) * 2).withMinute(0));
                m.setStatusMatch(StatusMatch.MENUNGGU);

                HasilPesertaMatch h1 = buatSlot(1, r == 1 ? "Menunggu Peserta" : "Pemenang " + labelPrefix(matchesInRound * 2) + (2 * i + 1));
                HasilPesertaMatch h2 = buatSlot(2, r == 1 ? "Menunggu Peserta" : "Pemenang " + labelPrefix(matchesInRound * 2) + (2 * i + 2));
                m.getDaftarHasil().add(h1);
                m.getDaftarHasil().add(h2);
                roundList.add(m);
                all.add(m);
            }
            rounds.add(roundList);
            matchesInRound /= 2;
        }

        for (int r = 0; r + 1 < rounds.size(); r++) {
            List<Pertandingan> cur = rounds.get(r);
            List<Pertandingan> nxt = rounds.get(r + 1);
            for (int i = 0; i < cur.size(); i++) {
                cur.get(i).setNextWinMatchId(nxt.get(i / 2).getId());
                cur.get(i).setNextWinSlot((i % 2) + 1);
            }
        }

        int[] seedOrder = standardSeedPairs(bracketSize);
        List<Pertandingan> r1 = rounds.get(0);
        for (int i = 0; i < r1.size(); i++) {
            Pertandingan m = r1.get(i);
            int idxA = seedOrder[i * 2] - 1;
            int idxB = seedOrder[i * 2 + 1] - 1;
            PesertaTurnamen pa = idxA < peserta.size() ? peserta.get(idxA) : null;
            PesertaTurnamen pb = idxB < peserta.size() ? peserta.get(idxB) : null;
            isiPesertaSlot(m.getSlot(1), pa, "BYE");
            isiPesertaSlot(m.getSlot(2), pb, "BYE");

            if (pa != null && pb != null) {
                m.setStatusMatch(StatusMatch.SIAP);
            } else if (pa != null || pb != null) {
                PesertaTurnamen autoWin = pa != null ? pa : pb;
                HasilPesertaMatch wSlot = pa != null ? m.getSlot(1) : m.getSlot(2);
                HasilPesertaMatch lSlot = pa != null ? m.getSlot(2) : m.getSlot(1);
                wSlot.setStatusHasil(Hasil.MENANG);
                wSlot.setSkorUtama(1);
                wSlot.setPoinDiperoleh(1);
                lSlot.setStatusHasil(Hasil.KALAH);
                m.setCatatanHasil("BYE");
                m.setStatusMatch(StatusMatch.SELESAI);
                if (m.getNextWinMatchId() != null) {
                    Pertandingan next = cariById(all, m.getNextWinMatchId());
                    if (next != null) {
                        isiPesertaSlot(next.getSlot(m.getNextWinSlot()), autoWin, "Menunggu Pemenang");
                        cekSiap(next);
                    }
                }
            }
        }
        return all;
    }

    private List<Pertandingan> generateDoubleElimination(
            int turnamenId, int faseId, List<PesertaTurnamen> peserta, LocalDateTime start, boolean withReset) {
        int bracketSize = nextPowerOfTwo(Math.min(8, Math.max(4, peserta.size())));
        int tempId = -1;
        List<Pertandingan> all = new ArrayList<>();

        if (bracketSize == 4) {
            Pertandingan ubSf1 = buatMatchK(tempId--, turnamenId, faseId, "UB-SF1", "UPPER", 1, 1, start, "Seed 1", "Seed 4");
            Pertandingan ubSf2 = buatMatchK(tempId--, turnamenId, faseId, "UB-SF2", "UPPER", 1, 2, start.plusHours(2), "Seed 2", "Seed 3");
            Pertandingan ubF = buatMatchK(tempId--, turnamenId, faseId, "UB-F", "UPPER", 2, 1, start.plusDays(1), "Pemenang UB-SF1", "Pemenang UB-SF2");
            Pertandingan lbR1 = buatMatchK(tempId--, turnamenId, faseId, "LB-R1", "LOWER", 1, 1, start.plusDays(1).plusHours(2), "Kalah UB-SF1", "Kalah UB-SF2");
            Pertandingan lbF = buatMatchK(tempId--, turnamenId, faseId, "LB-F", "LOWER", 2, 1, start.plusDays(2), "Kalah UB-F", "Pemenang LB-R1");
            Pertandingan gf = buatMatchK(tempId--, turnamenId, faseId, "GF", "GRAND_FINAL", 3, 1, start.plusDays(3), "Juara Upper", "Juara Lower");

            ubSf1.setNextWinMatchId(ubF.getId()); ubSf1.setNextWinSlot(1);
            ubSf1.setNextLoseMatchId(lbR1.getId()); ubSf1.setNextLoseSlot(1);
            ubSf2.setNextWinMatchId(ubF.getId()); ubSf2.setNextWinSlot(2);
            ubSf2.setNextLoseMatchId(lbR1.getId()); ubSf2.setNextLoseSlot(2);
            ubF.setNextWinMatchId(gf.getId()); ubF.setNextWinSlot(1);
            ubF.setNextLoseMatchId(lbF.getId()); ubF.setNextLoseSlot(1);
            lbR1.setNextWinMatchId(lbF.getId()); lbR1.setNextWinSlot(2);
            lbF.setNextWinMatchId(gf.getId()); lbF.setNextWinSlot(2);

            isiSeedKeMatch(ubSf1, peserta, 0, 3);
            isiSeedKeMatch(ubSf2, peserta, 1, 2);
            all.addAll(List.of(ubSf1, ubSf2, ubF, lbR1, lbF, gf));
            if (withReset) {
                Pertandingan gfReset = buatMatchK(tempId--, turnamenId, faseId, "GF-RESET", "GRAND_FINAL", 4, 1,
                        start.plusDays(3).plusHours(3), "Kalah GF (Jika Reset)", "Pemenang GF (Lower)");
                gf.setNextLoseMatchId(gfReset.getId());
                gf.setNextLoseSlot(1);
                all.add(gfReset);
            }
            return all;
        }

        // Double Elimination 8 Tim
        Pertandingan[] ubQf = new Pertandingan[4];
        for (int i = 0; i < 4; i++) {
            ubQf[i] = buatMatchK(tempId--, turnamenId, faseId, "UB-QF" + (i + 1), "UPPER", 1, i + 1,
                    start.plusHours(i * 2L), "Seed " + (i + 1), "Lawan");
        }
        Pertandingan[] ubSf = new Pertandingan[2];
        for (int i = 0; i < 2; i++) {
            ubSf[i] = buatMatchK(tempId--, turnamenId, faseId, "UB-SF" + (i + 1), "UPPER", 2, i + 1,
                    start.plusDays(1).plusHours(i * 2L), "Pemenang UB-QF" + (2 * i + 1), "Pemenang UB-QF" + (2 * i + 2));
        }
        Pertandingan ubF = buatMatchK(tempId--, turnamenId, faseId, "UB-F", "UPPER", 3, 1,
                start.plusDays(2), "Pemenang UB-SF1", "Pemenang UB-SF2");

        Pertandingan[] lbR1 = new Pertandingan[2];
        for (int i = 0; i < 2; i++) {
            lbR1[i] = buatMatchK(tempId--, turnamenId, faseId, "LB-R1-" + (i + 1), "LOWER", 1, i + 1,
                    start.plusDays(1).plusHours(4 + i * 2L), "Kalah UB-QF" + (2 * i + 1), "Kalah UB-QF" + (2 * i + 2));
        }
        Pertandingan[] lbR2 = new Pertandingan[2];
        for (int i = 0; i < 2; i++) {
            lbR2[i] = buatMatchK(tempId--, turnamenId, faseId, "LB-R2-" + (i + 1), "LOWER", 2, i + 1,
                    start.plusDays(2).plusHours(2 + i * 2L), "Kalah UB-SF" + (2 - i), "Pemenang LB-R1-" + (i + 1));
        }
        Pertandingan lbSf = buatMatchK(tempId--, turnamenId, faseId, "LB-SF", "LOWER", 3, 1,
                start.plusDays(3), "Pemenang LB-R2-1", "Pemenang LB-R2-2");
        Pertandingan lbF = buatMatchK(tempId--, turnamenId, faseId, "LB-F", "LOWER", 4, 1,
                start.plusDays(3).plusHours(3), "Kalah UB-F", "Pemenang LB-SF");
        Pertandingan gf = buatMatchK(tempId--, turnamenId, faseId, "GF", "GRAND_FINAL", 4, 1,
                start.plusDays(4), "Juara Upper", "Juara Lower");

        for (int i = 0; i < 4; i++) {
            ubQf[i].setNextWinMatchId(ubSf[i / 2].getId());
            ubQf[i].setNextWinSlot((i % 2) + 1);
            ubQf[i].setNextLoseMatchId(lbR1[i / 2].getId());
            ubQf[i].setNextLoseSlot((i % 2) + 1);
        }
        for (int i = 0; i < 2; i++) {
            ubSf[i].setNextWinMatchId(ubF.getId());
            ubSf[i].setNextWinSlot(i + 1);
            ubSf[i].setNextLoseMatchId(lbR2[1 - i].getId());
            ubSf[i].setNextLoseSlot(1);

            lbR1[i].setNextWinMatchId(lbR2[i].getId());
            lbR1[i].setNextWinSlot(2);

            lbR2[i].setNextWinMatchId(lbSf.getId());
            lbR2[i].setNextWinSlot(i + 1);
        }
        ubF.setNextWinMatchId(gf.getId());
        ubF.setNextWinSlot(1);
        ubF.setNextLoseMatchId(lbF.getId());
        ubF.setNextLoseSlot(1);
        lbSf.setNextWinMatchId(lbF.getId());
        lbSf.setNextWinSlot(2);
        lbF.setNextWinMatchId(gf.getId());
        lbF.setNextWinSlot(2);

        int[] pairs = standardSeedPairs(8);
        for (int i = 0; i < 4; i++) {
            isiSeedKeMatch(ubQf[i], peserta, pairs[i * 2] - 1, pairs[i * 2 + 1] - 1);
            HasilPesertaMatch s1 = ubQf[i].getSlot(1);
            HasilPesertaMatch s2 = ubQf[i].getSlot(2);
            if (s1.getPesertaId() != null && s2.getPesertaId() == null) {
                ubQf[i].setStatusMatch(StatusMatch.SELESAI);
                ubQf[i].setCatatanHasil("Auto-BYE");
                s1.setStatusHasil(Hasil.MENANG);
                s1.setPoinDiperoleh(1.0);
                s2.setStatusHasil(Hasil.KALAH);
                Pertandingan nextWin = ubSf[i / 2];
                HasilPesertaMatch winSlot = nextWin.getSlot(ubQf[i].getNextWinSlot());
                winSlot.setPesertaId(s1.getPesertaId());
                winSlot.setNamaPeserta(s1.getNamaPeserta());
                cekSiap(nextWin);
                HasilPesertaMatch loseSlot = lbR1[i / 2].getSlot(ubQf[i].getNextLoseSlot());
                loseSlot.setPlaceholderTeks("BYE");
            }
        }
        for (int i = 0; i < 2; i++) {
            HasilPesertaMatch ls1 = lbR1[i].getSlot(1);
            HasilPesertaMatch ls2 = lbR1[i].getSlot(2);
            if (ls1.getPesertaId() == null && ls2.getPesertaId() == null
                    && "BYE".equalsIgnoreCase(ls1.getPlaceholderTeks())
                    && "BYE".equalsIgnoreCase(ls2.getPlaceholderTeks())) {
                lbR1[i].setStatusMatch(StatusMatch.SELESAI);
                lbR1[i].setCatatanHasil("Double BYE");
                lbR2[i].getSlot(lbR1[i].getNextWinSlot()).setPlaceholderTeks("BYE");
            }
        }

        all.addAll(List.of(ubQf));
        all.addAll(List.of(ubSf));
        all.add(ubF);
        all.addAll(List.of(lbR1));
        all.addAll(List.of(lbR2));
        all.add(lbSf);
        all.add(lbF);
        all.add(gf);
        if (withReset) {
            Pertandingan gfReset = buatMatchK(tempId--, turnamenId, faseId, "GF-RESET", "GRAND_FINAL", 5, 1,
                    start.plusDays(4).plusHours(3), "Kalah GF (Jika Reset)", "Pemenang GF (Lower)");
            gf.setNextLoseMatchId(gfReset.getId());
            gf.setNextLoseSlot(1);
            all.add(gfReset);
        }
        return all;
    }

    /** Hybrid Playoff 6 Tim (Standar MPL Indonesia): PI-1 (3v6) & PI-2 (4v5) Single Elim -> UB-SF1 (1vP1) & UB-SF2 (2vP2) DE. */
    private List<Pertandingan> generateHybridPlayoff6(
            int turnamenId, int faseId, List<PesertaTurnamen> peserta, LocalDateTime start) {
        int tempId = -1;
        Pertandingan pi1 = buatMatchK(tempId--, turnamenId, faseId, "PI-1", "UPPER", 1, 1, start, "Seed 3", "Seed 6");
        Pertandingan pi2 = buatMatchK(tempId--, turnamenId, faseId, "PI-2", "UPPER", 1, 2, start.plusHours(2), "Seed 4", "Seed 5");

        Pertandingan ubSf1 = buatMatchK(tempId--, turnamenId, faseId, "UB-SF1", "UPPER", 2, 1, start.plusDays(1), "Seed 1 (Bye)", "Pemenang PI-1");
        Pertandingan ubSf2 = buatMatchK(tempId--, turnamenId, faseId, "UB-SF2", "UPPER", 2, 2, start.plusDays(1).plusHours(2), "Seed 2 (Bye)", "Pemenang PI-2");
        Pertandingan ubF = buatMatchK(tempId--, turnamenId, faseId, "UB-F", "UPPER", 3, 1, start.plusDays(2), "Pemenang UB-SF1", "Pemenang UB-SF2");

        Pertandingan lbR1 = buatMatchK(tempId--, turnamenId, faseId, "LB-R1", "LOWER", 2, 1, start.plusDays(2).plusHours(2), "Kalah UB-SF1", "Kalah UB-SF2");
        Pertandingan lbF = buatMatchK(tempId--, turnamenId, faseId, "LB-F", "LOWER", 3, 1, start.plusDays(3), "Kalah UB-F", "Pemenang LB-R1");
        Pertandingan gf = buatMatchK(tempId--, turnamenId, faseId, "GF", "GRAND_FINAL", 4, 1, start.plusDays(4), "Juara Upper", "Juara Lower");

        // Play-In adalah Single Elimination (nextLose = null => langsung gugur)
        pi1.setNextWinMatchId(ubSf1.getId()); pi1.setNextWinSlot(2);
        pi2.setNextWinMatchId(ubSf2.getId()); pi2.setNextWinSlot(2);

        ubSf1.setNextWinMatchId(ubF.getId()); ubSf1.setNextWinSlot(1);
        ubSf1.setNextLoseMatchId(lbR1.getId()); ubSf1.setNextLoseSlot(1);
        ubSf2.setNextWinMatchId(ubF.getId()); ubSf2.setNextWinSlot(2);
        ubSf2.setNextLoseMatchId(lbR1.getId()); ubSf2.setNextLoseSlot(2);
        ubF.setNextWinMatchId(gf.getId()); ubF.setNextWinSlot(1);
        ubF.setNextLoseMatchId(lbF.getId()); ubF.setNextLoseSlot(1);
        lbR1.setNextWinMatchId(lbF.getId()); lbR1.setNextWinSlot(2);
        lbF.setNextWinMatchId(gf.getId()); lbF.setNextWinSlot(2);

        isiSeedKeMatch(pi1, peserta, 2, 5);
        isiSeedKeMatch(pi2, peserta, 3, 4);
        isiPesertaSlot(ubSf1.getSlot(1), peserta.get(0), "Seed 1");
        isiPesertaSlot(ubSf2.getSlot(1), peserta.get(1), "Seed 2");

        return new ArrayList<>(List.of(pi1, pi2, ubSf1, ubSf2, ubF, lbR1, lbF, gf));
    }

    private Pertandingan buatMatchK(
            int id, int turnamenId, int faseId, String kode, String bracket,
            int ronde, int slot, LocalDateTime waktu, String ph1, String ph2) {
        Pertandingan m = new Pertandingan();
        m.setId(id);
        m.setTurnamenId(turnamenId);
        m.setFaseSistemId(faseId);
        m.setKodeMatch(kode);
        m.setKodeGrupAtauLobby(bracket);
        m.setRondeKe(ronde);
        m.setSlotUrutan(slot);
        m.setJadwalWaktu(waktu);
        m.setStatusMatch(StatusMatch.MENUNGGU);
        m.getDaftarHasil().add(buatSlot(1, ph1));
        m.getDaftarHasil().add(buatSlot(2, ph2));
        return m;
    }

    private HasilPesertaMatch buatSlot(int slotKe, String placeholder) {
        HasilPesertaMatch h = new HasilPesertaMatch();
        h.setSlotKe(slotKe);
        h.setPlaceholderTeks(placeholder);
        h.setStatusHasil(Hasil.MENUNGGU);
        return h;
    }

    private void isiPesertaSlot(HasilPesertaMatch h, PesertaTurnamen p, String fallback) {
        if (p != null) {
            h.setPesertaId(p.getId());
            h.setNamaPeserta(p.getNamaTampilan());
        } else {
            h.setPesertaId(null);
            h.setNamaPeserta(null);
            h.setPlaceholderTeks(fallback);
        }
    }

    private void isiSeedKeMatch(Pertandingan m, List<PesertaTurnamen> peserta, int idxA, int idxB) {
        PesertaTurnamen pa = idxA >= 0 && idxA < peserta.size() ? peserta.get(idxA) : null;
        PesertaTurnamen pb = idxB >= 0 && idxB < peserta.size() ? peserta.get(idxB) : null;
        isiPesertaSlot(m.getSlot(1), pa, "BYE");
        isiPesertaSlot(m.getSlot(2), pb, "BYE");
        if (pa != null && pb != null) {
            m.setStatusMatch(StatusMatch.SIAP);
        }
    }

    private void cekSiap(Pertandingan m) {
        if (m.isSiapDimainkan() && m.getStatusMatch() == StatusMatch.MENUNGGU) {
            m.setStatusMatch(StatusMatch.SIAP);
        }
    }

    private Pertandingan cariById(List<Pertandingan> list, int id) {
        for (Pertandingan p : list) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    public static int nextPowerOfTwo(int n) {
        int p = 1;
        while (p < n) {
            p *= 2;
        }
        return p;
    }

    private static String labelPrefix(int matchesInRound) {
        return switch (matchesInRound) {
            case 1 -> "F";
            case 2 -> "SF";
            case 4 -> "QF";
            default -> "R16-";
        };
    }

    private static int[] standardSeedPairs(int size) {
        return switch (size) {
            case 2 -> new int[] {1, 2};
            case 4 -> new int[] {1, 4, 2, 3};
            case 8 -> new int[] {1, 8, 4, 5, 2, 7, 3, 6};
            default -> new int[] {1, 16, 8, 9, 4, 13, 5, 12, 2, 15, 7, 10, 3, 14, 6, 11};
        };
    }
}

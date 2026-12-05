package arenaforge.service;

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
 * Engine GSL_GROUP (ESL Snapdragon Pro Series / M4 / M5 / MSC):
 * Setiap grup 4 tim memainkan tepat 5 pertandingan Double Elimination Mini-Bracket:
 * M1 (1v4), M2 (2v3), WIN (Pemenang M1 vs Pemenang M2 -> Seed 1 Lolos),
 * ELIM (Kalah M1 vs Kalah M2 -> Kalah Gugur), DEC (Kalah WIN vs Pemenang ELIM -> Seed 2 Lolos).
 */
public class GslGroupEngine implements StageEngine {

    @Override
    public TipeFase getTipeFase() {
        return TipeFase.GSL_GROUP;
    }

    @Override
    public List<Pertandingan> generateMatches(
            Turnamen turnamen,
            FaseTurnamen fase,
            List<PesertaTurnamen> peserta,
            LocalDateTime waktuMulai) throws AturanTurnamenException {
        if (peserta == null || peserta.size() < 4 || peserta.size() % 4 != 0) {
            throw new AturanTurnamenException(
                    "GSL Group Stage membutuhkan jumlah peserta kelipatan 4 per grup (4, 8, 16, dst; saat ini "
                            + (peserta == null ? 0 : peserta.size()) + ").");
        }
        LocalDateTime start = waktuMulai != null ? waktuMulai : LocalDateTime.now().plusHours(2);
        int jmlGrup = Math.max(1, Math.min(fase.getJumlahGrupAtauPot(), peserta.size() / 4));
        List<List<PesertaTurnamen>> groups = new ArrayList<>();
        for (int g = 0; g < jmlGrup; g++) {
            groups.add(new ArrayList<>());
        }
        for (int i = 0; i < peserta.size(); i++) {
            int gIdx = i % jmlGrup;
            PesertaTurnamen p = peserta.get(i);
            p.setGrupAwal("Grup " + (char) ('A' + gIdx));
            groups.get(gIdx).add(p);
        }

        List<Pertandingan> all = new ArrayList<>();
        int tempId = -1;
        for (int g = 0; g < jmlGrup; g++) {
            char huruf = (char) ('A' + g);
            String grupNama = "Grup " + huruf;
            String prefix = "G" + huruf + "-";
            List<PesertaTurnamen> mem = groups.get(g);
            PesertaTurnamen p1 = mem.size() > 0 ? mem.get(0) : null;
            PesertaTurnamen p2 = mem.size() > 1 ? mem.get(1) : null;
            PesertaTurnamen p3 = mem.size() > 2 ? mem.get(2) : null;
            PesertaTurnamen p4 = mem.size() > 3 ? mem.get(3) : null;

            LocalDateTime base = start.plusHours(g * 2L);
            Pertandingan m1 = buatMatch(tempId--, turnamen.getId(), fase.getId(), prefix + "M1", grupNama, 1, 1, base, p1, p4, "Seed 1", "Seed 4");
            Pertandingan m2 = buatMatch(tempId--, turnamen.getId(), fase.getId(), prefix + "M2", grupNama, 1, 2, base.plusHours(1), p2, p3, "Seed 2", "Seed 3");
            Pertandingan win = buatMatch(tempId--, turnamen.getId(), fase.getId(), prefix + "WIN", grupNama, 2, 1, base.plusDays(1), null, null, "Pemenang " + prefix + "M1", "Pemenang " + prefix + "M2");
            Pertandingan elim = buatMatch(tempId--, turnamen.getId(), fase.getId(), prefix + "ELIM", grupNama, 2, 2, base.plusDays(1).plusHours(2), null, null, "Kalah " + prefix + "M1", "Kalah " + prefix + "M2");
            Pertandingan dec = buatMatch(tempId--, turnamen.getId(), fase.getId(), prefix + "DEC", grupNama, 3, 1, base.plusDays(2), null, null, "Kalah " + prefix + "WIN", "Pemenang " + prefix + "ELIM");

            m1.setNextWinMatchId(win.getId()); m1.setNextWinSlot(1);
            m1.setNextLoseMatchId(elim.getId()); m1.setNextLoseSlot(1);
            m2.setNextWinMatchId(win.getId()); m2.setNextWinSlot(2);
            m2.setNextLoseMatchId(elim.getId()); m2.setNextLoseSlot(2);
            win.setNextLoseMatchId(dec.getId()); win.setNextLoseSlot(1);
            elim.setNextWinMatchId(dec.getId()); elim.setNextWinSlot(2);

            all.addAll(List.of(m1, m2, win, elim, dec));
        }
        return all;
    }

    @Override
    public List<Pertandingan> generatePreviewMatches(FaseTurnamen fase) {
        int cap = Math.max(4, Math.min(8, fase.getKapasitasFase()));
        List<PesertaTurnamen> dummy = new ArrayList<>();
        for (int i = 1; i <= cap; i++) {
            dummy.add(new PesertaTurnamen(-i, 0, null, null, "Tim #" + i));
        }
        try {
            Turnamen t = new Turnamen();
            t.setId(1);
            List<Pertandingan> list = generateMatches(t, fase, dummy, LocalDateTime.now().plusDays(1));
            if (list.size() >= 5) {
                Pertandingan m1 = list.get(0);
                m1.getSlot(1).setSkorUtama(2); m1.getSlot(1).setStatusHasil(Hasil.MENANG);
                m1.getSlot(2).setSkorUtama(0); m1.getSlot(2).setStatusHasil(Hasil.KALAH);
                m1.setStatusMatch(StatusMatch.SELESAI);
                list.get(2).getSlot(1).setPesertaId(m1.getSlot(1).getPesertaId());
                list.get(2).getSlot(1).setNamaPeserta(m1.getSlot(1).getNamaTampilan());
                list.get(3).getSlot(1).setPesertaId(m1.getSlot(2).getPesertaId());
                list.get(3).getSlot(1).setNamaPeserta(m1.getSlot(2).getNamaTampilan());
            }
            return list;
        } catch (AturanTurnamenException e) {
            return List.of();
        }
    }

    private Pertandingan buatMatch(
            int id, int turnamenId, int faseId, String kode, String grup, int ronde, int slot,
            LocalDateTime waktu, PesertaTurnamen a, PesertaTurnamen b, String phA, String phB) {
        Pertandingan m = new Pertandingan();
        m.setId(id);
        m.setTurnamenId(turnamenId);
        m.setFaseSistemId(faseId);
        m.setKodeMatch(kode);
        m.setKodeGrupAtauLobby(grup);
        m.setRondeKe(ronde);
        m.setSlotUrutan(slot);
        m.setJadwalWaktu(waktu);
        m.setStatusMatch(a != null && b != null ? StatusMatch.SIAP : StatusMatch.MENUNGGU);
        m.getDaftarHasil().add(buatSlot(1, a, phA));
        m.getDaftarHasil().add(buatSlot(2, b, phB));
        return m;
    }

    private HasilPesertaMatch buatSlot(int slotKe, PesertaTurnamen p, String placeholder) {
        HasilPesertaMatch h = new HasilPesertaMatch();
        h.setSlotKe(slotKe);
        if (p != null) {
            h.setPesertaId(p.getId());
            h.setNamaPeserta(p.getNamaTampilan());
        }
        h.setPlaceholderTeks(placeholder);
        h.setStatusHasil(Hasil.MENUNGGU);
        return h;
    }
}

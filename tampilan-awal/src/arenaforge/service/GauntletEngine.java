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
 * Engine GAUNTLET (Stepladder / King of the Hill / Crew Battle KOTH):
 * Peserta berperingkat terbawah bertarung naik melawan unggulan lebih tinggi satu per satu hingga menantang Seed #1 di Grand Final.
 */
public class GauntletEngine implements StageEngine {

    @Override
    public TipeFase getTipeFase() {
        return TipeFase.GAUNTLET;
    }

    @Override
    public List<Pertandingan> generateMatches(
            Turnamen turnamen,
            FaseTurnamen fase,
            List<PesertaTurnamen> peserta,
            LocalDateTime waktuMulai) throws AturanTurnamenException {
        if (peserta == null || peserta.size() < 2) {
            throw new AturanTurnamenException("Gauntlet Stepladder membutuhkan minimal 2 peserta.");
        }
        LocalDateTime start = waktuMulai != null ? waktuMulai : LocalDateTime.now().plusHours(2);
        int n = peserta.size();
        int totalMatches = n - 1;
        List<Pertandingan> matches = new ArrayList<>(totalMatches);
        int tempId = -1;

        for (int idx = 0; idx < totalMatches; idx++) {
            int ronde = idx + 1;
            boolean isFinal = (idx == totalMatches - 1);
            String kode = isFinal ? "FINAL" : "STEP-" + ronde;
            Pertandingan m = new Pertandingan();
            m.setId(tempId--);
            m.setTurnamenId(turnamen.getId());
            m.setFaseSistemId(fase.getId());
            m.setKodeMatch(kode);
            m.setKodeGrupAtauLobby(isFinal ? "GRAND_FINAL" : "GAUNTLET");
            m.setRondeKe(ronde);
            m.setSlotUrutan(1);
            m.setJadwalWaktu(start.plusDays(idx));

            // Slot 1 selalu diisi unggulan menunggu di anak tangga ini (dari bawah: N-2, N-3, ..., 0)
            int upperIdx = n - 2 - idx;
            PesertaTurnamen upperSeed = peserta.get(upperIdx);
            HasilPesertaMatch s1 = new HasilPesertaMatch();
            s1.setSlotKe(1);
            s1.setPesertaId(upperSeed.getId());
            s1.setNamaPeserta(upperSeed.getNamaTampilan());
            s1.setPlaceholderTeks("Seed #" + (upperIdx + 1));
            s1.setStatusHasil(Hasil.MENUNGGU);

            HasilPesertaMatch s2 = new HasilPesertaMatch();
            s2.setSlotKe(2);
            if (idx == 0) {
                PesertaTurnamen bottom = peserta.get(n - 1);
                s2.setPesertaId(bottom.getId());
                s2.setNamaPeserta(bottom.getNamaTampilan());
                s2.setPlaceholderTeks("Seed #" + n);
                m.setStatusMatch(StatusMatch.SIAP);
            } else {
                s2.setPlaceholderTeks("Pemenang STEP-" + idx);
                m.setStatusMatch(StatusMatch.MENUNGGU);
            }
            s2.setStatusHasil(Hasil.MENUNGGU);

            m.getDaftarHasil().add(s1);
            m.getDaftarHasil().add(s2);
            matches.add(m);
        }

        for (int i = 0; i + 1 < matches.size(); i++) {
            matches.get(i).setNextWinMatchId(matches.get(i + 1).getId());
            matches.get(i).setNextWinSlot(2);
        }
        return matches;
    }

    @Override
    public List<Pertandingan> generatePreviewMatches(FaseTurnamen fase) {
        int cap = Math.max(3, Math.min(8, fase.getKapasitasFase()));
        List<PesertaTurnamen> dummy = new ArrayList<>();
        for (int i = 1; i <= cap; i++) {
            dummy.add(new PesertaTurnamen(-i, 0, null, null, "Seed #" + i));
        }
        try {
            Turnamen t = new Turnamen();
            t.setId(1);
            List<Pertandingan> list = generateMatches(t, fase, dummy, LocalDateTime.now().plusDays(1));
            if (list.size() >= 2) {
                Pertandingan first = list.get(0);
                HasilPesertaMatch win = first.getSlot(1);
                win.setSkorUtama(3); win.setStatusHasil(Hasil.MENANG);
                first.getSlot(2).setSkorUtama(1); first.getSlot(2).setStatusHasil(Hasil.KALAH);
                first.setStatusMatch(StatusMatch.SELESAI);
                list.get(1).getSlot(2).setPesertaId(win.getPesertaId());
                list.get(1).getSlot(2).setNamaPeserta(win.getNamaTampilan());
                list.get(1).setStatusMatch(StatusMatch.SIAP);
            }
            return list;
        } catch (AturanTurnamenException e) {
            return List.of();
        }
    }
}

package arenaforge.service;

import arenaforge.model.AturanTurnamenException;
import arenaforge.model.FaseTurnamen;
import arenaforge.model.Pertandingan;
import arenaforge.model.PesertaTurnamen;
import arenaforge.model.TipeFase;
import arenaforge.model.Turnamen;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Engine TEAM_MATCH_SERIES (FIDE Team Chess Olympiad 4 Papan / IFeL Multi-Mode Series):
 * Menggunakan rotasi Berger beregu untuk menyusun pertemuan antartim di mana skor per match berupa total Board/Series Points.
 */
public class TeamSeriesEngine implements StageEngine {
    private final GroupRobinEngine delegate = new GroupRobinEngine();

    @Override
    public TipeFase getTipeFase() {
        return TipeFase.TEAM_MATCH_SERIES;
    }

    @Override
    public List<Pertandingan> generateMatches(
            Turnamen turnamen,
            FaseTurnamen fase,
            List<PesertaTurnamen> peserta,
            LocalDateTime waktuMulai) throws AturanTurnamenException {
        if (peserta == null || peserta.size() < 2) {
            throw new AturanTurnamenException("Team Match Series membutuhkan minimal 2 tim.");
        }
        List<Pertandingan> list = delegate.generateMatches(turnamen, fase, peserta, waktuMulai);
        for (Pertandingan m : list) {
            if ("Grup A".equals(m.getKodeGrupAtauLobby()) && fase.getJumlahGrupAtauPot() == 1) {
                m.setKodeGrupAtauLobby("Liga Beregu (" + fase.getFormatBoAtauRonde() + ")");
            }
        }
        return list;
    }

    @Override
    public List<Pertandingan> generatePreviewMatches(FaseTurnamen fase) {
        int cap = Math.max(4, Math.min(8, fase.getKapasitasFase()));
        List<PesertaTurnamen> dummy = new ArrayList<>();
        for (int i = 1; i <= cap; i++) {
            dummy.add(new PesertaTurnamen(-i, 0, null, null, "Kontingen #" + i));
        }
        try {
            Turnamen t = new Turnamen();
            t.setId(1);
            List<Pertandingan> list = generateMatches(t, fase, dummy, LocalDateTime.now().plusDays(1));
            if (!list.isEmpty()) {
                Pertandingan m = list.get(0);
                m.getSlot(1).setSkorUtama(2.5);
                m.getSlot(1).setPoinDiperoleh(fase.getPoinMenangGrup());
                m.getSlot(1).setStatusHasil(arenaforge.model.Hasil.MENANG);
                m.getSlot(2).setSkorUtama(1.5);
                m.getSlot(2).setPoinDiperoleh(0.0);
                m.getSlot(2).setStatusHasil(arenaforge.model.Hasil.KALAH);
                m.setCatatanHasil("Board 2.5 - 1.5");
                m.setStatusMatch(arenaforge.model.StatusMatch.SELESAI);
            }
            return list;
        } catch (AturanTurnamenException e) {
            return List.of();
        }
    }
}

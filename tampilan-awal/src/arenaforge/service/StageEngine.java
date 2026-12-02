package arenaforge.service;

import arenaforge.model.AturanTurnamenException;
import arenaforge.model.FaseTurnamen;
import arenaforge.model.Pertandingan;
import arenaforge.model.PesertaTurnamen;
import arenaforge.model.TipeFase;
import arenaforge.model.Turnamen;
import java.time.LocalDateTime;
import java.util.List;

/** Kontrak Engine Polimorfik untuk men-generate jadwal/bagan sebuah fase maupun preview visualnya. */
public interface StageEngine {
    TipeFase getTipeFase();

    List<Pertandingan> generateMatches(
            Turnamen turnamen,
            FaseTurnamen fase,
            List<PesertaTurnamen> peserta,
            LocalDateTime waktuMulai) throws AturanTurnamenException;

    List<Pertandingan> generatePreviewMatches(FaseTurnamen fase);
}

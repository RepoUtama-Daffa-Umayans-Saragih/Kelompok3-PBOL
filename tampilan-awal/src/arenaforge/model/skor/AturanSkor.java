package arenaforge.model.skor;

import arenaforge.model.AturanTurnamenException;
import arenaforge.model.BarisKlasemen;
import arenaforge.model.FaseTurnamen;
import arenaforge.model.Pertandingan;
import arenaforge.model.TipeSkor;
import java.util.Comparator;

/** Kontrak Strategy Pattern untuk validasi input skor, perhitungan poin, dan sorting klasemen. */
public interface AturanSkor {
    TipeSkor getTipeSkor();

    String getRingkasanAturan(FaseTurnamen fase);

    void validasiDanHitung(Pertandingan match, FaseTurnamen fase) throws AturanTurnamenException;

    Comparator<BarisKlasemen> komparatorKlasemen(FaseTurnamen fase);

    String[] kolomKlasemen();

    Object[] ekstrakBarisTabel(int peringkat, BarisKlasemen baris);
}

package arenaforge.model.skor;

import arenaforge.model.AturanTurnamenException;
import arenaforge.model.BarisKlasemen;
import arenaforge.model.FaseTurnamen;
import arenaforge.model.Hasil;
import arenaforge.model.HasilPesertaMatch;
import arenaforge.model.Pertandingan;
import arenaforge.model.StatusMatch;
import arenaforge.model.TipeSkor;
import java.util.Comparator;

/**
 * Strategi skor Online Timed Arena (Lichess / Chess.com Arena):
 * Dasar: Menang = 2, Remis = 1, Kalah = 0; Bonus Berserk (+1 saat menang);
 * Bonus Win Streak Flame (Menang = 4, Remis = 2 setelah >=2 menang beruntun) diterapkan di StandingsService.
 */
public class SkorArenaStreak implements AturanSkor {

    @Override
    public TipeSkor getTipeSkor() {
        return TipeSkor.SKOR_ARENA_STREAK;
    }

    @Override
    public String getRingkasanAturan(FaseTurnamen fase) {
        int dur = fase.getDurasiMenit() > 0 ? fase.getDurasiMenit() : 90;
        return "Arena " + dur + " Menit: Menang 2 (Flame 4) / Remis 1 (2) / Berserk +1";
    }

    @Override
    public void validasiDanHitung(Pertandingan match, FaseTurnamen fase) throws AturanTurnamenException {
        if (match.getDaftarHasil().size() != 2) {
            throw new AturanTurnamenException("Partai Arena harus memiliki tepat 2 pemain.");
        }
        HasilPesertaMatch putih = match.getSlot(1);
        HasilPesertaMatch hitam = match.getSlot(2);
        if (putih == null || hitam == null || putih.getPesertaId() == null || hitam.getPesertaId() == null) {
            throw new AturanTurnamenException("Kedua pemain (Putih & Hitam) harus terisi.");
        }
        double p = putih.getSkorUtama();
        double h = hitam.getSkorUtama();
        boolean putihMenang = Math.abs(p - 1.0) < 1e-6 && Math.abs(h) < 1e-6;
        boolean hitamMenang = Math.abs(p) < 1e-6 && Math.abs(h - 1.0) < 1e-6;
        boolean remis = Math.abs(p - 0.5) < 1e-6 && Math.abs(h - 0.5) < 1e-6;
        if (!putihMenang && !hitamMenang && !remis) {
            throw new AturanTurnamenException("Skor Arena per partai harus 1 - 0, 0.5 - 0.5 (Remis), atau 0 - 1.");
        }

        if (remis) {
            putih.setStatusHasil(Hasil.SERI);
            hitam.setStatusHasil(Hasil.SERI);
            putih.setPoinDiperoleh(1.0);
            hitam.setPoinDiperoleh(1.0);
            match.setCatatanHasil("1 - 1 (Remis)");
        } else if (putihMenang) {
            putih.setStatusHasil(Hasil.MENANG);
            hitam.setStatusHasil(Hasil.KALAH);
            double pts = putih.isBerserk() ? 3.0 : 2.0;
            putih.setPoinDiperoleh(pts);
            hitam.setPoinDiperoleh(0.0);
            match.setCatatanHasil((putih.isBerserk() ? "3 - 0 (Berserk +1)" : "2 - 0"));
        } else {
            putih.setStatusHasil(Hasil.KALAH);
            hitam.setStatusHasil(Hasil.MENANG);
            double pts = hitam.isBerserk() ? 3.0 : 2.0;
            putih.setPoinDiperoleh(0.0);
            hitam.setPoinDiperoleh(pts);
            match.setCatatanHasil((hitam.isBerserk() ? "0 - 3 (Berserk +1)" : "0 - 2"));
        }
        match.setStatusMatch(StatusMatch.SELESAI);
    }

    @Override
    public Comparator<BarisKlasemen> komparatorKlasemen(FaseTurnamen fase) {
        return Comparator.comparingDouble(BarisKlasemen::getTotalPoin)
                .thenComparingInt(BarisKlasemen::getMenang)
                .thenComparingInt(BarisKlasemen::getMaxWinStreak)
                .reversed();
    }

    @Override
    public String[] kolomKlasemen() {
        return new String[] {"#", "Pemain", "Main", "M", "S", "K", "Streak", "Poin Arena", "Status"};
    }

    @Override
    public Object[] ekstrakBarisTabel(int peringkat, BarisKlasemen b) {
        String st = b.getWinStreak() >= 2 ? "FLAME (" + b.getWinStreak() + ")" : (b.isLolos() ? "LOLOS" : "AKTIF");
        return new Object[] {
            peringkat,
            b.getPeserta().getNamaTampilan(),
            b.getMain(),
            b.getMenang(),
            b.getSeri(),
            b.getKalah(),
            b.getMaxWinStreak() >= 2 ? b.getMaxWinStreak() + "x Flame" : String.valueOf(b.getMaxWinStreak()),
            Pertandingan.formatAngka(b.getTotalPoin()),
            st
        };
    }
}

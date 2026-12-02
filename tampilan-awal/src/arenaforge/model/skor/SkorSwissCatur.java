package arenaforge.model.skor;

import arenaforge.model.AturanTurnamenException;
import arenaforge.model.BarisKlasemen;
import arenaforge.model.FaseTurnamen;
import arenaforge.model.Hasil;
import arenaforge.model.HasilPesertaMatch;
import arenaforge.model.Pertandingan;
import arenaforge.model.StatusMatch;
import arenaforge.model.TipeFase;
import arenaforge.model.TipeSkor;
import java.util.Comparator;
import java.util.Locale;

/**
 * Strategi skor Catur (Swiss / Round Robin / Quads / Knockout + Armageddon):
 * 1.0 Menang, 0.5 Remis, 0.0 Kalah + tie-breaker Buchholz Cut-1, Buchholz, dan Sonneborn-Berger.
 * Pada mode Knockout + Armageddon, remis (0.5 - 0.5) memenangkan pemain Hitam (Draw Odds).
 */
public class SkorSwissCatur implements AturanSkor {

    @Override
    public TipeSkor getTipeSkor() {
        return TipeSkor.SKOR_SWISS_CATUR;
    }

    @Override
    public String getRingkasanAturan(FaseTurnamen fase) {
        if (fase.getTipeFase() == TipeFase.KNOCKOUT) {
            return fase.hasAturanTambahan("ARMAGEDDON")
                    ? "Knockout Catur + Armageddon (5m Putih vs 4m Hitam, Remis = Hitam Menang)"
                    : "Knockout Catur 1v1 (Wajib ada pemenang seri)";
        }
        if (fase.getTipeFase() == TipeFase.GROUP_ROBIN || fase.hasAturanTambahan("TIEBREAK_SB_FIRST")) {
            return "Menang = 1 | Remis = 0.5 | Kalah = 0 (Tie-break: Sonneborn-Berger -> Wins)";
        }
        return "Menang = 1 | Remis = 0.5 | Kalah = 0 (Tie-break: BH Cut-1 -> Buchholz -> SB)";
    }

    @Override
    public void validasiDanHitung(Pertandingan match, FaseTurnamen fase) throws AturanTurnamenException {
        if (match.getDaftarHasil().size() != 2) {
            throw new AturanTurnamenException("Pertandingan Catur 1v1 harus memiliki tepat 2 pemain.");
        }
        HasilPesertaMatch putih = match.getSlot(1);
        HasilPesertaMatch hitam = match.getSlot(2);
        if (putih == null || hitam == null || putih.getPesertaId() == null || hitam.getPesertaId() == null) {
            throw new AturanTurnamenException("Kedua pemain (Putih & Hitam) harus terisi sebelum hasil dicatat.");
        }

        double p = putih.getSkorUtama();
        double h = hitam.getSkorUtama();
        if (fase.getTipeFase() == TipeFase.KNOCKOUT) {
            boolean armageddonMode = fase.hasAturanTambahan("ARMAGEDDON")
                    && match.getCatatanHasil() != null
                    && match.getCatatanHasil().toLowerCase(Locale.ROOT).contains("armageddon");
            if (Math.abs(p - h) < 1e-6) {
                if (armageddonMode && Math.abs(p - 0.5) < 1e-6) {
                    // Draw Odds Armageddon: Hitam (Slot 2) dinyatakan pemenang seri!
                    putih.setPoinDiperoleh(0.0);
                    hitam.setPoinDiperoleh(1.0);
                    putih.setStatusHasil(Hasil.KALAH);
                    hitam.setStatusHasil(Hasil.MENANG);
                    match.setCatatanHasil("Armageddon 0.5-0.5 (Hitam Menang)");
                    match.setStatusMatch(StatusMatch.SELESAI);
                    return;
                }
                throw new AturanTurnamenException("Babak Knockout Catur tidak boleh berakhir remis"
                        + (fase.hasAturanTambahan("ARMAGEDDON") ? " kecuali partai Armageddon (Hitam Menang)." : "."));
            }
            int bo = SkorBO.parseJumlahGameBO(fase.getFormatBoAtauRonde());
            if (p < 0 || h < 0 || Math.max(p, h) > Math.max(bo, 20)) {
                throw new AturanTurnamenException("Skor Knockout Catur tidak valid untuk format " + fase.getFormatBoAtauRonde() + ".");
            }
            putih.setPoinDiperoleh(p > h ? 1.0 : 0.0);
            hitam.setPoinDiperoleh(h > p ? 1.0 : 0.0);
            putih.setStatusHasil(p > h ? Hasil.MENANG : Hasil.KALAH);
            hitam.setStatusHasil(h > p ? Hasil.MENANG : Hasil.KALAH);
            String prefix = armageddonMode ? "Armageddon " : "";
            match.setCatatanHasil(prefix + Pertandingan.formatAngka(p) + " - " + Pertandingan.formatAngka(h));
        } else {
            boolean putihMenang = Math.abs(p - 1.0) < 1e-6 && Math.abs(h) < 1e-6;
            boolean hitamMenang = Math.abs(p) < 1e-6 && Math.abs(h - 1.0) < 1e-6;
            boolean remis = Math.abs(p - 0.5) < 1e-6 && Math.abs(h - 0.5) < 1e-6;
            if (!putihMenang && !hitamMenang && !remis) {
                throw new AturanTurnamenException("Skor Catur per papan harus 1 - 0, 0.5 - 0.5 (Remis), atau 0 - 1.");
            }
            putih.setSkorUtama(p);
            hitam.setSkorUtama(h);
            putih.setPoinDiperoleh(p);
            hitam.setPoinDiperoleh(h);
            if (remis) {
                putih.setStatusHasil(Hasil.SERI);
                hitam.setStatusHasil(Hasil.SERI);
            } else if (putihMenang) {
                putih.setStatusHasil(Hasil.MENANG);
                hitam.setStatusHasil(Hasil.KALAH);
            } else {
                putih.setStatusHasil(Hasil.KALAH);
                hitam.setStatusHasil(Hasil.MENANG);
            }
            match.setCatatanHasil(Pertandingan.formatAngka(p) + " - " + Pertandingan.formatAngka(h));
        }
        match.setStatusMatch(StatusMatch.SELESAI);
    }

    @Override
    public Comparator<BarisKlasemen> komparatorKlasemen(FaseTurnamen fase) {
        if (fase.getTipeFase() == TipeFase.GROUP_ROBIN || fase.hasAturanTambahan("TIEBREAK_SB_FIRST")) {
            return Comparator.comparingDouble(BarisKlasemen::getTotalPoin)
                    .thenComparingDouble(BarisKlasemen::getSonnebornBerger)
                    .thenComparingInt(BarisKlasemen::getMenang)
                    .reversed();
        }
        return Comparator.comparingDouble(BarisKlasemen::getTotalPoin)
                .thenComparingDouble(BarisKlasemen::getBuchholzCut1)
                .thenComparingDouble(BarisKlasemen::getBuchholz)
                .thenComparingDouble(BarisKlasemen::getSonnebornBerger)
                .thenComparingInt(BarisKlasemen::getMenang)
                .reversed();
    }

    @Override
    public String[] kolomKlasemen() {
        return new String[] {"#", "Pemain", "Main", "M", "Remis", "K", "Poin", "BH Cut-1", "Buchholz", "SB", "Status"};
    }

    @Override
    public Object[] ekstrakBarisTabel(int peringkat, BarisKlasemen b) {
        return new Object[] {
            peringkat,
            b.getPeserta().getNamaTampilan(),
            b.getMain(),
            b.getMenang(),
            b.getSeri(),
            b.getKalah(),
            Pertandingan.formatAngka(b.getTotalPoin()),
            String.format(Locale.US, "%.1f", b.getBuchholzCut1()),
            String.format(Locale.US, "%.1f", b.getBuchholz()),
            String.format(Locale.US, "%.1f", b.getSonnebornBerger()),
            b.isLolos() ? "LOLOS" : "AKTIF"
        };
    }
}

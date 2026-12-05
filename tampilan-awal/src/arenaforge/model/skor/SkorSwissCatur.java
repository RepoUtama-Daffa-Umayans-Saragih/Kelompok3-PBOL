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
        if (fase.getTipeFase() == TipeFase.KNOCKOUT
                || fase.getTipeFase() == TipeFase.GAUNTLET
                || fase.getTipeFase() == TipeFase.GSL_GROUP) {
            return fase.hasAturanTambahan("ARMAGEDDON")
                    ? "Knockout Catur + Armageddon (5m Putih vs 4m Hitam, Remis = Hitam Menang)"
                    : "Knockout Catur 1v1 (Wajib ada pemenang seri)";
        }
        if (fase.getTipeFase() == TipeFase.GROUP_ROBIN || fase.hasAturanTambahan("TIEBREAK_SB_FIRST")) {
            return "Menang = 1 | Remis = 0.5 | Kalah = 0 (Tie-break: Sonneborn-Berger -> Wins)";
        }
        return "Menang = 1 | Remis = 0.5 | Kalah = 0 (Tie-break: BH Cut-1 -> Buchholz -> SB)";
    }

    public static int parseJumlahPartaiCatur(String format) {
        if (format == null || format.isBlank()) {
            return 1;
        }
        String up = format.toUpperCase(Locale.ROOT).trim();
        for (int n : new int[] {12, 10, 9, 7, 6, 5, 4, 3, 2, 1}) {
            if (up.contains("BO" + n)) {
                return n;
            }
        }
        if (up.contains("GAME") || up.contains("PARTAI")) {
            StringBuilder digits = new StringBuilder();
            for (int i = 0; i < up.length(); i++) {
                char ch = up.charAt(i);
                if (Character.isDigit(ch)) {
                    digits.append(ch);
                } else if (digits.length() > 0) {
                    break;
                }
            }
            if (digits.length() > 0) {
                return Math.max(1, Math.min(20, Integer.parseInt(digits.toString())));
            }
        }
        return 1;
    }

    private static boolean isKelipatanSetengah(double v) {
        return Double.isFinite(v) && Math.abs(v * 2.0 - Math.round(v * 2.0)) < 1e-6;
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

        double p = Math.round(putih.getSkorUtama() * 2.0) / 2.0;
        double h = Math.round(hitam.getSkorUtama() * 2.0) / 2.0;
        if (!isKelipatanSetengah(putih.getSkorUtama()) || !isKelipatanSetengah(hitam.getSkorUtama()) || p < 0 || h < 0) {
            throw new AturanTurnamenException("Skor Catur harus kelipatan 0.5 (mis. 0, 0.5, 1, 1.5, 2) dan tidak boleh negatif.");
        }

        boolean wajibPemenang = fase.getTipeFase() == TipeFase.KNOCKOUT
                || fase.getTipeFase() == TipeFase.GAUNTLET
                || fase.getTipeFase() == TipeFase.GSL_GROUP;

        if (wajibPemenang) {
            boolean armageddonMode = fase.hasAturanTambahan("ARMAGEDDON")
                    && match.getCatatanHasil() != null
                    && match.getCatatanHasil().toLowerCase(Locale.ROOT).contains("armageddon");
            if (armageddonMode) {
                boolean putihMenang = Math.abs(p - 1.0) < 1e-6 && Math.abs(h) < 1e-6;
                boolean hitamMenang = Math.abs(p) < 1e-6 && Math.abs(h - 1.0) < 1e-6;
                boolean remis = Math.abs(p - 0.5) < 1e-6 && Math.abs(h - 0.5) < 1e-6;
                if (!putihMenang && !hitamMenang && !remis) {
                    throw new AturanTurnamenException("Partai Armageddon (Putih 5m vs Hitam 4m) hanya menerima skor 1 - 0, 0.5 - 0.5, atau 0 - 1.");
                }
                putih.setSkorUtama(p);
                hitam.setSkorUtama(h);
                if (remis || hitamMenang) {
                    putih.setPoinDiperoleh(0.0);
                    hitam.setPoinDiperoleh(1.0);
                    putih.setStatusHasil(Hasil.KALAH);
                    hitam.setStatusHasil(Hasil.MENANG);
                    match.setCatatanHasil(remis
                            ? "Armageddon: 0.5-0.5 (Hitam Menang)"
                            : "Armageddon: 0-1 (Hitam Menang)");
                } else {
                    putih.setPoinDiperoleh(1.0);
                    hitam.setPoinDiperoleh(0.0);
                    putih.setStatusHasil(Hasil.MENANG);
                    hitam.setStatusHasil(Hasil.KALAH);
                    match.setCatatanHasil("Armageddon: 1-0 (Putih Menang)");
                }
                match.setStatusMatch(StatusMatch.SELESAI);
                return;
            }

            if (Math.abs(p - h) < 1e-6) {
                throw new AturanTurnamenException("Babak Knockout Catur tidak boleh berakhir remis"
                        + (fase.hasAturanTambahan("ARMAGEDDON")
                        ? " — aktifkan opsi Partai Armageddon untuk menentukan pemenang." : "."));
            }

            String fmtAktif = SkorBO.resolusiFormatMatch(match, fase);
            int maxGames = parseJumlahPartaiCatur(fmtAktif);
            if (maxGames <= 1) {
                boolean validSatu = (Math.abs(p - 1.0) < 1e-6 && Math.abs(h) < 1e-6)
                        || (Math.abs(p) < 1e-6 && Math.abs(h - 1.0) < 1e-6);
                if (!validSatu) {
                    throw new AturanTurnamenException("Format 1 Partai hanya mengizinkan skor 1 - 0 atau 0 - 1.");
                }
            } else {
                double total = p + h;
                double hi = Math.max(p, h);
                double minWin = (maxGames % 2 == 0) ? (maxGames / 2.0 + 0.5) : (maxGames / 2.0);
                if (total <= 0 || total > maxGames + 1e-6 || hi + 1e-6 < minWin) {
                    throw new AturanTurnamenException("Skor Catur format " + fmtAktif
                            + " tidak valid: total skor maksimal " + maxGames
                            + " dan pemenang wajib meraih minimal " + Pertandingan.formatAngka(minWin) + " poin.");
                }
            }

            putih.setSkorUtama(p);
            hitam.setSkorUtama(h);
            putih.setPoinDiperoleh(p > h ? 1.0 : 0.0);
            hitam.setPoinDiperoleh(h > p ? 1.0 : 0.0);
            putih.setStatusHasil(p > h ? Hasil.MENANG : Hasil.KALAH);
            hitam.setStatusHasil(h > p ? Hasil.MENANG : Hasil.KALAH);
            match.setCatatanHasil(Pertandingan.formatAngka(p) + " - " + Pertandingan.formatAngka(h));
        } else {
            boolean putihMenang = Math.abs(p - 1.0) < 1e-6 && Math.abs(h) < 1e-6;
            boolean hitamMenang = Math.abs(p) < 1e-6 && Math.abs(h - 1.0) < 1e-6;
            boolean remis = Math.abs(p - 0.5) < 1e-6 && Math.abs(h - 0.5) < 1e-6;
            if (!putihMenang && !hitamMenang && !remis) {
                throw new AturanTurnamenException("Skor Catur per papan harus tepat 1 - 0, 0.5 - 0.5 (Remis), atau 0 - 1.");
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

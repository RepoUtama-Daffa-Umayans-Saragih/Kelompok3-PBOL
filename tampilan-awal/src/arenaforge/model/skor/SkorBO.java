package arenaforge.model.skor;

import arenaforge.model.AturanEliminasi;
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
 * Strategi skor Best-Of / First-To (BO1, BO2, BO3, BO5, BO7, FT4, FT5, FT7, FT15, FT40):
 * Mendukung Grand Final format override, MPL Match Point (1 vs 3), dan pool dinamis Swiss 3W/3L.
 */
public class SkorBO implements AturanSkor {

    @Override
    public TipeSkor getTipeSkor() {
        return TipeSkor.SKOR_BO;
    }

    public static int parseJumlahGameBO(String format) {
        if (format == null) {
            return 3;
        }
        String up = format.toUpperCase(Locale.ROOT).trim();
        for (int n : new int[] {40, 15, 7, 5, 4, 3, 2, 1}) {
            if (up.contains("BO" + n)) {
                return n;
            }
        }
        return 3;
    }

    public static Integer parseTargetFirstTo(String format) {
        if (format == null) {
            return null;
        }
        String up = format.toUpperCase(Locale.ROOT).trim();
        int idx = up.indexOf("FT");
        if (idx >= 0) {
            StringBuilder digits = new StringBuilder();
            for (int i = idx + 2; i < up.length(); i++) {
                char ch = up.charAt(i);
                if (Character.isDigit(ch)) {
                    digits.append(ch);
                } else if (digits.length() > 0) {
                    break;
                }
            }
            if (digits.length() > 0) {
                return Integer.parseInt(digits.toString());
            }
        }
        return null;
    }

    public static String resolusiFormatMatch(Pertandingan match, FaseTurnamen fase) {
        if (match != null && ("GRAND_FINAL".equalsIgnoreCase(match.getKodeGrupAtauLobby())
                || "FINAL".equalsIgnoreCase(match.getKodeMatch())
                || (match.getNextWinMatchId() == null && fase.getTipeFase() == TipeFase.GAUNTLET))
                && fase.getFormatGrandFinal() != null && !fase.getFormatGrandFinal().isBlank()) {
            return fase.getFormatGrandFinal();
        }
        if (match != null && fase.getTipeFase() == TipeFase.SWISS
                && fase.getAturanEliminasi() == AturanEliminasi.SWISS_3W_3L) {
            String lbl = match.getKodeGrupAtauLobby();
            if (lbl != null && lbl.toUpperCase(Locale.ROOT).contains("BO3")) {
                return "BO3";
            }
            if (lbl != null && lbl.toUpperCase(Locale.ROOT).contains("BO1")) {
                return "BO1";
            }
        }
        return fase.getFormatBoAtauRonde();
    }

    public static boolean isFormatMurniFT(String fmt) {
        if (fmt == null || fmt.isBlank()) {
            return false;
        }
        String up = fmt.trim().toUpperCase(Locale.ROOT);
        if (up.startsWith("FT") || up.startsWith("FIRST TO")) {
            return true;
        }
        int idxFt = up.indexOf("FT");
        int idxBo = up.indexOf("BO");
        return idxFt >= 0 && (idxBo < 0 || idxFt < idxBo);
    }

    public static int parseBatasMaksSkor(Pertandingan match, FaseTurnamen fase) {
        String fmtAktif = resolusiFormatMatch(match, fase);
        boolean murniFT = isFormatMurniFT(fmtAktif);
        if (murniFT) {
            Integer targetFT = parseTargetFirstTo(fmtAktif);
            return targetFT != null ? targetFT : 5;
        }
        int bo = parseJumlahGameBO(fmtAktif);
        if (bo == 2 && fase.getTipeFase() == TipeFase.GROUP_ROBIN) {
            return 2;
        }
        return (bo / 2) + 1;
    }

    @Override
    public String getRingkasanAturan(FaseTurnamen fase) {
        String fmt = fase.getFormatBoAtauRonde();
        if (isFormatMurniFT(fmt)) {
            Integer ft = parseTargetFirstTo(fmt);
            return "Format " + fmt + (ft != null ? " (First to " + ft + " menang)" : "");
        }
        int bo = parseJumlahGameBO(fmt);
        if (bo == 2 && fase.getTipeFase() == TipeFase.GROUP_ROBIN) {
            return "Format BO2 (2-0 = 3 pts, 1-1 = 1 pt, 0-2 = 0 pt)";
        }
        String gf = fase.getFormatGrandFinal() != null ? " | GF " + fase.getFormatGrandFinal() : "";
        String mpl = fase.getTipeFase() == TipeFase.GROUP_ROBIN && Math.abs(fase.getPoinMenangGrup() - 1.0) < 1e-6
                ? " | MPL 1 Match Point" : "";
        String fearless = fase.hasAturanTambahan("FEARLESS_DRAFT") ? " | Fearless Draft" : "";
        return "Format " + fmt + gf + mpl + fearless;
    }

    @Override
    public void validasiDanHitung(Pertandingan match, FaseTurnamen fase) throws AturanTurnamenException {
        if (match.getDaftarHasil().size() != 2) {
            throw new AturanTurnamenException("Pertandingan wajib memiliki tepat 2 peserta.");
        }
        HasilPesertaMatch a = match.getSlot(1);
        HasilPesertaMatch b = match.getSlot(2);
        if (a == null || b == null || a.getPesertaId() == null || b.getPesertaId() == null) {
            throw new AturanTurnamenException("Kedua slot peserta harus terisi sebelum skor dicatat.");
        }
        if (Math.abs(a.getSkorUtama() - Math.round(a.getSkorUtama())) > 1e-6
                || Math.abs(b.getSkorUtama() - Math.round(b.getSkorUtama())) > 1e-6) {
            throw new AturanTurnamenException("Skor Best-Of / First-To wajib berupa bilangan bulat.");
        }
        int sa = (int) Math.round(a.getSkorUtama());
        int sb = (int) Math.round(b.getSkorUtama());
        if (sa < 0 || sb < 0) {
            throw new AturanTurnamenException("Skor tidak boleh negatif.");
        }

        String fmtAktif = resolusiFormatMatch(match, fase);
        boolean murniFT = isFormatMurniFT(fmtAktif);
        int bo = parseJumlahGameBO(fmtAktif);

        if (murniFT) {
            Integer targetFT = parseTargetFirstTo(fmtAktif);
            int target = targetFT != null ? targetFT : 5;
            if (Math.max(sa, sb) != target || Math.min(sa, sb) >= target) {
                throw new AturanTurnamenException("Format " + fmtAktif + " mengharuskan pemenang mencapai tepat skor "
                        + target + " dengan lawan di bawah " + target + ".");
            }
        } else if (bo == 2 && fase.getTipeFase() == TipeFase.GROUP_ROBIN) {
            if (sa + sb != 2) {
                throw new AturanTurnamenException("Format BO2 Fase Grup harus berjumlah 2 game (2-0, 1-1, atau 0-2).");
            }
        } else {
            int target = (bo / 2) + 1;
            boolean valid = Math.max(sa, sb) == target && Math.min(sa, sb) < target;
            if (!valid) {
                throw new AturanTurnamenException("Format " + fmtAktif + " mengharuskan pemenang meraih tepat "
                        + target + " kemenangan game dan tidak boleh seri.");
            }
        }

        a.setSkorUtama(sa);
        b.setSkorUtama(sb);
        a.setGolMasuk(sa);
        a.setGolKebobolan(sb);
        b.setGolMasuk(sb);
        b.setGolKebobolan(sa);
        a.setSkorPenalti(null);
        b.setSkorPenalti(null);

        boolean pakaiPoinGrup = fase.getTipeFase() == TipeFase.GROUP_ROBIN || fase.getTipeFase() == TipeFase.SWISS;
        double ptsMenang = pakaiPoinGrup ? fase.getPoinMenangGrup() : 1.0;

        if (sa > sb) {
            a.setStatusHasil(Hasil.MENANG);
            b.setStatusHasil(Hasil.KALAH);
            a.setPoinDiperoleh(ptsMenang);
            b.setPoinDiperoleh(0.0);
        } else if (sb > sa) {
            a.setStatusHasil(Hasil.KALAH);
            b.setStatusHasil(Hasil.MENANG);
            a.setPoinDiperoleh(0.0);
            b.setPoinDiperoleh(ptsMenang);
        } else {
            a.setStatusHasil(Hasil.SERI);
            b.setStatusHasil(Hasil.SERI);
            a.setPoinDiperoleh(1.0);
            b.setPoinDiperoleh(1.0);
        }
        match.setCatatanHasil(fmtAktif);
        match.setStatusMatch(StatusMatch.SELESAI);
    }

    @Override
    public Comparator<BarisKlasemen> komparatorKlasemen(FaseTurnamen fase) {
        if (fase != null && fase.getTipeFase() == TipeFase.SWISS) {
            return Comparator.comparingDouble(BarisKlasemen::getTotalPoin)
                    .thenComparingDouble(BarisKlasemen::getBuchholz)
                    .thenComparingInt(BarisKlasemen::getSelisih)
                    .thenComparingInt(BarisKlasemen::getGolMasuk)
                    .reversed();
        }
        return Comparator.comparingDouble(BarisKlasemen::getTotalPoin)
                .thenComparingInt(BarisKlasemen::getSelisih)
                .thenComparingInt(BarisKlasemen::getGolMasuk)
                .reversed();
    }

    @Override
    public String[] kolomKlasemen() {
        return new String[] {"#", "Peserta", "Main", "M", "S", "K", "GW-GL", "NGW", "Poin", "Status"};
    }

    @Override
    public Object[] ekstrakBarisTabel(int peringkat, BarisKlasemen b) {
        String gwGl = b.getGolMasuk() + "-" + b.getGolKebobolan();
        String ngw = (b.getSelisih() > 0 ? "+" : "") + b.getSelisih();
        return new Object[] {
            peringkat,
            b.getPeserta().getNamaTampilan(),
            b.getMain(),
            b.getMenang(),
            b.getSeri(),
            b.getKalah(),
            gwGl,
            ngw,
            Pertandingan.formatAngka(b.getTotalPoin()),
            b.isLolos() ? "LOLOS" : "AKTIF"
        };
    }
}

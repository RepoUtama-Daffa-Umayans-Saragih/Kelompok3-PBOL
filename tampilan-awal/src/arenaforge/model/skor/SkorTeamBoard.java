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
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Strategi skor Team Match Series (FIDE Team Chess Olympiad 4 Papan / IFeL Multi-Mode):
 * Skor per pertemuan diisi dalam Board/Series Points (mis. 2.5 - 1.5 atau 4.0 - 0.0),
 * Match Points: Menang = 2 (atau poinMenangGrup), Seri = 1, Kalah = 0.
 */
public class SkorTeamBoard implements AturanSkor {

    @Override
    public TipeSkor getTipeSkor() {
        return TipeSkor.SKOR_TEAM_BOARD;
    }

    private static final Pattern POLA_PAPAN = Pattern.compile("(\\d+)\\s*PAPAN", Pattern.CASE_INSENSITIVE);

    public static int parseJumlahPapan(FaseTurnamen fase) {
        if (fase == null) {
            return 0;
        }
        if (fase.hasAturanTambahan("FOUR_BOARDS")) {
            return 4;
        }
        String fmt = fase.getFormatBoAtauRonde();
        if (fmt != null && !fmt.isBlank()) {
            Matcher m = POLA_PAPAN.matcher(fmt.toUpperCase(Locale.ROOT));
            if (m.find()) {
                int n = Integer.parseInt(m.group(1));
                if (n >= 2 && n <= 16) {
                    return n;
                }
            }
        }
        return 0;
    }

    @Override
    public String getRingkasanAturan(FaseTurnamen fase) {
        String mp = Pertandingan.formatAngka(fase.getPoinMenangGrup());
        return "Team Series (Match Pts " + mp + "-1-0 + Board Pts; Tiebreak: OSB -> Board Pts)";
    }

    @Override
    public void validasiDanHitung(Pertandingan match, FaseTurnamen fase) throws AturanTurnamenException {
        if (match.getDaftarHasil().size() != 2) {
            throw new AturanTurnamenException("Pertandingan tim beregu wajib memiliki tepat 2 tim.");
        }
        HasilPesertaMatch a = match.getSlot(1);
        HasilPesertaMatch b = match.getSlot(2);
        if (a == null || b == null || a.getPesertaId() == null || b.getPesertaId() == null) {
            throw new AturanTurnamenException("Kedua tim harus terisi sebelum hasil seri dicatat.");
        }
        double ba = a.getSkorUtama();
        double bb = b.getSkorUtama();
        if (Math.abs(ba * 2.0 - Math.round(ba * 2.0)) > 1e-6
                || Math.abs(bb * 2.0 - Math.round(bb * 2.0)) > 1e-6
                || ba < 0 || bb < 0 || ba + bb <= 0 || ba + bb > 32.0) {
            throw new AturanTurnamenException("Skor Board/Series harus kelipatan 0.5 dalam rentang total > 0 s.d. 32.");
        }
        int papanTetap = parseJumlahPapan(fase);
        if (papanTetap > 0 && Math.abs((ba + bb) - papanTetap) > 1e-6) {
            throw new AturanTurnamenException(
                    "Match " + papanTetap + " Papan wajib berjumlah tepat " + papanTetap
                            + ".0 poin board (contoh: 2.5 - 1.5 atau 2.0 - 2.0).");
        }
        ba = Math.round(ba * 2.0) / 2.0;
        bb = Math.round(bb * 2.0) / 2.0;
        a.setSkorUtama(ba);
        b.setSkorUtama(bb);

        double winMp = fase.getPoinMenangGrup() > 0 ? fase.getPoinMenangGrup() : 2.0;
        if (Math.abs(ba - bb) < 1e-6) {
            a.setStatusHasil(Hasil.SERI);
            b.setStatusHasil(Hasil.SERI);
            a.setPoinDiperoleh(1.0);
            b.setPoinDiperoleh(1.0);
        } else if (ba > bb) {
            a.setStatusHasil(Hasil.MENANG);
            b.setStatusHasil(Hasil.KALAH);
            a.setPoinDiperoleh(winMp);
            b.setPoinDiperoleh(0.0);
        } else {
            a.setStatusHasil(Hasil.KALAH);
            b.setStatusHasil(Hasil.MENANG);
            a.setPoinDiperoleh(0.0);
            b.setPoinDiperoleh(winMp);
        }
        match.setCatatanHasil("Board " + Pertandingan.formatAngka(ba) + " - " + Pertandingan.formatAngka(bb));
        match.setStatusMatch(StatusMatch.SELESAI);
    }

    @Override
    public Comparator<BarisKlasemen> komparatorKlasemen(FaseTurnamen fase) {
        return Comparator.comparingDouble(BarisKlasemen::getTotalPoin)
                .thenComparingDouble(BarisKlasemen::getSonnebornBerger)
                .thenComparingDouble(BarisKlasemen::getBoardPoints)
                .thenComparingInt(BarisKlasemen::getMenang)
                .reversed();
    }

    @Override
    public String[] kolomKlasemen() {
        return new String[] {"#", "Tim", "Main", "M", "S", "K", "Board Pts", "OSB/SB", "Match Pts", "Status"};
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
            Pertandingan.formatAngka(b.getBoardPoints()),
            String.format(java.util.Locale.US, "%.1f", b.getSonnebornBerger()),
            Pertandingan.formatAngka(b.getTotalPoin()),
            b.isLolos() ? "LOLOS" : "AKTIF"
        };
    }
}

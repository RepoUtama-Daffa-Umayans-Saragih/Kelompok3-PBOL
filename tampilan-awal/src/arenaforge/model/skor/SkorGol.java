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

/**
 * Strategi skor Gol (eFootball): Poin 3-1-0, Selisih Gol (GD), Gol Memasukkan (GF),
 * mendukung Knockout 2-Leg Agregat (tanpa away goals), Extra Time, Golden Goal, dan Adu Penalti.
 */
public class SkorGol implements AturanSkor {

    @Override
    public TipeSkor getTipeSkor() {
        return TipeSkor.SKOR_GOL;
    }

    @Override
    public String getRingkasanAturan(FaseTurnamen fase) {
        if (fase.getTipeFase() == TipeFase.KNOCKOUT
                || fase.getTipeFase() == TipeFase.GAUNTLET
                || fase.getTipeFase() == TipeFase.GSL_GROUP) {
            if (fase.getJumlahLeg() >= 2 && fase.getTipeFase() != TipeFase.GSL_GROUP) {
                return "2-Leg Agregat (No Away Goals) -> Golden Goal / Adu Penalti";
            }
            return "Skor Gol 1v1 + Extra Time / Golden Goal & Adu Penalti";
        }
        String tb = fase.hasAturanTambahan("TIEBREAK_FIFAE_H2H_FIRST")
                ? "Tiebreak FIFAe: Poin -> H2H -> GD -> GF"
                : "Tiebreak: Poin -> GD -> GF";
        return "Poin 3 Menang / 1 Seri / 0 Kalah | " + tb;
    }

    @Override
    public void validasiDanHitung(Pertandingan match, FaseTurnamen fase) throws AturanTurnamenException {
        if (match.getDaftarHasil().size() != 2) {
            throw new AturanTurnamenException("Pertandingan eFootball wajib memiliki 2 peserta.");
        }
        HasilPesertaMatch a = match.getSlot(1);
        HasilPesertaMatch b = match.getSlot(2);
        if (a == null || b == null || a.getPesertaId() == null || b.getPesertaId() == null) {
            throw new AturanTurnamenException("Kedua peserta wajib terisi sebelum input skor.");
        }
        if (Math.abs(a.getSkorUtama() - Math.round(a.getSkorUtama())) > 1e-6
                || Math.abs(b.getSkorUtama() - Math.round(b.getSkorUtama())) > 1e-6) {
            throw new AturanTurnamenException("Skor gol wajib berupa bilangan bulat.");
        }
        int g1A = (int) Math.round(a.getSkorUtama());
        int g1B = (int) Math.round(b.getSkorUtama());
        if (g1A < 0 || g1B < 0 || g1A > 30 || g1B > 30) {
            throw new AturanTurnamenException("Jumlah gol per pertandingan harus berada dalam rentang 0 - 30.");
        }

        boolean twoLegKnockout = (fase.getTipeFase() == TipeFase.KNOCKOUT || fase.getTipeFase() == TipeFase.GAUNTLET)
                && fase.getJumlahLeg() >= 2;
        int totalA = g1A;
        int totalB = g1B;
        if (twoLegKnockout) {
            if (a.getSkorLeg2() != null && Math.abs(a.getSkorLeg2() - Math.round(a.getSkorLeg2())) > 1e-6
                    || b.getSkorLeg2() != null && Math.abs(b.getSkorLeg2() - Math.round(b.getSkorLeg2())) > 1e-6) {
                throw new AturanTurnamenException("Skor gol Leg 2 wajib berupa bilangan bulat.");
            }
            int g2A = a.getSkorLeg2() != null ? (int) Math.round(a.getSkorLeg2()) : 0;
            int g2B = b.getSkorLeg2() != null ? (int) Math.round(b.getSkorLeg2()) : 0;
            if (g2A < 0 || g2B < 0 || g2A > 30 || g2B > 30) {
                throw new AturanTurnamenException("Skor gol Leg 2 harus berada dalam rentang 0 - 30.");
            }
            a.setSkorLeg2((double) g2A);
            b.setSkorLeg2((double) g2B);
            totalA += g2A;
            totalB += g2B;
        } else {
            a.setSkorLeg2(null);
            b.setSkorLeg2(null);
        }

        a.setSkorUtama(g1A);
        b.setSkorUtama(g1B);
        a.setGolMasuk(totalA);
        a.setGolKebobolan(totalB);
        b.setGolMasuk(totalB);
        b.setGolKebobolan(totalA);

        boolean wajibPemenang = fase.getTipeFase() == TipeFase.KNOCKOUT
                || fase.getTipeFase() == TipeFase.GAUNTLET
                || fase.getTipeFase() == TipeFase.GSL_GROUP;
        if (wajibPemenang && totalA == totalB) {
            Integer penA = a.getSkorPenalti();
            Integer penB = b.getSkorPenalti();
            if (penA == null || penB == null || penA < 0 || penB < 0 || penA > 30 || penB > 30 || penA.equals(penB)) {
                throw new AturanTurnamenException("Babak gugur tidak boleh berakhir imbang — isi skor Adu Penalti / Golden Goal (0-30) yang berbeda.");
            }
            if (penA > penB) {
                a.setStatusHasil(Hasil.MENANG);
                b.setStatusHasil(Hasil.KALAH);
                a.setPoinDiperoleh(1.0);
                b.setPoinDiperoleh(0.0);
            } else {
                a.setStatusHasil(Hasil.KALAH);
                b.setStatusHasil(Hasil.MENANG);
                a.setPoinDiperoleh(0.0);
                b.setPoinDiperoleh(1.0);
            }
            match.setCatatanHasil((twoLegKnockout ? "Agregat " + totalA + "-" + totalB + " • " : "")
                    + "Penalti " + penA + "-" + penB);
        } else {
            a.setSkorPenalti(null);
            b.setSkorPenalti(null);
            boolean pakaiPoinLiga = fase.getTipeFase() == TipeFase.GROUP_ROBIN || fase.getTipeFase() == TipeFase.SWISS;
            double winPts = pakaiPoinLiga ? fase.getPoinMenangGrup() : 1.0;
            if (totalA > totalB) {
                a.setStatusHasil(Hasil.MENANG);
                b.setStatusHasil(Hasil.KALAH);
                a.setPoinDiperoleh(winPts);
                b.setPoinDiperoleh(0.0);
            } else if (totalB > totalA) {
                a.setStatusHasil(Hasil.KALAH);
                b.setStatusHasil(Hasil.MENANG);
                a.setPoinDiperoleh(0.0);
                b.setPoinDiperoleh(winPts);
            } else {
                a.setStatusHasil(Hasil.SERI);
                b.setStatusHasil(Hasil.SERI);
                a.setPoinDiperoleh(1.0);
                b.setPoinDiperoleh(1.0);
            }
            if (twoLegKnockout) {
                match.setCatatanHasil("Agregat " + totalA + "-" + totalB);
            } else if (match.getCatatanHasil() == null || match.getCatatanHasil().startsWith("Penalti")
                    || match.getCatatanHasil().startsWith("Agregat")) {
                match.setCatatanHasil("Full Time");
            }
        }
        match.setStatusMatch(StatusMatch.SELESAI);
    }

    @Override
    public Comparator<BarisKlasemen> komparatorKlasemen(FaseTurnamen fase) {
        return Comparator.comparingDouble(BarisKlasemen::getTotalPoin)
                .thenComparingInt(BarisKlasemen::getSelisih)
                .thenComparingInt(BarisKlasemen::getGolMasuk)
                .thenComparingDouble(BarisKlasemen::getBuchholz)
                .reversed();
    }

    @Override
    public String[] kolomKlasemen() {
        return new String[] {"#", "Peserta", "Main", "M", "S", "K", "GF", "GA", "GD", "Poin", "Status"};
    }

    @Override
    public Object[] ekstrakBarisTabel(int peringkat, BarisKlasemen b) {
        String gd = (b.getSelisih() > 0 ? "+" : "") + b.getSelisih();
        return new Object[] {
            peringkat,
            b.getPeserta().getNamaTampilan(),
            b.getMain(),
            b.getMenang(),
            b.getSeri(),
            b.getKalah(),
            b.getGolMasuk(),
            b.getGolKebobolan(),
            gd,
            Pertandingan.formatAngka(b.getTotalPoin()),
            b.isLolos() ? "LOLOS" : "AKTIF"
        };
    }
}

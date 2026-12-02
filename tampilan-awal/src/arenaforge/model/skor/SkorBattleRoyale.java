package arenaforge.model.skor;

import arenaforge.model.AturanTurnamenException;
import arenaforge.model.BarisKlasemen;
import arenaforge.model.FaseTurnamen;
import arenaforge.model.Hasil;
import arenaforge.model.HasilPesertaMatch;
import arenaforge.model.ModeKunciJuara;
import arenaforge.model.Pertandingan;
import arenaforge.model.StatusMatch;
import arenaforge.model.TipeSkor;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;

/**
 * Strategi skor Battle Royale (Free Fire 12T/48P & PUBG Mobile 16T/60P S.U.P.E.R):
 * Mendukung FFWS strict tie-breaker (Booyah -> Kill) vs S.U.P.E.R (WWCD -> Placement -> Kill),
 * Headstart Point Rush, Champion Rush, dan Smash Rule.
 */
public class SkorBattleRoyale implements AturanSkor {

    private static final double[] FALLBACK_FFWS_12 = {12, 9, 8, 7, 6, 5, 4, 3, 2, 1, 0, 0};
    private static final double[] FALLBACK_SUPER_16 = {10, 6, 5, 4, 3, 2, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0};

    @Override
    public TipeSkor getTipeSkor() {
        return TipeSkor.SKOR_BATTLE_ROYALE;
    }

    @Override
    public String getRingkasanAturan(FaseTurnamen fase) {
        double killPts = fase.getBobotKill();
        String base = "Placement 1-" + fase.getPesertaPerMatch() + " + " + Pertandingan.formatAngka(killPts) + " Poin/Kill";
        if (fase.getModeKunciJuara() == ModeKunciJuara.CHAMPION_RUSH) {
            return base + " | Champion Rush >= " + Pertandingan.formatAngka(fase.getAmbangKunciJuara()) + " + Booyah";
        }
        if (fase.getModeKunciJuara() == ModeKunciJuara.SMASH_RULE) {
            return base + " | Smash Rule >= " + Pertandingan.formatAngka(fase.getAmbangKunciJuara()) + " + WWCD";
        }
        if (fase.getModeKunciJuara() == ModeKunciJuara.POINT_RUSH_HEADSTART) {
            return base + " | Point Rush (+10/+7/+5/+3/+2/+1 Headstart)";
        }
        return base;
    }

    public static double hitungPlacementDefault(FaseTurnamen fase, int peringkat) {
        if (!fase.getDaftarPoinPeringkat().isEmpty()) {
            double found = fase.cariPoinPlacement(peringkat);
            if (found > 0 || peringkat > fase.getDaftarPoinPeringkat().size()) {
                return found;
            }
            // Cek jika memang peringkat tersebut tersimpan 0 secara eksplisit
            for (var a : fase.getDaftarPoinPeringkat()) {
                if (a.getPeringkat() == peringkat) {
                    return a.getPoinPlacement();
                }
            }
        }
        if (fase.getPesertaPerMatch() >= 40) {
            // Skala Solo 48/60 Pemain
            return switch (peringkat) {
                case 1 -> 20;
                case 2 -> 16;
                case 3 -> 15;
                case 4 -> 13;
                case 5 -> 11;
                case 6 -> 8;
                case 7 -> 7;
                case 8 -> 6;
                case 9, 10 -> 5;
                default -> peringkat <= 15 ? 4 : peringkat <= 20 ? 3 : peringkat <= 30 ? 2 : peringkat <= 40 ? 1 : 0;
            };
        }
        double[] tbl = fase.getPesertaPerMatch() >= 15 ? FALLBACK_SUPER_16 : FALLBACK_FFWS_12;
        return peringkat >= 1 && peringkat <= tbl.length ? tbl[peringkat - 1] : 0.0;
    }

    @Override
    public void validasiDanHitung(Pertandingan match, FaseTurnamen fase) throws AturanTurnamenException {
        int n = match.getDaftarHasil().size();
        if (n < 2) {
            throw new AturanTurnamenException("Lobby harus berisi minimal 2 peserta.");
        }
        Set<Integer> dipakai = new HashSet<>();
        double bobotKill = fase.getBobotKill();
        String juaraNama = null;

        for (HasilPesertaMatch h : match.getDaftarHasil()) {
            Integer rank = h.getPeringkatLobby();
            if (rank == null || rank < 1 || rank > n) {
                throw new AturanTurnamenException("Setiap peserta di lobby harus memiliki peringkat unik 1 sampai " + n + ".");
            }
            if (!dipakai.add(rank)) {
                throw new AturanTurnamenException("Peringkat #" + rank + " terduplikasi di dalam lobby.");
            }
            if (h.getJumlahKill() < 0) {
                throw new AturanTurnamenException("Jumlah kill tidak boleh negatif (" + h.getNamaTampilan() + ").");
            }
            double placePts = hitungPlacementDefault(fase, rank);
            double total = placePts + (h.getJumlahKill() * bobotKill);
            h.setSkorUtama(total);
            h.setPoinDiperoleh(total);
            h.setStatusHasil(rank == 1 ? Hasil.MENANG : Hasil.KALAH);
            if (rank == 1) {
                juaraNama = h.getNamaTampilan();
            }
        }
        match.setCatatanHasil(juaraNama != null ? "Winner: " + juaraNama : "Selesai");
        match.setStatusMatch(StatusMatch.SELESAI);
    }

    @Override
    public Comparator<BarisKlasemen> komparatorKlasemen(FaseTurnamen fase) {
        if (fase.hasAturanTambahan("TIEBREAK_FFWS_KILL_FIRST")) {
            // Standar FFWS Resmi: Total Poin -> Jumlah Booyah -> Total Kill -> Placement Match Terakhir
            return Comparator.comparingDouble(BarisKlasemen::getTotalPoin)
                    .thenComparingInt(BarisKlasemen::getJumlahJuaraMatch)
                    .thenComparingInt(BarisKlasemen::getTotalKill)
                    .reversed()
                    .thenComparingInt(BarisKlasemen::getPosisiMatchTerakhir);
        }
        // Standar S.U.P.E.R: Total Poin -> Jumlah WWCD -> Total Placement Points -> Total Kill -> Match Terakhir
        return Comparator.comparingDouble(BarisKlasemen::getTotalPoin)
                .thenComparingInt(BarisKlasemen::getJumlahJuaraMatch)
                .thenComparingDouble(BarisKlasemen::getPoinPlacement)
                .thenComparingInt(BarisKlasemen::getTotalKill)
                .reversed()
                .thenComparingInt(BarisKlasemen::getPosisiMatchTerakhir);
    }

    @Override
    public String[] kolomKlasemen() {
        return new String[] {"#", "Tim / Peserta", "Match", "Booyah/WWCD", "Place Pts", "Kill", "Headstart", "Total Poin", "Status"};
    }

    @Override
    public Object[] ekstrakBarisTabel(int peringkat, BarisKlasemen b) {
        String st = b.isEligibleKunciJuara() ? "ELIGIBLE" : (b.isLolos() ? "LOLOS" : "AKTIF");
        return new Object[] {
            peringkat,
            b.getPeserta().getNamaTampilan(),
            b.getMain(),
            b.getJumlahJuaraMatch(),
            Pertandingan.formatAngka(b.getPoinPlacement()),
            b.getTotalKill(),
            b.getPoinHeadstart() > 0 ? "+" + Pertandingan.formatAngka(b.getPoinHeadstart()) : "-",
            Pertandingan.formatAngka(b.getTotalPoin()),
            st
        };
    }
}

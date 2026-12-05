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
 * Strategi skor Solo/Duo Lobby 8 pemain (Magic Chess: Go Go):
 * Poin finis 1-8, jumlah Top 4, rata-rata peringkat, serta dukungan mode Checkmate 18 Poin.
 */
public class SkorSoloLobby implements AturanSkor {

    private static final double[] FALLBACK_8P = {8, 7, 6, 5, 4, 3, 2, 1};

    @Override
    public TipeSkor getTipeSkor() {
        return TipeSkor.SKOR_SOLO_LOBBY;
    }

    @Override
    public String getRingkasanAturan(FaseTurnamen fase) {
        String base = "Poin Finis Lobby 1-" + fase.getPesertaPerMatch() + " (Tie-break: #1 -> Top 4 -> Rata2 Rank)";
        if (fase.getModeKunciJuara() == ModeKunciJuara.CHECKMATE) {
            return base + " | Checkmate >= " + Pertandingan.formatAngka(fase.getAmbangKunciJuara()) + " + Finis #1";
        }
        return base;
    }

    public static double hitungPoinDefault(FaseTurnamen fase, int peringkat) {
        if (!fase.getDaftarPoinPeringkat().isEmpty()) {
            for (var a : fase.getDaftarPoinPeringkat()) {
                if (a.getPeringkat() == peringkat) {
                    return a.getPoinPlacement();
                }
            }
        }
        return peringkat >= 1 && peringkat <= FALLBACK_8P.length ? FALLBACK_8P[peringkat - 1] : Math.max(0, 9 - peringkat);
    }

    @Override
    public void validasiDanHitung(Pertandingan match, FaseTurnamen fase) throws AturanTurnamenException {
        int n = match.getDaftarHasil().size();
        if (n < 2) {
            throw new AturanTurnamenException("Lobby harus memiliki minimal 2 peserta.");
        }
        Set<Integer> dipakai = new HashSet<>();
        String juaraNama = null;

        for (HasilPesertaMatch h : match.getDaftarHasil()) {
            if (h.getPesertaId() == null) {
                throw new AturanTurnamenException("Semua slot peserta lobby harus terisi.");
            }
            Integer rank = h.getPeringkatLobby();
            if (rank == null || rank < 1 || rank > n) {
                throw new AturanTurnamenException("Setiap peserta harus mendapat peringkat unik 1 sampai " + n + ".");
            }
            if (!dipakai.add(rank)) {
                throw new AturanTurnamenException("Peringkat #" + rank + " terduplikasi di dalam lobby.");
            }
            if (h.getJumlahKill() != 0) {
                throw new AturanTurnamenException("Mode Solo Lobby tidak menggunakan poin kill; jumlah kill harus 0 (" + h.getNamaTampilan() + ").");
            }
            double pts = hitungPoinDefault(fase, rank);
            h.setJumlahKill(0);
            h.setSkorUtama(pts);
            h.setPoinDiperoleh(pts);
            h.setStatusHasil(rank == 1 ? Hasil.MENANG : Hasil.KALAH);
            if (rank == 1) {
                juaraNama = h.getNamaTampilan();
            }
        }
        match.setCatatanHasil(juaraNama != null ? "Finis #1: " + juaraNama : "Selesai");
        match.setStatusMatch(StatusMatch.SELESAI);
    }

    @Override
    public Comparator<BarisKlasemen> komparatorKlasemen(FaseTurnamen fase) {
        return Comparator.comparingDouble(BarisKlasemen::getTotalPoin)
                .thenComparingInt(BarisKlasemen::getJumlahJuaraMatch)
                .thenComparingInt(BarisKlasemen::getJumlahTop4)
                .reversed()
                .thenComparingDouble(BarisKlasemen::getRataPeringkat)
                .thenComparingInt(BarisKlasemen::getPosisiMatchTerakhir);
    }

    @Override
    public String[] kolomKlasemen() {
        return new String[] {"#", "Peserta", "Ronde", "Finis #1", "Top 4", "Rata2 Rank", "Total Poin", "Status"};
    }

    @Override
    public Object[] ekstrakBarisTabel(int peringkat, BarisKlasemen b) {
        String avg = b.getMain() == 0 ? "-" : String.format(java.util.Locale.US, "%.2f", b.getRataPeringkat());
        String st = b.isEligibleKunciJuara() ? "CHECKMATE" : (b.isLolos() ? "LOLOS" : "AKTIF");
        return new Object[] {
            peringkat,
            b.getPeserta().getNamaTampilan(),
            b.getMain(),
            b.getJumlahJuaraMatch(),
            b.getJumlahTop4(),
            avg,
            Pertandingan.formatAngka(b.getTotalPoin()),
            st
        };
    }
}

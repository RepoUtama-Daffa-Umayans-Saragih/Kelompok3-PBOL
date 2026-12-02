package arenaforge.model;

/**
 * Baris klasemen serbaguna untuk seluruh 8 engine (Group Robin, Swiss 3W/3L & Dutch, Lobby BR/MCGG,
 * Timed Arena, GSL, Team Board Olympiad), lengkap dengan metrik tie-breaker resmi.
 */
public class BarisKlasemen {
    private final PesertaTurnamen peserta;
    private final String grup;
    private int main;
    private int menang;
    private int seri;
    private int kalah;
    private double totalPoin;
    private double poinHeadstart;
    private double poinPlacement;
    private int totalKill;
    private int jumlahJuaraMatch;
    private int jumlahTop4;
    private int golMasuk;
    private int golKebobolan;
    private double buchholz;
    private double buchholzCut1;
    private double sonnebornBerger;
    private double boardPoints;
    private int winStreak;
    private int maxWinStreak;
    private int totalPeringkat;
    private int posisiMatchTerakhir = 999;
    private int peringkatAkhir;
    private boolean lolos;
    private boolean eligibleKunciJuara;

    public BarisKlasemen(PesertaTurnamen peserta, String grup) {
        this.peserta = peserta;
        this.grup = grup;
        if (peserta != null && peserta.getPoinHeadstart() > 0) {
            this.poinHeadstart = peserta.getPoinHeadstart();
            this.totalPoin = peserta.getPoinHeadstart();
        }
    }

    public void catatMatch(HasilPesertaMatch h) {
        main++;
        totalPoin += h.getPoinDiperoleh();
        golMasuk += h.getGolMasuk();
        golKebobolan += h.getGolKebobolan();
        totalKill += h.getJumlahKill();
        boardPoints += h.getSkorUtama();

        if (h.getStatusHasil() == Hasil.MENANG) {
            menang++;
            winStreak++;
            maxWinStreak = Math.max(maxWinStreak, winStreak);
        } else if (h.getStatusHasil() == Hasil.SERI) {
            seri++;
            winStreak = 0;
        } else if (h.getStatusHasil() == Hasil.KALAH) {
            kalah++;
            winStreak = 0;
        }

        if (h.getPeringkatLobby() != null) {
            int rank = h.getPeringkatLobby();
            totalPeringkat += rank;
            posisiMatchTerakhir = rank;
            if (rank == 1) {
                jumlahJuaraMatch++;
            }
            if (rank <= 4) {
                jumlahTop4++;
            }
        }
    }

    public PesertaTurnamen getPeserta() {
        return peserta;
    }

    public String getGrup() {
        return grup;
    }

    public int getMain() {
        return main;
    }

    public int getMenang() {
        return menang;
    }

    public int getSeri() {
        return seri;
    }

    public int getKalah() {
        return kalah;
    }

    public double getTotalPoin() {
        return totalPoin;
    }

    public void setTotalPoin(double totalPoin) {
        this.totalPoin = totalPoin;
    }

    public void tambahTotalPoin(double delta) {
        this.totalPoin += delta;
    }

    public double getPoinHeadstart() {
        return poinHeadstart;
    }

    public void setPoinHeadstart(double poinHeadstart) {
        this.poinHeadstart = poinHeadstart;
    }

    public double getPoinPlacement() {
        return poinPlacement;
    }

    public void setPoinPlacement(double poinPlacement) {
        this.poinPlacement = poinPlacement;
    }

    public void tambahPoinPlacement(double nilai) {
        this.poinPlacement += nilai;
    }

    public int getTotalKill() {
        return totalKill;
    }

    public int getJumlahJuaraMatch() {
        return jumlahJuaraMatch;
    }

    public int getJumlahTop4() {
        return jumlahTop4;
    }

    public int getGolMasuk() {
        return golMasuk;
    }

    public int getGolKebobolan() {
        return golKebobolan;
    }

    public int getSelisih() {
        return golMasuk - golKebobolan;
    }

    public double getBuchholz() {
        return buchholz;
    }

    public void setBuchholz(double buchholz) {
        this.buchholz = buchholz;
    }

    public double getBuchholzCut1() {
        return buchholzCut1;
    }

    public void setBuchholzCut1(double buchholzCut1) {
        this.buchholzCut1 = buchholzCut1;
    }

    public double getSonnebornBerger() {
        return sonnebornBerger;
    }

    public void setSonnebornBerger(double sonnebornBerger) {
        this.sonnebornBerger = sonnebornBerger;
    }

    public double getBoardPoints() {
        return boardPoints;
    }

    public void setBoardPoints(double boardPoints) {
        this.boardPoints = boardPoints;
    }

    public int getWinStreak() {
        return winStreak;
    }

    public void setWinStreak(int winStreak) {
        this.winStreak = winStreak;
    }

    public int getMaxWinStreak() {
        return maxWinStreak;
    }

    public void setMaxWinStreak(int maxWinStreak) {
        this.maxWinStreak = maxWinStreak;
    }

    public double getRataPeringkat() {
        return main == 0 ? 999.0 : (double) totalPeringkat / main;
    }

    public int getPosisiMatchTerakhir() {
        return posisiMatchTerakhir;
    }

    public int getPeringkatAkhir() {
        return peringkatAkhir;
    }

    public void setPeringkatAkhir(int peringkatAkhir) {
        this.peringkatAkhir = peringkatAkhir;
    }

    public boolean isLolos() {
        return lolos;
    }

    public void setLolos(boolean lolos) {
        this.lolos = lolos;
    }

    public boolean isEligibleKunciJuara() {
        return eligibleKunciJuara;
    }

    public void setEligibleKunciJuara(boolean eligibleKunciJuara) {
        this.eligibleKunciJuara = eligibleKunciJuara;
    }
}

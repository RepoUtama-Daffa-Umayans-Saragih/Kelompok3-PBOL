package arenaforge.model;

/** Konfigurasi poin placement (peringkat 1..N) dan bobot per kill untuk fase lobby/battle royale. */
public class AturanPoinPeringkat extends BaseEntity {
    private int faseSistemId;
    private int peringkat;
    private double poinPlacement;
    private double poinPerKill;

    public AturanPoinPeringkat() {
    }

    public AturanPoinPeringkat(int id, int faseSistemId, int peringkat, double poinPlacement, double poinPerKill) {
        super(id);
        this.faseSistemId = faseSistemId;
        this.peringkat = peringkat;
        this.poinPlacement = poinPlacement;
        this.poinPerKill = poinPerKill;
    }

    public AturanPoinPeringkat(int peringkat, double poinPlacement, double poinPerKill) {
        this(0, 0, peringkat, poinPlacement, poinPerKill);
    }

    public int getFaseSistemId() {
        return faseSistemId;
    }

    public void setFaseSistemId(int faseSistemId) {
        this.faseSistemId = faseSistemId;
    }

    public int getPeringkat() {
        return peringkat;
    }

    public void setPeringkat(int peringkat) {
        this.peringkat = peringkat;
    }

    public double getPoinPlacement() {
        return poinPlacement;
    }

    public void setPoinPlacement(double poinPlacement) {
        this.poinPlacement = poinPlacement;
    }

    public double getPoinPerKill() {
        return poinPerKill;
    }

    public void setPoinPerKill(double poinPerKill) {
        this.poinPerKill = poinPerKill;
    }
}

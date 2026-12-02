package arenaforge.model;

/** Baris hasil satu peserta dalam sebuah pertandingan (mendukung 2 hingga 60 slot, Leg-2, Berserk, Penalti). */
public class HasilPesertaMatch extends BaseEntity {
    private int pertandinganId;
    private Integer pesertaId;
    private String namaPeserta;
    private int slotKe = 1;
    private String placeholderTeks = "TBD";
    private double skorUtama;
    private Double skorLeg2;
    private double poinDiperoleh;
    private Integer peringkatLobby;
    private int jumlahKill;
    private int golMasuk;
    private int golKebobolan;
    private Integer skorPenalti;
    private boolean berserk;
    private String catatanSlot;
    private Hasil statusHasil = Hasil.MENUNGGU;

    public HasilPesertaMatch() {
    }

    public String getNamaTampilan() {
        if (namaPeserta != null && !namaPeserta.isBlank()) {
            return namaPeserta;
        }
        return placeholderTeks != null && !placeholderTeks.isBlank() ? placeholderTeks : "TBD";
    }

    public int getPertandinganId() {
        return pertandinganId;
    }

    public void setPertandinganId(int pertandinganId) {
        this.pertandinganId = pertandinganId;
    }

    public Integer getPesertaId() {
        return pesertaId;
    }

    public void setPesertaId(Integer pesertaId) {
        this.pesertaId = pesertaId;
    }

    public String getNamaPeserta() {
        return namaPeserta;
    }

    public void setNamaPeserta(String namaPeserta) {
        this.namaPeserta = namaPeserta;
    }

    public int getSlotKe() {
        return slotKe;
    }

    public void setSlotKe(int slotKe) {
        this.slotKe = slotKe;
    }

    public String getPlaceholderTeks() {
        return placeholderTeks;
    }

    public void setPlaceholderTeks(String placeholderTeks) {
        this.placeholderTeks = placeholderTeks;
    }

    public double getSkorUtama() {
        return skorUtama;
    }

    public void setSkorUtama(double skorUtama) {
        this.skorUtama = skorUtama;
    }

    public Double getSkorLeg2() {
        return skorLeg2;
    }

    public void setSkorLeg2(Double skorLeg2) {
        this.skorLeg2 = skorLeg2;
    }

    public double getPoinDiperoleh() {
        return poinDiperoleh;
    }

    public void setPoinDiperoleh(double poinDiperoleh) {
        this.poinDiperoleh = poinDiperoleh;
    }

    public Integer getPeringkatLobby() {
        return peringkatLobby;
    }

    public void setPeringkatLobby(Integer peringkatLobby) {
        this.peringkatLobby = peringkatLobby;
    }

    public int getJumlahKill() {
        return jumlahKill;
    }

    public void setJumlahKill(int jumlahKill) {
        this.jumlahKill = jumlahKill;
    }

    public int getGolMasuk() {
        return golMasuk;
    }

    public void setGolMasuk(int golMasuk) {
        this.golMasuk = golMasuk;
    }

    public int getGolKebobolan() {
        return golKebobolan;
    }

    public void setGolKebobolan(int golKebobolan) {
        this.golKebobolan = golKebobolan;
    }

    public Integer getSkorPenalti() {
        return skorPenalti;
    }

    public void setSkorPenalti(Integer skorPenalti) {
        this.skorPenalti = skorPenalti;
    }

    public boolean isBerserk() {
        return berserk;
    }

    public void setBerserk(boolean berserk) {
        this.berserk = berserk;
    }

    public String getCatatanSlot() {
        return catatanSlot;
    }

    public void setCatatanSlot(String catatanSlot) {
        this.catatanSlot = catatanSlot;
    }

    public Hasil getStatusHasil() {
        return statusHasil;
    }

    public void setStatusHasil(Hasil statusHasil) {
        this.statusHasil = statusHasil;
    }
}

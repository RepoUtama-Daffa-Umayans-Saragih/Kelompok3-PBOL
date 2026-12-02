package arenaforge.model;

/** Peserta terdaftar di sebuah turnamen (menyatukan peserta Tim maupun Solo, UID/Server ID, dan Headstart). */
public class PesertaTurnamen extends BaseEntity {
    private int turnamenId;
    private Integer teamId;
    private Integer userId;
    private String namaTampilan;
    private String grupAwal;
    private int seedNomor;
    private StatusPeserta statusPeserta = StatusPeserta.TERDAFTAR;
    private Integer posisiAkhir;
    private String ingameUid;
    private String serverId;
    private double poinHeadstart;

    public PesertaTurnamen() {
    }

    public PesertaTurnamen(int id, int turnamenId, Integer teamId, Integer userId, String namaTampilan) {
        super(id);
        this.turnamenId = turnamenId;
        this.teamId = teamId;
        this.userId = userId;
        this.namaTampilan = namaTampilan;
    }

    public int getTurnamenId() {
        return turnamenId;
    }

    public void setTurnamenId(int turnamenId) {
        this.turnamenId = turnamenId;
    }

    public Integer getTeamId() {
        return teamId;
    }

    public void setTeamId(Integer teamId) {
        this.teamId = teamId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getNamaTampilan() {
        return namaTampilan;
    }

    public void setNamaTampilan(String namaTampilan) {
        this.namaTampilan = namaTampilan;
    }

    public String getGrupAwal() {
        return grupAwal;
    }

    public void setGrupAwal(String grupAwal) {
        this.grupAwal = grupAwal;
    }

    public int getSeedNomor() {
        return seedNomor;
    }

    public void setSeedNomor(int seedNomor) {
        this.seedNomor = seedNomor;
    }

    public StatusPeserta getStatusPeserta() {
        return statusPeserta;
    }

    public void setStatusPeserta(StatusPeserta statusPeserta) {
        this.statusPeserta = statusPeserta;
    }

    public Integer getPosisiAkhir() {
        return posisiAkhir;
    }

    public void setPosisiAkhir(Integer posisiAkhir) {
        this.posisiAkhir = posisiAkhir;
    }

    public String getIngameUid() {
        return ingameUid;
    }

    public void setIngameUid(String ingameUid) {
        this.ingameUid = ingameUid == null || ingameUid.isBlank() ? null : ingameUid.trim();
    }

    public String getServerId() {
        return serverId;
    }

    public void setServerId(String serverId) {
        this.serverId = serverId == null || serverId.isBlank() ? null : serverId.trim();
    }

    public double getPoinHeadstart() {
        return poinHeadstart;
    }

    public void setPoinHeadstart(double poinHeadstart) {
        this.poinHeadstart = poinHeadstart;
    }

    @Override
    public String toString() {
        return namaTampilan;
    }
}

package arenaforge.model;

/** Anggota roster di dalam sebuah Team beserta role in-game dan status inti/cadangan. */
public class TeamMember extends BaseEntity {
    private int teamId;
    private Integer userId;
    private String nicknameIngame;
    private Integer gameRoleId;
    private String namaRole;
    private boolean cadangan;

    public TeamMember() {
    }

    public TeamMember(int id, int teamId, Integer userId, String nicknameIngame, Integer gameRoleId, String namaRole, boolean cadangan) {
        super(id);
        this.teamId = teamId;
        this.userId = userId;
        this.nicknameIngame = nicknameIngame;
        this.gameRoleId = gameRoleId;
        this.namaRole = namaRole;
        this.cadangan = cadangan;
    }

    public int getTeamId() {
        return teamId;
    }

    public void setTeamId(int teamId) {
        this.teamId = teamId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getNicknameIngame() {
        return nicknameIngame;
    }

    public void setNicknameIngame(String nicknameIngame) {
        this.nicknameIngame = nicknameIngame;
    }

    public Integer getGameRoleId() {
        return gameRoleId;
    }

    public void setGameRoleId(Integer gameRoleId) {
        this.gameRoleId = gameRoleId;
    }

    public String getNamaRole() {
        return namaRole == null ? "-" : namaRole;
    }

    public void setNamaRole(String namaRole) {
        this.namaRole = namaRole;
    }

    public boolean isCadangan() {
        return cadangan;
    }

    public void setCadangan(boolean cadangan) {
        this.cadangan = cadangan;
    }

    @Override
    public String toString() {
        return nicknameIngame + " (" + getNamaRole() + (cadangan ? " - Cadangan" : " - Inti") + ")";
    }
}

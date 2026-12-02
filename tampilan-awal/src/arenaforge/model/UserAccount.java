package arenaforge.model;

/** Entitas akun pengguna ArenaForge (Panitia, User/Player, atau Penonton). */
public class UserAccount extends BaseEntity {
    private String username;
    private String namaLengkap;
    private RoleAkun roleAkun;
    private int eloRating = 1200;

    public UserAccount() {
    }

    public UserAccount(int id, String username, String namaLengkap, RoleAkun roleAkun, int eloRating) {
        super(id);
        this.username = username;
        this.namaLengkap = namaLengkap;
        this.roleAkun = roleAkun;
        this.eloRating = eloRating;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }

    public RoleAkun getRoleAkun() {
        return roleAkun;
    }

    public void setRoleAkun(RoleAkun roleAkun) {
        this.roleAkun = roleAkun;
    }

    public int getEloRating() {
        return eloRating;
    }

    public void setEloRating(int eloRating) {
        this.eloRating = eloRating;
    }

    @Override
    public String toString() {
        return namaLengkap + " (@" + username + ")";
    }
}

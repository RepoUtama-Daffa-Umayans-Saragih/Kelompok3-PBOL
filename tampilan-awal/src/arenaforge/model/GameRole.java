package arenaforge.model;

/** Role resmi pemain di dalam sebuah game (mis. EXP, Jungle, Rusher, IGL). */
public class GameRole extends BaseEntity {
    private int gameId;
    private String namaRole;

    public GameRole() {
    }

    public GameRole(int id, int gameId, String namaRole) {
        super(id);
        this.gameId = gameId;
        this.namaRole = namaRole;
    }

    public int getGameId() {
        return gameId;
    }

    public void setGameId(int gameId) {
        this.gameId = gameId;
    }

    public String getNamaRole() {
        return namaRole;
    }

    public void setNamaRole(String namaRole) {
        this.namaRole = namaRole;
    }

    @Override
    public String toString() {
        return namaRole;
    }
}

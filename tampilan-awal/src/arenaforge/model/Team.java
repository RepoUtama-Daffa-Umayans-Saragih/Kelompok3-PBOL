package arenaforge.model;

import java.util.ArrayList;
import java.util.List;

/** Entitas Tim beserta validasi roster inti & cadangan terhadap GameProfile. */
public class Team extends BaseEntity {
    private int gameId;
    private String namaGame = "";
    private String namaTim;
    private String tagTim = "";
    private Integer kaptenUserId;
    private final List<TeamMember> roster = new ArrayList<>();

    public Team() {
    }

    public int jumlahIntiTerisi() {
        int c = 0;
        for (TeamMember m : roster) {
            if (!m.isCadangan()) {
                c++;
            }
        }
        return c;
    }

    public int jumlahCadanganTerisi() {
        int c = 0;
        for (TeamMember m : roster) {
            if (m.isCadangan()) {
                c++;
            }
        }
        return c;
    }

    public boolean isRosterLengkap(GameProfile game) {
        if (game == null) {
            return !roster.isEmpty();
        }
        return jumlahIntiTerisi() >= game.getJumlahInti();
    }

    public void validasiRoster(GameProfile game) throws AturanTurnamenException {
        validasiRoster(game, null);
    }

    public void validasiRoster(GameProfile game, SistemTurnamen sistem) throws AturanTurnamenException {
        if (game == null) {
            throw new AturanTurnamenException("Profil game tim tidak valid.");
        }
        if (game.getId() != gameId) {
            throw new AturanTurnamenException("Tim " + namaTim + " bukan untuk game " + game.getNamaGame() + ".");
        }
        int wajibInti = sistem != null ? sistem.getJumlahIntiEfektif(game) : game.getJumlahInti();
        int maksCad = sistem != null ? sistem.getMaksCadanganEfektif(game) : game.getMaksCadangan();
        int inti = jumlahIntiTerisi();
        int cad = jumlahCadanganTerisi();
        if (inti < wajibInti) {
            throw new AturanTurnamenException("Roster " + namaTim + " belum lengkap: wajib " + wajibInti
                    + " pemain inti, baru terisi " + inti + ".");
        }
        if (cad > maksCad) {
            throw new AturanTurnamenException("Cadangan tim " + namaTim + " melebihi batas maksimal (" + maksCad + ").");
        }
    }

    public int getGameId() {
        return gameId;
    }

    public void setGameId(int gameId) {
        this.gameId = gameId;
    }

    public String getNamaGame() {
        return namaGame;
    }

    public void setNamaGame(String namaGame) {
        this.namaGame = namaGame;
    }

    public String getNamaTim() {
        return namaTim;
    }

    public void setNamaTim(String namaTim) {
        this.namaTim = namaTim;
    }

    public String getTagTim() {
        return tagTim;
    }

    public void setTagTim(String tagTim) {
        this.tagTim = tagTim == null ? "" : tagTim.trim().toUpperCase();
    }

    public Integer getKaptenUserId() {
        return kaptenUserId;
    }

    public void setKaptenUserId(Integer kaptenUserId) {
        this.kaptenUserId = kaptenUserId;
    }

    public List<TeamMember> getRoster() {
        return roster;
    }

    public void setRoster(List<TeamMember> members) {
        roster.clear();
        if (members != null) {
            roster.addAll(members);
        }
    }

    @Override
    public String toString() {
        return namaTim + (tagTim != null && !tagTim.isBlank() ? " [" + tagTim + "]" : "");
    }
}

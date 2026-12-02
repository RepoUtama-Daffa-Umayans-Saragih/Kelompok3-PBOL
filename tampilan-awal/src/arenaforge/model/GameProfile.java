package arenaforge.model;

import java.util.ArrayList;
import java.util.List;

/** Profil master sebuah game: mode Tim/Solo, kapasitas roster, role resmi, dan sistem turnamen. */
public class GameProfile extends BaseEntity {
    private String kodeGame;
    private String namaGame;
    private TipePeserta tipePeserta = TipePeserta.TIM;
    private int jumlahInti = 5;
    private int maksCadangan = 2;
    private String badgeMode = "5v5 Tim";
    private String deskripsi = "";
    private final List<GameRole> daftarRole = new ArrayList<>();
    private final List<SistemTurnamen> daftarSistem = new ArrayList<>();

    public GameProfile() {
    }

    public boolean isSolo() {
        return tipePeserta == TipePeserta.SOLO;
    }

    public int kapasitas() {
        return jumlahInti + maksCadangan;
    }

    public String deskripsiRoster() {
        if (isSolo() || (jumlahInti == 1 && maksCadangan == 0)) {
            return "1 Pemain (Solo)";
        }
        return jumlahInti + " Inti" + (maksCadangan > 0 ? " + " + maksCadangan + " Cadangan" : "");
    }

    public String getKodeGame() {
        return kodeGame;
    }

    public void setKodeGame(String kodeGame) {
        this.kodeGame = kodeGame;
    }

    public String getNamaGame() {
        return namaGame;
    }

    public void setNamaGame(String namaGame) {
        this.namaGame = namaGame;
    }

    public TipePeserta getTipePeserta() {
        return tipePeserta;
    }

    public void setTipePeserta(TipePeserta tipePeserta) {
        this.tipePeserta = tipePeserta;
    }

    public int getJumlahInti() {
        return jumlahInti;
    }

    public void setJumlahInti(int jumlahInti) {
        this.jumlahInti = jumlahInti;
    }

    public int getMaksCadangan() {
        return maksCadangan;
    }

    public void setMaksCadangan(int maksCadangan) {
        this.maksCadangan = maksCadangan;
    }

    public String getBadgeMode() {
        return badgeMode;
    }

    public void setBadgeMode(String badgeMode) {
        this.badgeMode = badgeMode;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi == null ? "" : deskripsi.trim();
    }

    public List<GameRole> getDaftarRole() {
        return daftarRole;
    }

    public void setDaftarRole(List<GameRole> roles) {
        daftarRole.clear();
        if (roles != null) {
            daftarRole.addAll(roles);
        }
    }

    public List<SistemTurnamen> getDaftarSistem() {
        return daftarSistem;
    }

    public void setDaftarSistem(List<SistemTurnamen> sistem) {
        daftarSistem.clear();
        if (sistem != null) {
            daftarSistem.addAll(sistem);
        }
    }

    @Override
    public String toString() {
        return namaGame;
    }
}

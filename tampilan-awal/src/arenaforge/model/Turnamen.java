package arenaforge.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Entitas Turnamen terpadu yang menyimpan profil game, sistem fase, peserta, dan seluruh pertandingan. */
public class Turnamen extends BaseEntity {
    private String kodeTurnamen;
    private int gameId;
    private GameProfile gameProfile;
    private int sistemId;
    private SistemTurnamen sistemTurnamen;
    private String namaTurnamen;
    private LocalDate tanggalMulai = LocalDate.now();
    private int kuotaPeserta = 8;
    private StatusTurnamen status = StatusTurnamen.PENDAFTARAN;
    private Integer faseAktifId;
    private Integer createdBy;
    private final List<PesertaTurnamen> daftarPeserta = new ArrayList<>();
    private final List<Pertandingan> daftarPertandingan = new ArrayList<>();

    public Turnamen() {
    }

    public boolean isSoloEfektif() {
        if (sistemTurnamen != null) {
            return sistemTurnamen.isSoloEfektif(gameProfile);
        }
        return gameProfile != null && gameProfile.isSolo();
    }

    public String getLabelModeEfektif() {
        if (sistemTurnamen != null) {
            return sistemTurnamen.getLabelModeEfektif(gameProfile);
        }
        return gameProfile != null ? gameProfile.getBadgeMode() : "-";
    }

    public String deskripsiRosterEfektif() {
        if (sistemTurnamen != null) {
            return sistemTurnamen.deskripsiRosterEfektif(gameProfile);
        }
        return gameProfile != null ? gameProfile.deskripsiRoster() : "-";
    }

    public FaseTurnamen getFaseAktif() {
        if (sistemTurnamen == null) {
            return null;
        }
        if (faseAktifId != null) {
            return sistemTurnamen.cariFaseById(faseAktifId);
        }
        return sistemTurnamen.getDaftarFase().isEmpty() ? null : sistemTurnamen.getDaftarFase().get(0);
    }

    public List<Pertandingan> getPertandinganUntukFase(int faseId) {
        List<Pertandingan> hasil = new ArrayList<>();
        for (Pertandingan p : daftarPertandingan) {
            if (p.getFaseSistemId() == faseId) {
                hasil.add(p);
            }
        }
        return hasil;
    }

    public PesertaTurnamen getJuara() {
        for (PesertaTurnamen p : daftarPeserta) {
            if (p.getStatusPeserta() == StatusPeserta.JUARA) {
                return p;
            }
        }
        return null;
    }

    public PesertaTurnamen cariPesertaById(Integer pesertaId) {
        if (pesertaId == null) {
            return null;
        }
        for (PesertaTurnamen p : daftarPeserta) {
            if (p.getId() == pesertaId) {
                return p;
            }
        }
        return null;
    }

    public String getKodeTurnamen() {
        return kodeTurnamen;
    }

    public void setKodeTurnamen(String kodeTurnamen) {
        this.kodeTurnamen = kodeTurnamen;
    }

    public int getGameId() {
        return gameId;
    }

    public void setGameId(int gameId) {
        this.gameId = gameId;
    }

    public GameProfile getGameProfile() {
        return gameProfile;
    }

    public void setGameProfile(GameProfile gameProfile) {
        this.gameProfile = gameProfile;
        if (gameProfile != null) {
            this.gameId = gameProfile.getId();
        }
    }

    public int getSistemId() {
        return sistemId;
    }

    public void setSistemId(int sistemId) {
        this.sistemId = sistemId;
    }

    public SistemTurnamen getSistemTurnamen() {
        return sistemTurnamen;
    }

    public void setSistemTurnamen(SistemTurnamen sistemTurnamen) {
        this.sistemTurnamen = sistemTurnamen;
        if (sistemTurnamen != null) {
            this.sistemId = sistemTurnamen.getId();
        }
    }

    public String getNamaTurnamen() {
        return namaTurnamen;
    }

    public void setNamaTurnamen(String namaTurnamen) {
        this.namaTurnamen = namaTurnamen;
    }

    public LocalDate getTanggalMulai() {
        return tanggalMulai;
    }

    public void setTanggalMulai(LocalDate tanggalMulai) {
        this.tanggalMulai = tanggalMulai;
    }

    public int getKuotaPeserta() {
        return kuotaPeserta;
    }

    public void setKuotaPeserta(int kuotaPeserta) {
        this.kuotaPeserta = kuotaPeserta;
    }

    public StatusTurnamen getStatus() {
        return status;
    }

    public void setStatus(StatusTurnamen status) {
        this.status = status;
    }

    public Integer getFaseAktifId() {
        return faseAktifId;
    }

    public void setFaseAktifId(Integer faseAktifId) {
        this.faseAktifId = faseAktifId;
    }

    public Integer getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Integer createdBy) {
        this.createdBy = createdBy;
    }

    public List<PesertaTurnamen> getDaftarPeserta() {
        return daftarPeserta;
    }

    public void setDaftarPeserta(List<PesertaTurnamen> daftar) {
        daftarPeserta.clear();
        if (daftar != null) {
            daftarPeserta.addAll(daftar);
        }
    }

    public List<Pertandingan> getDaftarPertandingan() {
        return daftarPertandingan;
    }

    public void setDaftarPertandingan(List<Pertandingan> daftar) {
        daftarPertandingan.clear();
        if (daftar != null) {
            daftarPertandingan.addAll(daftar);
        }
    }

    @Override
    public String toString() {
        return namaTurnamen;
    }
}

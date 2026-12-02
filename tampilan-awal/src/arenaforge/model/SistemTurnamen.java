package arenaforge.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Blueprint sistem pertandingan (bawaan maupun buatan Admin) yang tersusun atas 1..N fase. */
public class SistemTurnamen extends BaseEntity {
    private int gameId;
    private String namaSistem;
    private String deskripsi = "";
    private Integer dibuatOleh;
    private boolean bawaan;
    private KategoriSistem kategoriSistem = KategoriSistem.PRO_RESMI;
    private TipePeserta modePesertaOverride;
    private Integer jmlIntiOverride;
    private Integer maksCadanganOverride;
    private String labelModeOverride;
    private String aturanKhususRingkas;
    private final List<FaseTurnamen> daftarFase = new ArrayList<>();

    public SistemTurnamen() {
    }

    public int getKuotaAwal() {
        return daftarFase.isEmpty() ? 8 : daftarFase.get(0).getKapasitasFase();
    }

    public boolean isSoloEfektif(GameProfile game) {
        if (modePesertaOverride != null) {
            return modePesertaOverride == TipePeserta.SOLO;
        }
        return game != null && game.isSolo();
    }

    public int getJumlahIntiEfektif(GameProfile game) {
        if (jmlIntiOverride != null) {
            return jmlIntiOverride;
        }
        return game != null ? game.getJumlahInti() : 1;
    }

    public int getMaksCadanganEfektif(GameProfile game) {
        if (maksCadanganOverride != null) {
            return maksCadanganOverride;
        }
        return game != null ? game.getMaksCadangan() : 0;
    }

    public String getLabelModeEfektif(GameProfile game) {
        if (labelModeOverride != null && !labelModeOverride.isBlank()) {
            return labelModeOverride;
        }
        return game != null ? game.getBadgeMode() : "-";
    }

    public String deskripsiRosterEfektif(GameProfile game) {
        if (isSoloEfektif(game) || (getJumlahIntiEfektif(game) == 1 && getMaksCadanganEfektif(game) == 0)) {
            return "1 Pemain (Solo)";
        }
        int inti = getJumlahIntiEfektif(game);
        int cad = getMaksCadanganEfektif(game);
        return inti + " Inti" + (cad > 0 ? " + " + cad + " Cadangan" : "");
    }

    public FaseTurnamen cariFaseById(int faseId) {
        for (FaseTurnamen f : daftarFase) {
            if (f.getId() == faseId) {
                return f;
            }
        }
        return daftarFase.isEmpty() ? null : daftarFase.get(0);
    }

    public FaseTurnamen getFaseBerikutnya(FaseTurnamen sekarang) {
        if (sekarang == null) {
            return null;
        }
        for (FaseTurnamen f : daftarFase) {
            if (f.getUrutanFase() == sekarang.getUrutanFase() + 1) {
                return f;
            }
        }
        return null;
    }

    public int getGameId() {
        return gameId;
    }

    public void setGameId(int gameId) {
        this.gameId = gameId;
    }

    public String getNamaSistem() {
        return namaSistem;
    }

    public void setNamaSistem(String namaSistem) {
        this.namaSistem = namaSistem;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi == null ? "" : deskripsi.trim();
    }

    public Integer getDibuatOleh() {
        return dibuatOleh;
    }

    public void setDibuatOleh(Integer dibuatOleh) {
        this.dibuatOleh = dibuatOleh;
    }

    public boolean isBawaan() {
        return bawaan;
    }

    public void setBawaan(boolean bawaan) {
        this.bawaan = bawaan;
    }

    public KategoriSistem getKategoriSistem() {
        return kategoriSistem;
    }

    public void setKategoriSistem(KategoriSistem kategoriSistem) {
        this.kategoriSistem = kategoriSistem == null ? KategoriSistem.PRO_RESMI : kategoriSistem;
    }

    public TipePeserta getModePesertaOverride() {
        return modePesertaOverride;
    }

    public void setModePesertaOverride(TipePeserta modePesertaOverride) {
        this.modePesertaOverride = modePesertaOverride;
    }

    public Integer getJmlIntiOverride() {
        return jmlIntiOverride;
    }

    public void setJmlIntiOverride(Integer jmlIntiOverride) {
        this.jmlIntiOverride = jmlIntiOverride;
    }

    public Integer getMaksCadanganOverride() {
        return maksCadanganOverride;
    }

    public void setMaksCadanganOverride(Integer maksCadanganOverride) {
        this.maksCadanganOverride = maksCadanganOverride;
    }

    public String getLabelModeOverride() {
        return labelModeOverride;
    }

    public void setLabelModeOverride(String labelModeOverride) {
        this.labelModeOverride = labelModeOverride == null || labelModeOverride.isBlank() ? null : labelModeOverride.trim();
    }

    public String getAturanKhususRingkas() {
        return aturanKhususRingkas;
    }

    public void setAturanKhususRingkas(String aturanKhususRingkas) {
        this.aturanKhususRingkas = aturanKhususRingkas == null || aturanKhususRingkas.isBlank() ? null : aturanKhususRingkas.trim();
    }

    public List<FaseTurnamen> getDaftarFase() {
        return daftarFase;
    }

    public void setDaftarFase(List<FaseTurnamen> daftar) {
        daftarFase.clear();
        if (daftar != null) {
            daftarFase.addAll(daftar);
            daftarFase.sort(Comparator.comparingInt(FaseTurnamen::getUrutanFase));
        }
    }

    @Override
    public String toString() {
        return namaSistem;
    }
}

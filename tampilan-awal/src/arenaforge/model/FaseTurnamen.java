package arenaforge.model;

import arenaforge.model.skor.AturanSkor;
import arenaforge.model.skor.AturanSkorFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Satu tahapan (stage) di dalam SistemTurnamen beserta parameter lengkap mesin fase dan strategi skornya. */
public class FaseTurnamen extends BaseEntity {
    private int sistemId;
    private int urutanFase = 1;
    private String namaFase = "Fase 1";
    private TipeFase tipeFase = TipeFase.KNOCKOUT;
    private TipeSkor tipeSkor = TipeSkor.SKOR_BO;
    private int pesertaPerMatch = 2;
    private int kapasitasFase = 8;
    private int jumlahGrupAtauPot = 1;
    private String formatBoAtauRonde = "BO3";
    private int jumlahRonde = 1;
    private int batasLolos = 1;
    private AturanEliminasi aturanEliminasi = AturanEliminasi.GUGUR_1X;
    private String aturanTiebreaker = "Menang Seri";

    private int jumlahLeg = 1;
    private String formatGrandFinal;
    private double poinMenangGrup = 3.0;
    private int targetMenangLolos = 0;
    private int batasKalahGugur = 0;
    private ModeKunciJuara modeKunciJuara = ModeKunciJuara.TIDAK_ADA;
    private double ambangKunciJuara = 0.0;
    private int maksMatchKunci = 0;
    private ModeReseed modeReseed = ModeReseed.TETAP;
    private int durasiMenit = 0;
    private String aturanTambahan = "";

    private final List<AturanPoinPeringkat> daftarPoinPeringkat = new ArrayList<>();

    public FaseTurnamen() {
    }

    public AturanSkor getAturanSkor() {
        return AturanSkorFactory.dariTipe(tipeSkor);
    }

    public boolean hasAturanTambahan(String token) {
        if (aturanTambahan == null || aturanTambahan.isBlank() || token == null || token.isBlank()) {
            return false;
        }
        return aturanTambahan.toUpperCase(Locale.ROOT).contains(token.toUpperCase(Locale.ROOT));
    }

    public boolean isMatchPointMode() {
        return modeKunciJuara == ModeKunciJuara.CHAMPION_RUSH
                || modeKunciJuara == ModeKunciJuara.SMASH_RULE
                || modeKunciJuara == ModeKunciJuara.CHECKMATE;
    }

    public double cariPoinPlacement(int peringkat) {
        for (AturanPoinPeringkat a : daftarPoinPeringkat) {
            if (a.getPeringkat() == peringkat) {
                return a.getPoinPlacement();
            }
        }
        return 0;
    }

    public double getBobotKill() {
        if (daftarPoinPeringkat.isEmpty()) {
            return tipeSkor == TipeSkor.SKOR_BATTLE_ROYALE ? 1.0 : 0.0;
        }
        return daftarPoinPeringkat.get(0).getPoinPerKill();
    }

    public int getSistemId() {
        return sistemId;
    }

    public void setSistemId(int sistemId) {
        this.sistemId = sistemId;
    }

    public int getUrutanFase() {
        return urutanFase;
    }

    public void setUrutanFase(int urutanFase) {
        this.urutanFase = urutanFase;
    }

    public String getNamaFase() {
        return namaFase;
    }

    public void setNamaFase(String namaFase) {
        this.namaFase = namaFase;
    }

    public TipeFase getTipeFase() {
        return tipeFase;
    }

    public void setTipeFase(TipeFase tipeFase) {
        this.tipeFase = tipeFase;
    }

    public TipeSkor getTipeSkor() {
        return tipeSkor;
    }

    public void setTipeSkor(TipeSkor tipeSkor) {
        this.tipeSkor = tipeSkor;
    }

    public int getPesertaPerMatch() {
        return pesertaPerMatch;
    }

    public void setPesertaPerMatch(int pesertaPerMatch) {
        this.pesertaPerMatch = Math.max(2, pesertaPerMatch);
    }

    public int getKapasitasFase() {
        return kapasitasFase;
    }

    public void setKapasitasFase(int kapasitasFase) {
        this.kapasitasFase = Math.max(2, kapasitasFase);
    }

    public int getJumlahGrupAtauPot() {
        return jumlahGrupAtauPot;
    }

    public void setJumlahGrupAtauPot(int jumlahGrupAtauPot) {
        this.jumlahGrupAtauPot = Math.max(1, jumlahGrupAtauPot);
    }

    public String getFormatBoAtauRonde() {
        return formatBoAtauRonde;
    }

    public void setFormatBoAtauRonde(String formatBoAtauRonde) {
        this.formatBoAtauRonde = formatBoAtauRonde == null || formatBoAtauRonde.isBlank() ? "BO3" : formatBoAtauRonde.trim();
    }

    public int getJumlahRonde() {
        return jumlahRonde;
    }

    public void setJumlahRonde(int jumlahRonde) {
        this.jumlahRonde = Math.max(1, jumlahRonde);
    }

    public int getBatasLolos() {
        return batasLolos;
    }

    public void setBatasLolos(int batasLolos) {
        this.batasLolos = Math.max(1, batasLolos);
    }

    public AturanEliminasi getAturanEliminasi() {
        return aturanEliminasi;
    }

    public void setAturanEliminasi(AturanEliminasi aturanEliminasi) {
        this.aturanEliminasi = aturanEliminasi;
    }

    public String getAturanTiebreaker() {
        return aturanTiebreaker;
    }

    public void setAturanTiebreaker(String aturanTiebreaker) {
        this.aturanTiebreaker = aturanTiebreaker == null ? "" : aturanTiebreaker.trim();
    }

    public int getJumlahLeg() {
        return jumlahLeg;
    }

    public void setJumlahLeg(int jumlahLeg) {
        this.jumlahLeg = Math.max(1, jumlahLeg);
    }

    public String getFormatGrandFinal() {
        return formatGrandFinal;
    }

    public void setFormatGrandFinal(String formatGrandFinal) {
        this.formatGrandFinal = formatGrandFinal == null || formatGrandFinal.isBlank() ? null : formatGrandFinal.trim();
    }

    public double getPoinMenangGrup() {
        return poinMenangGrup;
    }

    public void setPoinMenangGrup(double poinMenangGrup) {
        this.poinMenangGrup = Math.max(0.5, poinMenangGrup);
    }

    public int getTargetMenangLolos() {
        return targetMenangLolos;
    }

    public void setTargetMenangLolos(int targetMenangLolos) {
        this.targetMenangLolos = Math.max(0, targetMenangLolos);
    }

    public int getBatasKalahGugur() {
        return batasKalahGugur;
    }

    public void setBatasKalahGugur(int batasKalahGugur) {
        this.batasKalahGugur = Math.max(0, batasKalahGugur);
    }

    public ModeKunciJuara getModeKunciJuara() {
        return modeKunciJuara;
    }

    public void setModeKunciJuara(ModeKunciJuara modeKunciJuara) {
        this.modeKunciJuara = modeKunciJuara == null ? ModeKunciJuara.TIDAK_ADA : modeKunciJuara;
    }

    public double getAmbangKunciJuara() {
        return ambangKunciJuara;
    }

    public void setAmbangKunciJuara(double ambangKunciJuara) {
        this.ambangKunciJuara = Math.max(0.0, ambangKunciJuara);
    }

    public int getMaksMatchKunci() {
        return maksMatchKunci;
    }

    public void setMaksMatchKunci(int maksMatchKunci) {
        this.maksMatchKunci = Math.max(0, maksMatchKunci);
    }

    public ModeReseed getModeReseed() {
        return modeReseed;
    }

    public void setModeReseed(ModeReseed modeReseed) {
        this.modeReseed = modeReseed == null ? ModeReseed.TETAP : modeReseed;
    }

    public int getDurasiMenit() {
        return durasiMenit;
    }

    public void setDurasiMenit(int durasiMenit) {
        this.durasiMenit = Math.max(0, durasiMenit);
    }

    public String getAturanTambahan() {
        return aturanTambahan;
    }

    public void setAturanTambahan(String aturanTambahan) {
        this.aturanTambahan = aturanTambahan == null ? "" : aturanTambahan.trim();
    }

    public List<AturanPoinPeringkat> getDaftarPoinPeringkat() {
        return daftarPoinPeringkat;
    }

    public void setDaftarPoinPeringkat(List<AturanPoinPeringkat> daftar) {
        daftarPoinPeringkat.clear();
        if (daftar != null) {
            daftarPoinPeringkat.addAll(daftar);
        }
    }

    @Override
    public String toString() {
        return urutanFase + ". " + namaFase + " (" + tipeFase.name() + ")";
    }
}

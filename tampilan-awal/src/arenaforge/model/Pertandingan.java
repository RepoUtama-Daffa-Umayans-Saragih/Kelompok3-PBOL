package arenaforge.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Pertandingan generik yang menampung 2 peserta (H2H/Swiss) hingga 16 peserta (Lobby/Pot).
 */
public class Pertandingan extends BaseEntity {
    private int turnamenId;
    private int faseSistemId;
    private String kodeMatch = "M1";
    private String kodeGrupAtauLobby = "";
    private int rondeKe = 1;
    private int slotUrutan = 1;
    private LocalDateTime jadwalWaktu;
    private StatusMatch statusMatch = StatusMatch.MENUNGGU;
    private String catatanHasil;
    private Integer nextWinMatchId;
    private int nextWinSlot = 1;
    private Integer nextLoseMatchId;
    private int nextLoseSlot = 1;
    private final List<HasilPesertaMatch> daftarHasil = new ArrayList<>();

    public Pertandingan() {
    }

    public boolean isSelesai() {
        return statusMatch == StatusMatch.SELESAI;
    }

    public boolean isSiapDimainkan() {
        if (daftarHasil.size() < 2) {
            return false;
        }
        for (HasilPesertaMatch h : daftarHasil) {
            if (h.getPesertaId() == null) {
                return false;
            }
        }
        return true;
    }

    public HasilPesertaMatch getSlot(int slotKe) {
        for (HasilPesertaMatch h : daftarHasil) {
            if (h.getSlotKe() == slotKe) {
                return h;
            }
        }
        return null;
    }

    public boolean melibatkanPeserta(Integer pesertaId) {
        if (pesertaId == null) {
            return false;
        }
        for (HasilPesertaMatch h : daftarHasil) {
            if (pesertaId.equals(h.getPesertaId())) {
                return true;
            }
        }
        return false;
    }

    public HasilPesertaMatch getPemenang() {
        for (HasilPesertaMatch h : daftarHasil) {
            if (h.getStatusHasil() == Hasil.MENANG) {
                return h;
            }
        }
        return null;
    }

    public HasilPesertaMatch getKalah() {
        for (HasilPesertaMatch h : daftarHasil) {
            if (h.getStatusHasil() == Hasil.KALAH) {
                return h;
            }
        }
        return null;
    }

    public String teksSkorH2H() {
        if (!isSelesai() || daftarHasil.size() < 2) {
            return "-";
        }
        HasilPesertaMatch a = getSlot(1);
        HasilPesertaMatch b = getSlot(2);
        if (a == null || b == null) {
            return "-";
        }
        if (a.getSkorLeg2() != null && b.getSkorLeg2() != null) {
            String l1 = formatAngka(a.getSkorUtama()) + "-" + formatAngka(b.getSkorUtama());
            String l2 = formatAngka(a.getSkorLeg2()) + "-" + formatAngka(b.getSkorLeg2());
            double agA = a.getSkorUtama() + a.getSkorLeg2();
            double agB = b.getSkorUtama() + b.getSkorLeg2();
            String pen = (a.getSkorPenalti() != null && b.getSkorPenalti() != null)
                    ? " (P:" + a.getSkorPenalti() + "-" + b.getSkorPenalti() + ")" : "";
            return formatAngka(agA) + " - " + formatAngka(agB) + " [" + l1 + " | " + l2 + "]" + pen;
        }
        String sa = formatAngka(a.getSkorUtama());
        String sb = formatAngka(b.getSkorUtama());
        if (a.getSkorPenalti() != null && b.getSkorPenalti() != null) {
            return sa + " - " + sb + " (P: " + a.getSkorPenalti() + "-" + b.getSkorPenalti() + ")";
        }
        return sa + " - " + sb;
    }

    public static String formatAngka(double v) {
        if (Math.abs(v - Math.rint(v)) < 1e-6) {
            return String.valueOf((int) Math.rint(v));
        }
        return String.format(java.util.Locale.US, "%.1f", v);
    }

    public String ringkasanJudul() {
        if (daftarHasil.size() == 2) {
            HasilPesertaMatch a = getSlot(1);
            HasilPesertaMatch b = getSlot(2);
            return (a != null ? a.getNamaTampilan() : "TBD") + " vs " + (b != null ? b.getNamaTampilan() : "TBD");
        }
        return kodeGrupAtauLobby + " — Match #" + rondeKe + " (" + daftarHasil.size() + " Peserta)";
    }

    public int getTurnamenId() {
        return turnamenId;
    }

    public void setTurnamenId(int turnamenId) {
        this.turnamenId = turnamenId;
    }

    public int getFaseSistemId() {
        return faseSistemId;
    }

    public void setFaseSistemId(int faseSistemId) {
        this.faseSistemId = faseSistemId;
    }

    public String getKodeMatch() {
        return kodeMatch;
    }

    public void setKodeMatch(String kodeMatch) {
        this.kodeMatch = kodeMatch;
    }

    public String getKodeGrupAtauLobby() {
        return kodeGrupAtauLobby;
    }

    public void setKodeGrupAtauLobby(String kodeGrupAtauLobby) {
        this.kodeGrupAtauLobby = kodeGrupAtauLobby == null ? "" : kodeGrupAtauLobby;
    }

    public int getRondeKe() {
        return rondeKe;
    }

    public void setRondeKe(int rondeKe) {
        this.rondeKe = rondeKe;
    }

    public int getSlotUrutan() {
        return slotUrutan;
    }

    public void setSlotUrutan(int slotUrutan) {
        this.slotUrutan = slotUrutan;
    }

    public LocalDateTime getJadwalWaktu() {
        return jadwalWaktu;
    }

    public void setJadwalWaktu(LocalDateTime jadwalWaktu) {
        this.jadwalWaktu = jadwalWaktu;
    }

    public StatusMatch getStatusMatch() {
        return statusMatch;
    }

    public void setStatusMatch(StatusMatch statusMatch) {
        this.statusMatch = statusMatch;
    }

    public String getCatatanHasil() {
        return catatanHasil;
    }

    public void setCatatanHasil(String catatanHasil) {
        this.catatanHasil = catatanHasil;
    }

    public Integer getNextWinMatchId() {
        return nextWinMatchId;
    }

    public void setNextWinMatchId(Integer nextWinMatchId) {
        this.nextWinMatchId = nextWinMatchId;
    }

    public int getNextWinSlot() {
        return nextWinSlot;
    }

    public void setNextWinSlot(int nextWinSlot) {
        this.nextWinSlot = nextWinSlot;
    }

    public Integer getNextLoseMatchId() {
        return nextLoseMatchId;
    }

    public void setNextLoseMatchId(Integer nextLoseMatchId) {
        this.nextLoseMatchId = nextLoseMatchId;
    }

    public int getNextLoseSlot() {
        return nextLoseSlot;
    }

    public void setNextLoseSlot(int nextLoseSlot) {
        this.nextLoseSlot = nextLoseSlot;
    }

    public List<HasilPesertaMatch> getDaftarHasil() {
        return daftarHasil;
    }

    public void setDaftarHasil(List<HasilPesertaMatch> daftar) {
        daftarHasil.clear();
        if (daftar != null) {
            daftarHasil.addAll(daftar);
            daftarHasil.sort(Comparator.comparingInt(HasilPesertaMatch::getSlotKe));
        }
    }

    @Override
    public String toString() {
        return kodeMatch + ": " + ringkasanJudul();
    }
}

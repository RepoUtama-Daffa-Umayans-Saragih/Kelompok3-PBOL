package arenaforge.user;

import arenaforge.DataSementara;
import arenaforge.model.Game;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Data contoh untuk Portal Player selama belum ada database.
 * Player demo: Viter (P01), ikut satu turnamen Mobile Legends dan satu Free Fire.
 */
public final class DataPortal {
    public static final String ID_PLAYER = "P01";
    public static final String NAMA_PLAYER = "Viter";

    /** Urutan laga setengah kompetisi untuk grup 4 tim: 6 laga dalam 3 matchday. */
    private static final int[][] PASANGAN_GRUP = {{0, 1}, {2, 3}, {0, 2}, {1, 3}, {0, 3}, {1, 2}};

    /** Huruf untuk kode lomba, tanpa 0/O dan 1/I supaya tidak tertukar saat diketik. */
    private static final String HURUF_KODE = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom ACAK = new SecureRandom();

    /** Lomba yang diikuti player. Bertambah saat player mendaftarkan tim lewat menu Ikut lomba. */
    private static final List<Turnamen> DIIKUTI = new ArrayList<>(List.of(mlbbCup(), ffShowdown()));

    /** Semua lomba yang punya kode. Lomba dari menu Buat lomba ditambahkan ke sini. */
    private static final List<Lomba> LOMBA = new ArrayList<>(List.of(
            new Lomba("MLBB-CUP26", "MLBB Cup 2026", "Mobile Legends", 16, 16, "Panitia ArenaForge",
                    Lomba.GRUP_KNOCKOUT, 5, 2, false),
            new Lomba("FF-SHOW26", "FF Showdown 2026", "Free Fire", 8, 8, "Panitia ArenaForge",
                    Lomba.GRUP_KNOCKOUT, 4, 2, false),
            new Lomba("LIGA-KAMPUS", "Liga Kampus MLBB", "Mobile Legends", 16, 9, "Panitia ArenaForge",
                    Lomba.LIGA, 5, 2, true),
            new Lomba("TKN-RANKED", "Tekken Ranked Night", "Tekken", 8, 8, "Panitia ArenaForge",
                    Lomba.KNOCKOUT, 1, 0, false)));

    private DataPortal() {
    }

    public static List<Turnamen> turnamenDiikuti() {
        return DIIKUTI;
    }

    /** Lomba dengan kode ini (huruf besar/kecil tidak dibedakan), atau null kalau tidak ada. */
    public static Lomba cariLomba(String kode) {
        String dicari = kode.trim().toUpperCase(Locale.ROOT);
        return LOMBA.stream().filter(lomba -> lomba.kode().equals(dicari)).findFirst().orElse(null);
    }

    /**
     * Mendaftarkan tim player ke lomba. Lomba itu lalu muncul di Dashboard (jadwal menyusul dari panitia).
     * Mengembalikan pesan kesalahan, atau null kalau berhasil.
     */
    public static String daftarkanTim(Lomba lomba, String namaTim, String roleSaya, List<Anggota> roster) {
        Lomba terbaru = cariLomba(lomba.kode());
        if (terbaru == null) {
            return "Lomba " + lomba.nama() + " sudah tidak ada.";
        }
        if (sudahDiikuti(terbaru)) {
            return "Kamu sudah terdaftar di " + terbaru.nama() + ".";
        }
        if (terbaru.penuh()) {
            return "Kuota " + terbaru.nama() + " baru saja penuh (" + terbaru.kuota() + " peserta).";
        }

        Turnamen t = new Turnamen(terbaru.nama(), terbaru.game(),
                terbaru.kuota() + " peserta, " + terbaru.format().toLowerCase(Locale.ROOT)
                        + ", jadwal menyusul dari penyelenggara", namaTim.trim(), roleSaya, 2);
        t.setTahapanAwal(switch (terbaru.format()) {
            case Lomba.LIGA -> List.of("Liga");
            case Lomba.KNOCKOUT -> List.of("Knockout");
            default -> List.of("Fase Grup", "Knockout");
        });
        t.setFormatLomba(terbaru.format());
        for (Anggota anggota : roster) {
            t.tambahAnggota(anggota);
        }
        DIIKUTI.add(t);
        LOMBA.set(LOMBA.indexOf(terbaru), terbaru.denganTerdaftar(terbaru.terdaftar() + 1));
        return null;
    }

    public static boolean sudahDiikuti(Lomba lomba) {
        return DIIKUTI.stream().anyMatch(t -> t.getNama().equals(lomba.nama()));
    }

    public static boolean namaLombaDipakai(String nama) {
        return LOMBA.stream().anyMatch(lomba -> lomba.nama().equalsIgnoreCase(nama.trim()));
    }

    /** Lomba yang dibuat player sendiri, yang terbaru di depan. */
    public static List<Lomba> lombaBuatanSaya() {
        List<Lomba> hasil = new ArrayList<>();
        for (Lomba lomba : LOMBA) {
            if (lomba.penyelenggara().equals(NAMA_PLAYER)) {
                hasil.add(0, lomba);
            }
        }
        return hasil;
    }

    /**
     * Membuat lomba baru milik player dengan kode unik, mis. "MLBB-7Q2K".
     * Format dan aturan roster (inti, cadangan, cadangan wajib) ditentukan pembuat lomba.
     */
    public static Lomba buatLomba(String nama, String game, int kuota, String format,
                                  int inti, int cadangan, boolean cadanganWajib) {
        Game dipilih = DataSementara.cariGame(game);
        String awalan = dipilih == null ? "LOMBA" : dipilih.awalanKode();
        String kode;
        do {
            StringBuilder akhiran = new StringBuilder();
            for (int i = 0; i < 4; i++) {
                akhiran.append(HURUF_KODE.charAt(ACAK.nextInt(HURUF_KODE.length())));
            }
            kode = awalan + "-" + akhiran;
        } while (cariLomba(kode) != null);

        Lomba lomba = new Lomba(kode, nama.trim(), game, kuota, 0, NAMA_PLAYER, format,
                inti, cadangan, cadangan > 0 && cadanganWajib);
        LOMBA.add(lomba);
        return lomba;
    }

    /** 16 tim, 4 grup. Fase grup dan perempat final selesai, semifinal belum dimainkan. */
    private static Turnamen mlbbCup() {
        Turnamen t = new Turnamen("MLBB Cup 2026", "Mobile Legends",
                "16 tim, fase grup Bo2, knockout Bo3", "Team Alpha", "Jungler", 2);

        isiGrup(t, "Grup A", LocalDate.of(2026, 11, 2), 3, 13,
                List.of("Team Alpha", "Rex Squad", "Nova Esports", "Iron Wolves"),
                "2-0", "1-1", "1-1", "2-0", "2-0", "2-0");
        isiGrup(t, "Grup B", LocalDate.of(2026, 11, 2), 3, 17,
                List.of("Team Omega", "Storm Raiders", "Blaze Unit", "Ember Knights"),
                "2-0", "0-2", "2-0", "2-0", "1-1", "2-0");
        isiGrup(t, "Grup C", LocalDate.of(2026, 11, 3), 3, 13,
                List.of("Team Beta", "Kraken Five", "Titan Core", "Rogue Unit"),
                "1-1", "2-0", "2-0", "2-0", "2-0", "1-1");
        isiGrup(t, "Grup D", LocalDate.of(2026, 11, 3), 3, 17,
                List.of("Vortex Gaming", "Shadow Lynx", "Crimson Owls", "Zenith Five"),
                "0-2", "2-0", "1-1", "2-0", "2-0", "1-1");

        // Juara grup bertemu runner-up grup lain
        laga(t, "Perempat Final", november(14, 13), "Team Alpha", "Storm Raiders", "2-1");
        laga(t, "Perempat Final", november(14, 16), "Team Beta", "Crimson Owls", "2-0");
        laga(t, "Perempat Final", november(15, 13), "Team Omega", "Rex Squad", "2-0");
        laga(t, "Perempat Final", november(15, 16), "Shadow Lynx", "Kraken Five", "1-2");
        laga(t, "Semifinal", november(21, 15), "Team Alpha", "Team Beta", null);
        laga(t, "Semifinal", november(21, 19), "Team Omega", "Kraken Five", null);
        laga(t, "Final", november(22, 19), "Pemenang SF1", "Pemenang SF2", null);

        t.tambahAnggota(new Anggota(NAMA_PLAYER, "Jungler", true));
        t.tambahAnggota(new Anggota("Raka", "Roamer", true));
        t.tambahAnggota(new Anggota("Dimas", "Mid Laner", true));
        t.tambahAnggota(new Anggota("Sasa", "Gold Laner", true));
        t.tambahAnggota(new Anggota("Bima", "EXP Laner", true));
        t.tambahAnggota(new Anggota("Fajar", "Gold Laner", false));
        t.tambahAnggota(new Anggota("Nadia", "Roamer", false));
        return t;
    }

    /** 8 tim, 2 grup. Fase grup masih berjalan, tinggal satu matchday. */
    private static Turnamen ffShowdown() {
        Turnamen t = new Turnamen("FF Showdown 2026", "Free Fire",
                "8 tim, fase grup Bo2, knockout Bo3", "Phoenix Squad", "Rusher", 2);

        isiGrup(t, "Grup A", LocalDate.of(2026, 11, 15), 2, 13,
                List.of("Garuda Strike", "Night Owls", "Red Hawks", "Sky Breakers"),
                "2-0", "0-2", "2-0", "1-1", null, null);
        isiGrup(t, "Grup B", LocalDate.of(2026, 11, 15), 2, 17,
                List.of("Phoenix Squad", "Lava Rangers", "Ghost Unit", "Blitz Crew"),
                "2-0", "1-1", "1-1", "2-0", null, null);

        laga(t, "Semifinal", november(23, 15), "Juara Grup A", "Runner-up Grup B", null);
        laga(t, "Semifinal", november(23, 19), "Juara Grup B", "Runner-up Grup A", null);
        laga(t, "Final", november(24, 19), "Pemenang SF1", "Pemenang SF2", null);

        t.tambahAnggota(new Anggota(NAMA_PLAYER, "Rusher", true));
        t.tambahAnggota(new Anggota("Gilang", "Sniper", true));
        t.tambahAnggota(new Anggota("Putri", "Support", true));
        t.tambahAnggota(new Anggota("Yoga", "IGL", true));
        t.tambahAnggota(new Anggota("Rendi", "Rusher", false));
        t.tambahAnggota(new Anggota("Wulan", "Support", false));
        return t;
    }

    /**
     * Mendaftarkan grup 4 tim beserta 6 laganya. Dua laga per matchday (jam dan jam+2),
     * matchday berikutnya berjarak beberapa hari. Skor ditulis "2-0"; null = belum dimainkan.
     */
    private static void isiGrup(Turnamen t, String namaGrup, LocalDate mulai, int jarakHari, int jam,
                                List<String> tim, String... skor) {
        t.tambahGrup(namaGrup, tim);
        for (int i = 0; i < PASANGAN_GRUP.length; i++) {
            LocalDateTime waktu = mulai.plusDays((long) (i / 2) * jarakHari).atTime(jam + (i % 2) * 2, 0);
            Integer[] hasil = bacaSkor(skor[i]);
            t.tambahLaga(new Laga("Fase Grup", namaGrup, waktu,
                    tim.get(PASANGAN_GRUP[i][0]), tim.get(PASANGAN_GRUP[i][1]), hasil[0], hasil[1]));
        }
    }

    private static void laga(Turnamen t, String fase, LocalDateTime waktu, String timA, String timB, String skor) {
        Integer[] hasil = bacaSkor(skor);
        t.tambahLaga(new Laga(fase, null, waktu, timA, timB, hasil[0], hasil[1]));
    }

    private static Integer[] bacaSkor(String skor) {
        if (skor == null) {
            return new Integer[] {null, null};
        }
        String[] bagian = skor.split("-");
        return new Integer[] {Integer.valueOf(bagian[0]), Integer.valueOf(bagian[1])};
    }

    private static LocalDateTime november(int tanggal, int jam) {
        return LocalDateTime.of(2026, 11, tanggal, jam, 0);
    }
}

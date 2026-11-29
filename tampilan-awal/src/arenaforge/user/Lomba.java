package arenaforge.user;

/**
 * Lomba yang bisa diikuti lewat kode. Dipakai menu Ikut lomba (mencari kode)
 * dan menu Buat lomba (lomba baru dari player).
 *
 * @param format        "Grup lalu knockout", "Knockout saja", atau "Liga"
 * @param inti          jumlah pemain inti per tim, ditentukan pembuat lomba
 * @param cadangan      jumlah cadangan per tim
 * @param cadanganWajib true kalau semua slot cadangan harus diisi saat membuat tim
 */
public record Lomba(String kode, String nama, String game, int kuota, int terdaftar, String penyelenggara,
                    String format, int inti, int cadangan, boolean cadanganWajib) {

    public static final String GRUP_KNOCKOUT = "Grup lalu knockout";
    public static final String KNOCKOUT = "Knockout saja";
    public static final String LIGA = "Liga";
    public static final String[] SEMUA_FORMAT = {GRUP_KNOCKOUT, KNOCKOUT, LIGA};

    /** Batas total pemain per tim (inti + cadangan). */
    public static final int MAKS_PEMAIN = 22;

    public boolean penuh() {
        return terdaftar >= kuota;
    }

    /** Mis. "5 inti + 2 cadangan (cadangan tidak wajib)". */
    public String aturanRoster() {
        if (cadangan == 0) {
            return inti + (inti == 1 ? " pemain (solo)" : " pemain inti, tanpa cadangan");
        }
        return inti + " inti + " + cadangan + " cadangan (cadangan " + (cadanganWajib ? "wajib" : "tidak wajib") + ")";
    }

    /** Salinan dengan jumlah peserta terdaftar yang baru. */
    Lomba denganTerdaftar(int jumlah) {
        return new Lomba(kode, nama, game, kuota, jumlah, penyelenggara, format, inti, cadangan, cadanganWajib);
    }
}

package arenaforge.db;

import arenaforge.db.DatabaseSyncService.HasilEkspor;
import arenaforge.db.DatabaseSyncService.HasilSync;
import arenaforge.db.DatabaseSyncService.ModeSync;
import arenaforge.db.DatabaseSyncService.StatusSync;
import java.sql.SQLException;

/**
 * Entry point CLI satu perintah untuk sinkronisasi & ekspor database MariaDB ArenaForge via JDBC murni.
 * Penggunaan:
 *   (tanpa argumen) / --sync : Sinkronkan DB lokal ke schema.sql + team_snapshot.sql (atau seed.sql)
 *   --seed                   : Reset & isi ulang DB dari schema.sql + seed.sql saja
 *   --sim                    : Reset & isi schema.sql + seed.sql lalu jalankan DeepSimulationRunner
 *   --export                 : Ekspor database saat ini ke database/team_snapshot.sql untuk git push
 *   --status                 : Cek apakah DB lokal sudah sama dengan skrip SQL terbaru di Git
 */
public final class DbSyncCli {

    private DbSyncCli() {
    }

    public static void main(String[] args) {
        String cmd = args != null && args.length > 0 && args[0] != null
                ? args[0].trim().toLowerCase()
                : "sync";

        System.out.println("============================================================");
        System.out.println(" ArenaForge — Auto-Sync & Database Updater (MariaDB JDBC)");
        System.out.println("============================================================");
        System.out.println(" Target DB  : " + DatabaseConfig.getHost() + ":" + DatabaseConfig.getPort()
                + "/" + DatabaseConfig.getDatabase() + " (user: " + DatabaseConfig.getUser() + ")");
        System.out.println(" Konfigurasi: " + DatabaseConfig.getSumberKonfigurasi());
        System.out.println();

        DatabaseSyncService service = new DatabaseSyncService();

        try {
            switch (cmd) {
                case "", "sync", "--sync" -> jalankanSync(service, ModeSync.AUTO);
                case "--seed" -> jalankanSync(service, ModeSync.SEED_ONLY);
                case "--sim" -> jalankanSync(service, ModeSync.SEED_AND_SIM);
                case "--export" -> jalankanEkspor(service);
                case "--status" -> jalankanStatus(service);
                case "--help", "-h", "help" -> cetakBantuan();
                default -> {
                    System.err.println("[ERROR] Opsi tidak dikenali: " + args[0]);
                    System.err.println();
                    cetakBantuan();
                    flushStreams();
                    System.exit(2);
                }
            }
        } catch (Throwable err) {
            tanganiError(err);
            flushStreams();
            System.exit(1);
        }
        flushStreams();
    }

    private static void jalankanStatus(DatabaseSyncService service) {
        StatusSync st = service.cekStatusSync();
        System.out.println(" Status     : " + st.status());
        System.out.println(" Keterangan : " + st.ringkasan());
        System.out.println(" Sumber Git : " + st.sumberRepo());
        if (!st.checksumRepo().isEmpty()) {
            System.out.println(" Versi Git  : " + potongHash(st.checksumRepo()));
        }
        if (!st.checksumLokal().isEmpty()) {
            System.out.println(" Versi Lokal: " + potongHash(st.checksumLokal())
                    + " (" + st.sumberLokal() + ", " + st.syncedAt() + ")");
        }
        if (st.isServerMati()) {
            cetakPanduanServerMati();
            flushStreams();
            System.exit(1);
        }
    }

    private static void jalankanSync(DatabaseSyncService service, ModeSync mode) throws Exception {
        System.out.println("[PROSES] Menyinkronkan database MariaDB (" + mode + ")...");
        HasilSync hasil = service.sinkronkan(mode);
        System.out.println("[OK] Sinkronisasi database selesai!");
        System.out.println(" Sumber Data     : " + hasil.sumberData());
        System.out.println(" Jumlah File SQL : " + hasil.jumlahFile()
                + " (" + hasil.jumlahStatement() + " statement dieksekusi)");
        System.out.println(" Jumlah Tabel    : " + hasil.jumlahTabel() + " tabel aktif");
        System.out.println(" Simulasi Penuh  : " + (hasil.simulasiDijalankan() ? "YA (user1..user72)" : "TIDAK"));
        System.out.println(" Versi SHA-256   : " + potongHash(hasil.checksumSha256()));
    }

    private static void jalankanEkspor(DatabaseSyncService service) throws Exception {
        System.out.println("[PROSES] Mengekspor seluruh data database ke team_snapshot.sql...");
        HasilEkspor hasil = service.eksporKeTeamSnapshot();
        System.out.println("[OK] Ekspor snapshot tim berhasil!");
        System.out.println(" File Output   : " + hasil.filePath());
        System.out.println(" Jumlah Tabel  : " + hasil.jumlahTabel());
        System.out.println(" Jumlah Baris  : " + hasil.jumlahBaris());
        System.out.println(" Versi SHA-256 : " + potongHash(hasil.checksumSha256()));
        System.out.println();
        System.out.println(" Langkah selanjutnya sebelum git push:");
        System.out.println("   git add database/team_snapshot.sql");
        System.out.println("   git commit -m \"Update snapshot database tim\"");
        System.out.println("   git push");
    }

    private static void tanganiError(Throwable err) {
        String msg = kumpulkanPesan(err).toLowerCase();
        if (msg.contains("connection refused") || msg.contains("could not connect")
                || msg.contains("connect timed out") || msg.contains("socket fail")
                || msg.contains("communications link failure")) {
            cetakPanduanServerMati();
            return;
        }
        if (err instanceof SQLException sqlEx && (sqlEx.getErrorCode() == 1045 || "28000".equals(sqlEx.getSQLState()))) {
            System.err.println("[ERROR] Akses ditolak untuk user MariaDB \"" + DatabaseConfig.getUser() + "\".");
            System.err.println("Periksa username/password di db.local.properties atau lewat Pengaturan DB.");
            return;
        }
        System.err.println("[ERROR] " + err.getMessage());
        if (err.getCause() != null && err.getCause().getMessage() != null) {
            System.err.println("Detail : " + err.getCause().getMessage());
        }
    }

    private static void cetakPanduanServerMati() {
        System.err.println();
        System.err.println("[ERROR] Server MariaDB belum menyala atau tidak dapat dijangkau di "
                + DatabaseConfig.getHost() + ":" + DatabaseConfig.getPort() + ".");
        System.err.println("Nyalakan MySQL/MariaDB di Laragon atau XAMPP terlebih dahulu, lalu jalankan ulang perintah ini.");
        System.err.println("Jika port/user/password di laptop ini berbeda, buat/ubah file db.local.properties (git-ignored).");
    }

    private static void cetakBantuan() {
        System.out.println("Penggunaan DbSyncCli:");
        System.out.println("  (tanpa argumen)  Sinkronkan schema.sql + team_snapshot.sql (atau seed.sql)");
        System.out.println("  --seed           Reset & isi DB dari schema.sql + seed.sql saja");
        System.out.println("  --sim            Reset & isi schema.sql + seed.sql lalu jalankan simulasi DeepSimulationRunner");
        System.out.println("  --export         Ekspor data DB saat ini ke database/team_snapshot.sql");
        System.out.println("  --status         Cek status kesesuaian DB lokal vs file SQL terbaru di Git");
    }

    private static String potongHash(String hash) {
        if (hash == null || hash.isEmpty()) {
            return "-";
        }
        return hash.length() > 16 ? hash.substring(0, 16) + "..." : hash;
    }

    private static String kumpulkanPesan(Throwable err) {
        StringBuilder sb = new StringBuilder();
        Throwable cur = err;
        while (cur != null) {
            if (cur.getMessage() != null) {
                sb.append(cur.getMessage()).append(' ');
            }
            cur = cur.getCause();
        }
        return sb.toString();
    }

    private static void flushStreams() {
        System.out.flush();
        System.err.flush();
    }
}

package arenaforge.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Factory koneksi JDBC ke MariaDB dengan timeout singkat (dalam milidetik) dan pesan error ramah pengguna.
 */
public final class DatabaseConnection {

    public record StatusKoneksi(boolean terhubung, String pesan) {
    }

    static {
        try {
            Class.forName("org.mariadb.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Driver JDBC MariaDB (org.mariadb.jdbc.Driver) tidak ditemukan.", e);
        }
    }

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return getConnection(15000);
    }

    public static Connection getConnection(int socketTimeoutMs) throws SQLException {
        return openJdbc(DatabaseConfig.getJdbcUrl(), socketTimeoutMs);
    }

    /** Koneksi level server MariaDB (tanpa memilih database) untuk cek koneksi & CREATE DATABASE. */
    public static Connection getServerConnection() throws SQLException {
        return openJdbc(DatabaseConfig.getServerJdbcUrl(), 30000);
    }

    /** Koneksi dengan socket timeout lebih longgar (60 detik) untuk impor/ekspor skrip SQL. */
    public static Connection getSyncConnection() throws SQLException {
        return getConnection(60000);
    }

    private static Connection openJdbc(String url, int socketTimeoutMs) throws SQLException {
        DriverManager.setLoginTimeout(4);
        Properties props = new Properties();
        props.setProperty("user", DatabaseConfig.getUser());
        props.setProperty("password", DatabaseConfig.getPassword());
        // MariaDB Connector/J memakai satuan milidetik untuk connectTimeout & socketTimeout
        props.setProperty("connectTimeout", "4000");
        props.setProperty("socketTimeout", String.valueOf(Math.max(5000, socketTimeoutMs)));
        return DriverManager.getConnection(url, props);
    }

    public static StatusKoneksi testConnection() {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM games");
             ResultSet rs = ps.executeQuery()) {
            int jumlahGame = rs.next() ? rs.getInt(1) : 0;
            return new StatusKoneksi(true,
                    "Terhubung ke MariaDB (" + DatabaseConfig.getHost() + ":" + DatabaseConfig.getPort()
                            + "/" + DatabaseConfig.getDatabase() + ") — " + jumlahGame + " game tersedia.");
        } catch (Throwable t) {
            return new StatusKoneksi(false, pesanErrorRamah(t));
        }
    }

    public static String pesanErrorRamah(Throwable error) {
        if (error == null) {
            return "Terjadi kesalahan koneksi database yang tidak diketahui.";
        }
        String raw = kumpulkanPesan(error).toLowerCase();
        if (raw.contains("connection refused") || raw.contains("could not connect")
                || raw.contains("connect timed out") || raw.contains("socket fail")
                || raw.contains("communications link failure")) {
            return "Server MariaDB (Laragon/XAMPP) belum menyala atau tidak dapat dijangkau di "
                    + DatabaseConfig.getHost() + ":" + DatabaseConfig.getPort() + ".\n"
                    + "Nyalakan layanan MySQL/MariaDB terlebih dahulu, atau klik 'Pengaturan DB' / atur db.local.properties.";
        }
        if (raw.contains("unknown database") || raw.contains("1049")) {
            return "Database \"" + DatabaseConfig.getDatabase() + "\" belum dibuat di MariaDB.\n"
                    + "Jalankan .\\sync-db.bat atau klik tombol 'Sinkronkan DB Terbaru' di Pengaturan DB.";
        }
        if (raw.contains("access denied") || raw.contains("28000") || raw.contains("1045")) {
            return "Username atau password MariaDB untuk user \"" + DatabaseConfig.getUser() + "\" tidak cocok.\n"
                    + "Sesuaikan di tombol 'Pengaturan DB' (disimpan ke db.local.properties; default Laragon/XAMPP: root tanpa password).";
        }
        if ((raw.contains("table") && raw.contains("doesn't exist")) || raw.contains("1146")) {
            return "Tabel ArenaForge belum ditemukan di database \"" + DatabaseConfig.getDatabase() + "\".\n"
                    + "Jalankan .\\sync-db.bat atau klik tombol 'Sinkronkan DB Terbaru' di Pengaturan DB.";
        }
        if (raw.contains("duplicate entry") || raw.contains("1062")) {
            return "Data dengan kode atau nama yang sama sudah terdaftar di database.";
        }
        if (raw.contains("foreign key constraint fails") || raw.contains("1451")) {
            return "Data ini masih digunakan oleh turnamen atau tim lain sehingga tidak dapat dihapus.";
        }
        return "Gagal terhubung ke MariaDB: " + error.getMessage();
    }

    private static String kumpulkanPesan(Throwable t) {
        StringBuilder sb = new StringBuilder();
        Throwable cur = t;
        while (cur != null) {
            if (cur.getMessage() != null) {
                sb.append(cur.getMessage()).append(' ');
            }
            cur = cur.getCause();
        }
        return sb.toString();
    }
}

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
        DriverManager.setLoginTimeout(4);
        Properties props = new Properties();
        props.setProperty("user", DatabaseConfig.getUser());
        props.setProperty("password", DatabaseConfig.getPassword());
        // MariaDB Connector/J memakai satuan milidetik untuk connectTimeout & socketTimeout
        props.setProperty("connectTimeout", "4000");
        props.setProperty("socketTimeout", "15000");
        return DriverManager.getConnection(DatabaseConfig.getJdbcUrl(), props);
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
                || raw.contains("connect timed out") || raw.contains("socket fail")) {
            return "Server MariaDB (Laragon/XAMPP) belum menyala atau tidak dapat dijangkau di "
                    + DatabaseConfig.getHost() + ":" + DatabaseConfig.getPort() + ".\n"
                    + "Nyalakan layanan MySQL/MariaDB terlebih dahulu, atau klik 'Pengaturan DB' untuk menyesuaikan host/port.";
        }
        if (raw.contains("unknown database") || raw.contains("1049")) {
            return "Database \"" + DatabaseConfig.getDatabase() + "\" belum dibuat di MariaDB.\n"
                    + "Impor file database/schema.sql dan database/seed.sql lewat DBeaver, HeidiSQL, atau phpMyAdmin.";
        }
        if (raw.contains("access denied") || raw.contains("28000") || raw.contains("1045")) {
            return "Username atau password MariaDB untuk user \"" + DatabaseConfig.getUser() + "\" tidak cocok.\n"
                    + "Periksa kembali di tombol 'Pengaturan DB' atau file db.properties (default XAMPP/Laragon: root tanpa password).";
        }
        if ((raw.contains("table") && raw.contains("doesn't exist")) || raw.contains("1146")) {
            return "Tabel ArenaForge belum ditemukan di database \"" + DatabaseConfig.getDatabase() + "\".\n"
                    + "Impor file database/schema.sql dan database/seed.sql terlebih dahulu.";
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

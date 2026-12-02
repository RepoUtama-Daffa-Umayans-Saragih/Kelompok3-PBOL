package arenaforge.db;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Konfigurasi koneksi MariaDB terpusat.
 * Urutan prioritas: override runtime -> environment variable -> ./db.properties -> classpath /arenaforge/db.properties -> default.
 */
public final class DatabaseConfig {
    private static final Path LOCAL_PROPERTIES = Path.of("db.properties");
    private static final String CLASSPATH_PROPERTIES = "/arenaforge/db.properties";

    private static String host = "localhost";
    private static String port = "3306";
    private static String database = "arenaforge";
    private static String user = "root";
    private static String password = "";
    private static String customUrl;

    static {
        reload();
    }

    private DatabaseConfig() {
    }

    public static synchronized void reload() {
        Properties props = new Properties();
        try (InputStream cp = DatabaseConfig.class.getResourceAsStream(CLASSPATH_PROPERTIES)) {
            if (cp != null) {
                props.load(cp);
            }
        } catch (IOException ignored) {
        }
        if (Files.isRegularFile(LOCAL_PROPERTIES)) {
            try (InputStream local = Files.newInputStream(LOCAL_PROPERTIES)) {
                props.load(local);
            } catch (IOException ignored) {
            }
        }
        host = ambilNilai(props.getProperty("db.host"), System.getenv("ARENAFORGE_DB_HOST"), "localhost");
        port = ambilNilai(props.getProperty("db.port"), System.getenv("ARENAFORGE_DB_PORT"), "3306");
        database = ambilNilai(props.getProperty("db.name"), System.getenv("ARENAFORGE_DB_NAME"), "arenaforge");
        user = ambilNilai(props.getProperty("db.user"), System.getenv("ARENAFORGE_DB_USER"), "root");
        password = ambilPassword(props.getProperty("db.password"), System.getenv("ARENAFORGE_DB_PASS"), "");
        customUrl = kosongKeNull(System.getenv("ARENAFORGE_DB_URL"));
    }

    private static String ambilNilai(String fileVal, String envVal, String fallback) {
        if (envVal != null && !envVal.isBlank()) {
            return envVal.trim();
        }
        if (fileVal != null && !fileVal.isBlank()) {
            return fileVal.trim();
        }
        return fallback;
    }

    private static String ambilPassword(String fileVal, String envVal, String fallback) {
        if (envVal != null) {
            return envVal;
        }
        if (fileVal != null) {
            return fileVal;
        }
        return fallback;
    }

    private static String kosongKeNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    public static synchronized String getJdbcUrl() {
        if (customUrl != null) {
            return customUrl;
        }
        return "jdbc:mariadb://" + host + ":" + port + "/" + database
                + "?useUnicode=true&characterEncoding=UTF-8";
    }

    public static synchronized String getHost() {
        return host;
    }

    public static synchronized String getPort() {
        return port;
    }

    public static synchronized String getDatabase() {
        return database;
    }

    public static synchronized String getUser() {
        return user;
    }

    public static synchronized String getPassword() {
        return password;
    }

    public static synchronized void update(String newHost, String newPort, String newDatabase, String newUser, String newPassword) {
        host = newHost == null || newHost.isBlank() ? "localhost" : newHost.trim();
        port = newPort == null || newPort.isBlank() ? "3306" : newPort.trim();
        database = newDatabase == null || newDatabase.isBlank() ? "arenaforge" : newDatabase.trim();
        user = newUser == null || newUser.isBlank() ? "root" : newUser.trim();
        password = newPassword == null ? "" : newPassword;
        customUrl = null;
    }

    public static synchronized void saveToFile() throws IOException {
        Properties props = new Properties();
        props.setProperty("db.host", host);
        props.setProperty("db.port", port);
        props.setProperty("db.name", database);
        props.setProperty("db.user", user);
        props.setProperty("db.password", password);
        try (OutputStream out = Files.newOutputStream(LOCAL_PROPERTIES)) {
            props.store(out, "ArenaForge MariaDB Connection Configuration");
        }
    }
}

package arenaforge.db;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.Properties;
import java.util.Set;

/**
 * Konfigurasi koneksi MariaDB terpusat.
 * Urutan prioritas (rendah -> tinggi):
 * default -> classpath /arenaforge/db.properties -> db.properties -> db.local.properties (git-ignored) -> environment variables.
 */
public final class DatabaseConfig {
    private static final String FILE_TRACKED = "db.properties";
    private static final String FILE_LOCAL_OVERRIDE = "db.local.properties";
    private static final String CLASSPATH_PROPERTIES = "/arenaforge/db.properties";

    private static String host = "localhost";
    private static String port = "3306";
    private static String database = "arenaforge";
    private static String user = "root";
    private static String password = "";
    private static String customUrl;
    private static Path activeLocalConfigPath;
    private static String sumberKonfigurasi = "db.properties (bawaan repo)";

    static {
        reload();
    }

    private DatabaseConfig() {
    }

    /** Menemukan root repo yang memiliki folder database/schema.sql dari working dir atau lokasi kelas. */
    public static Path resolveProjectRoot() {
        Path cwd = Path.of("").toAbsolutePath().normalize();
        Path found = cariRootKeAtas(cwd, 4);
        if (found != null) {
            return found;
        }
        try {
            var codeSource = DatabaseConfig.class.getProtectionDomain().getCodeSource();
            if (codeSource != null && codeSource.getLocation() != null) {
                Path loc = Path.of(codeSource.getLocation().toURI()).toAbsolutePath().normalize();
                Path start = Files.isRegularFile(loc) ? loc.getParent() : loc;
                found = cariRootKeAtas(start, 6);
                if (found != null) {
                    return found;
                }
            }
        } catch (URISyntaxException | IllegalArgumentException ignored) {
        }
        return null;
    }

    private static Path cariRootKeAtas(Path start, int maxDepth) {
        Path cur = start;
        for (int i = 0; i <= maxDepth && cur != null; i++) {
            if (Files.isRegularFile(cur.resolve("database").resolve("schema.sql"))) {
                return cur;
            }
            cur = cur.getParent();
        }
        return null;
    }

    private static Set<Path> kumpulkanKandidatFile(String fileName) {
        Set<Path> candidates = new LinkedHashSet<>();
        Path root = resolveProjectRoot();
        if (root != null) {
            candidates.add(root.resolve(fileName).toAbsolutePath().normalize());
            candidates.add(root.resolve("tampilan-awal").resolve(fileName).toAbsolutePath().normalize());
        }
        candidates.add(Path.of(fileName).toAbsolutePath().normalize());
        return candidates;
    }

    public static synchronized void reload() {
        Properties props = new Properties();
        String sumber = "default bawaan";

        try (InputStream cp = DatabaseConfig.class.getResourceAsStream(CLASSPATH_PROPERTIES)) {
            if (cp != null) {
                props.load(cp);
                sumber = "db.properties (bawaan repo)";
            }
        } catch (IOException ignored) {
        }

        for (Path p : kumpulkanKandidatFile(FILE_TRACKED)) {
            if (Files.isRegularFile(p)) {
                try (InputStream in = Files.newInputStream(p)) {
                    props.load(in);
                    sumber = p.toString();
                } catch (IOException ignored) {
                }
            }
        }

        Path loadedLocal = null;
        for (Path p : kumpulkanKandidatFile(FILE_LOCAL_OVERRIDE)) {
            if (Files.isRegularFile(p)) {
                try (InputStream in = Files.newInputStream(p)) {
                    props.load(in);
                    loadedLocal = p;
                    sumber = FILE_LOCAL_OVERRIDE + " (" + p + ")";
                } catch (IOException ignored) {
                }
            }
        }
        activeLocalConfigPath = loadedLocal;

        String envHost = System.getenv("ARENAFORGE_DB_HOST");
        String envPort = System.getenv("ARENAFORGE_DB_PORT");
        String envName = System.getenv("ARENAFORGE_DB_NAME");
        String envUser = System.getenv("ARENAFORGE_DB_USER");
        String envPass = System.getenv("ARENAFORGE_DB_PASS");
        String envUrl = System.getenv("ARENAFORGE_DB_URL");

        host = ambilNilai(props.getProperty("db.host"), envHost, "localhost");
        port = ambilNilai(props.getProperty("db.port"), envPort, "3306");
        database = ambilNilai(props.getProperty("db.name"), envName, "arenaforge");
        user = ambilNilai(props.getProperty("db.user"), envUser, "root");
        password = ambilPassword(props.getProperty("db.password"), envPass, "");
        customUrl = kosongKeNull(envUrl);

        if (customUrl != null || adaNilai(envHost) || adaNilai(envPort)
                || adaNilai(envName) || adaNilai(envUser) || envPass != null) {
            sumber = "environment variable (ARENAFORGE_DB_*)";
        }
        sumberKonfigurasi = sumber;
    }

    private static boolean adaNilai(String s) {
        return s != null && !s.isBlank();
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

    /** URL JDBC ke server MariaDB tanpa memilih database (untuk CREATE DATABASE IF NOT EXISTS). */
    public static synchronized String getServerJdbcUrl() {
        if (customUrl != null) {
            String base = customUrl;
            String query = "";
            int qIdx = customUrl.indexOf('?');
            if (qIdx >= 0) {
                base = customUrl.substring(0, qIdx);
                query = customUrl.substring(qIdx);
            }
            int schemeIdx = base.indexOf("://");
            if (schemeIdx >= 0) {
                int slashIdx = base.indexOf('/', schemeIdx + 3);
                if (slashIdx >= 0) {
                    base = base.substring(0, slashIdx + 1);
                } else {
                    base = base + "/";
                }
                return base + (query.isEmpty() ? "?useUnicode=true&characterEncoding=UTF-8" : query);
            }
        }
        return "jdbc:mariadb://" + host + ":" + port + "/?useUnicode=true&characterEncoding=UTF-8";
    }

    /** Path target untuk menyimpan override koneksi lokal tim (db.local.properties). */
    public static synchronized Path getLocalOverridePath() {
        if (activeLocalConfigPath != null && Files.isRegularFile(activeLocalConfigPath)) {
            return activeLocalConfigPath;
        }
        Path root = resolveProjectRoot();
        if (root != null) {
            Path rootLocal = root.resolve(FILE_LOCAL_OVERRIDE).toAbsolutePath().normalize();
            Path moduleLocal = root.resolve("tampilan-awal").resolve(FILE_LOCAL_OVERRIDE).toAbsolutePath().normalize();
            if (Files.isRegularFile(moduleLocal) && !Files.isRegularFile(rootLocal)) {
                return moduleLocal;
            }
            return rootLocal;
        }
        return Path.of(FILE_LOCAL_OVERRIDE).toAbsolutePath().normalize();
    }

    public static synchronized String getSumberKonfigurasi() {
        return sumberKonfigurasi;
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
        Path target = getLocalOverridePath();
        if (target.getParent() != null) {
            Files.createDirectories(target.getParent());
        }
        Properties props = new Properties();
        props.setProperty("db.host", host);
        props.setProperty("db.port", port);
        props.setProperty("db.name", database);
        props.setProperty("db.user", user);
        props.setProperty("db.password", password);
        try (OutputStream out = Files.newOutputStream(target)) {
            props.store(out, "ArenaForge Local MariaDB Override (git-ignored)");
        }
        activeLocalConfigPath = target;
        sumberKonfigurasi = FILE_LOCAL_OVERRIDE + " (" + target + ")";
    }
}

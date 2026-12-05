package arenaforge.db;

import arenaforge.sim.DeepSimulationRunner;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Layanan sinkronisasi & ekspor snapshot database MariaDB berbasis JDBC murni.
 * Menghitung checksum SHA-256 skrip SQL Git (schema.sql + team_snapshot.sql/seed.sql),
 * melacak versi di tabel arenaforge_sync_meta, serta mendukung ekspor data tabel
 * ke database/team_snapshot.sql agar perubahan data GUI mudah dibagikan lewat Git.
 */
public final class DatabaseSyncService {

    public static final String SYNC_META_TABLE = "arenaforge_sync_meta";
    private static final int EXPORT_BATCH_SIZE = 50;
    private static final DateTimeFormatter TS_SECONDS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter TS_FRACTION = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSS");

    public enum ModeSync {
        AUTO,
        SEED_ONLY,
        SEED_AND_SIM
    }

    public enum KodeStatusSync {
        SERVER_MATI,
        DB_BELUM_ADA,
        PERLU_UPDATE,
        SUDAH_TERBARU
    }

    public record StatusSync(
            KodeStatusSync status,
            String ringkasan,
            String checksumLokal,
            String checksumRepo,
            String sumberRepo,
            String sumberLokal,
            String syncedAt) {

        public boolean isServerMati() {
            return status == KodeStatusSync.SERVER_MATI;
        }

        public boolean isDbBelumAda() {
            return status == KodeStatusSync.DB_BELUM_ADA;
        }

        public boolean isPerluUpdate() {
            return status == KodeStatusSync.PERLU_UPDATE;
        }

        public boolean isSudahTerbaru() {
            return status == KodeStatusSync.SUDAH_TERBARU;
        }
    }

    public record HasilSync(
            String sumberData,
            String checksumSha256,
            int jumlahFile,
            int jumlahStatement,
            int jumlahTabel,
            boolean simulasiDijalankan) {
    }

    public record HasilEkspor(
            Path filePath,
            int jumlahTabel,
            int jumlahBaris,
            String checksumSha256) {
    }

    /** Menemukan folder database/ baik saat dijalankan dari root repo maupun dari tampilan-awal/. */
    public Path resolveDatabaseDir() throws IOException {
        Path root = DatabaseConfig.resolveProjectRoot();
        if (root != null) {
            Path dbDir = root.resolve("database").toAbsolutePath().normalize();
            if (Files.isRegularFile(dbDir.resolve("schema.sql"))) {
                return dbDir;
            }
        }
        Path[] fallbacks = {
                Path.of("database").toAbsolutePath().normalize(),
                Path.of("..", "database").toAbsolutePath().normalize()
        };
        for (Path cand : fallbacks) {
            if (Files.isRegularFile(cand.resolve("schema.sql"))) {
                return cand;
            }
        }
        throw new IOException(
                "Folder database/ (berisi schema.sql) tidak ditemukan dari working directory: "
                        + Path.of("").toAbsolutePath().normalize());
    }

    public List<Path> pilihFileSql(Path dbDir, ModeSync mode) throws IOException {
        Path schema = dbDir.resolve("schema.sql");
        if (!Files.isRegularFile(schema)) {
            throw new IOException("File wajib tidak ditemukan: " + schema);
        }
        Path snapshot = dbDir.resolve("team_snapshot.sql");
        Path seed = dbDir.resolve("seed.sql");

        List<Path> files = new ArrayList<>();
        files.add(schema);
        if (mode == ModeSync.AUTO && Files.isRegularFile(snapshot) && Files.size(snapshot) > 0) {
            files.add(snapshot);
        } else {
            if (!Files.isRegularFile(seed)) {
                throw new IOException("File seed wajib tidak ditemukan: " + seed);
            }
            files.add(seed);
        }
        return files;
    }

    /** Menghitung SHA-256 gabungan file SQL dengan normalisasi LF agar konsisten lintas OS. */
    public String hitungChecksum(List<Path> files) throws IOException {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            for (Path file : files) {
                md.update((file.getFileName().toString() + "\n").getBytes(StandardCharsets.UTF_8));
                String content = Files.readString(file, StandardCharsets.UTF_8);
                if (!content.isEmpty() && content.charAt(0) == '\uFEFF') {
                    content = content.substring(1);
                }
                String normalized = content.replace("\r\n", "\n").replace("\r", "\n");
                md.update(normalized.getBytes(StandardCharsets.UTF_8));
                md.update((byte) '\n');
            }
            byte[] digest = md.digest();
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritma SHA-256 tidak tersedia.", e);
        }
    }

    /** Memeriksa status sinkronisasi database MariaDB lokal terhadap file SQL repo saat ini. */
    public StatusSync cekStatusSync() {
        String sumberRepo = "database/schema.sql";
        String checksumRepo = "";
        try {
            Path dbDir = resolveDatabaseDir();
            List<Path> activeFiles = pilihFileSql(dbDir, ModeSync.AUTO);
            sumberRepo = activeFiles.stream()
                    .map(p -> p.getFileName().toString())
                    .collect(Collectors.joining(" + "));
            checksumRepo = hitungChecksum(activeFiles);
        } catch (IOException ex) {
            return new StatusSync(
                    KodeStatusSync.PERLU_UPDATE,
                    "Folder skrip SQL tidak dapat dibaca: " + ex.getMessage(),
                    "", "", sumberRepo, "", "");
        }

        try (Connection serverConn = DatabaseConnection.getServerConnection()) {
            if (!cekDatabaseAda(serverConn, DatabaseConfig.getDatabase())) {
                return new StatusSync(
                        KodeStatusSync.DB_BELUM_ADA,
                        "Database \"" + DatabaseConfig.getDatabase() + "\" belum ada di server MariaDB.",
                        "", checksumRepo, sumberRepo, "", "");
            }
        } catch (SQLException ex) {
            return new StatusSync(
                    KodeStatusSync.SERVER_MATI,
                    DatabaseConnection.pesanErrorRamah(ex),
                    "", checksumRepo, sumberRepo, "", "");
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (!cekTabelAda(conn, "games")) {
                return new StatusSync(
                        KodeStatusSync.DB_BELUM_ADA,
                        "Database \"" + DatabaseConfig.getDatabase() + "\" masih kosong (tabel ArenaForge belum dibuat).",
                        "", checksumRepo, sumberRepo, "", "");
            }
            if (!cekTabelAda(conn, SYNC_META_TABLE)) {
                return new StatusSync(
                        KodeStatusSync.PERLU_UPDATE,
                        "Pembaruan database terbaru terdeteksi dari Git (" + sumberRepo + ").",
                        "", checksumRepo, sumberRepo, "belum tercatat", "");
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT checksum_sha256, sumber_data, DATE_FORMAT(synced_at, '%Y-%m-%d %H:%i:%s') "
                            + "FROM " + SYNC_META_TABLE + " WHERE id = 1");
                 ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return new StatusSync(
                            KodeStatusSync.PERLU_UPDATE,
                            "Pembaruan database terbaru terdeteksi dari Git (" + sumberRepo + ").",
                            "", checksumRepo, sumberRepo, "belum tercatat", "");
                }
                String checksumLokal = rs.getString(1);
                String sumberLokal = rs.getString(2);
                String syncedAt = rs.getString(3);
                if (checksumRepo.equalsIgnoreCase(checksumLokal)) {
                    return new StatusSync(
                            KodeStatusSync.SUDAH_TERBARU,
                            "Database lokal sudah sinkron dengan Git (" + sumberRepo + ").",
                            checksumLokal, checksumRepo, sumberRepo, sumberLokal, syncedAt);
                }
                return new StatusSync(
                        KodeStatusSync.PERLU_UPDATE,
                        "Pembaruan database terbaru terdeteksi dari Git (" + sumberRepo + ").",
                        checksumLokal, checksumRepo, sumberRepo, sumberLokal, syncedAt);
            }
        } catch (SQLException ex) {
            return new StatusSync(
                    KodeStatusSync.SERVER_MATI,
                    DatabaseConnection.pesanErrorRamah(ex),
                    "", checksumRepo, sumberRepo, "", "");
        }
    }

    /** Menjalankan sinkronisasi skrip SQL melalui JDBC murni sesuai ModeSync. */
    public HasilSync sinkronkan(ModeSync mode) throws Exception {
        ModeSync efektif = mode == null ? ModeSync.AUTO : mode;
        Path dbDir = resolveDatabaseDir();
        List<Path> files = pilihFileSql(dbDir, efektif);
        String sumberData = files.stream()
                .map(p -> p.getFileName().toString())
                .collect(Collectors.joining(" + "));
        String checksum = hitungChecksum(files);

        SqlScriptRunner.ensureDatabaseExists(DatabaseConfig.getDatabase());

        int totalStatements = 0;
        try (Connection conn = DatabaseConnection.getSyncConnection();
             Statement st = conn.createStatement()) {
            try {
                for (Path file : files) {
                    st.execute("SET NAMES utf8mb4");
                    st.execute("SET FOREIGN_KEY_CHECKS = 0");
                    SqlScriptRunner.ExecutionResult res = SqlScriptRunner.executeFile(conn, file);
                    totalStatements += res.executedStatements();
                }
            } finally {
                try {
                    st.execute("SET FOREIGN_KEY_CHECKS = 1");
                } catch (SQLException ignored) {
                }
            }
        }

        boolean ranSim = false;
        if (efektif == ModeSync.SEED_AND_SIM) {
            new DeepSimulationRunner().run();
            ranSim = true;
            sumberData = sumberData + " + DeepSimulationRunner";
        }

        int jumlahTabel;
        try (Connection conn = DatabaseConnection.getSyncConnection()) {
            ensureSyncMetaTable(conn);
            simpanSyncMeta(conn, checksum, sumberData);
            jumlahTabel = ambilDaftarTabelAplikasi(conn).size();
        }

        return new HasilSync(sumberData, checksum, files.size(), totalStatements, jumlahTabel, ranSim);
    }

    /**
     * Mengekspor seluruh isi tabel aplikasi di database saat ini ke database/team_snapshot.sql
     * dalam format SQL MariaDB yang aman diimpor balik oleh anggota tim.
     */
    public HasilEkspor eksporKeTeamSnapshot() throws IOException, SQLException {
        Path dbDir = resolveDatabaseDir();
        Path snapshotFile = dbDir.resolve("team_snapshot.sql");
        Path tempFile = dbDir.resolve("team_snapshot.sql.tmp");

        int totalBaris = 0;
        int totalTabel;

        try (Connection conn = DatabaseConnection.getSyncConnection()) {
            List<String> tables = ambilDaftarTabelAplikasi(conn);
            totalTabel = tables.size();

            try (BufferedWriter out = Files.newBufferedWriter(tempFile, StandardCharsets.UTF_8)) {
                out.write("-- ============================================================================\n");
                out.write("-- ArenaForge Team Database Snapshot (team_snapshot.sql)\n");
                out.write("-- Dihasilkan otomatis oleh DatabaseSyncService pada "
                        + LocalDateTime.now().format(TS_SECONDS) + "\n");
                out.write("-- Sumber DB: " + DatabaseConfig.getHost() + ":" + DatabaseConfig.getPort()
                        + "/" + DatabaseConfig.getDatabase() + "\n");
                out.write("-- ============================================================================\n\n");
                out.write("SET NAMES utf8mb4;\n");
                out.write("SET FOREIGN_KEY_CHECKS = 0;\n\n");

                for (String table : tables) {
                    String quotedTable = "`" + table.replace("`", "``") + "`";
                    out.write("TRUNCATE TABLE " + quotedTable + ";\n");
                }
                out.write("\n");

                for (String table : tables) {
                    totalBaris += tulisDataTabel(conn, table, out);
                }

                out.write("SET FOREIGN_KEY_CHECKS = 1;\n");
            }
        }

        Files.move(tempFile, snapshotFile, StandardCopyOption.REPLACE_EXISTING);

        List<Path> activeFiles = pilihFileSql(dbDir, ModeSync.AUTO);
        String checksum = hitungChecksum(activeFiles);
        String sumber = activeFiles.stream()
                .map(p -> p.getFileName().toString())
                .collect(Collectors.joining(" + "));

        try (Connection conn = DatabaseConnection.getSyncConnection()) {
            ensureSyncMetaTable(conn);
            simpanSyncMeta(conn, checksum, sumber);
        }

        return new HasilEkspor(snapshotFile, totalTabel, totalBaris, checksum);
    }

    private static int tulisDataTabel(Connection conn, String tableName, BufferedWriter out)
            throws SQLException, IOException {
        String quotedTable = "`" + tableName.replace("`", "``") + "`";
        String query = "SELECT * FROM " + quotedTable;
        int rowCount = 0;

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(query)) {
            ResultSetMetaData meta = rs.getMetaData();
            int colCount = meta.getColumnCount();
            if (colCount == 0) {
                return 0;
            }

            StringBuilder colList = new StringBuilder();
            for (int c = 1; c <= colCount; c++) {
                if (c > 1) {
                    colList.append(", ");
                }
                colList.append('`').append(meta.getColumnName(c).replace("`", "``")).append('`');
            }
            String insertPrefix = "INSERT INTO " + quotedTable + " (" + colList + ") VALUES\n";

            List<String> batchRows = new ArrayList<>(EXPORT_BATCH_SIZE);
            while (rs.next()) {
                StringBuilder rowSql = new StringBuilder("(");
                for (int c = 1; c <= colCount; c++) {
                    if (c > 1) {
                        rowSql.append(", ");
                    }
                    Object val = rs.getObject(c);
                    rowSql.append(formatSqlLiteral(val));
                }
                rowSql.append(')');
                batchRows.add(rowSql.toString());
                rowCount++;

                if (batchRows.size() >= EXPORT_BATCH_SIZE) {
                    tulisBatchInsert(out, insertPrefix, batchRows);
                    batchRows.clear();
                }
            }
            if (!batchRows.isEmpty()) {
                tulisBatchInsert(out, insertPrefix, batchRows);
            } else {
                out.write("-- Tabel " + tableName + " kosong (0 baris)\n\n");
            }
        }
        return rowCount;
    }

    private static void tulisBatchInsert(BufferedWriter out, String insertPrefix, List<String> rows)
            throws IOException {
        out.write(insertPrefix);
        for (int i = 0; i < rows.size(); i++) {
            out.write(rows.get(i));
            out.write(i == rows.size() - 1 ? ";\n\n" : ",\n");
        }
    }

    static String formatSqlLiteral(Object val) {
        if (val == null) {
            return "NULL";
        }
        if (val instanceof Boolean b) {
            return b ? "1" : "0";
        }
        if (val instanceof BigDecimal bd) {
            return bd.toPlainString();
        }
        if (val instanceof Number) {
            return val.toString();
        }
        if (val instanceof Date d) {
            return "'" + d.toLocalDate() + "'";
        }
        if (val instanceof Time t) {
            return "'" + t.toLocalTime() + "'";
        }
        if (val instanceof Timestamp ts) {
            LocalDateTime ldt = ts.toLocalDateTime();
            return "'" + (ldt.getNano() == 0 ? ldt.format(TS_SECONDS) : ldt.format(TS_FRACTION)) + "'";
        }
        if (val instanceof LocalDate ld) {
            return "'" + ld + "'";
        }
        if (val instanceof LocalDateTime ldt) {
            return "'" + (ldt.getNano() == 0 ? ldt.format(TS_SECONDS) : ldt.format(TS_FRACTION)) + "'";
        }
        if (val instanceof byte[] bytes) {
            StringBuilder hex = new StringBuilder("X'");
            for (byte b : bytes) {
                hex.append(String.format("%02x", b));
            }
            hex.append('\'');
            return hex.toString();
        }
        return quoteAndEscapeString(val.toString());
    }

    private static String quoteAndEscapeString(String raw) {
        StringBuilder sb = new StringBuilder(raw.length() + 8);
        sb.append('\'');
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            switch (c) {
                case '\\' -> sb.append("\\\\");
                case '\'' -> sb.append("\\'");
                case '\r' -> sb.append("\\r");
                case '\n' -> sb.append("\\n");
                case '\0' -> sb.append("\\0");
                case '\t' -> sb.append("\\t");
                default -> sb.append(c);
            }
        }
        sb.append('\'');
        return sb.toString();
    }

    private static boolean cekDatabaseAda(Connection serverConn, String dbName) throws SQLException {
        try (PreparedStatement ps = serverConn.prepareStatement(
                "SELECT SCHEMA_NAME FROM INFORMATION_SCHEMA.SCHEMATA WHERE SCHEMA_NAME = ?")) {
            ps.setString(1, dbName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static boolean cekTabelAda(Connection conn, String tableName) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES "
                        + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ?")) {
            ps.setString(1, tableName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static List<String> ambilDaftarTabelAplikasi(Connection conn) throws SQLException {
        List<String> tables = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES "
                        + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_TYPE = 'BASE TABLE' "
                        + "AND TABLE_NAME <> ? ORDER BY TABLE_NAME")) {
            ps.setString(1, SYNC_META_TABLE);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tables.add(rs.getString(1));
                }
            }
        }
        return tables;
    }

    private static void ensureSyncMetaTable(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS `" + SYNC_META_TABLE + "` ("
                    + "id INT PRIMARY KEY, "
                    + "checksum_sha256 VARCHAR(64) NOT NULL, "
                    + "sumber_data VARCHAR(160) NOT NULL, "
                    + "synced_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci");
        }
    }

    private static void simpanSyncMeta(Connection conn, String checksum, String sumber) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO `" + SYNC_META_TABLE + "` (id, checksum_sha256, sumber_data) VALUES (1, ?, ?) "
                        + "ON DUPLICATE KEY UPDATE checksum_sha256 = VALUES(checksum_sha256), "
                        + "sumber_data = VALUES(sumber_data), synced_at = CURRENT_TIMESTAMP")) {
            ps.setString(1, checksum);
            ps.setString(2, sumber.length() > 160 ? sumber.substring(0, 160) : sumber);
            ps.executeUpdate();
        }
    }
}

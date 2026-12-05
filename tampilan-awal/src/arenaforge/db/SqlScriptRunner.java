package arenaforge.db;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Parser dan eksekutor file SQL UTF-8 berbasis JDBC murni (tanpa bergantung pada mysql.exe / mariadb.exe).
 * Menangani komentar baris (-- dan #), komentar blok (/* ... * /), dan string literal dengan tanda kutip
 * serta titik koma di dalam string secara aman.
 */
public final class SqlScriptRunner {

    private static final Pattern SKIP_DB_SWITCH = Pattern.compile(
            "^\\s*(?:CREATE\\s+DATABASE|USE)\\b.*",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    public record ParsedStatement(int index, int startLine, String sql) {
    }

    public record ExecutionResult(String fileName, int executedStatements, int skippedStatements) {
    }

    private SqlScriptRunner() {
    }

    /** Memastikan database target tersedia di server MariaDB. */
    public static void ensureDatabaseExists(String dbName) throws SQLException {
        if (dbName == null || dbName.isBlank()) {
            throw new IllegalArgumentException("Nama database tidak boleh kosong.");
        }
        String safeId = dbName.trim().replace("`", "``");
        String ddl = "CREATE DATABASE IF NOT EXISTS `" + safeId
                + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci";
        try (Connection conn = DatabaseConnection.getServerConnection();
             Statement st = conn.createStatement()) {
            st.execute(ddl);
        }
    }

    /** Membaca file SQL UTF-8, memecah statement dengan aman, lalu mengeksekusi lewat koneksi JDBC aktif. */
    public static ExecutionResult executeFile(Connection conn, Path sqlFile) throws IOException, SQLException {
        if (conn == null) {
            throw new IllegalArgumentException("Koneksi JDBC tidak boleh null.");
        }
        if (sqlFile == null || !Files.isRegularFile(sqlFile)) {
            throw new IOException("File SQL tidak ditemukan: " + sqlFile);
        }
        String fileName = sqlFile.getFileName().toString();
        String rawSql = Files.readString(sqlFile, StandardCharsets.UTF_8);
        List<ParsedStatement> statements = parse(rawSql);

        int executed = 0;
        int skipped = 0;
        try (Statement st = conn.createStatement()) {
            for (ParsedStatement stmt : statements) {
                if (SKIP_DB_SWITCH.matcher(stmt.sql()).matches()) {
                    skipped++;
                    continue;
                }
                try {
                    st.execute(stmt.sql());
                    executed++;
                } catch (SQLException ex) {
                    throw new SQLException(
                            "Gagal mengeksekusi " + fileName + " pada statement #" + stmt.index()
                                    + " (baris " + stmt.startLine() + "): " + ex.getMessage()
                                    + " | SQL: " + ringkasSql(stmt.sql()),
                            ex.getSQLState(),
                            ex.getErrorCode(),
                            ex);
                }
            }
        }
        return new ExecutionResult(fileName, executed, skipped);
    }

    /** Memecah skrip SQL mentah menjadi daftar statement yang valid. */
    public static List<ParsedStatement> parse(String rawSql) {
        List<ParsedStatement> result = new ArrayList<>();
        if (rawSql == null || rawSql.isEmpty()) {
            return result;
        }
        String sql = rawSql.charAt(0) == '\uFEFF' ? rawSql.substring(1) : rawSql;
        int len = sql.length();

        StringBuilder current = new StringBuilder();
        boolean inSingleQuote = false;
        boolean inDoubleQuote = false;
        boolean inBacktick = false;
        boolean inLineComment = false;
        boolean inBlockComment = false;

        int currentLine = 1;
        int stmtStartLine = 1;
        int stmtIndex = 0;

        for (int i = 0; i < len; i++) {
            char c = sql.charAt(i);
            char next = i + 1 < len ? sql.charAt(i + 1) : '\0';

            if (inLineComment) {
                if (c == '\n') {
                    inLineComment = false;
                    currentLine++;
                    if (current.length() > 0) {
                        current.append('\n');
                    }
                }
                continue;
            }

            if (inBlockComment) {
                if (c == '*' && next == '/') {
                    inBlockComment = false;
                    i++;
                    if (current.length() > 0) {
                        current.append(' ');
                    }
                } else if (c == '\n') {
                    currentLine++;
                }
                continue;
            }

            if (inSingleQuote) {
                current.append(c);
                if (c == '\\') {
                    if (i + 1 < len) {
                        char escaped = sql.charAt(++i);
                        current.append(escaped);
                        if (escaped == '\n') {
                            currentLine++;
                        }
                    }
                } else if (c == '\'') {
                    if (next == '\'') {
                        current.append(sql.charAt(++i));
                    } else {
                        inSingleQuote = false;
                    }
                } else if (c == '\n') {
                    currentLine++;
                }
                continue;
            }

            if (inDoubleQuote) {
                current.append(c);
                if (c == '\\') {
                    if (i + 1 < len) {
                        char escaped = sql.charAt(++i);
                        current.append(escaped);
                        if (escaped == '\n') {
                            currentLine++;
                        }
                    }
                } else if (c == '"') {
                    if (next == '"') {
                        current.append(sql.charAt(++i));
                    } else {
                        inDoubleQuote = false;
                    }
                } else if (c == '\n') {
                    currentLine++;
                }
                continue;
            }

            if (inBacktick) {
                current.append(c);
                if (c == '`') {
                    if (next == '`') {
                        current.append(sql.charAt(++i));
                    } else {
                        inBacktick = false;
                    }
                } else if (c == '\n') {
                    currentLine++;
                }
                continue;
            }

            // Di luar string dan komentar
            if (c == '-' && next == '-') {
                inLineComment = true;
                i++;
                continue;
            }
            if (c == '#') {
                inLineComment = true;
                continue;
            }
            if (c == '/' && next == '*') {
                inBlockComment = true;
                i++;
                continue;
            }
            if (c == '\'') {
                if (current.length() == 0) {
                    stmtStartLine = currentLine;
                }
                inSingleQuote = true;
                current.append(c);
                continue;
            }
            if (c == '"') {
                if (current.length() == 0) {
                    stmtStartLine = currentLine;
                }
                inDoubleQuote = true;
                current.append(c);
                continue;
            }
            if (c == '`') {
                if (current.length() == 0) {
                    stmtStartLine = currentLine;
                }
                inBacktick = true;
                current.append(c);
                continue;
            }
            if (c == ';') {
                String trimmed = current.toString().trim();
                if (!trimmed.isEmpty()) {
                    stmtIndex++;
                    result.add(new ParsedStatement(stmtIndex, stmtStartLine, trimmed));
                }
                current.setLength(0);
                continue;
            }

            if (c == '\n') {
                currentLine++;
            }
            if (current.length() == 0) {
                if (!Character.isWhitespace(c)) {
                    stmtStartLine = currentLine;
                    current.append(c);
                }
            } else {
                current.append(c);
            }
        }

        String tail = current.toString().trim();
        if (!tail.isEmpty()) {
            stmtIndex++;
            result.add(new ParsedStatement(stmtIndex, stmtStartLine, tail));
        }
        return result;
    }

    private static String ringkasSql(String sql) {
        String singleLine = sql.replaceAll("\\s+", " ").trim();
        return singleLine.length() > 140 ? singleLine.substring(0, 137) + "..." : singleLine;
    }
}

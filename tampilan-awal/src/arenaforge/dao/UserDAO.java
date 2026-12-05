package arenaforge.dao;

import arenaforge.db.DatabaseConnection;
import arenaforge.db.PasswordUtil;
import arenaforge.model.RoleAkun;
import arenaforge.model.UserAccount;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** JDBC Repository untuk tabel users. */
public class UserDAO {

    public record AuthRecord(UserAccount account, String passwordHash) {
    }

    public AuthRecord findAuthByUsername(String username) throws SQLException {
        String sql = "SELECT id, username, password_hash, nama_lengkap, role_akun, elo_rating FROM users WHERE LOWER(username) = LOWER(?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new AuthRecord(mapUser(rs), rs.getString("password_hash"));
                }
            }
        }
        return null;
    }

    public UserAccount findById(int id) throws SQLException {
        String sql = "SELECT id, username, nama_lengkap, role_akun, elo_rating FROM users WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapUser(rs) : null;
            }
        }
    }

    public List<UserAccount> findAllPlayers() throws SQLException {
        String sql = "SELECT id, username, nama_lengkap, role_akun, elo_rating FROM users WHERE role_akun = 'USER' ORDER BY nama_lengkap";
        List<UserAccount> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapUser(rs));
            }
        }
        return list;
    }

    public UserAccount insertUser(String username, String plainPassword, String namaLengkap, RoleAkun role, int elo) throws SQLException {
        String sql = "INSERT INTO users (username, password_hash, nama_lengkap, role_akun, elo_rating) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, username.trim());
            ps.setString(2, PasswordUtil.sha256(plainPassword));
            ps.setString(3, namaLengkap.trim());
            ps.setString(4, role.name());
            ps.setInt(5, elo);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                int id = keys.next() ? keys.getInt(1) : 0;
                return new UserAccount(id, username.trim(), namaLengkap.trim(), role, elo);
            }
        }
    }

    public void updateElo(int userId, int eloBaru) throws SQLException {
        String sql = "UPDATE users SET elo_rating = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, eloBaru);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    public List<String> findUserMatchStats(int userId) throws SQLException {
        String sql = """
                SELECT h.status_hasil, COUNT(DISTINCT h.id) AS jml
                FROM hasil_peserta_match h
                JOIN peserta_turnamen pt ON pt.id = h.peserta_id
                LEFT JOIN teams t ON t.id = pt.team_id
                LEFT JOIN team_members tm ON tm.team_id = t.id AND tm.user_id = ?
                WHERE (pt.user_id = ? OR tm.user_id = ? OR t.kapten_user_id = ?) AND h.status_hasil <> 'MENUNGGU'
                GROUP BY h.status_hasil
                """;
        List<String> stats = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            ps.setInt(3, userId);
            ps.setInt(4, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    stats.add(rs.getString("status_hasil") + ":" + rs.getInt("jml"));
                }
            }
        }
        return stats;
    }

    private UserAccount mapUser(ResultSet rs) throws SQLException {
        return new UserAccount(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("nama_lengkap"),
                RoleAkun.valueOf(rs.getString("role_akun")),
                rs.getInt("elo_rating"));
    }
}

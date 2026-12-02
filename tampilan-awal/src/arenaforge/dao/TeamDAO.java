package arenaforge.dao;

import arenaforge.db.DatabaseConnection;
import arenaforge.model.Team;
import arenaforge.model.TeamMember;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** JDBC Repository untuk tabel teams dan team_members. */
public class TeamDAO {

    public List<Team> findAll() throws SQLException {
        String sql = """
                SELECT t.id, t.game_id, g.nama_game, t.nama_tim, t.tag_tim, t.kapten_user_id
                FROM teams t
                JOIN games g ON g.id = t.game_id
                ORDER BY g.id, t.nama_tim
                """;
        Map<Integer, Team> map = new LinkedHashMap<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Team t = mapTeam(rs);
                map.put(t.getId(), t);
            }
        }
        muatMembers(map);
        return new ArrayList<>(map.values());
    }

    public List<Team> findByGameId(int gameId) throws SQLException {
        String sql = """
                SELECT t.id, t.game_id, g.nama_game, t.nama_tim, t.tag_tim, t.kapten_user_id
                FROM teams t
                JOIN games g ON g.id = t.game_id
                WHERE t.game_id = ?
                ORDER BY t.nama_tim
                """;
        Map<Integer, Team> map = new LinkedHashMap<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, gameId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Team t = mapTeam(rs);
                    map.put(t.getId(), t);
                }
            }
        }
        muatMembers(map);
        return new ArrayList<>(map.values());
    }

    public List<Team> findByUserId(int userId) throws SQLException {
        String sql = """
                SELECT DISTINCT t.id, t.game_id, g.nama_game, t.nama_tim, t.tag_tim, t.kapten_user_id
                FROM teams t
                JOIN games g ON g.id = t.game_id
                LEFT JOIN team_members tm ON tm.team_id = t.id
                WHERE t.kapten_user_id = ? OR tm.user_id = ?
                ORDER BY g.id, t.nama_tim
                """;
        Map<Integer, Team> map = new LinkedHashMap<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Team t = mapTeam(rs);
                    map.put(t.getId(), t);
                }
            }
        }
        muatMembers(map);
        return new ArrayList<>(map.values());
    }

    public Team insertTeamWithMembers(Team team) throws SQLException {
        String sqlTeam = "INSERT INTO teams (game_id, nama_tim, tag_tim, kapten_user_id) VALUES (?, ?, ?, ?)";
        String sqlMem = "INSERT INTO team_members (team_id, user_id, nickname_ingame, game_role_id, is_cadangan) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean oldAuto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlTeam, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, team.getGameId());
                    ps.setString(2, team.getNamaTim());
                    ps.setString(3, team.getTagTim());
                    if (team.getKaptenUserId() != null) {
                        ps.setInt(4, team.getKaptenUserId());
                    } else {
                        ps.setNull(4, Types.INTEGER);
                    }
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            team.setId(keys.getInt(1));
                        }
                    }
                }
                try (PreparedStatement psM = conn.prepareStatement(sqlMem, Statement.RETURN_GENERATED_KEYS)) {
                    for (TeamMember m : team.getRoster()) {
                        m.setTeamId(team.getId());
                        psM.setInt(1, team.getId());
                        if (m.getUserId() != null) {
                            psM.setInt(2, m.getUserId());
                        } else {
                            psM.setNull(2, Types.INTEGER);
                        }
                        psM.setString(3, m.getNicknameIngame());
                        if (m.getGameRoleId() != null) {
                            psM.setInt(4, m.getGameRoleId());
                        } else {
                            psM.setNull(4, Types.INTEGER);
                        }
                        psM.setBoolean(5, m.isCadangan());
                        psM.executeUpdate();
                        try (ResultSet keys = psM.getGeneratedKeys()) {
                            if (keys.next()) {
                                m.setId(keys.getInt(1));
                            }
                        }
                    }
                }
                conn.commit();
                return team;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(oldAuto);
            }
        }
    }

    public TeamMember addMember(int teamId, TeamMember m) throws SQLException {
        String sql = "INSERT INTO team_members (team_id, user_id, nickname_ingame, game_role_id, is_cadangan) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            m.setTeamId(teamId);
            ps.setInt(1, teamId);
            if (m.getUserId() != null) {
                ps.setInt(2, m.getUserId());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setString(3, m.getNicknameIngame());
            if (m.getGameRoleId() != null) {
                ps.setInt(4, m.getGameRoleId());
            } else {
                ps.setNull(4, Types.INTEGER);
            }
            ps.setBoolean(5, m.isCadangan());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    m.setId(keys.getInt(1));
                }
            }
        }
        return m;
    }

    public void removeMember(int memberId) throws SQLException {
        String sql = "DELETE FROM team_members WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            ps.executeUpdate();
        }
    }

    public void deleteTeam(int teamId) throws SQLException {
        String sql = "DELETE FROM teams WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, teamId);
            ps.executeUpdate();
        }
    }

    private void muatMembers(Map<Integer, Team> teamMap) throws SQLException {
        if (teamMap.isEmpty()) {
            return;
        }
        String sql = """
                SELECT tm.id, tm.team_id, tm.user_id, tm.nickname_ingame, tm.game_role_id, gr.nama_role, tm.is_cadangan
                FROM team_members tm
                LEFT JOIN game_roles gr ON gr.id = tm.game_role_id
                ORDER BY tm.team_id, tm.is_cadangan, tm.id
                """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Team t = teamMap.get(rs.getInt("team_id"));
                if (t != null) {
                    int uid = rs.getInt("user_id");
                    Integer userId = rs.wasNull() ? null : uid;
                    int rid = rs.getInt("game_role_id");
                    Integer roleId = rs.wasNull() ? null : rid;
                    t.getRoster().add(new TeamMember(
                            rs.getInt("id"),
                            rs.getInt("team_id"),
                            userId,
                            rs.getString("nickname_ingame"),
                            roleId,
                            rs.getString("nama_role"),
                            rs.getBoolean("is_cadangan")));
                }
            }
        }
    }

    private Team mapTeam(ResultSet rs) throws SQLException {
        Team t = new Team();
        t.setId(rs.getInt("id"));
        t.setGameId(rs.getInt("game_id"));
        t.setNamaGame(rs.getString("nama_game"));
        t.setNamaTim(rs.getString("nama_tim"));
        t.setTagTim(rs.getString("tag_tim"));
        int kap = rs.getInt("kapten_user_id");
        t.setKaptenUserId(rs.wasNull() ? null : kap);
        return t;
    }
}

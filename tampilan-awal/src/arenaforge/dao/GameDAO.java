package arenaforge.dao;

import arenaforge.db.DatabaseConnection;
import arenaforge.model.GameProfile;
import arenaforge.model.GameRole;
import arenaforge.model.SistemTurnamen;
import arenaforge.model.TipePeserta;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** JDBC Repository untuk tabel games dan game_roles beserta sistem turnamen terkait. */
public class GameDAO {

    public List<GameProfile> findAllLengkap() throws SQLException {
        Map<Integer, GameProfile> byId = new LinkedHashMap<>();
        String sqlGames = "SELECT id, kode_game, nama_game, tipe_peserta, jml_inti, maks_cadangan, badge_mode, deskripsi FROM games ORDER BY id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlGames);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                GameProfile gp = mapGame(rs);
                byId.put(gp.getId(), gp);
            }
        }
        if (byId.isEmpty()) {
            return List.of();
        }

        String sqlRoles = "SELECT id, game_id, nama_role FROM game_roles ORDER BY game_id, id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlRoles);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                GameProfile gp = byId.get(rs.getInt("game_id"));
                if (gp != null) {
                    gp.getDaftarRole().add(new GameRole(rs.getInt("id"), rs.getInt("game_id"), rs.getString("nama_role")));
                }
            }
        }

        SistemTurnamenDAO sistemDAO = new SistemTurnamenDAO();
        Map<Integer, List<SistemTurnamen>> sistemByGame = sistemDAO.findAllGroupedByGame();
        for (GameProfile gp : byId.values()) {
            gp.setDaftarSistem(sistemByGame.getOrDefault(gp.getId(), List.of()));
        }
        return new ArrayList<>(byId.values());
    }

    public GameProfile findByIdLengkap(int gameId) throws SQLException {
        String sql = "SELECT id, kode_game, nama_game, tipe_peserta, jml_inti, maks_cadangan, badge_mode, deskripsi FROM games WHERE id = ?";
        GameProfile gp = null;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, gameId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    gp = mapGame(rs);
                }
            }
        }
        if (gp == null) {
            return null;
        }
        String sqlRoles = "SELECT id, game_id, nama_role FROM game_roles WHERE game_id = ? ORDER BY id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlRoles)) {
            ps.setInt(1, gameId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    gp.getDaftarRole().add(new GameRole(rs.getInt("id"), gameId, rs.getString("nama_role")));
                }
            }
        }
        gp.setDaftarSistem(new SistemTurnamenDAO().findByGameId(gameId));
        return gp;
    }

    public GameProfile insertGameWithRoles(GameProfile game, List<String> roleNames) throws SQLException {
        String sqlGame = "INSERT INTO games (kode_game, nama_game, tipe_peserta, jml_inti, maks_cadangan, badge_mode, deskripsi) VALUES (?, ?, ?, ?, ?, ?, ?)";
        String sqlRole = "INSERT INTO game_roles (game_id, nama_role) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean oldAuto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlGame, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, game.getKodeGame().toUpperCase());
                    ps.setString(2, game.getNamaGame());
                    ps.setString(3, game.getTipePeserta().name());
                    ps.setInt(4, game.getJumlahInti());
                    ps.setInt(5, game.getMaksCadangan());
                    ps.setString(6, game.getBadgeMode());
                    ps.setString(7, game.getDeskripsi());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            game.setId(keys.getInt(1));
                        }
                    }
                }
                game.getDaftarRole().clear();
                try (PreparedStatement psRole = conn.prepareStatement(sqlRole, Statement.RETURN_GENERATED_KEYS)) {
                    for (String role : roleNames) {
                        if (role == null || role.isBlank()) {
                            continue;
                        }
                        psRole.setInt(1, game.getId());
                        psRole.setString(2, role.trim());
                        psRole.executeUpdate();
                        try (ResultSet keys = psRole.getGeneratedKeys()) {
                            int roleId = keys.next() ? keys.getInt(1) : 0;
                            game.getDaftarRole().add(new GameRole(roleId, game.getId(), role.trim()));
                        }
                    }
                }
                conn.commit();
                return game;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(oldAuto);
            }
        }
    }

    public void deleteGame(int gameId) throws SQLException {
        String sql = "DELETE FROM games WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, gameId);
            ps.executeUpdate();
        }
    }

    private GameProfile mapGame(ResultSet rs) throws SQLException {
        GameProfile gp = new GameProfile();
        gp.setId(rs.getInt("id"));
        gp.setKodeGame(rs.getString("kode_game"));
        gp.setNamaGame(rs.getString("nama_game"));
        gp.setTipePeserta(TipePeserta.valueOf(rs.getString("tipe_peserta")));
        gp.setJumlahInti(rs.getInt("jml_inti"));
        gp.setMaksCadangan(rs.getInt("maks_cadangan"));
        gp.setBadgeMode(rs.getString("badge_mode"));
        gp.setDeskripsi(rs.getString("deskripsi"));
        return gp;
    }
}

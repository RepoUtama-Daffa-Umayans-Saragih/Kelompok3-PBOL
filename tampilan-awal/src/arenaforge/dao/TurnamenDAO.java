package arenaforge.dao;

import arenaforge.db.DatabaseConnection;
import arenaforge.model.GameProfile;
import arenaforge.model.SistemTurnamen;
import arenaforge.model.StatusTurnamen;
import arenaforge.model.Turnamen;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** JDBC Repository untuk tabel turnamen (Single Source of Truth Admin & User). */
public class TurnamenDAO {

    public List<Turnamen> findAll() throws SQLException {
        String sql = """
                SELECT id, kode_turnamen, game_id, sistem_id, nama_turnamen, tanggal_mulai,
                       kuota_peserta, status, fase_aktif_id, created_by
                FROM turnamen
                ORDER BY CASE status WHEN 'BERLANGSUNG' THEN 1 WHEN 'PENDAFTARAN' THEN 2 ELSE 3 END, id DESC
                """;
        return queryListWithMetadata(sql, null);
    }

    public List<Turnamen> findByGameId(int gameId) throws SQLException {
        String sql = """
                SELECT id, kode_turnamen, game_id, sistem_id, nama_turnamen, tanggal_mulai,
                       kuota_peserta, status, fase_aktif_id, created_by
                FROM turnamen
                WHERE game_id = ?
                ORDER BY CASE status WHEN 'BERLANGSUNG' THEN 1 WHEN 'PENDAFTARAN' THEN 2 ELSE 3 END, id DESC
                """;
        return queryListWithMetadata(sql, gameId);
    }

    public List<Turnamen> findBySistemId(int sistemId) throws SQLException {
        String sql = """
                SELECT id, kode_turnamen, game_id, sistem_id, nama_turnamen, tanggal_mulai,
                       kuota_peserta, status, fase_aktif_id, created_by
                FROM turnamen
                WHERE sistem_id = ?
                ORDER BY CASE status WHEN 'BERLANGSUNG' THEN 1 WHEN 'PENDAFTARAN' THEN 2 ELSE 3 END, id DESC
                """;
        return queryListWithMetadata(sql, sistemId);
    }

    public List<Turnamen> findByUserId(int userId) throws SQLException {
        String sql = """
                SELECT DISTINCT tr.id, tr.kode_turnamen, tr.game_id, tr.sistem_id, tr.nama_turnamen, tr.tanggal_mulai,
                       tr.kuota_peserta, tr.status, tr.fase_aktif_id, tr.created_by
                FROM turnamen tr
                JOIN peserta_turnamen pt ON pt.turnamen_id = tr.id
                LEFT JOIN teams t ON t.id = pt.team_id
                LEFT JOIN team_members tm ON tm.team_id = t.id
                WHERE pt.user_id = ? OR t.kapten_user_id = ? OR tm.user_id = ?
                ORDER BY tr.id DESC
                """;
        List<Turnamen> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            ps.setInt(3, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapTurnamen(rs));
                }
            }
        }
        hydrasiRingan(list);
        return list;
    }

    public Turnamen findByIdLengkap(int turnamenId) throws SQLException {
        String sql = """
                SELECT id, kode_turnamen, game_id, sistem_id, nama_turnamen, tanggal_mulai,
                       kuota_peserta, status, fase_aktif_id, created_by
                FROM turnamen WHERE id = ?
                """;
        Turnamen t = null;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, turnamenId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    t = mapTurnamen(rs);
                }
            }
        }
        if (t == null) {
            return null;
        }
        t.setGameProfile(new GameDAO().findByIdLengkap(t.getGameId()));
        t.setSistemTurnamen(new SistemTurnamenDAO().findById(t.getSistemId()));
        t.setDaftarPeserta(new PesertaDAO().findByTurnamenId(turnamenId));
        t.setDaftarPertandingan(new PertandinganDAO().findByTurnamenId(turnamenId));
        return t;
    }

    public Turnamen insertTurnamen(Turnamen t) throws SQLException {
        String sql = """
                INSERT INTO turnamen (kode_turnamen, game_id, sistem_id, nama_turnamen, tanggal_mulai, kuota_peserta, status, fase_aktif_id, created_by)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.getKodeTurnamen());
            ps.setInt(2, t.getGameId());
            ps.setInt(3, t.getSistemId());
            ps.setString(4, t.getNamaTurnamen());
            ps.setDate(5, Date.valueOf(t.getTanggalMulai()));
            ps.setInt(6, t.getKuotaPeserta());
            ps.setString(7, t.getStatus().name());
            if (t.getFaseAktifId() != null) {
                ps.setInt(8, t.getFaseAktifId());
            } else {
                ps.setNull(8, Types.INTEGER);
            }
            if (t.getCreatedBy() != null) {
                ps.setInt(9, t.getCreatedBy());
            } else {
                ps.setNull(9, Types.INTEGER);
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    t.setId(keys.getInt(1));
                }
            }
        }
        return t;
    }

    public void updateStatusDanFaseAktif(int turnamenId, StatusTurnamen status, Integer faseAktifId) throws SQLException {
        String sql = "UPDATE turnamen SET status = ?, fase_aktif_id = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            if (faseAktifId != null) {
                ps.setInt(2, faseAktifId);
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setInt(3, turnamenId);
            ps.executeUpdate();
        }
    }

    public void deleteTurnamen(int turnamenId) throws SQLException {
        String sql = "DELETE FROM turnamen WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, turnamenId);
            ps.executeUpdate();
        }
    }

    public Map<Integer, Integer> countAktifByGameId() throws SQLException {
        String sql = "SELECT game_id, COUNT(*) AS jml FROM turnamen WHERE status IN ('PENDAFTARAN', 'BERLANGSUNG') GROUP BY game_id";
        Map<Integer, Integer> map = new HashMap<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getInt("game_id"), rs.getInt("jml"));
            }
        }
        return map;
    }

    public Turnamen cariByKode(String kode) throws SQLException {
        if (kode == null || kode.isBlank()) {
            return null;
        }
        String sql = "SELECT id FROM turnamen WHERE UPPER(TRIM(kode_turnamen)) = UPPER(TRIM(?)) LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return findByIdLengkap(rs.getInt("id"));
                }
            }
        }
        return null;
    }

    public boolean kodeTurnamenDipakai(String kode) throws SQLException {
        String sql = "SELECT 1 FROM turnamen WHERE kode_turnamen = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private List<Turnamen> queryListWithMetadata(String sql, Integer filterId) throws SQLException {
        List<Turnamen> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (filterId != null) {
                ps.setInt(1, filterId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapTurnamen(rs));
                }
            }
        }
        hydrasiRingan(list);
        return list;
    }

    private void hydrasiRingan(List<Turnamen> list) throws SQLException {
        if (list.isEmpty()) {
            return;
        }
        List<GameProfile> games = new GameDAO().findAllLengkap();
        Map<Integer, GameProfile> gameMap = new HashMap<>();
        Map<Integer, SistemTurnamen> sistemMap = new HashMap<>();
        for (GameProfile g : games) {
            gameMap.put(g.getId(), g);
            for (SistemTurnamen s : g.getDaftarSistem()) {
                sistemMap.put(s.getId(), s);
            }
        }
        PesertaDAO pesertaDAO = new PesertaDAO();
        for (Turnamen t : list) {
            t.setGameProfile(gameMap.get(t.getGameId()));
            t.setSistemTurnamen(sistemMap.get(t.getSistemId()));
            t.setDaftarPeserta(pesertaDAO.findByTurnamenId(t.getId()));
        }
    }

    private Turnamen mapTurnamen(ResultSet rs) throws SQLException {
        Turnamen t = new Turnamen();
        t.setId(rs.getInt("id"));
        t.setKodeTurnamen(rs.getString("kode_turnamen"));
        t.setGameId(rs.getInt("game_id"));
        t.setSistemId(rs.getInt("sistem_id"));
        t.setNamaTurnamen(rs.getString("nama_turnamen"));
        Date d = rs.getDate("tanggal_mulai");
        t.setTanggalMulai(d != null ? d.toLocalDate() : java.time.LocalDate.now());
        t.setKuotaPeserta(rs.getInt("kuota_peserta"));
        t.setStatus(StatusTurnamen.valueOf(rs.getString("status")));
        int fa = rs.getInt("fase_aktif_id");
        t.setFaseAktifId(rs.wasNull() ? null : fa);
        int cb = rs.getInt("created_by");
        t.setCreatedBy(rs.wasNull() ? null : cb);
        return t;
    }
}

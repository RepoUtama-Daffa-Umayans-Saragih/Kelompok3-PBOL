package arenaforge.dao;

import arenaforge.db.DatabaseConnection;
import arenaforge.model.PesertaTurnamen;
import arenaforge.model.StatusPeserta;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/** JDBC Repository untuk tabel peserta_turnamen (termasuk UID/Server ID dan Headstart Points). */
public class PesertaDAO {

    public List<PesertaTurnamen> findByTurnamenId(int turnamenId) throws SQLException {
        String sql = """
                SELECT id, turnamen_id, team_id, user_id, nama_tampilan, grup_awal, seed_nomor,
                       status_peserta, posisi_akhir, ingame_uid, server_id, poin_headstart
                FROM peserta_turnamen
                WHERE turnamen_id = ?
                ORDER BY CASE WHEN seed_nomor > 0 THEN seed_nomor ELSE 9999 END, id
                """;
        List<PesertaTurnamen> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, turnamenId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapPeserta(rs));
                }
            }
        }
        return list;
    }

    public PesertaTurnamen insertPeserta(PesertaTurnamen p) throws SQLException {
        String sql = """
                INSERT INTO peserta_turnamen
                (turnamen_id, team_id, user_id, nama_tampilan, grup_awal, seed_nomor,
                 status_peserta, posisi_akhir, ingame_uid, server_id, poin_headstart)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getTurnamenId());
            if (p.getTeamId() != null) ps.setInt(2, p.getTeamId()); else ps.setNull(2, Types.INTEGER);
            if (p.getUserId() != null) ps.setInt(3, p.getUserId()); else ps.setNull(3, Types.INTEGER);
            ps.setString(4, p.getNamaTampilan());
            ps.setString(5, p.getGrupAwal());
            ps.setInt(6, p.getSeedNomor());
            ps.setString(7, p.getStatusPeserta().name());
            if (p.getPosisiAkhir() != null) ps.setInt(8, p.getPosisiAkhir()); else ps.setNull(8, Types.INTEGER);
            ps.setString(9, p.getIngameUid());
            ps.setString(10, p.getServerId());
            ps.setDouble(11, p.getPoinHeadstart());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    p.setId(keys.getInt(1));
                }
            }
        }
        return p;
    }

    public void updateStatusDanPosisi(int pesertaId, StatusPeserta status, Integer posisiAkhir) throws SQLException {
        String sql = "UPDATE peserta_turnamen SET status_peserta = ?, posisi_akhir = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            if (posisiAkhir != null) ps.setInt(2, posisiAkhir); else ps.setNull(2, Types.INTEGER);
            ps.setInt(3, pesertaId);
            ps.executeUpdate();
        }
    }

    public void updateHeadstart(int pesertaId, double poinHeadstart) throws SQLException {
        String sql = "UPDATE peserta_turnamen SET poin_headstart = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, poinHeadstart);
            ps.setInt(2, pesertaId);
            ps.executeUpdate();
        }
    }

    public void updateGrupDanSeed(int pesertaId, String grupAwal, int seedNomor) throws SQLException {
        String sql = "UPDATE peserta_turnamen SET grup_awal = ?, seed_nomor = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, grupAwal);
            ps.setInt(2, seedNomor);
            ps.setInt(3, pesertaId);
            ps.executeUpdate();
        }
    }

    public List<PesertaTurnamen> insertPesertaBatch(List<PesertaTurnamen> list) throws SQLException {
        if (list == null || list.isEmpty()) {
            return list == null ? List.of() : list;
        }
        String sql = """
                INSERT INTO peserta_turnamen
                (turnamen_id, team_id, user_id, nama_tampilan, grup_awal, seed_nomor,
                 status_peserta, posisi_akhir, ingame_uid, server_id, poin_headstart)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean oldAuto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                for (PesertaTurnamen p : list) {
                    ps.setInt(1, p.getTurnamenId());
                    if (p.getTeamId() != null) ps.setInt(2, p.getTeamId()); else ps.setNull(2, Types.INTEGER);
                    if (p.getUserId() != null) ps.setInt(3, p.getUserId()); else ps.setNull(3, Types.INTEGER);
                    ps.setString(4, p.getNamaTampilan());
                    ps.setString(5, p.getGrupAwal());
                    ps.setInt(6, p.getSeedNomor());
                    ps.setString(7, p.getStatusPeserta().name());
                    if (p.getPosisiAkhir() != null) ps.setInt(8, p.getPosisiAkhir()); else ps.setNull(8, Types.INTEGER);
                    ps.setString(9, p.getIngameUid());
                    ps.setString(10, p.getServerId());
                    ps.setDouble(11, p.getPoinHeadstart());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            p.setId(keys.getInt(1));
                        }
                    }
                }
                conn.commit();
                return list;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(oldAuto);
            }
        }
    }

    public void reseedPeserta(int turnamenId) throws SQLException {
        String sqlSelect = """
                SELECT id FROM peserta_turnamen
                WHERE turnamen_id = ?
                ORDER BY CASE WHEN seed_nomor > 0 THEN seed_nomor ELSE 9999 END, id
                """;
        String sqlUpdate = "UPDATE peserta_turnamen SET seed_nomor = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean oldAuto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                List<Integer> ids = new ArrayList<>();
                try (PreparedStatement psSel = conn.prepareStatement(sqlSelect)) {
                    psSel.setInt(1, turnamenId);
                    try (ResultSet rs = psSel.executeQuery()) {
                        while (rs.next()) {
                            ids.add(rs.getInt("id"));
                        }
                    }
                }
                try (PreparedStatement psUpd = conn.prepareStatement(sqlUpdate)) {
                    for (int i = 0; i < ids.size(); i++) {
                        psUpd.setInt(1, i + 1);
                        psUpd.setInt(2, ids.get(i));
                        psUpd.addBatch();
                    }
                    psUpd.executeBatch();
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(oldAuto);
            }
        }
    }

    public void deletePeserta(int pesertaId) throws SQLException {
        String sql = "DELETE FROM peserta_turnamen WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pesertaId);
            ps.executeUpdate();
        }
    }

    private PesertaTurnamen mapPeserta(ResultSet rs) throws SQLException {
        int tid = rs.getInt("team_id");
        Integer teamId = rs.wasNull() ? null : tid;
        int uid = rs.getInt("user_id");
        Integer userId = rs.wasNull() ? null : uid;
        int pos = rs.getInt("posisi_akhir");
        Integer posAkhir = rs.wasNull() ? null : pos;

        PesertaTurnamen p = new PesertaTurnamen(
                rs.getInt("id"),
                rs.getInt("turnamen_id"),
                teamId,
                userId,
                rs.getString("nama_tampilan"));
        p.setGrupAwal(rs.getString("grup_awal"));
        p.setSeedNomor(rs.getInt("seed_nomor"));
        p.setStatusPeserta(StatusPeserta.valueOf(rs.getString("status_peserta")));
        p.setPosisiAkhir(posAkhir);
        p.setIngameUid(rs.getString("ingame_uid"));
        p.setServerId(rs.getString("server_id"));
        p.setPoinHeadstart(rs.getDouble("poin_headstart"));
        return p;
    }
}

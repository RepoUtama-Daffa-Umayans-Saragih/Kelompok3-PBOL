package arenaforge.dao;

import arenaforge.db.DatabaseConnection;
import arenaforge.model.Hasil;
import arenaforge.model.HasilPesertaMatch;
import arenaforge.model.Pertandingan;
import arenaforge.model.StatusMatch;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * JDBC Repository untuk tabel pertandingan dan hasil_peserta_match.
 * Mendukung insert batch graf bracket (next_win_match_id & next_lose_match_id) secara transaksional.
 */
public class PertandinganDAO {

    public List<Pertandingan> findByTurnamenId(int turnamenId) throws SQLException {
        String sql = """
                SELECT id, turnamen_id, fase_sistem_id, kode_match, kode_grup_atau_lobby, ronde_ke, slot_urutan,
                       jadwal_waktu, status_match, catatan_hasil, next_win_match_id, next_win_slot,
                       next_lose_match_id, next_lose_slot
                FROM pertandingan
                WHERE turnamen_id = ?
                ORDER BY fase_sistem_id, ronde_ke, slot_urutan, id
                """;
        Map<Integer, Pertandingan> map = new LinkedHashMap<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, turnamenId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Pertandingan p = mapPertandingan(rs);
                    map.put(p.getId(), p);
                }
            }
        }
        muatHasil(map);
        return new ArrayList<>(map.values());
    }

    public List<Pertandingan> findByTurnamenAndFase(int turnamenId, int faseId) throws SQLException {
        String sql = """
                SELECT id, turnamen_id, fase_sistem_id, kode_match, kode_grup_atau_lobby, ronde_ke, slot_urutan,
                       jadwal_waktu, status_match, catatan_hasil, next_win_match_id, next_win_slot,
                       next_lose_match_id, next_lose_slot
                FROM pertandingan
                WHERE turnamen_id = ? AND fase_sistem_id = ?
                ORDER BY ronde_ke, slot_urutan, id
                """;
        Map<Integer, Pertandingan> map = new LinkedHashMap<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, turnamenId);
            ps.setInt(2, faseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Pertandingan p = mapPertandingan(rs);
                    map.put(p.getId(), p);
                }
            }
        }
        muatHasil(map);
        return new ArrayList<>(map.values());
    }

    public void insertPertandinganBatch(List<Pertandingan> matches) throws SQLException {
        if (matches == null || matches.isEmpty()) {
            return;
        }
        String sqlMatch = """
                INSERT INTO pertandingan
                (turnamen_id, fase_sistem_id, kode_match, kode_grup_atau_lobby, ronde_ke, slot_urutan,
                 jadwal_waktu, status_match, catatan_hasil, next_win_slot, next_lose_slot)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        String sqlUpdateLink = "UPDATE pertandingan SET next_win_match_id = ?, next_lose_match_id = ? WHERE id = ?";
        String sqlHasil = """
                INSERT INTO hasil_peserta_match
                (pertandingan_id, peserta_id, slot_ke, placeholder_teks, skor_utama, skor_leg2, poin_diperoleh,
                 peringkat_lobby, jumlah_kill, gol_masuk, gol_kebobolan, skor_penalti, is_berserk, catatan_slot, status_hasil)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean oldAuto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                Map<Integer, Integer> tempToRealId = new HashMap<>();
                // Simpan ID sementara (negatif) sebelum ditimpa dengan ID DB
                List<Integer> tempWinTargets = new ArrayList<>(matches.size());
                List<Integer> tempLoseTargets = new ArrayList<>(matches.size());

                try (PreparedStatement ps = conn.prepareStatement(sqlMatch, Statement.RETURN_GENERATED_KEYS)) {
                    for (Pertandingan m : matches) {
                        int oldTempId = m.getId();
                        tempWinTargets.add(m.getNextWinMatchId());
                        tempLoseTargets.add(m.getNextLoseMatchId());

                        ps.setInt(1, m.getTurnamenId());
                        ps.setInt(2, m.getFaseSistemId());
                        ps.setString(3, m.getKodeMatch());
                        ps.setString(4, m.getKodeGrupAtauLobby());
                        ps.setInt(5, m.getRondeKe());
                        ps.setInt(6, m.getSlotUrutan());
                        if (m.getJadwalWaktu() != null) {
                            ps.setTimestamp(7, Timestamp.valueOf(m.getJadwalWaktu()));
                        } else {
                            ps.setNull(7, Types.TIMESTAMP);
                        }
                        ps.setString(8, m.getStatusMatch().name());
                        ps.setString(9, m.getCatatanHasil());
                        ps.setInt(10, m.getNextWinSlot());
                        ps.setInt(11, m.getNextLoseSlot());
                        ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            if (keys.next()) {
                                int realId = keys.getInt(1);
                                m.setId(realId);
                                if (oldTempId != 0) {
                                    tempToRealId.put(oldTempId, realId);
                                }
                            }
                        }
                    }
                }

                // Pass 2: resolve next_win_match_id dan next_lose_match_id
                try (PreparedStatement psLink = conn.prepareStatement(sqlUpdateLink)) {
                    boolean hasLinks = false;
                    for (int i = 0; i < matches.size(); i++) {
                        Pertandingan m = matches.get(i);
                        Integer rawWin = tempWinTargets.get(i);
                        Integer rawLose = tempLoseTargets.get(i);
                        Integer realWin = rawWin == null ? null : tempToRealId.getOrDefault(rawWin, rawWin > 0 ? rawWin : null);
                        Integer realLose = rawLose == null ? null : tempToRealId.getOrDefault(rawLose, rawLose > 0 ? rawLose : null);
                        m.setNextWinMatchId(realWin);
                        m.setNextLoseMatchId(realLose);
                        if (realWin != null || realLose != null) {
                            if (realWin != null) {
                                psLink.setInt(1, realWin);
                            } else {
                                psLink.setNull(1, Types.INTEGER);
                            }
                            if (realLose != null) {
                                psLink.setInt(2, realLose);
                            } else {
                                psLink.setNull(2, Types.INTEGER);
                            }
                            psLink.setInt(3, m.getId());
                            psLink.addBatch();
                            hasLinks = true;
                        }
                    }
                    if (hasLinks) {
                        psLink.executeBatch();
                    }
                }

                // Pass 3: insert seluruh slot hasil_peserta_match
                try (PreparedStatement psHasil = conn.prepareStatement(sqlHasil, Statement.RETURN_GENERATED_KEYS)) {
                    for (Pertandingan m : matches) {
                        for (HasilPesertaMatch h : m.getDaftarHasil()) {
                            h.setPertandinganId(m.getId());
                            psHasil.setInt(1, m.getId());
                            if (h.getPesertaId() != null) {
                                psHasil.setInt(2, h.getPesertaId());
                            } else {
                                psHasil.setNull(2, Types.INTEGER);
                            }
                            psHasil.setInt(3, h.getSlotKe());
                            psHasil.setString(4, h.getPlaceholderTeks());
                            psHasil.setDouble(5, h.getSkorUtama());
                            if (h.getSkorLeg2() != null) psHasil.setDouble(6, h.getSkorLeg2()); else psHasil.setNull(6, Types.DECIMAL);
                            psHasil.setDouble(7, h.getPoinDiperoleh());
                            if (h.getPeringkatLobby() != null) {
                                psHasil.setInt(8, h.getPeringkatLobby());
                            } else {
                                psHasil.setNull(8, Types.INTEGER);
                            }
                            psHasil.setInt(9, h.getJumlahKill());
                            psHasil.setInt(10, h.getGolMasuk());
                            psHasil.setInt(11, h.getGolKebobolan());
                            if (h.getSkorPenalti() != null) {
                                psHasil.setInt(12, h.getSkorPenalti());
                            } else {
                                psHasil.setNull(12, Types.INTEGER);
                            }
                            psHasil.setBoolean(13, h.isBerserk());
                            psHasil.setString(14, h.getCatatanSlot());
                            psHasil.setString(15, h.getStatusHasil().name());
                            psHasil.executeUpdate();
                            try (ResultSet keys = psHasil.getGeneratedKeys()) {
                                if (keys.next()) {
                                    h.setId(keys.getInt(1));
                                }
                            }
                        }
                    }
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

    public void saveHasilPertandingan(Pertandingan match) throws SQLException {
        String sqlMatch = "UPDATE pertandingan SET status_match = ?, catatan_hasil = ? WHERE id = ?";
        String sqlHasil = """
                UPDATE hasil_peserta_match
                SET peserta_id = ?, skor_utama = ?, skor_leg2 = ?, poin_diperoleh = ?, peringkat_lobby = ?,
                    jumlah_kill = ?, gol_masuk = ?, gol_kebobolan = ?, skor_penalti = ?,
                    is_berserk = ?, catatan_slot = ?, status_hasil = ?
                WHERE id = ?
                """;
        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean oldAuto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psM = conn.prepareStatement(sqlMatch)) {
                    psM.setString(1, match.getStatusMatch().name());
                    psM.setString(2, match.getCatatanHasil());
                    psM.setInt(3, match.getId());
                    psM.executeUpdate();
                }
                try (PreparedStatement psH = conn.prepareStatement(sqlHasil)) {
                    for (HasilPesertaMatch h : match.getDaftarHasil()) {
                        if (h.getPesertaId() != null) {
                            psH.setInt(1, h.getPesertaId());
                        } else {
                            psH.setNull(1, Types.INTEGER);
                        }
                        psH.setDouble(2, h.getSkorUtama());
                        if (h.getSkorLeg2() != null) psH.setDouble(3, h.getSkorLeg2()); else psH.setNull(3, Types.DECIMAL);
                        psH.setDouble(4, h.getPoinDiperoleh());
                        if (h.getPeringkatLobby() != null) {
                            psH.setInt(5, h.getPeringkatLobby());
                        } else {
                            psH.setNull(5, Types.INTEGER);
                        }
                        psH.setInt(6, h.getJumlahKill());
                        psH.setInt(7, h.getGolMasuk());
                        psH.setInt(8, h.getGolKebobolan());
                        if (h.getSkorPenalti() != null) {
                            psH.setInt(9, h.getSkorPenalti());
                        } else {
                            psH.setNull(9, Types.INTEGER);
                        }
                        psH.setBoolean(10, h.isBerserk());
                        psH.setString(11, h.getCatatanSlot());
                        psH.setString(12, h.getStatusHasil().name());
                        psH.setInt(13, h.getId());
                        psH.addBatch();
                    }
                    psH.executeBatch();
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

    public void assignPesertaToSlot(int matchId, int slotKe, int pesertaId) throws SQLException {
        String sqlSlot = "UPDATE hasil_peserta_match SET peserta_id = ? WHERE pertandingan_id = ? AND slot_ke = ?";
        String sqlCheckReady = """
                UPDATE pertandingan
                SET status_match = CASE
                    WHEN status_match = 'MENUNGGU' AND NOT EXISTS (
                        SELECT 1 FROM hasil_peserta_match WHERE pertandingan_id = ? AND peserta_id IS NULL
                    ) THEN 'SIAP'
                    ELSE status_match
                END
                WHERE id = ?
                """;
        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean oldAuto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlSlot)) {
                    ps.setInt(1, pesertaId);
                    ps.setInt(2, matchId);
                    ps.setInt(3, slotKe);
                    ps.executeUpdate();
                }
                try (PreparedStatement psReady = conn.prepareStatement(sqlCheckReady)) {
                    psReady.setInt(1, matchId);
                    psReady.setInt(2, matchId);
                    psReady.executeUpdate();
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

    public void updateJadwal(int matchId, LocalDateTime jadwalBaru) throws SQLException {
        String sql = "UPDATE pertandingan SET jadwal_waktu = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (jadwalBaru != null) {
                ps.setTimestamp(1, Timestamp.valueOf(jadwalBaru));
            } else {
                ps.setNull(1, Types.TIMESTAMP);
            }
            ps.setInt(2, matchId);
            ps.executeUpdate();
        }
    }

    public void deleteByTurnamenAndFase(int turnamenId, int faseId) throws SQLException {
        String sql = "DELETE FROM pertandingan WHERE turnamen_id = ? AND fase_sistem_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, turnamenId);
            ps.setInt(2, faseId);
            ps.executeUpdate();
        }
    }

    private void muatHasil(Map<Integer, Pertandingan> matchMap) throws SQLException {
        if (matchMap.isEmpty()) {
            return;
        }
        String sql = """
                SELECT h.id, h.pertandingan_id, h.peserta_id, pt.nama_tampilan, h.slot_ke, h.placeholder_teks,
                       h.skor_utama, h.skor_leg2, h.poin_diperoleh, h.peringkat_lobby, h.jumlah_kill,
                       h.gol_masuk, h.gol_kebobolan, h.skor_penalti, h.is_berserk, h.catatan_slot, h.status_hasil
                FROM hasil_peserta_match h
                LEFT JOIN peserta_turnamen pt ON pt.id = h.peserta_id
                WHERE h.pertandingan_id IN (SELECT id FROM pertandingan WHERE turnamen_id = ?)
                ORDER BY h.pertandingan_id, h.slot_ke, h.id
                """;
        int anyTurnamenId = matchMap.values().iterator().next().getTurnamenId();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, anyTurnamenId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Pertandingan p = matchMap.get(rs.getInt("pertandingan_id"));
                    if (p != null) {
                        HasilPesertaMatch h = new HasilPesertaMatch();
                        h.setId(rs.getInt("id"));
                        h.setPertandinganId(rs.getInt("pertandingan_id"));
                        int pid = rs.getInt("peserta_id");
                        h.setPesertaId(rs.wasNull() ? null : pid);
                        h.setNamaPeserta(rs.getString("nama_tampilan"));
                        h.setSlotKe(rs.getInt("slot_ke"));
                        h.setPlaceholderTeks(rs.getString("placeholder_teks"));
                        h.setSkorUtama(rs.getDouble("skor_utama"));
                        double leg2 = rs.getDouble("skor_leg2");
                        h.setSkorLeg2(rs.wasNull() ? null : leg2);
                        h.setPoinDiperoleh(rs.getDouble("poin_diperoleh"));
                        int rank = rs.getInt("peringkat_lobby");
                        h.setPeringkatLobby(rs.wasNull() ? null : rank);
                        h.setJumlahKill(rs.getInt("jumlah_kill"));
                        h.setGolMasuk(rs.getInt("gol_masuk"));
                        h.setGolKebobolan(rs.getInt("gol_kebobolan"));
                        int pen = rs.getInt("skor_penalti");
                        h.setSkorPenalti(rs.wasNull() ? null : pen);
                        h.setBerserk(rs.getBoolean("is_berserk"));
                        h.setCatatanSlot(rs.getString("catatan_slot"));
                        h.setStatusHasil(Hasil.valueOf(rs.getString("status_hasil")));
                        p.getDaftarHasil().add(h);
                    }
                }
            }
        }
    }

    private Pertandingan mapPertandingan(ResultSet rs) throws SQLException {
        Pertandingan p = new Pertandingan();
        p.setId(rs.getInt("id"));
        p.setTurnamenId(rs.getInt("turnamen_id"));
        p.setFaseSistemId(rs.getInt("fase_sistem_id"));
        p.setKodeMatch(rs.getString("kode_match"));
        p.setKodeGrupAtauLobby(rs.getString("kode_grup_atau_lobby"));
        p.setRondeKe(rs.getInt("ronde_ke"));
        p.setSlotUrutan(rs.getInt("slot_urutan"));
        Timestamp ts = rs.getTimestamp("jadwal_waktu");
        p.setJadwalWaktu(ts != null ? ts.toLocalDateTime() : null);
        p.setStatusMatch(StatusMatch.valueOf(rs.getString("status_match")));
        p.setCatatanHasil(rs.getString("catatan_hasil"));
        int nw = rs.getInt("next_win_match_id");
        p.setNextWinMatchId(rs.wasNull() ? null : nw);
        p.setNextWinSlot(rs.getInt("next_win_slot"));
        int nl = rs.getInt("next_lose_match_id");
        p.setNextLoseMatchId(rs.wasNull() ? null : nl);
        p.setNextLoseSlot(rs.getInt("next_lose_slot"));
        return p;
    }
}

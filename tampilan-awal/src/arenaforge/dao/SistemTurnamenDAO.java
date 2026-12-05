package arenaforge.dao;

import arenaforge.db.DatabaseConnection;
import arenaforge.model.AturanEliminasi;
import arenaforge.model.AturanPoinPeringkat;
import arenaforge.model.FaseTurnamen;
import arenaforge.model.KategoriSistem;
import arenaforge.model.ModeKunciJuara;
import arenaforge.model.ModeReseed;
import arenaforge.model.SistemTurnamen;
import arenaforge.model.TipeFase;
import arenaforge.model.TipePeserta;
import arenaforge.model.TipeSkor;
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

/** JDBC Repository untuk sistem_turnamen, fase_sistem, dan aturan_poin_peringkat (Skema Komprehensif). */
public class SistemTurnamenDAO {

    private static final String COLS_SISTEM = """
            id, game_id, nama_sistem, deskripsi, dibuat_oleh, is_bawaan,
            kategori_sistem, mode_peserta_override, jml_inti_override,
            maks_cadangan_override, label_mode_override, aturan_khusus_ringkas
            """;

    public Map<Integer, List<SistemTurnamen>> findAllGroupedByGame() throws SQLException {
        Map<Integer, SistemTurnamen> sistemById = new LinkedHashMap<>();
        String sqlSistem = "SELECT " + COLS_SISTEM + " FROM sistem_turnamen ORDER BY is_bawaan DESC, id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlSistem);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                SistemTurnamen s = mapSistem(rs);
                sistemById.put(s.getId(), s);
            }
        }
        muatFaseDanPoin(sistemById);

        Map<Integer, List<SistemTurnamen>> grouped = new LinkedHashMap<>();
        for (SistemTurnamen s : sistemById.values()) {
            grouped.computeIfAbsent(s.getGameId(), k -> new ArrayList<>()).add(s);
        }
        return grouped;
    }

    public List<SistemTurnamen> findByGameId(int gameId) throws SQLException {
        Map<Integer, SistemTurnamen> sistemById = new LinkedHashMap<>();
        String sql = "SELECT " + COLS_SISTEM + " FROM sistem_turnamen WHERE game_id = ? ORDER BY is_bawaan DESC, id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, gameId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    SistemTurnamen s = mapSistem(rs);
                    sistemById.put(s.getId(), s);
                }
            }
        }
        muatFaseDanPoin(sistemById);
        return new ArrayList<>(sistemById.values());
    }

    public SistemTurnamen findById(int sistemId) throws SQLException {
        Map<Integer, SistemTurnamen> sistemById = new LinkedHashMap<>();
        String sql = "SELECT " + COLS_SISTEM + " FROM sistem_turnamen WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sistemId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    SistemTurnamen s = mapSistem(rs);
                    sistemById.put(s.getId(), s);
                }
            }
        }
        muatFaseDanPoin(sistemById);
        return sistemById.get(sistemId);
    }

    public SistemTurnamen insertSistemLengkap(SistemTurnamen sistem) throws SQLException {
        String sqlSistem = """
                INSERT INTO sistem_turnamen
                (game_id, nama_sistem, deskripsi, dibuat_oleh, is_bawaan, kategori_sistem,
                 mode_peserta_override, jml_inti_override, maks_cadangan_override, label_mode_override, aturan_khusus_ringkas)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        String sqlFase = """
                INSERT INTO fase_sistem
                (sistem_id, urutan_fase, nama_fase, tipe_fase, tipe_skor, peserta_per_match, kapasitas_fase,
                 jumlah_grup_atau_pot, format_bo_atau_ronde, jml_ronde, jml_lolos, aturan_eliminasi, aturan_tiebreaker,
                 jumlah_leg, format_grand_final, poin_menang_grup, target_menang_lolos, batas_kalah_gugur,
                 mode_kunci_juara, ambang_kunci_juara, maks_match_kunci, mode_reseed, durasi_menit, aturan_tambahan)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        String sqlPoin = "INSERT INTO aturan_poin_peringkat (fase_sistem_id, peringkat, poin_placement, poin_per_kill) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            boolean oldAuto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlSistem, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, sistem.getGameId());
                    ps.setString(2, sistem.getNamaSistem());
                    ps.setString(3, sistem.getDeskripsi());
                    if (sistem.getDibuatOleh() != null) ps.setInt(4, sistem.getDibuatOleh()); else ps.setNull(4, Types.INTEGER);
                    ps.setBoolean(5, sistem.isBawaan());
                    ps.setString(6, sistem.getKategoriSistem().name());
                    if (sistem.getModePesertaOverride() != null) ps.setString(7, sistem.getModePesertaOverride().name()); else ps.setNull(7, Types.VARCHAR);
                    if (sistem.getJmlIntiOverride() != null) ps.setInt(8, sistem.getJmlIntiOverride()); else ps.setNull(8, Types.INTEGER);
                    if (sistem.getMaksCadanganOverride() != null) ps.setInt(9, sistem.getMaksCadanganOverride()); else ps.setNull(9, Types.INTEGER);
                    ps.setString(10, sistem.getLabelModeOverride());
                    ps.setString(11, sistem.getAturanKhususRingkas());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            sistem.setId(keys.getInt(1));
                        }
                    }
                }

                try (PreparedStatement psFase = conn.prepareStatement(sqlFase, Statement.RETURN_GENERATED_KEYS);
                     PreparedStatement psPoin = conn.prepareStatement(sqlPoin)) {
                    int order = 1;
                    boolean hasPoin = false;
                    for (FaseTurnamen f : sistem.getDaftarFase()) {
                        f.setSistemId(sistem.getId());
                        f.setUrutanFase(order++);
                        psFase.setInt(1, sistem.getId());
                        psFase.setInt(2, f.getUrutanFase());
                        String nmFase = f.getNamaFase();
                        psFase.setString(3, (nmFase == null || nmFase.isBlank()) ? ("Fase " + f.getUrutanFase()) : nmFase.trim());
                        psFase.setString(4, f.getTipeFase().name());
                        psFase.setString(5, f.getTipeSkor().name());
                        psFase.setInt(6, f.getPesertaPerMatch());
                        psFase.setInt(7, f.getKapasitasFase());
                        psFase.setInt(8, f.getJumlahGrupAtauPot());
                        String fmt = f.getFormatBoAtauRonde();
                        psFase.setString(9, (fmt == null || fmt.isBlank()) ? "BO3" : fmt.trim());
                        psFase.setInt(10, f.getJumlahRonde());
                        psFase.setInt(11, f.getBatasLolos());
                        psFase.setString(12, f.getAturanEliminasi().name());
                        String tb = f.getAturanTiebreaker();
                        psFase.setString(13, (tb == null || tb.isBlank()) ? "Menang Seri" : tb.trim());
                        psFase.setInt(14, f.getJumlahLeg());
                        psFase.setString(15, f.getFormatGrandFinal());
                        psFase.setDouble(16, f.getPoinMenangGrup());
                        psFase.setInt(17, f.getTargetMenangLolos());
                        psFase.setInt(18, f.getBatasKalahGugur());
                        psFase.setString(19, f.getModeKunciJuara().name());
                        psFase.setDouble(20, f.getAmbangKunciJuara());
                        psFase.setInt(21, f.getMaksMatchKunci());
                        psFase.setString(22, f.getModeReseed().name());
                        psFase.setInt(23, f.getDurasiMenit());
                        psFase.setString(24, f.getAturanTambahan());
                        psFase.executeUpdate();
                        try (ResultSet keys = psFase.getGeneratedKeys()) {
                            if (keys.next()) {
                                f.setId(keys.getInt(1));
                            }
                        }

                        for (AturanPoinPeringkat a : f.getDaftarPoinPeringkat()) {
                            a.setFaseSistemId(f.getId());
                            psPoin.setInt(1, f.getId());
                            psPoin.setInt(2, a.getPeringkat());
                            psPoin.setDouble(3, a.getPoinPlacement());
                            psPoin.setDouble(4, a.getPoinPerKill());
                            psPoin.addBatch();
                            hasPoin = true;
                        }
                    }
                    if (hasPoin) {
                        psPoin.executeBatch();
                    }
                }

                conn.commit();
                return sistem;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(oldAuto);
            }
        }
    }

    public void deleteSistem(int sistemId) throws SQLException {
        String sql = "DELETE FROM sistem_turnamen WHERE id = ? AND is_bawaan = 0";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sistemId);
            ps.executeUpdate();
        }
    }

    private void muatFaseDanPoin(Map<Integer, SistemTurnamen> sistemById) throws SQLException {
        if (sistemById.isEmpty()) {
            return;
        }
        Map<Integer, FaseTurnamen> faseById = new LinkedHashMap<>();
        String sqlFase = """
                SELECT id, sistem_id, urutan_fase, nama_fase, tipe_fase, tipe_skor, peserta_per_match,
                       kapasitas_fase, jumlah_grup_atau_pot, format_bo_atau_ronde, jml_ronde, jml_lolos,
                       aturan_eliminasi, aturan_tiebreaker, jumlah_leg, format_grand_final, poin_menang_grup,
                       target_menang_lolos, batas_kalah_gugur, mode_kunci_juara, ambang_kunci_juara,
                       maks_match_kunci, mode_reseed, durasi_menit, aturan_tambahan
                FROM fase_sistem
                ORDER BY sistem_id, urutan_fase
                """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlFase);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int sid = rs.getInt("sistem_id");
                SistemTurnamen s = sistemById.get(sid);
                if (s != null) {
                    FaseTurnamen f = mapFase(rs);
                    s.getDaftarFase().add(f);
                    faseById.put(f.getId(), f);
                }
            }
        }
        if (faseById.isEmpty()) {
            return;
        }
        String sqlPoin = "SELECT id, fase_sistem_id, peringkat, poin_placement, poin_per_kill FROM aturan_poin_peringkat ORDER BY fase_sistem_id, peringkat";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlPoin);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                FaseTurnamen f = faseById.get(rs.getInt("fase_sistem_id"));
                if (f != null) {
                    f.getDaftarPoinPeringkat().add(new AturanPoinPeringkat(
                            rs.getInt("id"),
                            rs.getInt("fase_sistem_id"),
                            rs.getInt("peringkat"),
                            rs.getDouble("poin_placement"),
                            rs.getDouble("poin_per_kill")));
                }
            }
        }
    }

    private SistemTurnamen mapSistem(ResultSet rs) throws SQLException {
        SistemTurnamen s = new SistemTurnamen();
        s.setId(rs.getInt("id"));
        s.setGameId(rs.getInt("game_id"));
        s.setNamaSistem(rs.getString("nama_sistem"));
        s.setDeskripsi(rs.getString("deskripsi"));
        int dibuat = rs.getInt("dibuat_oleh");
        s.setDibuatOleh(rs.wasNull() ? null : dibuat);
        s.setBawaan(rs.getBoolean("is_bawaan"));
        String kat = rs.getString("kategori_sistem");
        if (kat != null) s.setKategoriSistem(KategoriSistem.valueOf(kat));
        String modeOvr = rs.getString("mode_peserta_override");
        if (modeOvr != null) s.setModePesertaOverride(TipePeserta.valueOf(modeOvr));
        int intiOvr = rs.getInt("jml_inti_override");
        if (!rs.wasNull()) s.setJmlIntiOverride(intiOvr);
        int cadOvr = rs.getInt("maks_cadangan_override");
        if (!rs.wasNull()) s.setMaksCadanganOverride(cadOvr);
        s.setLabelModeOverride(rs.getString("label_mode_override"));
        s.setAturanKhususRingkas(rs.getString("aturan_khusus_ringkas"));
        return s;
    }

    private FaseTurnamen mapFase(ResultSet rs) throws SQLException {
        FaseTurnamen f = new FaseTurnamen();
        f.setId(rs.getInt("id"));
        f.setSistemId(rs.getInt("sistem_id"));
        f.setUrutanFase(rs.getInt("urutan_fase"));
        f.setNamaFase(rs.getString("nama_fase"));
        f.setTipeFase(TipeFase.valueOf(rs.getString("tipe_fase")));
        f.setTipeSkor(TipeSkor.valueOf(rs.getString("tipe_skor")));
        f.setPesertaPerMatch(rs.getInt("peserta_per_match"));
        f.setKapasitasFase(rs.getInt("kapasitas_fase"));
        f.setJumlahGrupAtauPot(rs.getInt("jumlah_grup_atau_pot"));
        f.setFormatBoAtauRonde(rs.getString("format_bo_atau_ronde"));
        f.setJumlahRonde(rs.getInt("jml_ronde"));
        f.setBatasLolos(rs.getInt("jml_lolos"));
        f.setAturanEliminasi(AturanEliminasi.valueOf(rs.getString("aturan_eliminasi")));
        f.setAturanTiebreaker(rs.getString("aturan_tiebreaker"));
        f.setJumlahLeg(rs.getInt("jumlah_leg"));
        f.setFormatGrandFinal(rs.getString("format_grand_final"));
        f.setPoinMenangGrup(rs.getDouble("poin_menang_grup"));
        f.setTargetMenangLolos(rs.getInt("target_menang_lolos"));
        f.setBatasKalahGugur(rs.getInt("batas_kalah_gugur"));
        String mkj = rs.getString("mode_kunci_juara");
        if (mkj != null) f.setModeKunciJuara(ModeKunciJuara.valueOf(mkj));
        f.setAmbangKunciJuara(rs.getDouble("ambang_kunci_juara"));
        f.setMaksMatchKunci(rs.getInt("maks_match_kunci"));
        String mr = rs.getString("mode_reseed");
        if (mr != null) f.setModeReseed(ModeReseed.valueOf(mr));
        f.setDurasiMenit(rs.getInt("durasi_menit"));
        f.setAturanTambahan(rs.getString("aturan_tambahan"));
        return f;
    }
}

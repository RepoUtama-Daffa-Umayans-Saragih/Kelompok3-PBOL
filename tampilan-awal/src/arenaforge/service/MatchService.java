package arenaforge.service;

import arenaforge.dao.PertandinganDAO;
import arenaforge.dao.PesertaDAO;
import arenaforge.dao.TurnamenDAO;
import arenaforge.model.AturanEliminasi;
import arenaforge.model.AturanTurnamenException;
import arenaforge.model.BarisKlasemen;
import arenaforge.model.FaseTurnamen;
import arenaforge.model.Hasil;
import arenaforge.model.HasilPesertaMatch;
import arenaforge.model.Pertandingan;
import arenaforge.model.PesertaTurnamen;
import arenaforge.model.StatusMatch;
import arenaforge.model.StatusPeserta;
import arenaforge.model.StatusTurnamen;
import arenaforge.model.TipeFase;
import arenaforge.model.Turnamen;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Mengelola penyimpanan hasil pertandingan, validasi skor polimorfik,
 * perambatan Bracket / GSL / Gauntlet / Bracket Reset,
 * update status Swiss 3W/3L, serta penguncian Juara Instan (Champion Rush / Smash Rule / Checkmate).
 */
public class MatchService {
    private final PertandinganDAO pertandinganDAO = new PertandinganDAO();
    private final PesertaDAO pesertaDAO = new PesertaDAO();
    private final TurnamenDAO turnamenDAO = new TurnamenDAO();

    public void simpanHasil(Turnamen turnamen, FaseTurnamen fase, Pertandingan match)
            throws AturanTurnamenException, SQLException {
        if (turnamen == null || fase == null || match == null) {
            throw new AturanTurnamenException("Data turnamen, fase, atau pertandingan tidak lengkap.");
        }
        if (isBracketType(fase.getTipeFase())) {
            periksaAnakKnockoutBelumSelesai(turnamen, match);
        }

        // Snapshot kelayakan Kunci Juara SEBELUM match saat ini dihitung
        Integer eligibleWinnerCandidateId = cekKandidatKunciJuaraSebelumMatch(turnamen, fase, match);

        fase.getAturanSkor().validasiDanHitung(match, fase);
        pertandinganDAO.saveHasilPertandingan(match);

        if (isBracketType(fase.getTipeFase())) {
            prosesPropagasiBracket(turnamen, fase, match);
        } else if (fase.getTipeFase() == TipeFase.SWISS && fase.getAturanEliminasi() == AturanEliminasi.SWISS_3W_3L) {
            perbaruiStatusSwiss3W3L(turnamen, fase);
        } else if (fase.isMatchPointMode() && eligibleWinnerCandidateId != null) {
            HasilPesertaMatch winner = match.getPemenang();
            if (winner != null && Integer.valueOf(eligibleWinnerCandidateId).equals(winner.getPesertaId())
                    && turnamen.getSistemTurnamen().getFaseBerikutnya(fase) == null) {
                kunciJuaraInstan(turnamen, fase, eligibleWinnerCandidateId);
            }
        }
    }

    public void updateJadwal(Pertandingan match, LocalDateTime waktuBaru) throws AturanTurnamenException, SQLException {
        if (waktuBaru == null) {
            throw new AturanTurnamenException("Waktu jadwal wajib diisi.");
        }
        pertandinganDAO.updateJadwal(match.getId(), waktuBaru);
        match.setJadwalWaktu(waktuBaru);
    }

    private boolean isBracketType(TipeFase tipe) {
        return tipe == TipeFase.KNOCKOUT || tipe == TipeFase.GSL_GROUP || tipe == TipeFase.GAUNTLET;
    }

    private Integer cekKandidatKunciJuaraSebelumMatch(Turnamen turnamen, FaseTurnamen fase, Pertandingan match) {
        if (!fase.isMatchPointMode() || fase.getAmbangKunciJuara() <= 0) {
            return null;
        }
        List<Pertandingan> priorMatches = new ArrayList<>();
        for (Pertandingan m : turnamen.getPertandinganUntukFase(fase.getId())) {
            if (m.getId() != match.getId() && m.isSelesai()) {
                priorMatches.add(m);
            }
        }
        List<BarisKlasemen> rows = new StandingsService()
                .hitungKlasemenKeseluruhan(fase, turnamen.getDaftarPeserta(), priorMatches);
        for (BarisKlasemen b : rows) {
            if (b.getTotalPoin() >= fase.getAmbangKunciJuara()) {
                for (HasilPesertaMatch h : match.getDaftarHasil()) {
                    if (Integer.valueOf(b.getPeserta().getId()).equals(h.getPesertaId())
                            && h.getPeringkatLobby() != null && h.getPeringkatLobby() == 1) {
                        return b.getPeserta().getId();
                    }
                }
            }
        }
        return null;
    }

    private void kunciJuaraInstan(Turnamen turnamen, FaseTurnamen fase, int juaraId) throws SQLException {
        List<Pertandingan> allFase = turnamen.getPertandinganUntukFase(fase.getId());
        List<BarisKlasemen> finalRows = new StandingsService()
                .hitungKlasemenKeseluruhan(fase, turnamen.getDaftarPeserta(), allFase);
        pesertaDAO.updateStatusDanPosisi(juaraId, StatusPeserta.JUARA, 1);
        int pos = 2;
        for (BarisKlasemen b : finalRows) {
            if (b.getPeserta().getId() == juaraId) {
                b.getPeserta().setStatusPeserta(StatusPeserta.JUARA);
                b.getPeserta().setPosisiAkhir(1);
            } else {
                b.getPeserta().setStatusPeserta(StatusPeserta.GUGUR);
                b.getPeserta().setPosisiAkhir(pos);
                pesertaDAO.updateStatusDanPosisi(b.getPeserta().getId(), StatusPeserta.GUGUR, pos);
                pos++;
            }
        }
        turnamen.setStatus(StatusTurnamen.SELESAI);
        turnamenDAO.updateStatusDanFaseAktif(turnamen.getId(), StatusTurnamen.SELESAI, fase.getId());
    }

    public void sinkronStatusSwiss3W3L(Turnamen turnamen, FaseTurnamen fase) throws SQLException {
        if (turnamen != null && fase != null && fase.getAturanEliminasi() == AturanEliminasi.SWISS_3W_3L) {
            perbaruiStatusSwiss3W3L(turnamen, fase);
        }
    }

    private void perbaruiStatusSwiss3W3L(Turnamen turnamen, FaseTurnamen fase) throws SQLException {
        int tw = fase.getTargetMenangLolos() > 0 ? fase.getTargetMenangLolos() : 3;
        int bl = fase.getBatasKalahGugur() > 0 ? fase.getBatasKalahGugur() : 3;
        Map<Integer, Integer> w = new HashMap<>();
        Map<Integer, Integer> l = new HashMap<>();
        for (Pertandingan m : turnamen.getPertandinganUntukFase(fase.getId())) {
            if (!m.isSelesai()) continue;
            for (HasilPesertaMatch h : m.getDaftarHasil()) {
                if (h.getPesertaId() == null) continue;
                if (h.getStatusHasil() == Hasil.MENANG) w.merge(h.getPesertaId(), 1, Integer::sum);
                if (h.getStatusHasil() == Hasil.KALAH) l.merge(h.getPesertaId(), 1, Integer::sum);
            }
        }
        for (PesertaTurnamen p : turnamen.getDaftarPeserta()) {
            int wins = w.getOrDefault(p.getId(), 0);
            int losses = l.getOrDefault(p.getId(), 0);
            if (wins >= tw && p.getStatusPeserta() != StatusPeserta.LOLOS) {
                p.setStatusPeserta(StatusPeserta.LOLOS);
                pesertaDAO.updateStatusDanPosisi(p.getId(), StatusPeserta.LOLOS, null);
            } else if (losses >= bl && p.getStatusPeserta() != StatusPeserta.GUGUR) {
                p.setStatusPeserta(StatusPeserta.GUGUR);
                pesertaDAO.updateStatusDanPosisi(p.getId(), StatusPeserta.GUGUR, null);
            }
        }
    }

    private void periksaAnakKnockoutBelumSelesai(Turnamen turnamen, Pertandingan match) throws AturanTurnamenException {
        for (Pertandingan other : turnamen.getDaftarPertandingan()) {
            if (match.getNextWinMatchId() != null && other.getId() == match.getNextWinMatchId() && other.isSelesai()) {
                throw new AturanTurnamenException("Pertandingan tujuan pemenang (" + other.getKodeMatch()
                        + ") sudah selesai, skor tidak dapat diubah.");
            }
            if (match.getNextLoseMatchId() != null && other.getId() == match.getNextLoseMatchId() && other.isSelesai()
                    && !"GF-RESET".equalsIgnoreCase(other.getKodeMatch())) {
                throw new AturanTurnamenException("Pertandingan tujuan lower bracket (" + other.getKodeMatch()
                        + ") sudah selesai, skor tidak dapat diubah.");
            }
        }
    }

    private void prosesPropagasiBracket(Turnamen turnamen, FaseTurnamen fase, Pertandingan match) throws SQLException {
        HasilPesertaMatch winner = match.getPemenang();
        HasilPesertaMatch loser = match.getKalah();
        boolean faseTerakhir = turnamen.getSistemTurnamen() == null
                || turnamen.getSistemTurnamen().getFaseBerikutnya(fase) == null;

        // Kasus GSL Group Stage: Pemenang WIN (Seed 1) dan DEC (Seed 2) berstatus LOLOS tanpa menutup fase sebelum semua grup selesai
        if (fase.getTipeFase() == TipeFase.GSL_GROUP && match.getNextWinMatchId() == null) {
            if (winner != null && winner.getPesertaId() != null) {
                pesertaDAO.updateStatusDanPosisi(winner.getPesertaId(), StatusPeserta.LOLOS, null);
                sinkronMemoriStatus(turnamen, winner.getPesertaId(), StatusPeserta.LOLOS, null);
            }
            if (loser != null && loser.getPesertaId() != null) {
                if (match.getNextLoseMatchId() != null) {
                    pertandinganDAO.assignPesertaToSlot(match.getNextLoseMatchId(), match.getNextLoseSlot(), loser.getPesertaId());
                    sinkronMemoriSlot(turnamen, match.getNextLoseMatchId(), match.getNextLoseSlot(),
                            loser.getPesertaId(), loser.getNamaTampilan());
                } else {
                    pesertaDAO.updateStatusDanPosisi(loser.getPesertaId(), StatusPeserta.GUGUR, null);
                    sinkronMemoriStatus(turnamen, loser.getPesertaId(), StatusPeserta.GUGUR, null);
                }
            }
            return;
        }

        // Kasus Double Elimination + Bracket Reset: GF Set 1
        if ("GF".equalsIgnoreCase(match.getKodeMatch()) && match.getNextLoseMatchId() != null
                && winner != null && winner.getPesertaId() != null && loser != null && loser.getPesertaId() != null) {
            if (winner.getSlotKe() == 1) {
                // Juara Upper langsung menang GF Set 1 => Tidak perlu Bracket Reset!
                Pertandingan resetMatch = cariById(turnamen, match.getNextLoseMatchId());
                if (resetMatch != null) {
                    resetMatch.setStatusMatch(StatusMatch.SELESAI);
                    resetMatch.setCatatanHasil("Reset Tidak Diperlukan");
                    pertandinganDAO.saveHasilPertandingan(resetMatch);
                }
                StatusPeserta statusJuara = faseTerakhir ? StatusPeserta.JUARA : StatusPeserta.LOLOS;
                pesertaDAO.updateStatusDanPosisi(winner.getPesertaId(), statusJuara, 1);
                sinkronMemoriStatus(turnamen, winner.getPesertaId(), statusJuara, 1);
                pesertaDAO.updateStatusDanPosisi(loser.getPesertaId(), StatusPeserta.GUGUR, 2);
                sinkronMemoriStatus(turnamen, loser.getPesertaId(), StatusPeserta.GUGUR, 2);
                if (faseTerakhir) {
                    turnamen.setStatus(StatusTurnamen.SELESAI);
                    turnamenDAO.updateStatusDanFaseAktif(turnamen.getId(), StatusTurnamen.SELESAI, match.getFaseSistemId());
                }
                return;
            } else {
                // Juara Lower menang GF Set 1 => Picu GF-RESET! Slot 1 = Juara Upper (loser GF1), Slot 2 = Juara Lower (winner GF1)
                pertandinganDAO.assignPesertaToSlot(match.getNextLoseMatchId(), 1, loser.getPesertaId());
                pertandinganDAO.assignPesertaToSlot(match.getNextLoseMatchId(), 2, winner.getPesertaId());
                sinkronMemoriSlot(turnamen, match.getNextLoseMatchId(), 1, loser.getPesertaId(), loser.getNamaTampilan());
                sinkronMemoriSlot(turnamen, match.getNextLoseMatchId(), 2, winner.getPesertaId(), winner.getNamaTampilan());
                pesertaDAO.updateStatusDanPosisi(loser.getPesertaId(), StatusPeserta.LOWER, null);
                pesertaDAO.updateStatusDanPosisi(winner.getPesertaId(), StatusPeserta.LOWER, null);
                sinkronMemoriStatus(turnamen, loser.getPesertaId(), StatusPeserta.LOWER, null);
                sinkronMemoriStatus(turnamen, winner.getPesertaId(), StatusPeserta.LOWER, null);
                return;
            }
        }

        if (winner != null && winner.getPesertaId() != null) {
            if (match.getNextWinMatchId() != null) {
                pertandinganDAO.assignPesertaToSlot(match.getNextWinMatchId(), match.getNextWinSlot(), winner.getPesertaId());
                sinkronMemoriSlot(turnamen, match.getNextWinMatchId(), match.getNextWinSlot(),
                        winner.getPesertaId(), winner.getNamaTampilan());
                if ("LOWER".equals(match.getKodeGrupAtauLobby())) {
                    pesertaDAO.updateStatusDanPosisi(winner.getPesertaId(), StatusPeserta.LOWER, null);
                    sinkronMemoriStatus(turnamen, winner.getPesertaId(), StatusPeserta.LOWER, null);
                } else if ("UPPER".equals(match.getKodeGrupAtauLobby())) {
                    pesertaDAO.updateStatusDanPosisi(winner.getPesertaId(), StatusPeserta.UPPER, null);
                    sinkronMemoriStatus(turnamen, winner.getPesertaId(), StatusPeserta.UPPER, null);
                }
            } else {
                StatusPeserta statusJuara = faseTerakhir ? StatusPeserta.JUARA : StatusPeserta.LOLOS;
                pesertaDAO.updateStatusDanPosisi(winner.getPesertaId(), statusJuara, 1);
                sinkronMemoriStatus(turnamen, winner.getPesertaId(), statusJuara, 1);
                if (loser != null && loser.getPesertaId() != null) {
                    pesertaDAO.updateStatusDanPosisi(loser.getPesertaId(), StatusPeserta.GUGUR, 2);
                    sinkronMemoriStatus(turnamen, loser.getPesertaId(), StatusPeserta.GUGUR, 2);
                }
                if (faseTerakhir) {
                    turnamen.setStatus(StatusTurnamen.SELESAI);
                    turnamenDAO.updateStatusDanFaseAktif(turnamen.getId(), StatusTurnamen.SELESAI, match.getFaseSistemId());
                }
                return;
            }
        }

        if (loser != null && loser.getPesertaId() != null) {
            if (match.getNextLoseMatchId() != null) {
                pertandinganDAO.assignPesertaToSlot(match.getNextLoseMatchId(), match.getNextLoseSlot(), loser.getPesertaId());
                sinkronMemoriSlot(turnamen, match.getNextLoseMatchId(), match.getNextLoseSlot(),
                        loser.getPesertaId(), loser.getNamaTampilan());
                pesertaDAO.updateStatusDanPosisi(loser.getPesertaId(), StatusPeserta.LOWER, null);
                sinkronMemoriStatus(turnamen, loser.getPesertaId(), StatusPeserta.LOWER, null);
                Pertandingan dropTarget = cariById(turnamen, match.getNextLoseMatchId());
                cekDanPropagasiBye(turnamen, dropTarget, loser.getPesertaId(), loser.getNamaTampilan(), match.getNextLoseSlot());
            } else {
                pesertaDAO.updateStatusDanPosisi(loser.getPesertaId(), StatusPeserta.GUGUR, null);
                sinkronMemoriStatus(turnamen, loser.getPesertaId(), StatusPeserta.GUGUR, null);
            }
        }
    }

    private void cekDanPropagasiBye(
            Turnamen turnamen, Pertandingan targetMatch, int pesertaId, String namaPeserta, int slotTerisi) throws SQLException {
        if (targetMatch == null || targetMatch.isSelesai()) {
            return;
        }
        int slotLawan = slotTerisi == 1 ? 2 : 1;
        HasilPesertaMatch sTerisi = targetMatch.getSlot(slotTerisi);
        HasilPesertaMatch sLawan = targetMatch.getSlot(slotLawan);
        if (sTerisi == null || sLawan == null || sLawan.getPesertaId() != null) {
            return;
        }
        if (!"BYE".equalsIgnoreCase(sLawan.getPlaceholderTeks())) {
            return;
        }
        sTerisi.setStatusHasil(Hasil.MENANG);
        sTerisi.setPoinDiperoleh(1.0);
        sLawan.setStatusHasil(Hasil.KALAH);
        sLawan.setPoinDiperoleh(0.0);
        targetMatch.setStatusMatch(StatusMatch.SELESAI);
        targetMatch.setCatatanHasil("Auto-BYE Lower Bracket");
        pertandinganDAO.saveHasilPertandingan(targetMatch);

        if (targetMatch.getNextWinMatchId() != null) {
            pertandinganDAO.assignPesertaToSlot(targetMatch.getNextWinMatchId(), targetMatch.getNextWinSlot(), pesertaId);
            sinkronMemoriSlot(turnamen, targetMatch.getNextWinMatchId(), targetMatch.getNextWinSlot(), pesertaId, namaPeserta);
            Pertandingan nextTarget = cariById(turnamen, targetMatch.getNextWinMatchId());
            cekDanPropagasiBye(turnamen, nextTarget, pesertaId, namaPeserta, targetMatch.getNextWinSlot());
        }
    }

    private void sinkronMemoriSlot(Turnamen turnamen, int matchId, int slotKe, Integer pesertaId, String nama) {
        Pertandingan target = cariById(turnamen, matchId);
        if (target == null) {
            return;
        }
        HasilPesertaMatch slot = target.getSlot(slotKe);
        if (slot != null) {
            slot.setPesertaId(pesertaId);
            slot.setNamaPeserta(nama);
        }
        if (target.isSiapDimainkan() && target.getStatusMatch() == StatusMatch.MENUNGGU) {
            target.setStatusMatch(StatusMatch.SIAP);
        }
    }

    private void sinkronMemoriStatus(Turnamen turnamen, int pesertaId, StatusPeserta status, Integer pos) {
        for (PesertaTurnamen p : turnamen.getDaftarPeserta()) {
            if (p.getId() == pesertaId) {
                p.setStatusPeserta(status);
                if (pos != null) {
                    p.setPosisiAkhir(pos);
                }
                break;
            }
        }
    }

    private Pertandingan cariById(Turnamen turnamen, int id) {
        for (Pertandingan m : turnamen.getDaftarPertandingan()) {
            if (m.getId() == id) return m;
        }
        return null;
    }
}

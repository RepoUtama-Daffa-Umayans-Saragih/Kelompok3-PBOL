package arenaforge.service;

import arenaforge.dao.PertandinganDAO;
import arenaforge.dao.PesertaDAO;
import arenaforge.dao.TurnamenDAO;
import arenaforge.model.AturanEliminasi;
import arenaforge.model.AturanTurnamenException;
import arenaforge.model.BarisKlasemen;
import arenaforge.model.FaseTurnamen;
import arenaforge.model.ModeKunciJuara;
import arenaforge.model.ModeReseed;
import arenaforge.model.Pertandingan;
import arenaforge.model.PesertaTurnamen;
import arenaforge.model.StatusPeserta;
import arenaforge.model.StatusTurnamen;
import arenaforge.model.TipeFase;
import arenaforge.model.Turnamen;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Mengatur transisi antar fase turnamen (Fase N -> Fase N+1), konversi Headstart Points (Point Rush),
 * serta penobatan juara pada fase akhir.
 */
public class StageTransitionService {
    private static final double[] HEADSTART_POINTS = {10, 7, 5, 3, 2, 1};

    private final StandingsService standingsService = new StandingsService();
    private final PertandinganDAO pertandinganDAO = new PertandinganDAO();
    private final PesertaDAO pesertaDAO = new PesertaDAO();
    private final TurnamenDAO turnamenDAO = new TurnamenDAO();

    public boolean isFaseSiapTransisi(Turnamen turnamen, FaseTurnamen fase) {
        if (turnamen == null || fase == null || turnamen.getStatus() != StatusTurnamen.BERLANGSUNG) {
            return false;
        }
        FaseTurnamen aktif = turnamen.getFaseAktif();
        if (aktif == null || aktif.getId() != fase.getId()) {
            return false;
        }
        List<Pertandingan> matches = turnamen.getPertandinganUntukFase(fase.getId());
        if (matches.isEmpty()) {
            return false;
        }
        if (fase.getTipeFase() == TipeFase.ARENA_TIMED) {
            return matches.stream().anyMatch(Pertandingan::isSelesai)
                    && matches.stream().allMatch(Pertandingan::isSelesai);
        }
        for (Pertandingan m : matches) {
            if (!m.isSelesai()) {
                return false;
            }
        }
        if (fase.getTipeFase() == TipeFase.SWISS) {
            int maxRonde = matches.stream().mapToInt(Pertandingan::getRondeKe).max().orElse(0);
            if (fase.getAturanEliminasi() == AturanEliminasi.SWISS_3W_3L) {
                boolean masihAktif = turnamen.getDaftarPeserta().stream()
                        .anyMatch(p -> p.getStatusPeserta() == StatusPeserta.AKTIF);
                return !masihAktif || maxRonde >= fase.getJumlahRonde();
            }
            return maxRonde >= fase.getJumlahRonde();
        }
        if (fase.getTipeFase() == TipeFase.LOBBY_POINTS && fase.getModeReseed() == ModeReseed.SNAKE_RESEED) {
            int maxRonde = matches.stream().mapToInt(Pertandingan::getRondeKe).max().orElse(0);
            return maxRonde >= fase.getJumlahRonde();
        }
        return true;
    }

    public String lanjutKeFaseBerikutnya(Turnamen turnamen, FaseTurnamen faseSekarang)
            throws AturanTurnamenException, SQLException {
        if (!isFaseSiapTransisi(turnamen, faseSekarang)) {
            throw new AturanTurnamenException("Semua pertandingan pada fase \"" + faseSekarang.getNamaFase()
                    + "\" harus selesai terlebih dahulu.");
        }

        List<Pertandingan> matchesFase = turnamen.getPertandinganUntukFase(faseSekarang.getId());
        FaseTurnamen faseBerikutnya = turnamen.getSistemTurnamen().getFaseBerikutnya(faseSekarang);

        if (faseBerikutnya == null) {
            return selesaikanTurnamenDariFase(turnamen, faseSekarang, matchesFase);
        }

        List<PesertaTurnamen> kandidat = new ArrayList<>();
        for (PesertaTurnamen p : turnamen.getDaftarPeserta()) {
            if (p.getStatusPeserta() != StatusPeserta.GUGUR) {
                kandidat.add(p);
            }
        }
        List<PesertaTurnamen> lolos = standingsService.pilihPesertaLolos(turnamen, faseSekarang, kandidat, matchesFase);
        if (lolos.size() < 2) {
            throw new AturanTurnamenException("Minimal 2 peserta lolos dibutuhkan untuk melanjutkan ke fase berikutnya.");
        }

        // Konversi Poin Headstart jika fase sekarang adalah Point Rush / PMSL Super Weekend
        Map<Integer, Double> headstartMap = new HashMap<>();
        if (faseSekarang.getModeKunciJuara() == ModeKunciJuara.POINT_RUSH_HEADSTART) {
            for (int i = 0; i < lolos.size(); i++) {
                double bonus = i < HEADSTART_POINTS.length ? HEADSTART_POINTS[i] : 0.0;
                headstartMap.put(lolos.get(i).getId(), bonus);
            }
        }

        Set<Integer> lolosIds = new HashSet<>();
        for (PesertaTurnamen p : lolos) {
            lolosIds.add(p.getId());
        }

        boolean nextDoubleElim = faseBerikutnya.getTipeFase() == TipeFase.KNOCKOUT
                && (faseBerikutnya.getAturanEliminasi() == AturanEliminasi.GUGUR_2X
                || faseBerikutnya.getAturanEliminasi() == AturanEliminasi.GUGUR_2X_RESET
                || faseBerikutnya.getAturanEliminasi() == AturanEliminasi.HYBRID_PLAYOFF);

        for (PesertaTurnamen p : kandidat) {
            if (lolosIds.contains(p.getId())) {
                StatusPeserta st = nextDoubleElim ? StatusPeserta.UPPER : StatusPeserta.AKTIF;
                p.setStatusPeserta(st);
                pesertaDAO.updateStatusDanPosisi(p.getId(), st, null);
                double hs = headstartMap.getOrDefault(p.getId(), 0.0);
                p.setPoinHeadstart(hs);
                pesertaDAO.updateHeadstart(p.getId(), hs);
            } else {
                p.setStatusPeserta(StatusPeserta.GUGUR);
                pesertaDAO.updateStatusDanPosisi(p.getId(), StatusPeserta.GUGUR, null);
            }
        }

        pertandinganDAO.deleteByTurnamenAndFase(turnamen.getId(), faseBerikutnya.getId());

        StageEngine engine = StageEngineFactory.dariTipe(faseBerikutnya.getTipeFase());
        List<Pertandingan> nextMatches = engine.generateMatches(turnamen, faseBerikutnya, lolos, LocalDateTime.now().plusHours(4));
        pertandinganDAO.insertPertandinganBatch(nextMatches);
        for (PesertaTurnamen p : lolos) {
            pesertaDAO.updateGrupDanSeed(p.getId(), p.getGrupAwal(), p.getSeedNomor());
        }
        turnamen.setFaseAktifId(faseBerikutnya.getId());
        turnamenDAO.updateStatusDanFaseAktif(turnamen.getId(), StatusTurnamen.BERLANGSUNG, faseBerikutnya.getId());

        return lolos.size() + " peserta lolos ke fase \"" + faseBerikutnya.getNamaFase() + "\"!"
                + (headstartMap.isEmpty() ? "" : " (Headstart Points Point Rush telah diterapkan)");
    }

    private String selesaikanTurnamenDariFase(
            Turnamen turnamen, FaseTurnamen faseAkhir, List<Pertandingan> matchesFase) throws SQLException {
        if (faseAkhir.getTipeFase() != TipeFase.KNOCKOUT && faseAkhir.getTipeFase() != TipeFase.GAUNTLET) {
            List<BarisKlasemen> finalStandings = standingsService.hitungKlasemenKeseluruhan(
                    faseAkhir, turnamen.getDaftarPeserta(), matchesFase);
            for (int i = 0; i < finalStandings.size(); i++) {
                PesertaTurnamen p = finalStandings.get(i).getPeserta();
                int pos = i + 1;
                StatusPeserta st = pos == 1 ? StatusPeserta.JUARA : StatusPeserta.GUGUR;
                p.setStatusPeserta(st);
                p.setPosisiAkhir(pos);
                pesertaDAO.updateStatusDanPosisi(p.getId(), st, pos);
            }
        }
        turnamen.setStatus(StatusTurnamen.SELESAI);
        turnamenDAO.updateStatusDanFaseAktif(turnamen.getId(), StatusTurnamen.SELESAI, faseAkhir.getId());
        PesertaTurnamen juara = turnamen.getJuara();
        return juara != null
                ? "Turnamen selesai! Juara: " + juara.getNamaTampilan()
                : "Turnamen telah diselesaikan.";
    }
}

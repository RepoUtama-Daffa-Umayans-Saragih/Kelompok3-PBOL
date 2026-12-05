package arenaforge.sim;

import arenaforge.dao.GameDAO;
import arenaforge.dao.PertandinganDAO;
import arenaforge.dao.SistemTurnamenDAO;
import arenaforge.dao.TeamDAO;
import arenaforge.dao.TurnamenDAO;
import arenaforge.dao.UserDAO;
import arenaforge.model.AturanEliminasi;
import arenaforge.model.AturanPoinPeringkat;
import arenaforge.model.AturanTurnamenException;
import arenaforge.model.FaseTurnamen;
import arenaforge.model.GameProfile;
import arenaforge.model.GameRole;
import arenaforge.model.HasilPesertaMatch;
import arenaforge.model.KategoriSistem;
import arenaforge.model.ModeKunciJuara;
import arenaforge.model.ModeReseed;
import arenaforge.model.Pertandingan;
import arenaforge.model.PesertaTurnamen;
import arenaforge.model.RoleAkun;
import arenaforge.model.SistemTurnamen;
import arenaforge.model.StatusMatch;
import arenaforge.model.StatusPeserta;
import arenaforge.model.StatusTurnamen;
import arenaforge.model.Team;
import arenaforge.model.TeamMember;
import arenaforge.model.TipeFase;
import arenaforge.model.TipeSkor;
import arenaforge.model.Turnamen;
import arenaforge.model.UserAccount;
import arenaforge.model.skor.SkorBattleRoyale;
import arenaforge.service.ArenaTimedEngine;
import arenaforge.service.AuthService;
import arenaforge.service.LobbyPointsEngine;
import arenaforge.service.MatchService;
import arenaforge.service.StageTransitionService;
import arenaforge.service.SwissPairingService;
import arenaforge.service.TournamentService;
import arenaforge.service.TournamentService.UserBannerInfo;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Simulasi End-to-End Idempoten di MariaDB menggunakan Services & DAOs resmi ArenaForge.
 * Membuat akun user1..user72, tim valid sesuai role game, 3 sistem kustom baru, dan
 * 15 turnamen lintas seluruh 6 cabang game (8 SELESAI, 5 BERLANGSUNG, 2 PENDAFTARAN).
 */
public final class DeepSimulationRunner {
    private static final String SIM_PREFIX = "[SIM]";
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM HH:mm");

    private final AuthService authService = new AuthService();
    private final UserDAO userDAO = new UserDAO();
    private final GameDAO gameDAO = new GameDAO();
    private final SistemTurnamenDAO sistemDAO = new SistemTurnamenDAO();
    private final TeamDAO teamDAO = new TeamDAO();
    private final TurnamenDAO turnamenDAO = new TurnamenDAO();
    private final PertandinganDAO pertandinganDAO = new PertandinganDAO();
    private final TournamentService tournamentService = new TournamentService();
    private final MatchService matchService = new MatchService();
    private final StageTransitionService transitionService = new StageTransitionService();
    private final LobbyPointsEngine lobbyEngine = new LobbyPointsEngine();
    private final SwissPairingService swissEngine = new SwissPairingService();
    private final ArenaTimedEngine arenaEngine = new ArenaTimedEngine();

    public static void main(String[] args) throws Exception {
        new DeepSimulationRunner().run();
    }

    public void run() throws Exception {
        System.out.println("=== ARENAFORGE DEEP END-TO-END SIMULATION ===");
        cleanSimEntities();

        UserAccount admin = authService.login("admin", "admin".toCharArray(), RoleAkun.PANITIA);
        if (admin == null) {
            throw new IllegalStateException("Akun panitia default admin/admin tidak ditemukan.");
        }

        List<UserAccount> simUsers = ensureUsers1To72();
        UserAccount user1 = authService.login("user1", "user1".toCharArray(), RoleAkun.USER);
        if (user1 == null || user1.getId() != simUsers.get(0).getId()) {
            throw new IllegalStateException("Login user1/user1 gagal diverifikasi.");
        }
        System.out.println("[OK] Akun simUsers: " + simUsers.size() + " aktif (user1 id=" + user1.getId() + ", admin id=" + admin.getId() + ")");

        Map<String, GameProfile> games = muatGamesMap();
        List<Team> mlbbTeams = createTeamsForGame(games.get("MLBB"), "Vanguard", "ML", 8, 5, 1, simUsers);
        List<Team> ffTeams = createTeamsForGame(games.get("FF"), "Blaze FF", "FF", 18, 4, 0, simUsers);
        List<Team> pubgTeams = createTeamsForGame(games.get("PUBGM"), "Obsidian", "PG", 16, 4, 0, simUsers);
        List<Team> efCoopTeams = createTeamsForGame(games.get("EFOOTBALL"), "Coop Duo", "EF", 8, 2, 0, simUsers);
        List<Team> caturTeams = createTeamsForGame(games.get("CATUR"), "Olympiad", "CH", 6, 4, 1, simUsers);
        System.out.println("[OK] Tim role-valid [SIM]: MLBB=" + mlbbTeams.size()
                + ", FF=" + ffTeams.size() + ", PUBGM=" + pubgTeams.size()
                + ", eFootball-2v2=" + efCoopTeams.size() + ", Catur-4P=" + caturTeams.size());

        CustomSystems custom = createCustomSystems(games, admin);
        games = muatGamesMap();
        Map<Integer, SistemTurnamen> bySisId = indexSystems(games);
        System.out.println("[OK] 3 Sistem kustom [SIM] tersimpan: "
                + custom.mlbbReset.getId() + ", " + custom.mcggCheckmate.getId() + ", " + custom.efootballGsl.getId());

        List<Turnamen> allSimTournaments = new ArrayList<>();
        // 6 SELESAI
        allSimTournaments.add(runT1MlbbDeReset(games.get("MLBB"), custom.mlbbReset, mlbbTeams.subList(0, 6), admin));
        allSimTournaments.add(runT2FfChampionRush(games.get("FF"), bySisId.get(10), ffTeams, admin));
        allSimTournaments.add(runT3PubgmSuperTiebreak(games.get("PUBGM"), bySisId.get(15), pubgTeams, admin));
        allSimTournaments.add(runT4McggCheckmate20(games.get("MCGG"), custom.mcggCheckmate, simUsers.subList(0, 16), admin));
        allSimTournaments.add(runT5CaturSwiss15P(games.get("CATUR"), bySisId.get(25), simUsers.subList(0, 15), admin));
        allSimTournaments.add(runT6EfootballGsl2Leg(games.get("EFOOTBALL"), custom.efootballGsl, simUsers.subList(0, 8), admin));

        // 5 BERLANGSUNG
        allSimTournaments.add(runT7MlbbHybridLive(games.get("MLBB"), bySisId.get(3), mlbbTeams, admin));
        allSimTournaments.add(runT8FfClashSquadLive(games.get("FF"), bySisId.get(11), ffTeams.subList(0, 8), admin));
        allSimTournaments.add(runT9CaturTimedArenaLive(games.get("CATUR"), bySisId.get(29), simUsers.subList(0, 8), admin));
        allSimTournaments.add(runT10Efootball2v2Live(games.get("EFOOTBALL"), bySisId.get(35), efCoopTeams, admin));
        allSimTournaments.add(runT11McggDirectLobbyLive(games.get("MCGG"), bySisId.get(21), simUsers.subList(0, 8), admin));

        // 2 PENDAFTARAN
        allSimTournaments.add(runT12MlbbGslOpen(games.get("MLBB"), bySisId.get(5), mlbbTeams.subList(0, 4), admin));
        allSimTournaments.add(runT13CaturArmageddonOpen(games.get("CATUR"), bySisId.get(26), simUsers.subList(1, 5), admin));

        // #14 (SELESAI #7): Pembuktian Catur Knockout BO3 + Partai Armageddon (0.5-0.5 -> Hitam Menang)
        allSimTournaments.add(runT14CaturArmageddonMasters(games.get("CATUR"), bySisId.get(26), simUsers.subList(0, 4), admin));

        // #15 (SELESAI #8): FIDE Team Chess Olympiad 4 Papan Beregu (Match Points 2-1-0 + Board Pts total = 4.0)
        allSimTournaments.add(runT15CaturTeamOlympiad(games.get("CATUR"), bySisId.get(30), caturTeams, admin));

        verifyEndToEndState(allSimTournaments, user1, games);
    }

    private void cleanSimEntities() throws SQLException {
        for (Turnamen t : turnamenDAO.findAll()) {
            if (t.getNamaTurnamen() != null && t.getNamaTurnamen().startsWith(SIM_PREFIX)) {
                turnamenDAO.deleteTurnamen(t.getId());
            }
        }
        for (GameProfile g : gameDAO.findAllLengkap()) {
            for (SistemTurnamen s : g.getDaftarSistem()) {
                if (!s.isBawaan() && s.getNamaSistem() != null && s.getNamaSistem().startsWith(SIM_PREFIX)) {
                    sistemDAO.deleteSistem(s.getId());
                }
            }
        }
        for (Team team : teamDAO.findAll()) {
            if (team.getNamaTim() != null && team.getNamaTim().startsWith(SIM_PREFIX)) {
                teamDAO.deleteTeam(team.getId());
            }
        }
    }

    private List<UserAccount> ensureUsers1To72() throws Exception {
        List<UserAccount> list = new ArrayList<>(72);
        for (int i = 1; i <= 72; i++) {
            String uname = "user" + i;
            UserDAO.AuthRecord rec = userDAO.findAuthByUsername(uname);
            UserAccount acc;
            if (rec == null) {
                acc = authService.registerPlayer(uname, uname, "Sim Pro #" + i);
            } else {
                acc = rec.account();
            }
            int elo = (i == 1) ? 1785 : 1320 + ((i * 73) % 580);
            userDAO.updateElo(acc.getId(), elo);
            acc.setEloRating(elo);
            list.add(acc);
        }
        return list;
    }

    private List<Team> createTeamsForGame(
            GameProfile game,
            String baseName,
            String tagPrefix,
            int count,
            int intiCount,
            int cadCount,
            List<UserAccount> pool) throws Exception {
        List<Team> teams = new ArrayList<>(count);
        List<GameRole> roles = game.getDaftarRole();
        int step = intiCount + cadCount;
        for (int idx = 0; idx < count; idx++) {
            Team team = new Team();
            team.setGameId(game.getId());
            team.setNamaGame(game.getNamaGame());
            String nama = idx == 0
                    ? SIM_PREFIX + " " + baseName + " Alpha"
                    : SIM_PREFIX + " " + baseName + " #" + (idx + 1);
            team.setNamaTim(nama);
            team.setTagTim(String.format(Locale.ROOT, "%s%02d", tagPrefix, idx + 1));

            int start = (idx * step) % pool.size();
            UserAccount kapten = pool.get(start);
            team.setKaptenUserId(kapten.getId());
            for (int m = 0; m < step; m++) {
                UserAccount player = pool.get((start + m) % pool.size());
                GameRole role = roles.get(m % roles.size());
                boolean cad = m >= intiCount;
                team.getRoster().add(new TeamMember(0, 0, player.getId(),
                        player.getUsername().toUpperCase(Locale.ROOT) + "_" + tagPrefix,
                        role.getId(), role.getNamaRole(), cad));
            }
            teams.add(teamDAO.insertTeamWithMembers(team));
        }
        return teams;
    }

    private record CustomSystems(SistemTurnamen mlbbReset, SistemTurnamen mcggCheckmate, SistemTurnamen efootballGsl) {
    }

    private CustomSystems createCustomSystems(Map<String, GameProfile> games, UserAccount admin) throws SQLException {
        // 1. MLBB Double Elim 6-Tim + Bracket Reset
        SistemTurnamen mlbb = new SistemTurnamen();
        mlbb.setGameId(games.get("MLBB").getId());
        mlbb.setNamaSistem(SIM_PREFIX + " MLBB Double Elim 6T + Bracket Reset");
        mlbb.setDeskripsi("Simulasi Double Elimination 6 Tim (Auto-BYE + Bracket Reset GF Set 2).");
        mlbb.setDibuatOleh(admin.getId());
        mlbb.setBawaan(false);
        mlbb.setKategoriSistem(KategoriSistem.KOMUNITAS);
        mlbb.setAturanKhususRingkas("Bracket Reset jika Juara Lower menang GF1");
        FaseTurnamen mf = new FaseTurnamen();
        mf.setUrutanFase(1);
        mf.setNamaFase("Double Elim Playoff 6T");
        mf.setTipeFase(TipeFase.KNOCKOUT);
        mf.setTipeSkor(TipeSkor.SKOR_BO);
        mf.setKapasitasFase(6);
        mf.setPesertaPerMatch(2);
        mf.setJumlahGrupAtauPot(1);
        mf.setFormatBoAtauRonde("BO3");
        mf.setFormatGrandFinal("BO5");
        mf.setJumlahRonde(1);
        mf.setBatasLolos(1);
        mf.setAturanEliminasi(AturanEliminasi.GUGUR_2X_RESET);
        mf.setAturanTiebreaker("Pemenang Seri BO3/BO5");
        mlbb.setDaftarFase(List.of(mf));
        SistemTurnamen savedMlbb = sistemDAO.insertSistemLengkap(mlbb);

        // 2. MCGG Swiss-Reseed -> Checkmate 20
        SistemTurnamen mcgg = new SistemTurnamen();
        mcgg.setGameId(games.get("MCGG").getId());
        mcgg.setNamaSistem(SIM_PREFIX + " MCGG Swiss-Reseed -> Checkmate 20");
        mcgg.setDeskripsi("Multi-lobby Snake Reseed 16P dilanjutkan Final Lobby Checkmate 20 Poin.");
        mcgg.setDibuatOleh(admin.getId());
        mcgg.setBawaan(false);
        mcgg.setKategoriSistem(KategoriSistem.PRO_RESMI);
        mcgg.setAturanKhususRingkas("Checkmate >= 20 pts + Finis #1");

        FaseTurnamen mcF1 = new FaseTurnamen();
        mcF1.setUrutanFase(1);
        mcF1.setNamaFase("Kualifikasi Snake Reseed 16P");
        mcF1.setTipeFase(TipeFase.LOBBY_POINTS);
        mcF1.setTipeSkor(TipeSkor.SKOR_SOLO_LOBBY);
        mcF1.setKapasitasFase(16);
        mcF1.setPesertaPerMatch(8);
        mcF1.setJumlahGrupAtauPot(2);
        mcF1.setFormatBoAtauRonde("3 Ronde");
        mcF1.setJumlahRonde(3);
        mcF1.setBatasLolos(8);
        mcF1.setModeReseed(ModeReseed.SNAKE_RESEED);
        mcF1.setAturanEliminasi(AturanEliminasi.CUTOFF_KLASEMEN);
        mcF1.setAturanTiebreaker("Total Poin -> #1 -> Top 4 -> Rata2 Rank");
        mcF1.setDaftarPoinPeringkat(soloLobbyTable8P());

        FaseTurnamen mcF2 = new FaseTurnamen();
        mcF2.setUrutanFase(2);
        mcF2.setNamaFase("Grand Final Checkmate 20");
        mcF2.setTipeFase(TipeFase.LOBBY_POINTS);
        mcF2.setTipeSkor(TipeSkor.SKOR_SOLO_LOBBY);
        mcF2.setKapasitasFase(8);
        mcF2.setPesertaPerMatch(8);
        mcF2.setJumlahGrupAtauPot(1);
        mcF2.setFormatBoAtauRonde("Checkmate 20");
        mcF2.setJumlahRonde(6);
        mcF2.setBatasLolos(1);
        mcF2.setModeKunciJuara(ModeKunciJuara.CHECKMATE);
        mcF2.setAmbangKunciJuara(20.0);
        mcF2.setMaksMatchKunci(6);
        mcF2.setAturanEliminasi(AturanEliminasi.CUTOFF_KLASEMEN);
        mcF2.setAturanTiebreaker("Checkmate 20 + Finis #1");
        mcF2.setDaftarPoinPeringkat(soloLobbyTable8P());
        mcgg.setDaftarFase(List.of(mcF1, mcF2));
        SistemTurnamen savedMcgg = sistemDAO.insertSistemLengkap(mcgg);

        // 3. eFootball GSL 8P + KO 2-Leg Agregat
        SistemTurnamen ef = new SistemTurnamen();
        ef.setGameId(games.get("EFOOTBALL").getId());
        ef.setNamaSistem(SIM_PREFIX + " eFootball GSL 8P + KO 2-Leg");
        ef.setDeskripsi("Fase Grup GSL Dual-Tournament 8P lalu Playoff 2-Leg Agregat + Penalti.");
        ef.setDibuatOleh(admin.getId());
        ef.setBawaan(false);
        ef.setKategoriSistem(KategoriSistem.KOMUNITAS);
        ef.setAturanKhususRingkas("GSL wajib pemenang (Penalti jika seri) + Agregat 2-Leg");

        FaseTurnamen efF1 = new FaseTurnamen();
        efF1.setUrutanFase(1);
        efF1.setNamaFase("GSL Group Stage");
        efF1.setTipeFase(TipeFase.GSL_GROUP);
        efF1.setTipeSkor(TipeSkor.SKOR_GOL);
        efF1.setKapasitasFase(8);
        efF1.setPesertaPerMatch(2);
        efF1.setJumlahGrupAtauPot(2);
        efF1.setFormatBoAtauRonde("1 Leg");
        efF1.setJumlahRonde(1);
        efF1.setBatasLolos(4);
        efF1.setAturanEliminasi(AturanEliminasi.GUGUR_2X);
        efF1.setAturanTiebreaker("GSL Winner -> Adu Penalti");

        FaseTurnamen efF2 = new FaseTurnamen();
        efF2.setUrutanFase(2);
        efF2.setNamaFase("Playoff 2-Leg Agregat");
        efF2.setTipeFase(TipeFase.KNOCKOUT);
        efF2.setTipeSkor(TipeSkor.SKOR_GOL);
        efF2.setKapasitasFase(4);
        efF2.setPesertaPerMatch(2);
        efF2.setJumlahGrupAtauPot(1);
        efF2.setFormatBoAtauRonde("2-Leg");
        efF2.setJumlahLeg(2);
        efF2.setJumlahRonde(1);
        efF2.setBatasLolos(1);
        efF2.setAturanEliminasi(AturanEliminasi.GUGUR_1X);
        efF2.setAturanTiebreaker("Agregat Gol -> Adu Penalti");
        ef.setDaftarFase(List.of(efF1, efF2));
        SistemTurnamen savedEf = sistemDAO.insertSistemLengkap(ef);

        return new CustomSystems(savedMlbb, savedMcgg, savedEf);
    }

    private List<AturanPoinPeringkat> soloLobbyTable8P() {
        List<AturanPoinPeringkat> list = new ArrayList<>();
        for (int r = 1; r <= 8; r++) {
            list.add(new AturanPoinPeringkat(r, 9.0 - r, 0.0));
        }
        return list;
    }

    // =========================================================================
    // 6 TURNAMEN SELESAI
    // =========================================================================

    private Turnamen runT1MlbbDeReset(GameProfile game, SistemTurnamen sys, List<Team> teams, UserAccount admin) throws Exception {
        Turnamen t = tournamentService.buatTurnamen(game, sys,
                SIM_PREFIX + " MLBB 6T Double Elim Reset Cup", LocalDate.now().minusDays(6), 6, admin.getId());
        for (Team tm : teams) {
            tournamentService.daftarTimKeTurnamen(t, tm);
        }
        tournamentService.mulaiTurnamen(reload(t.getId()));

        while (true) {
            t = reload(t.getId());
            if (t.getStatus() == StatusTurnamen.SELESAI) {
                break;
            }
            FaseTurnamen fase = t.getFaseAktif();
            Pertandingan next = nextPlayableMatch(t, fase);
            if (next == null) {
                break;
            }
            boolean isBo5 = "GF".equalsIgnoreCase(next.getKodeMatch()) || "GF-RESET".equalsIgnoreCase(next.getKodeMatch());
            int winPts = isBo5 ? 3 : 2;
            int losePts = isBo5 ? 1 : 0;
            if ("GF".equalsIgnoreCase(next.getKodeMatch())) {
                // Juara Lower (slot 2) menang GF Set 1 => Memicu GF-RESET!
                next.getSlot(1).setSkorUtama(losePts);
                next.getSlot(2).setSkorUtama(winPts);
            } else {
                next.getSlot(1).setSkorUtama(winPts);
                next.getSlot(2).setSkorUtama(losePts);
            }
            matchService.simpanHasil(t, fase, next);
        }
        return reload(t.getId());
    }

    private Turnamen runT2FfChampionRush(GameProfile game, SistemTurnamen sys, List<Team> teams, UserAccount admin) throws Exception {
        Turnamen t = tournamentService.buatTurnamen(game, sys,
                SIM_PREFIX + " FFWS Champion Rush Showdown", LocalDate.now().minusDays(5), 18, admin.getId());
        for (Team tm : teams) {
            tournamentService.daftarTimKeTurnamen(t, tm);
        }
        tournamentService.mulaiTurnamen(reload(t.getId()));

        // Fase 1: Knockout 18T -> Top 12
        playLobbyMatchesFixedOrder(t.getId(), 5, 100);
        t = reload(t.getId());
        transitionService.lanjutKeFaseBerikutnya(t, t.getFaseAktif());

        // Fase 2: Point Rush 12T -> Headstart Points (+10..+1)
        playLobbyMatchesFixedOrder(t.getId(), 5, 100);
        t = reload(t.getId());
        transitionService.lanjutKeFaseBerikutnya(t, t.getFaseAktif());

        // Fase 3: Champion Rush 12T (threshold 80 pts + Booyah -> Kunci Juara Instan!)
        t = reload(t.getId());
        FaseTurnamen f3 = t.getFaseAktif();
        List<Pertandingan> mF3 = t.getPertandinganUntukFase(f3.getId());
        for (int idx = 0; idx < mF3.size(); idx++) {
            t = reload(t.getId());
            if (t.getStatus() == StatusTurnamen.SELESAI) {
                break;
            }
            f3 = t.getFaseAktif();
            Pertandingan m = findMatch(t, mF3.get(idx).getId());
            if (m.isSelesai()) {
                continue;
            }
            scoreBattleRoyaleMatch(m, f3, idx, 12);
            matchService.simpanHasil(t, f3, m);
        }
        t = reload(t.getId());
        if (t.getStatus() != StatusTurnamen.SELESAI) {
            transitionService.lanjutKeFaseBerikutnya(t, t.getFaseAktif());
        }
        return reload(t.getId());
    }

    private Turnamen runT3PubgmSuperTiebreak(GameProfile game, SistemTurnamen sys, List<Team> teams, UserAccount admin) throws Exception {
        Turnamen t = tournamentService.buatTurnamen(game, sys,
                SIM_PREFIX + " PUBGM S.U.P.E.R Grand Final 16T", LocalDate.now().minusDays(4), 16, admin.getId());
        for (Team tm : teams) {
            tournamentService.daftarTimKeTurnamen(t, tm);
        }
        tournamentService.mulaiTurnamen(reload(t.getId()));

        t = reload(t.getId());
        FaseTurnamen fase = t.getFaseAktif();
        List<Pertandingan> matches = t.getPertandinganUntukFase(fase.getId());
        // M1..M5: Buat top-2 punya total poin ketat (tiebreak WWCD antara slot 0 & slot 1)
        for (int r = 0; r < matches.size(); r++) {
            t = reload(t.getId());
            Pertandingan m = findMatch(t, matches.get(r).getId());
            List<HasilPesertaMatch> slots = m.getDaftarHasil();
            int n = slots.size();
            for (int i = 0; i < n; i++) {
                int rank;
                int kills;
                if (r < 2) {
                    rank = (i == 0) ? 1 : (i == 1) ? 2 : (i + 1);
                    kills = (i == 0) ? 6 : (i == 1) ? 9 : Math.max(0, 7 - (i % 6));
                } else {
                    rank = (i == 0) ? 2 : (i == 1) ? 1 : (i + 1);
                    kills = (i == 0) ? 8 : (i == 1) ? 5 : Math.max(0, 6 - (i % 5));
                }
                slots.get(i).setPeringkatLobby(rank);
                slots.get(i).setJumlahKill(kills);
            }
            matchService.simpanHasil(t, fase, m);
        }
        t = reload(t.getId());
        transitionService.lanjutKeFaseBerikutnya(t, t.getFaseAktif());
        return reload(t.getId());
    }

    private Turnamen runT4McggCheckmate20(GameProfile game, SistemTurnamen sys, List<UserAccount> players, UserAccount admin) throws Exception {
        Turnamen t = tournamentService.buatTurnamen(game, sys,
                SIM_PREFIX + " MCGG Swiss Reseed Checkmate 20", LocalDate.now().minusDays(3), 16, admin.getId());
        for (UserAccount u : players) {
            tournamentService.daftarSoloKeTurnamen(t, u, "MCGG" + u.getId(), "2026");
        }
        tournamentService.mulaiTurnamen(reload(t.getId()));

        // Fase 1: 3 ronde Snake Reseed
        for (int r = 1; r <= 3; r++) {
            t = reload(t.getId());
            FaseTurnamen f1 = t.getFaseAktif();
            for (Pertandingan m : t.getPertandinganUntukFase(f1.getId())) {
                if (!m.isSelesai()) {
                    scoreSoloLobbyFavoringLowSeed(m, r);
                    matchService.simpanHasil(t, f1, m);
                }
            }
            if (r < 3) {
                t = reload(t.getId());
                List<Pertandingan> next = lobbyEngine.generateNextReseedRound(
                        t, f1, t.getDaftarPeserta(), t.getPertandinganUntukFase(f1.getId()));
                pertandinganDAO.insertPertandinganBatch(next);
            }
        }
        t = reload(t.getId());
        transitionService.lanjutKeFaseBerikutnya(t, t.getFaseAktif());

        // Fase 2: Checkmate 20 (user1 harus konsisten #1/#2 untuk melewati 20 poin lalu finis #1)
        t = reload(t.getId());
        FaseTurnamen f2 = t.getFaseAktif();
        List<Pertandingan> mF2 = t.getPertandinganUntukFase(f2.getId());
        for (int idx = 0; idx < mF2.size(); idx++) {
            t = reload(t.getId());
            if (t.getStatus() == StatusTurnamen.SELESAI) {
                break;
            }
            Pertandingan m = findMatch(t, mF2.get(idx).getId());
            scoreSoloLobbyFavoringParticipant(m, players.get(0).getNamaLengkap(), idx);
            matchService.simpanHasil(t, t.getFaseAktif(), m);
        }
        t = reload(t.getId());
        if (t.getStatus() != StatusTurnamen.SELESAI) {
            transitionService.lanjutKeFaseBerikutnya(t, t.getFaseAktif());
        }
        return reload(t.getId());
    }

    private Turnamen runT5CaturSwiss15P(GameProfile game, SistemTurnamen sys, List<UserAccount> players, UserAccount admin) throws Exception {
        Turnamen t = tournamentService.buatTurnamen(game, sys,
                SIM_PREFIX + " FIDE Catur Swiss Open 15P", LocalDate.now().minusDays(2), 15, admin.getId());
        for (UserAccount u : players) {
            tournamentService.daftarSoloKeTurnamen(t, u);
        }
        tournamentService.mulaiTurnamen(reload(t.getId()));

        for (int r = 1; r <= 5; r++) {
            t = reload(t.getId());
            FaseTurnamen fase = t.getFaseAktif();
            List<Pertandingan> roundMatches = new ArrayList<>();
            for (Pertandingan m : t.getPertandinganUntukFase(fase.getId())) {
                if (m.getRondeKe() == r && !m.isSelesai() && m.isSiapDimainkan()) {
                    roundMatches.add(m);
                }
            }
            for (int idx = 0; idx < roundMatches.size(); idx++) {
                Pertandingan m = roundMatches.get(idx);
                if (idx == roundMatches.size() - 1) {
                    m.getSlot(1).setSkorUtama(0.5);
                    m.getSlot(2).setSkorUtama(0.5);
                } else if (idx % 2 == 0) {
                    m.getSlot(1).setSkorUtama(1.0);
                    m.getSlot(2).setSkorUtama(0.0);
                } else {
                    m.getSlot(1).setSkorUtama(0.0);
                    m.getSlot(2).setSkorUtama(1.0);
                }
                matchService.simpanHasil(t, fase, m);
            }
            if (r < 5) {
                t = reload(t.getId());
                List<Pertandingan> next = swissEngine.generateNextRound(
                        t, t.getFaseAktif(), t.getDaftarPeserta(), t.getPertandinganUntukFase(fase.getId()));
                pertandinganDAO.insertPertandinganBatch(next);
            }
        }
        t = reload(t.getId());
        transitionService.lanjutKeFaseBerikutnya(t, t.getFaseAktif());
        return reload(t.getId());
    }

    private Turnamen runT6EfootballGsl2Leg(GameProfile game, SistemTurnamen sys, List<UserAccount> players, UserAccount admin) throws Exception {
        Turnamen t = tournamentService.buatTurnamen(game, sys,
                SIM_PREFIX + " eFootball GSL + 2-Leg Penalty Cup", LocalDate.now().minusDays(2), 8, admin.getId());
        for (UserAccount u : players) {
            tournamentService.daftarSoloKeTurnamen(t, u);
        }
        tournamentService.mulaiTurnamen(reload(t.getId()));

        // Fase 1: GSL Group Stage (termasuk uji seri gol + adu penalti di GSL!)
        boolean didGslPenalty = false;
        while (true) {
            t = reload(t.getId());
            FaseTurnamen f1 = t.getFaseAktif();
            Pertandingan next = nextPlayableMatch(t, f1);
            if (next == null) {
                break;
            }
            if (!didGslPenalty && next.getKodeMatch().endsWith("-DEC")) {
                next.getSlot(1).setSkorUtama(1);
                next.getSlot(2).setSkorUtama(1);
                next.getSlot(1).setSkorPenalti(5);
                next.getSlot(2).setSkorPenalti(4);
                didGslPenalty = true;
            } else {
                next.getSlot(1).setSkorUtama(3);
                next.getSlot(2).setSkorUtama(1);
            }
            matchService.simpanHasil(t, f1, next);
        }
        t = reload(t.getId());
        transitionService.lanjutKeFaseBerikutnya(t, t.getFaseAktif());

        // Fase 2: Knockout 2-Leg Agregat + Penalti pada SF1
        while (true) {
            t = reload(t.getId());
            if (t.getStatus() == StatusTurnamen.SELESAI) {
                break;
            }
            FaseTurnamen f2 = t.getFaseAktif();
            Pertandingan next = nextPlayableMatch(t, f2);
            if (next == null) {
                break;
            }
            if ("SF1".equalsIgnoreCase(next.getKodeMatch())) {
                next.getSlot(1).setSkorUtama(2);
                next.getSlot(2).setSkorUtama(1);
                next.getSlot(1).setSkorLeg2(0.0);
                next.getSlot(2).setSkorLeg2(1.0);
                next.getSlot(1).setSkorPenalti(4);
                next.getSlot(2).setSkorPenalti(3);
            } else {
                next.getSlot(1).setSkorUtama(2);
                next.getSlot(2).setSkorUtama(0);
                next.getSlot(1).setSkorLeg2(1.0);
                next.getSlot(2).setSkorLeg2(1.0);
            }
            matchService.simpanHasil(t, f2, next);
        }
        return reload(t.getId());
    }

    // =========================================================================
    // 5 TURNAMEN BERLANGSUNG
    // =========================================================================

    private Turnamen runT7MlbbHybridLive(GameProfile game, SistemTurnamen sys, List<Team> teams, UserAccount admin) throws Exception {
        Turnamen t = tournamentService.buatTurnamen(game, sys,
                SIM_PREFIX + " MLBB MPL Hybrid Playoff Live", LocalDate.now().plusDays(1), 8, admin.getId());
        for (Team tm : teams) {
            tournamentService.daftarTimKeTurnamen(t, tm);
        }
        tournamentService.mulaiTurnamen(reload(t.getId()));

        t = reload(t.getId());
        FaseTurnamen f1 = t.getFaseAktif();
        int idx = 0;
        for (Pertandingan m : t.getPertandinganUntukFase(f1.getId())) {
            if (!m.isSelesai() && m.isSiapDimainkan()) {
                boolean firstStronger = (idx % 3 != 2);
                m.getSlot(1).setSkorUtama(firstStronger ? 2 : 1);
                m.getSlot(2).setSkorUtama(firstStronger ? 0 : 2);
                matchService.simpanHasil(t, f1, m);
                idx++;
            }
        }
        t = reload(t.getId());
        transitionService.lanjutKeFaseBerikutnya(t, t.getFaseAktif());

        // Mainkan Play-In PI-1 & PI-2 saja agar UB-SF1/UB-SF2 langsung SIAP (BERLANGSUNG)!
        t = reload(t.getId());
        FaseTurnamen f2 = t.getFaseAktif();
        for (Pertandingan m : t.getPertandinganUntukFase(f2.getId())) {
            if (m.isSiapDimainkan() && !m.isSelesai() && m.getKodeMatch().startsWith("PI")) {
                int boTarget = (arenaforge.model.skor.SkorBO.parseJumlahGameBO(
                        arenaforge.model.skor.SkorBO.resolusiFormatMatch(m, f2)) / 2) + 1;
                m.getSlot(1).setSkorUtama(boTarget);
                m.getSlot(2).setSkorUtama(Math.max(0, boTarget - 1));
                matchService.simpanHasil(t, f2, m);
            }
        }
        return reload(t.getId());
    }

    private Turnamen runT8FfClashSquadLive(GameProfile game, SistemTurnamen sys, List<Team> teams, UserAccount admin) throws Exception {
        Turnamen t = tournamentService.buatTurnamen(game, sys,
                SIM_PREFIX + " FF Clash Squad Swiss Live", LocalDate.now().plusDays(1), 8, admin.getId());
        for (Team tm : teams) {
            tournamentService.daftarTimKeTurnamen(t, tm);
        }
        tournamentService.mulaiTurnamen(reload(t.getId()));

        t = reload(t.getId());
        FaseTurnamen f1 = t.getFaseAktif();
        for (Pertandingan m : t.getPertandinganUntukFase(f1.getId())) {
            if (m.isSiapDimainkan() && !m.isSelesai()) {
                int boTarget = (arenaforge.model.skor.SkorBO.parseJumlahGameBO(
                        arenaforge.model.skor.SkorBO.resolusiFormatMatch(m, f1)) / 2) + 1;
                m.getSlot(1).setSkorUtama(boTarget);
                m.getSlot(2).setSkorUtama(Math.max(0, boTarget - 1));
                matchService.simpanHasil(t, f1, m);
            }
        }
        t = reload(t.getId());
        List<Pertandingan> next = swissEngine.generateNextRound(
                t, t.getFaseAktif(), t.getDaftarPeserta(), t.getPertandinganUntukFase(f1.getId()));
        pertandinganDAO.insertPertandinganBatch(next);
        return reload(t.getId());
    }

    private Turnamen runT9CaturTimedArenaLive(GameProfile game, SistemTurnamen sys, List<UserAccount> players, UserAccount admin) throws Exception {
        Turnamen t = tournamentService.buatTurnamen(game, sys,
                SIM_PREFIX + " Catur Timed Arena 90m Live", LocalDate.now(), 8, admin.getId());
        for (UserAccount u : players) {
            tournamentService.daftarSoloKeTurnamen(t, u);
        }
        tournamentService.mulaiTurnamen(reload(t.getId()));

        t = reload(t.getId());
        FaseTurnamen fase = t.getFaseAktif();
        List<Pertandingan> batch1 = t.getPertandinganUntukFase(fase.getId());
        for (int i = 0; i < batch1.size(); i++) {
            Pertandingan m = batch1.get(i);
            if (i == 0) {
                m.getSlot(1).setSkorUtama(1.0);
                m.getSlot(1).setBerserk(true);
                m.getSlot(2).setSkorUtama(0.0);
            } else if (i == batch1.size() - 1) {
                m.getSlot(1).setSkorUtama(0.5);
                m.getSlot(2).setSkorUtama(0.5);
            } else {
                m.getSlot(1).setSkorUtama(0.0);
                m.getSlot(2).setSkorUtama(1.0);
            }
            matchService.simpanHasil(t, fase, m);
        }
        t = reload(t.getId());
        List<Pertandingan> batch2 = arenaEngine.generateNextArenaBatch(
                t, t.getFaseAktif(), t.getDaftarPeserta(), t.getPertandinganUntukFase(fase.getId()));
        pertandinganDAO.insertPertandinganBatch(batch2);
        return reload(t.getId());
    }

    private Turnamen runT10Efootball2v2Live(GameProfile game, SistemTurnamen sys, List<Team> teams, UserAccount admin) throws Exception {
        Turnamen t = tournamentService.buatTurnamen(game, sys,
                SIM_PREFIX + " eFootball 2v2 Co-op Cup Live", LocalDate.now().plusDays(2), 8, admin.getId());
        for (Team tm : teams) {
            tournamentService.daftarTimKeTurnamen(t, tm);
        }
        tournamentService.mulaiTurnamen(reload(t.getId()));

        t = reload(t.getId());
        FaseTurnamen f1 = t.getFaseAktif();
        List<Pertandingan> list = t.getPertandinganUntukFase(f1.getId());
        for (int i = 0; i < Math.min(6, list.size()); i++) {
            Pertandingan m = list.get(i);
            m.getSlot(1).setSkorUtama(i % 2 == 0 ? 3 : 2);
            m.getSlot(2).setSkorUtama(i % 2 == 0 ? 1 : 2);
            matchService.simpanHasil(t, f1, m);
        }
        return reload(t.getId());
    }

    private Turnamen runT11McggDirectLobbyLive(GameProfile game, SistemTurnamen sys, List<UserAccount> players, UserAccount admin) throws Exception {
        Turnamen t = tournamentService.buatTurnamen(game, sys,
                SIM_PREFIX + " MCGG Direct Lobby 8P Live", LocalDate.now().plusDays(1), 8, admin.getId());
        for (UserAccount u : players) {
            tournamentService.daftarSoloKeTurnamen(t, u, "MCGG" + u.getId(), "2026");
        }
        tournamentService.mulaiTurnamen(reload(t.getId()));

        t = reload(t.getId());
        FaseTurnamen f1 = t.getFaseAktif();
        List<Pertandingan> list = t.getPertandinganUntukFase(f1.getId());
        for (int i = 0; i < Math.min(3, list.size()); i++) {
            Pertandingan m = findMatch(t, list.get(i).getId());
            scoreSoloLobbyFavoringParticipant(m, players.get(0).getNamaLengkap(), i);
            matchService.simpanHasil(t, f1, m);
            t = reload(t.getId());
        }
        return reload(t.getId());
    }

    // =========================================================================
    // 2 TURNAMEN PENDAFTARAN
    // =========================================================================

    private Turnamen runT12MlbbGslOpen(GameProfile game, SistemTurnamen sys, List<Team> teams, UserAccount admin) throws Exception {
        Turnamen t = tournamentService.buatTurnamen(game, sys,
                SIM_PREFIX + " MLBB GSL Open Qualifier", LocalDate.now().plusDays(5), 8, admin.getId());
        for (Team tm : teams) {
            tournamentService.daftarTimKeTurnamen(t, tm);
        }
        return reload(t.getId());
    }

    private Turnamen runT13CaturArmageddonOpen(GameProfile game, SistemTurnamen sys, List<UserAccount> players, UserAccount admin) throws Exception {
        Turnamen t = tournamentService.buatTurnamen(game, sys,
                SIM_PREFIX + " Catur Armageddon Knockout Open", LocalDate.now().plusDays(7), 8, admin.getId());
        for (UserAccount u : players) {
            tournamentService.daftarSoloKeTurnamen(t, u);
        }
        return reload(t.getId());
    }

    private Turnamen runT14CaturArmageddonMasters(GameProfile game, SistemTurnamen sys, List<UserAccount> players, UserAccount admin) throws Exception {
        Turnamen t = tournamentService.buatTurnamen(game, sys,
                SIM_PREFIX + " Catur Knockout Armageddon Masters", LocalDate.now().minusDays(1), 4, admin.getId());
        for (UserAccount u : players) {
            tournamentService.daftarSoloKeTurnamen(t, u);
        }
        tournamentService.mulaiTurnamen(reload(t.getId()));

        while (true) {
            t = reload(t.getId());
            if (t.getStatus() == StatusTurnamen.SELESAI) {
                break;
            }
            FaseTurnamen fase = t.getFaseAktif();
            Pertandingan next = nextPlayableMatch(t, fase);
            if (next == null) {
                break;
            }
            if ("SF1".equalsIgnoreCase(next.getKodeMatch())) {
                next.getSlot(1).setSkorUtama(2.0);
                next.getSlot(2).setSkorUtama(0.5);
            } else if ("SF2".equalsIgnoreCase(next.getKodeMatch())) {
                // Partai Armageddon remis 0.5-0.5 => Hitam (Slot 2) otomatis menang!
                next.setCatatanHasil("Armageddon");
                next.getSlot(1).setSkorUtama(0.5);
                next.getSlot(2).setSkorUtama(0.5);
            } else {
                next.getSlot(1).setSkorUtama(2.0);
                next.getSlot(2).setSkorUtama(1.0);
            }
            matchService.simpanHasil(t, fase, next);
        }
        return reload(t.getId());
    }

    private Turnamen runT15CaturTeamOlympiad(GameProfile game, SistemTurnamen sys, List<Team> teams, UserAccount admin) throws Exception {
        Turnamen t = tournamentService.buatTurnamen(game, sys,
                SIM_PREFIX + " FIDE Olympiad 4-Papan Beregu", LocalDate.now().minusDays(1), teams.size(), admin.getId());
        for (Team tm : teams) {
            tournamentService.daftarTimKeTurnamen(t, tm);
        }
        tournamentService.mulaiTurnamen(reload(t.getId()));

        t = reload(t.getId());
        FaseTurnamen fase = t.getFaseAktif();
        List<Pertandingan> matches = t.getPertandinganUntukFase(fase.getId());
        double[][] skorPapanValid = {
            {3.0, 1.0}, {2.5, 1.5}, {2.0, 2.0}, {3.5, 0.5}
        };
        for (int i = 0; i < matches.size(); i++) {
            t = reload(t.getId());
            Pertandingan m = findMatch(t, matches.get(i).getId());
            if (m == null || m.isSelesai()) {
                continue;
            }
            double[] pair = skorPapanValid[i % skorPapanValid.length];
            boolean alphaSlot2 = m.getSlot(2) != null && m.getSlot(2).getNamaTampilan().contains("Alpha");
            m.getSlot(1).setSkorUtama(alphaSlot2 ? pair[1] : pair[0]);
            m.getSlot(2).setSkorUtama(alphaSlot2 ? pair[0] : pair[1]);
            matchService.simpanHasil(t, fase, m);
        }
        t = reload(t.getId());
        transitionService.lanjutKeFaseBerikutnya(t, t.getFaseAktif());
        return reload(t.getId());
    }

    // =========================================================================
    // HELPERS
    // =========================================================================

    private Turnamen reload(int id) throws SQLException {
        return turnamenDAO.findByIdLengkap(id);
    }

    private Pertandingan findMatch(Turnamen t, int matchId) {
        for (Pertandingan m : t.getDaftarPertandingan()) {
            if (m.getId() == matchId) {
                return m;
            }
        }
        return null;
    }

    private Pertandingan nextPlayableMatch(Turnamen t, FaseTurnamen fase) {
        return t.getPertandinganUntukFase(fase.getId()).stream()
                .filter(m -> !m.isSelesai() && m.isSiapDimainkan())
                .sorted(Comparator.comparingInt(Pertandingan::getRondeKe).thenComparingInt(Pertandingan::getSlotUrutan))
                .findFirst().orElse(null);
    }

    private void playLobbyMatchesFixedOrder(int turnamenId, int bonusKillsTop1, int limit)
            throws AturanTurnamenException, SQLException {
        Turnamen initial = reload(turnamenId);
        List<Pertandingan> matches = initial.getPertandinganUntukFase(initial.getFaseAktif().getId());
        int count = Math.min(limit, matches.size());
        for (int idx = 0; idx < count; idx++) {
            Turnamen fresh = reload(turnamenId);
            FaseTurnamen fase = fresh.getFaseAktif();
            Pertandingan m = findMatch(fresh, matches.get(idx).getId());
            if (m != null && !m.isSelesai()) {
                scoreBattleRoyaleMatch(m, fase, idx, bonusKillsTop1);
                matchService.simpanHasil(fresh, fase, m);
            }
        }
    }

    private void scoreBattleRoyaleMatch(Pertandingan m, FaseTurnamen fase, int roundOffset, int topKills) {
        List<HasilPesertaMatch> slots = m.getDaftarHasil();
        int n = slots.size();
        for (int i = 0; i < n; i++) {
            // Peserta indeks 0 selalu finis #1 agar konsisten lolos & memicu Champion Rush
            int rank = (i == 0) ? 1 : (2 + ((i - 1 + (roundOffset % 2)) % (n - 1)));
            int kills = (rank == 1) ? topKills : Math.max(0, 7 - (rank % 6));
            HasilPesertaMatch h = slots.get(i);
            h.setPeringkatLobby(rank);
            h.setJumlahKill(kills);
            if (SkorBattleRoyale.hitungPlacementDefault(fase, rank) < 0) {
                h.setPeringkatLobby(n);
            }
        }
    }

    private void scoreSoloLobbyFavoringLowSeed(Pertandingan m, int roundNum) {
        List<HasilPesertaMatch> slots = m.getDaftarHasil();
        int n = slots.size();
        for (int i = 0; i < n; i++) {
            int rank = ((i + (roundNum - 1) * 0) % n) + 1;
            slots.get(i).setPeringkatLobby(rank);
        }
    }

    private void scoreSoloLobbyFavoringParticipant(Pertandingan m, String favDisplayName, int roundIdx) {
        List<HasilPesertaMatch> slots = m.getDaftarHasil();
        String exactTarget = favDisplayName.trim();
        int favIdx = -1;
        for (int i = 0; i < slots.size(); i++) {
            if (slots.get(i).getNamaTampilan().trim().equalsIgnoreCase(exactTarget)) {
                favIdx = i;
                break;
            }
        }
        int nextRank = favIdx >= 0 ? 2 : 1;
        for (int i = 0; i < slots.size(); i++) {
            if (i == favIdx) {
                slots.get(i).setPeringkatLobby(1);
            } else {
                int r = nextRank++;
                if (roundIdx % 2 == 1 && r == 2 && i + 1 < slots.size() && i + 1 != favIdx) {
                    // Sedikit variasi urutan di belakang juara
                    slots.get(i).setPeringkatLobby(r);
                } else {
                    slots.get(i).setPeringkatLobby(r);
                }
            }
        }
    }

    private Map<String, GameProfile> muatGamesMap() throws SQLException {
        Map<String, GameProfile> map = new HashMap<>();
        for (GameProfile g : gameDAO.findAllLengkap()) {
            map.put(g.getKodeGame().toUpperCase(Locale.ROOT), g);
        }
        return map;
    }

    private Map<Integer, SistemTurnamen> indexSystems(Map<String, GameProfile> games) {
        Map<Integer, SistemTurnamen> map = new HashMap<>();
        for (GameProfile g : games.values()) {
            for (SistemTurnamen s : g.getDaftarSistem()) {
                map.put(s.getId(), s);
            }
        }
        return map;
    }

    private void verifyEndToEndState(List<Turnamen> simTournaments, UserAccount user1, Map<String, GameProfile> games)
            throws SQLException {
        int selesai = 0;
        int berlangsung = 0;
        int pendaftaran = 0;
        int user1Joined = 0;
        int user1Juara = 0;

        System.out.println("\n=== RINGKASAN " + simTournaments.size() + " TURNAMEN SIMULASI ===");
        for (Turnamen t : simTournaments) {
            Turnamen fresh = reload(t.getId());
            if (fresh.getStatus() == StatusTurnamen.SELESAI) {
                selesai++;
                if (fresh.getJuara() == null) {
                    throw new AssertionError("Turnamen SELESAI tanpa juara: " + fresh.getNamaTurnamen());
                }
            } else if (fresh.getStatus() == StatusTurnamen.BERLANGSUNG) {
                berlangsung++;
                boolean hasSiap = fresh.getDaftarPertandingan().stream()
                        .anyMatch(m -> !m.isSelesai() && m.isSiapDimainkan());
                if (!hasSiap) {
                    throw new AssertionError("Turnamen BERLANGSUNG tanpa match SIAP: " + fresh.getNamaTurnamen());
                }
            } else {
                pendaftaran++;
            }

            // Audit integritas seluruh skor selesai pada turnamen [SIM]
            for (Pertandingan pm : fresh.getDaftarPertandingan()) {
                if (!pm.isSelesai()) {
                    continue;
                }
                String cat = pm.getCatatanHasil();
                if (cat != null && (cat.contains("BYE") || cat.contains("Reset"))) {
                    continue;
                }
                FaseTurnamen pf = fresh.getSistemTurnamen().cariFaseById(pm.getFaseSistemId());
                try {
                    pf.getAturanSkor().validasiDanHitung(pm, pf);
                } catch (AturanTurnamenException ex) {
                    throw new AssertionError("Skor DB tidak valid pada " + fresh.getNamaTurnamen()
                            + " (" + pm.getKodeMatch() + "): " + ex.getMessage());
                }
            }

            UserBannerInfo banner = tournamentService.hitungBannerUser(fresh, user1, FMT);
            if (banner != null) {
                user1Joined++;
                if (banner.juara()) {
                    user1Juara++;
                }
            }
            PesertaTurnamen j = fresh.getJuara();
            System.out.printf(" - %-46s | %-11s | Peserta=%2d | Match=%2d | Juara=%s%n",
                    fresh.getNamaTurnamen(),
                    fresh.getStatus(),
                    fresh.getDaftarPeserta().size(),
                    fresh.getDaftarPertandingan().size(),
                    j != null ? j.getNamaTampilan() : "-");
        }

        if (selesai != 8 || berlangsung != 5 || pendaftaran != 2) {
            throw new AssertionError("Distribusi status salah: SELESAI=" + selesai
                    + ", BERLANGSUNG=" + berlangsung + ", PENDAFTARAN=" + pendaftaran);
        }

        List<Turnamen> user1Turns = turnamenDAO.findByUserId(user1.getId());
        if (user1Turns.size() < 11) {
            throw new AssertionError("Portal User user1 semestinya terhubung >=11 turnamen, dapat: " + user1Turns.size());
        }
        List<String> user1Stats = userDAO.findUserMatchStats(user1.getId());
        if (user1Stats.isEmpty()) {
            throw new AssertionError("UserDAO.findUserMatchStats(user1) kosong!");
        }

        long bawaanCount = games.values().stream().flatMap(g -> g.getDaftarSistem().stream())
                .filter(SistemTurnamen::isBawaan).count();
        long customCount = games.values().stream().flatMap(g -> g.getDaftarSistem().stream())
                .filter(s -> !s.isBawaan() && s.getNamaSistem().startsWith(SIM_PREFIX)).count();
        if (bawaanCount != 36 || customCount != 3) {
            throw new AssertionError("Sistem turnamen tidak sesuai: bawaan=" + bawaanCount + ", custom[SIM]=" + customCount);
        }

        System.out.println("\n=== VERIFIKASI PORTAL USER (user1) & SISTEM ===");
        System.out.println(" - Turnamen diikuti user1        : " + user1Turns.size() + " (Banner valid=" + user1Joined + ", Juara=" + user1Juara + ")");
        System.out.println(" - Statistik match user1 (DAO)    : " + user1Stats);
        System.out.println(" - Total Game / Bawaan / Custom   : " + games.size() + " / " + bawaanCount + " / " + customCount);
        System.out.println("=== DEEP SIMULATION PASSED ===");
    }
}

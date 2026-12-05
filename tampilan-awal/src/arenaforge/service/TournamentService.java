package arenaforge.service;

import arenaforge.dao.PertandinganDAO;
import arenaforge.dao.PesertaDAO;
import arenaforge.dao.TeamDAO;
import arenaforge.dao.TurnamenDAO;
import arenaforge.model.AturanEliminasi;
import arenaforge.model.AturanTurnamenException;
import arenaforge.model.BarisKlasemen;
import arenaforge.model.FaseTurnamen;
import arenaforge.model.GameProfile;
import arenaforge.model.HasilPesertaMatch;
import arenaforge.model.Pertandingan;
import arenaforge.model.PesertaTurnamen;
import arenaforge.model.SistemTurnamen;
import arenaforge.model.StatusPeserta;
import arenaforge.model.StatusTurnamen;
import arenaforge.model.Team;
import arenaforge.model.TeamMember;
import arenaforge.model.TipeFase;
import arenaforge.model.TipeSkor;
import arenaforge.model.Turnamen;
import arenaforge.model.UserAccount;
import arenaforge.model.skor.SkorBO;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Layanan orkestrasi siklus hidup Turnamen: buat turnamen, pendaftaran TIM/SOLO, mulai & generate jadwal, dan info banner user. */
public class TournamentService {
    private static final String HURUF = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom ACAK = new SecureRandom();

    private final TurnamenDAO turnamenDAO = new TurnamenDAO();
    private final PesertaDAO pesertaDAO = new PesertaDAO();
    private final PertandinganDAO pertandinganDAO = new PertandinganDAO();
    private final TeamDAO teamDAO = new TeamDAO();
    private final StandingsService standingsService = new StandingsService();

    public record UserBannerInfo(
            Integer pesertaId,
            String namaPeserta,
            String statusLabel,
            String detailPosisi,
            String lagaBerikutnya,
            String jadwalBerikutnya,
            boolean juara,
            boolean gugur) {
    }

    public record EntriDaftarSolo(UserAccount user, String ingameUid, String serverId) {
    }

    public record EntriDaftarTim(Team team, String ingameUid, String serverId) {
    }

    public static void validasiKonfigurasiSistem(SistemTurnamen sistem) throws AturanTurnamenException {
        if (sistem == null || sistem.getDaftarFase().isEmpty()) {
            throw new AturanTurnamenException("Sistem turnamen wajib memiliki minimal 1 fase.");
        }
        List<FaseTurnamen> faseList = sistem.getDaftarFase();
        for (int i = 0; i < faseList.size(); i++) {
            FaseTurnamen f = faseList.get(i);
            boolean faseTerakhir = (i == faseList.size() - 1);
            if (f.getKapasitasFase() < 2) {
                throw new AturanTurnamenException("Kapasitas fase '" + f.getNamaFase() + "' minimal 2 peserta.");
            }
            if (f.getBatasLolos() < 1) {
                throw new AturanTurnamenException("Batas lolos fase '" + f.getNamaFase() + "' minimal 1 peserta.");
            }
            if (f.getBatasLolos() > f.getKapasitasFase()) {
                throw new AturanTurnamenException("Batas lolos fase '" + f.getNamaFase() + "' ("
                        + f.getBatasLolos() + ") tidak boleh melebihi kapasitas (" + f.getKapasitasFase() + ").");
            }
            if (!faseTerakhir && f.getBatasLolos() >= f.getKapasitasFase()
                    && f.getModeKunciJuara() == arenaforge.model.ModeKunciJuara.TIDAK_ADA
                    && f.getJumlahGrupAtauPot() <= 1 && f.getTipeFase() != TipeFase.LOBBY_POINTS) {
                throw new AturanTurnamenException("Fase non-final '" + f.getNamaFase()
                        + "' wajib menyaring peserta (batas lolos " + f.getBatasLolos()
                        + " harus < kapasitas " + f.getKapasitasFase() + ").");
            }
            if (f.getTipeFase() == TipeFase.GSL_GROUP && (f.getKapasitasFase() < 4 || f.getKapasitasFase() % 4 != 0)) {
                throw new AturanTurnamenException("Fase GSL Group '" + f.getNamaFase()
                        + "' wajib memiliki kapasitas kelipatan 4 (4, 8, 16, dst).");
            }
            if (f.getTipeFase() == TipeFase.KNOCKOUT && f.getAturanEliminasi() == AturanEliminasi.HYBRID_PLAYOFF
                    && f.getKapasitasFase() < 6) {
                throw new AturanTurnamenException("Hybrid Playoff pada fase '" + f.getNamaFase()
                        + "' membutuhkan kapasitas minimal 6 peserta.");
            }
            if ((f.getTipeFase() == TipeFase.KNOCKOUT || f.getTipeFase() == TipeFase.GAUNTLET)
                    && f.getTipeSkor() == TipeSkor.SKOR_BO
                    && !SkorBO.isFormatMurniFT(f.getFormatBoAtauRonde())
                    && SkorBO.parseJumlahGameBO(f.getFormatBoAtauRonde()) == 2) {
                throw new AturanTurnamenException("Fase '" + f.getNamaFase()
                        + "' berjenis Knockout/Gauntlet tidak boleh memakai BO2 yang dapat berakhir seri 1-1.");
            }
            if (f.getTipeFase() == TipeFase.SWISS && f.getAturanEliminasi() == AturanEliminasi.SWISS_3W_3L) {
                int targetW = Math.max(1, f.getTargetMenangLolos());
                if (f.getJumlahRonde() < targetW) {
                    throw new AturanTurnamenException("Jumlah ronde Swiss ('" + f.getNamaFase() + "': "
                            + f.getJumlahRonde() + ") lebih kecil dari target menang lolos (" + targetW + "W).");
                }
            }
            if (f.getJumlahGrupAtauPot() > 1 && (f.getKapasitasFase() / f.getJumlahGrupAtauPot()) < 2) {
                throw new AturanTurnamenException("Jumlah grup/lobby pada fase '" + f.getNamaFase()
                        + "' terlalu banyak — minimal 2 peserta per grup.");
            }
        }
    }

    public static boolean isUidServerRequired(Turnamen turnamen) {
        if (turnamen == null || turnamen.getSistemTurnamen() == null) {
            return false;
        }
        for (FaseTurnamen f : turnamen.getSistemTurnamen().getDaftarFase()) {
            if (f.hasAturanTambahan("UID_SERVER_REQUIRED")) {
                return true;
            }
        }
        return false;
    }

    public Turnamen buatTurnamen(GameProfile game, SistemTurnamen sistem, String nama, LocalDate tanggalMulai, int kuota, Integer createdBy)
            throws AturanTurnamenException, SQLException {
        if (game == null || sistem == null) {
            throw new AturanTurnamenException("Game dan sistem turnamen wajib dipilih.");
        }
        validasiKonfigurasiSistem(sistem);
        if (nama == null || nama.isBlank()) {
            throw new AturanTurnamenException("Nama turnamen wajib diisi.");
        }
        if (kuota < 2) {
            throw new AturanTurnamenException("Kuota peserta minimal 2.");
        }
        FaseTurnamen f1 = sistem.getDaftarFase().get(0);
        if (f1.getTipeFase() == TipeFase.GSL_GROUP && (kuota < 4 || kuota % 4 != 0)) {
            throw new AturanTurnamenException("Turnamen GSL Group mewajibkan kuota kelipatan 4 (4, 8, 16, dst).");
        }
        if (f1.getTipeFase() == TipeFase.KNOCKOUT && f1.getAturanEliminasi() == AturanEliminasi.HYBRID_PLAYOFF && kuota < 6) {
            throw new AturanTurnamenException("Turnamen Hybrid Playoff membutuhkan minimal 6 peserta.");
        }
        if (sistem.getDaftarFase().size() > 1 && kuota < f1.getBatasLolos()) {
            throw new AturanTurnamenException("Kuota peserta (" + kuota + ") tidak boleh kurang dari batas lolos fase 1 ("
                    + f1.getBatasLolos() + ").");
        }
        String kode = generateKodeUnik(game.getKodeGame());
        Turnamen t = new Turnamen();
        t.setKodeTurnamen(kode);
        t.setGameProfile(game);
        t.setSistemTurnamen(sistem);
        t.setNamaTurnamen(nama.trim());
        t.setTanggalMulai(tanggalMulai != null ? tanggalMulai : LocalDate.now());
        t.setKuotaPeserta(kuota);
        t.setStatus(StatusTurnamen.PENDAFTARAN);
        t.setFaseAktifId(sistem.getDaftarFase().isEmpty() ? null : sistem.getDaftarFase().get(0).getId());
        t.setCreatedBy(createdBy);
        return turnamenDAO.insertTurnamen(t);
    }

    public PesertaTurnamen daftarTimKeTurnamen(Turnamen turnamen, Team team) throws AturanTurnamenException, SQLException {
        return daftarTimKeTurnamen(turnamen, team, null, null);
    }

    public PesertaTurnamen daftarTimKeTurnamen(Turnamen turnamen, Team team, String uid, String serverId)
            throws AturanTurnamenException, SQLException {
        validasiPendaftaranUmum(turnamen);
        if (turnamen.isSoloEfektif()) {
            throw new AturanTurnamenException("Turnamen \"" + turnamen.getNamaTurnamen() + "\" menggunakan mode Solo, bukan Tim.");
        }
        if (team == null) {
            throw new AturanTurnamenException("Pilih tim terlebih dahulu.");
        }
        team.validasiRoster(turnamen.getGameProfile(), turnamen.getSistemTurnamen());
        if (isUidServerRequired(turnamen)
                && (uid == null || uid.isBlank() || serverId == null || serverId.isBlank())) {
            throw new AturanTurnamenException("Sistem turnamen ini mewajibkan pengisian In-Game UID dan Server ID.");
        }
        for (PesertaTurnamen p : turnamen.getDaftarPeserta()) {
            if (team.getId() == (p.getTeamId() == null ? -1 : p.getTeamId())) {
                throw new AturanTurnamenException("Tim " + team.getNamaTim() + " sudah terdaftar di turnamen ini.");
            }
        }
        PesertaTurnamen peserta = new PesertaTurnamen();
        peserta.setTurnamenId(turnamen.getId());
        peserta.setTeamId(team.getId());
        peserta.setNamaTampilan(team.getNamaTim());
        peserta.setSeedNomor(turnamen.getDaftarPeserta().size() + 1);
        peserta.setStatusPeserta(StatusPeserta.TERDAFTAR);
        peserta.setIngameUid(uid);
        peserta.setServerId(serverId);
        return pesertaDAO.insertPeserta(peserta);
    }

    public PesertaTurnamen daftarSoloKeTurnamen(Turnamen turnamen, UserAccount user) throws AturanTurnamenException, SQLException {
        return daftarSoloKeTurnamen(turnamen, user, null, null);
    }

    public PesertaTurnamen daftarSoloKeTurnamen(Turnamen turnamen, UserAccount user, String uid, String serverId)
            throws AturanTurnamenException, SQLException {
        validasiPendaftaranUmum(turnamen);
        if (!turnamen.isSoloEfektif()) {
            throw new AturanTurnamenException("Turnamen \"" + turnamen.getNamaTurnamen() + "\" memerlukan pendaftaran Tim.");
        }
        if (user == null || user.getId() <= 0) {
            throw new AturanTurnamenException("User tidak valid.");
        }
        if (isUidServerRequired(turnamen)
                && (uid == null || uid.isBlank() || serverId == null || serverId.isBlank())) {
            throw new AturanTurnamenException("Sistem turnamen ini mewajibkan pengisian In-Game UID dan Server ID.");
        }
        for (PesertaTurnamen p : turnamen.getDaftarPeserta()) {
            if (user.getId() == (p.getUserId() == null ? -1 : p.getUserId())) {
                throw new AturanTurnamenException("Kamu sudah terdaftar di turnamen ini.");
            }
        }
        PesertaTurnamen peserta = new PesertaTurnamen();
        peserta.setTurnamenId(turnamen.getId());
        peserta.setUserId(user.getId());
        peserta.setNamaTampilan(user.getNamaLengkap());
        peserta.setSeedNomor(turnamen.getDaftarPeserta().size() + 1);
        peserta.setStatusPeserta(StatusPeserta.TERDAFTAR);
        peserta.setIngameUid(uid);
        peserta.setServerId(serverId);
        return pesertaDAO.insertPeserta(peserta);
    }

    public Turnamen cariByKode(String kode) throws SQLException {
        return turnamenDAO.cariByKode(kode);
    }

    public List<PesertaTurnamen> daftarkanBanyakSolo(Turnamen turnamen, List<EntriDaftarSolo> entries)
            throws AturanTurnamenException, SQLException {
        if (turnamen == null || turnamen.getId() <= 0) {
            throw new AturanTurnamenException("Turnamen tidak valid.");
        }
        if (entries == null || entries.isEmpty()) {
            throw new AturanTurnamenException("Pilih minimal 1 pemain untuk didaftarkan.");
        }
        Turnamen fresh = turnamenDAO.findByIdLengkap(turnamen.getId());
        validasiPendaftaranUmum(fresh);
        if (!fresh.isSoloEfektif()) {
            throw new AturanTurnamenException("Turnamen \"" + fresh.getNamaTurnamen() + "\" memerlukan pendaftaran Tim.");
        }
        int sisaSlot = fresh.getKuotaPeserta() - fresh.getDaftarPeserta().size();
        if (entries.size() > sisaSlot) {
            throw new AturanTurnamenException("Pilihan (" + entries.size() + " pemain) melebihi sisa kuota turnamen ("
                    + Math.max(0, sisaSlot) + " slot tersisa).");
        }
        boolean butuhUid = isUidServerRequired(fresh);
        Set<Integer> sudahTerdaftar = new HashSet<>();
        for (PesertaTurnamen p : fresh.getDaftarPeserta()) {
            if (p.getUserId() != null) {
                sudahTerdaftar.add(p.getUserId());
            }
        }
        Set<Integer> batchIds = new HashSet<>();
        List<PesertaTurnamen> toInsert = new ArrayList<>(entries.size());
        int nextSeed = fresh.getDaftarPeserta().size() + 1;

        for (EntriDaftarSolo e : entries) {
            UserAccount u = e != null ? e.user() : null;
            if (u == null || u.getId() <= 0) {
                throw new AturanTurnamenException("Terdapat data user yang tidak valid.");
            }
            if (sudahTerdaftar.contains(u.getId())) {
                throw new AturanTurnamenException("Pemain " + u.getNamaLengkap() + " sudah terdaftar di turnamen ini.");
            }
            if (!batchIds.add(u.getId())) {
                throw new AturanTurnamenException("Pemain " + u.getNamaLengkap() + " terpilih lebih dari satu kali.");
            }
            String uid = e.ingameUid() == null ? null : e.ingameUid().trim();
            String srv = e.serverId() == null ? null : e.serverId().trim();
            if (butuhUid && (uid == null || uid.isBlank() || srv == null || srv.isBlank())) {
                throw new AturanTurnamenException("In-Game UID dan Server ID wajib diisi untuk " + u.getNamaLengkap() + ".");
            }
            PesertaTurnamen p = new PesertaTurnamen();
            p.setTurnamenId(fresh.getId());
            p.setUserId(u.getId());
            p.setNamaTampilan(u.getNamaLengkap());
            p.setSeedNomor(nextSeed++);
            p.setStatusPeserta(StatusPeserta.TERDAFTAR);
            p.setIngameUid(uid != null && !uid.isBlank() ? uid : null);
            p.setServerId(srv != null && !srv.isBlank() ? srv : null);
            toInsert.add(p);
        }
        return pesertaDAO.insertPesertaBatch(toInsert);
    }

    public List<PesertaTurnamen> daftarkanBanyakTim(Turnamen turnamen, List<EntriDaftarTim> entries)
            throws AturanTurnamenException, SQLException {
        if (turnamen == null || turnamen.getId() <= 0) {
            throw new AturanTurnamenException("Turnamen tidak valid.");
        }
        if (entries == null || entries.isEmpty()) {
            throw new AturanTurnamenException("Pilih minimal 1 tim untuk didaftarkan.");
        }
        Turnamen fresh = turnamenDAO.findByIdLengkap(turnamen.getId());
        validasiPendaftaranUmum(fresh);
        if (fresh.isSoloEfektif()) {
            throw new AturanTurnamenException("Turnamen \"" + fresh.getNamaTurnamen() + "\" menggunakan mode Solo, bukan Tim.");
        }
        int sisaSlot = fresh.getKuotaPeserta() - fresh.getDaftarPeserta().size();
        if (entries.size() > sisaSlot) {
            throw new AturanTurnamenException("Pilihan (" + entries.size() + " tim) melebihi sisa kuota turnamen ("
                    + Math.max(0, sisaSlot) + " slot tersisa).");
        }
        boolean butuhUid = isUidServerRequired(fresh);
        Set<Integer> sudahTerdaftar = new HashSet<>();
        for (PesertaTurnamen p : fresh.getDaftarPeserta()) {
            if (p.getTeamId() != null) {
                sudahTerdaftar.add(p.getTeamId());
            }
        }
        Set<Integer> batchIds = new HashSet<>();
        List<PesertaTurnamen> toInsert = new ArrayList<>(entries.size());
        int nextSeed = fresh.getDaftarPeserta().size() + 1;

        for (EntriDaftarTim e : entries) {
            Team team = e != null ? e.team() : null;
            if (team == null || team.getId() <= 0) {
                throw new AturanTurnamenException("Terdapat data tim yang tidak valid.");
            }
            if (sudahTerdaftar.contains(team.getId())) {
                throw new AturanTurnamenException("Tim " + team.getNamaTim() + " sudah terdaftar di turnamen ini.");
            }
            if (!batchIds.add(team.getId())) {
                throw new AturanTurnamenException("Tim " + team.getNamaTim() + " terpilih lebih dari satu kali.");
            }
            team.validasiRoster(fresh.getGameProfile(), fresh.getSistemTurnamen());
            String uid = e.ingameUid() == null ? null : e.ingameUid().trim();
            String srv = e.serverId() == null ? null : e.serverId().trim();
            if (butuhUid && (uid == null || uid.isBlank() || srv == null || srv.isBlank())) {
                throw new AturanTurnamenException("In-Game UID dan Server ID wajib diisi untuk tim " + team.getNamaTim() + ".");
            }
            PesertaTurnamen p = new PesertaTurnamen();
            p.setTurnamenId(fresh.getId());
            p.setTeamId(team.getId());
            p.setNamaTampilan(team.getNamaTim());
            p.setSeedNomor(nextSeed++);
            p.setStatusPeserta(StatusPeserta.TERDAFTAR);
            p.setIngameUid(uid != null && !uid.isBlank() ? uid : null);
            p.setServerId(srv != null && !srv.isBlank() ? srv : null);
            toInsert.add(p);
        }
        return pesertaDAO.insertPesertaBatch(toInsert);
    }

    public void hapusPesertaDariTurnamen(int turnamenId, int pesertaId) throws AturanTurnamenException, SQLException {
        Turnamen fresh = turnamenDAO.findByIdLengkap(turnamenId);
        if (fresh == null) {
            throw new AturanTurnamenException("Turnamen tidak ditemukan.");
        }
        if (fresh.getStatus() != StatusTurnamen.PENDAFTARAN) {
            throw new AturanTurnamenException(
                    "Peserta hanya dapat dikeluarkan saat turnamen masih berstatus PENDAFTARAN.");
        }
        boolean ada = fresh.getDaftarPeserta().stream().anyMatch(p -> p.getId() == pesertaId);
        if (!ada) {
            throw new AturanTurnamenException("Peserta tidak ditemukan di dalam turnamen ini.");
        }
        pesertaDAO.deletePeserta(pesertaId);
        pesertaDAO.reseedPeserta(turnamenId);
    }

    public static int hitungMinimalPesertaMulai(Turnamen turnamen) {
        if (turnamen == null || turnamen.getSistemTurnamen() == null
                || turnamen.getSistemTurnamen().getDaftarFase().isEmpty()) {
            return 2;
        }
        FaseTurnamen f1 = turnamen.getSistemTurnamen().getDaftarFase().get(0);
        if (f1.getTipeFase() == TipeFase.GSL_GROUP) {
            return 4;
        }
        if (f1.getTipeFase() == TipeFase.KNOCKOUT && f1.getAturanEliminasi() == AturanEliminasi.HYBRID_PLAYOFF) {
            return 6;
        }
        return 2;
    }

    public static String alasanBelumSiapMulai(Turnamen turnamen) {
        if (turnamen == null) {
            return "Turnamen tidak ditemukan.";
        }
        if (turnamen.getStatus() != StatusTurnamen.PENDAFTARAN) {
            return "Turnamen sudah dimulai atau selesai.";
        }
        int reg = turnamen.getDaftarPeserta().size();
        int min = hitungMinimalPesertaMulai(turnamen);
        if (reg < min) {
            return "Minimal butuh " + min + " peserta terdaftar (saat ini " + reg + ").";
        }
        if (turnamen.getSistemTurnamen() != null && !turnamen.getSistemTurnamen().getDaftarFase().isEmpty()) {
            FaseTurnamen f1 = turnamen.getSistemTurnamen().getDaftarFase().get(0);
            if (f1.getTipeFase() == TipeFase.GSL_GROUP && reg % 4 != 0) {
                return "GSL Group Stage mewajibkan jumlah peserta kelipatan 4 (saat ini " + reg + ").";
            }
        }
        return null;
    }

    public void mulaiTurnamen(Turnamen turnamen) throws AturanTurnamenException, SQLException {
        String alasan = alasanBelumSiapMulai(turnamen);
        if (alasan != null) {
            throw new AturanTurnamenException(alasan);
        }
        FaseTurnamen fase1 = turnamen.getSistemTurnamen().getDaftarFase().get(0);
        boolean doubleElim = fase1.getTipeFase() == TipeFase.KNOCKOUT
                && (fase1.getAturanEliminasi() == AturanEliminasi.GUGUR_2X
                || fase1.getAturanEliminasi() == AturanEliminasi.GUGUR_2X_RESET
                || fase1.getAturanEliminasi() == AturanEliminasi.HYBRID_PLAYOFF);

        List<PesertaTurnamen> peserta = turnamen.getDaftarPeserta();
        for (int i = 0; i < peserta.size(); i++) {
            PesertaTurnamen p = peserta.get(i);
            p.setSeedNomor(i + 1);
            StatusPeserta st = doubleElim ? StatusPeserta.UPPER : StatusPeserta.AKTIF;
            p.setStatusPeserta(st);
            pesertaDAO.updateStatusDanPosisi(p.getId(), st, null);
        }

        StageEngine engine = StageEngineFactory.dariTipe(fase1.getTipeFase());
        List<Pertandingan> matches = engine.generateMatches(turnamen, fase1, peserta, LocalDateTime.now().plusHours(2));
        pertandinganDAO.insertPertandinganBatch(matches);
        for (PesertaTurnamen p : peserta) {
            pesertaDAO.updateGrupDanSeed(p.getId(), p.getGrupAwal(), p.getSeedNomor());
        }

        turnamen.setStatus(StatusTurnamen.BERLANGSUNG);
        turnamen.setFaseAktifId(fase1.getId());
        turnamenDAO.updateStatusDanFaseAktif(turnamen.getId(), StatusTurnamen.BERLANGSUNG, fase1.getId());
    }

    public PesertaTurnamen cariPesertaMilikUser(Turnamen turnamen, UserAccount user) throws SQLException {
        if (turnamen == null || user == null || user.getId() <= 0) {
            return null;
        }
        for (PesertaTurnamen p : turnamen.getDaftarPeserta()) {
            if (p.getUserId() != null && p.getUserId() == user.getId()) {
                return p;
            }
        }
        List<Team> userTeams = teamDAO.findByUserId(user.getId());
        for (PesertaTurnamen p : turnamen.getDaftarPeserta()) {
            if (p.getTeamId() != null) {
                for (Team t : userTeams) {
                    if (t.getId() == p.getTeamId()) {
                        return p;
                    }
                    for (TeamMember tm : t.getRoster()) {
                        if (tm.getUserId() != null && tm.getUserId() == user.getId() && t.getId() == p.getTeamId()) {
                            return p;
                        }
                    }
                }
            }
        }
        return null;
    }

    public UserBannerInfo hitungBannerUser(Turnamen turnamen, UserAccount user, java.time.format.DateTimeFormatter fmt)
            throws SQLException {
        PesertaTurnamen p = cariPesertaMilikUser(turnamen, user);
        if (p == null) {
            return null;
        }
        FaseTurnamen faseAktif = turnamen.getFaseAktif();
        String namaFase = faseAktif != null ? faseAktif.getNamaFase() : "-";
        String detail = namaFase;

        boolean eligible = false;
        if (faseAktif != null && faseAktif.getTipeFase() != TipeFase.KNOCKOUT && faseAktif.getTipeFase() != TipeFase.GAUNTLET) {
            List<Pertandingan> matches = turnamen.getPertandinganUntukFase(faseAktif.getId());
            Map<String, List<BarisKlasemen>> map = standingsService.hitungKlasemenFase(
                    turnamen, faseAktif, turnamen.getDaftarPeserta(), matches);
            for (Map.Entry<String, List<BarisKlasemen>> e : map.entrySet()) {
                for (BarisKlasemen b : e.getValue()) {
                    if (b.getPeserta().getId() == p.getId()) {
                        detail = e.getKey() + " • Peringkat #" + b.getPeringkatAkhir()
                                + " (" + Pertandingan.formatAngka(b.getTotalPoin()) + " pts)";
                        eligible = b.isEligibleKunciJuara();
                        break;
                    }
                }
            }
        }

        Pertandingan liveMatch = turnamen.getDaftarPertandingan().stream()
                .filter(m -> m.getStatusMatch() == arenaforge.model.StatusMatch.BERLANGSUNG && m.melibatkanPeserta(p.getId()))
                .findFirst().orElse(null);

        Pertandingan nextMatch = liveMatch != null ? liveMatch : turnamen.getDaftarPertandingan().stream()
                .filter(m -> !m.isSelesai() && m.melibatkanPeserta(p.getId()))
                .sorted(Comparator.comparing(Pertandingan::getJadwalWaktu, Comparator.nullsLast(Comparator.naturalOrder())))
                .findFirst().orElse(null);

        String lagaBerikut = "Menunggu jadwal / babak selanjutnya";
        String jadwalStr = "-";
        if (nextMatch != null) {
            if (nextMatch.getDaftarHasil().size() == 2) {
                HasilPesertaMatch s1 = nextMatch.getSlot(1);
                HasilPesertaMatch s2 = nextMatch.getSlot(2);
                String lawan = s1 != null && Integer.valueOf(p.getId()).equals(s1.getPesertaId())
                        ? (s2 != null ? s2.getNamaTampilan() : "Menunggu Lawan")
                        : (s1 != null ? s1.getNamaTampilan() : "Menunggu Lawan");
                lagaBerikut = "[" + nextMatch.getKodeMatch() + "] vs " + lawan;
            } else {
                lagaBerikut = "[" + nextMatch.getKodeMatch() + "] " + nextMatch.getKodeGrupAtauLobby();
            }
            if (nextMatch.getJadwalWaktu() != null) {
                jadwalStr = fmt.format(nextMatch.getJadwalWaktu());
            }
        }

        String statusLabel;
        if (p.getStatusPeserta() == StatusPeserta.AKTIF && liveMatch != null) {
            statusLabel = "SEDANG BERTANDING (LIVE)";
        } else if (eligible && p.getStatusPeserta() != StatusPeserta.JUARA && p.getStatusPeserta() != StatusPeserta.GUGUR) {
            statusLabel = "MATCH POINT ELIGIBLE";
        } else {
            statusLabel = switch (p.getStatusPeserta()) {
                case JUARA -> "JUARA TURNAMEN";
                case GUGUR -> "TERELIMINASI";
                case UPPER -> "UPPER BRACKET";
                case LOWER -> "LOWER BRACKET";
                case LOLOS -> "LOLOS FASE BERIKUTNYA";
                case AKTIF -> nextMatch != null ? "MENUNGGU JADWAL" : "AKTIF BERTANDING";
                case TERDAFTAR -> "TERDAFTAR";
            };
        }

        return new UserBannerInfo(
                p.getId(),
                p.getNamaTampilan(),
                statusLabel,
                detail,
                lagaBerikut,
                jadwalStr,
                p.getStatusPeserta() == StatusPeserta.JUARA,
                p.getStatusPeserta() == StatusPeserta.GUGUR);
    }

    private void validasiPendaftaranUmum(Turnamen turnamen) throws AturanTurnamenException {
        if (turnamen == null) {
            throw new AturanTurnamenException("Turnamen tidak ditemukan.");
        }
        if (turnamen.getStatus() != StatusTurnamen.PENDAFTARAN) {
            throw new AturanTurnamenException("Pendaftaran sudah ditutup karena turnamen sedang berjalan/selesai.");
        }
        if (turnamen.getDaftarPeserta().size() >= turnamen.getKuotaPeserta()) {
            throw new AturanTurnamenException("Kuota " + turnamen.getKuotaPeserta() + " peserta sudah penuh.");
        }
    }

    private String generateKodeUnik(String prefix) throws SQLException {
        String clean = (prefix == null || prefix.isBlank() ? "AF" : prefix.toUpperCase());
        for (int attempt = 0; attempt < 20; attempt++) {
            StringBuilder sb = new StringBuilder(clean).append('-');
            for (int i = 0; i < 4; i++) {
                sb.append(HURUF.charAt(ACAK.nextInt(HURUF.length())));
            }
            String kode = sb.toString();
            if (!turnamenDAO.kodeTurnamenDipakai(kode)) {
                return kode;
            }
        }
        return clean + "-" + System.currentTimeMillis() % 10000;
    }
}

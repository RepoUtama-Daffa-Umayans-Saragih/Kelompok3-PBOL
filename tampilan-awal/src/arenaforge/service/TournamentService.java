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
import arenaforge.model.Turnamen;
import arenaforge.model.UserAccount;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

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

    public Turnamen buatTurnamen(GameProfile game, SistemTurnamen sistem, String nama, LocalDate tanggalMulai, int kuota, Integer createdBy)
            throws AturanTurnamenException, SQLException {
        if (game == null || sistem == null) {
            throw new AturanTurnamenException("Game dan sistem turnamen wajib dipilih.");
        }
        if (nama == null || nama.isBlank()) {
            throw new AturanTurnamenException("Nama turnamen wajib diisi.");
        }
        if (kuota < 2) {
            throw new AturanTurnamenException("Kuota peserta minimal 2.");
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

    public void mulaiTurnamen(Turnamen turnamen) throws AturanTurnamenException, SQLException {
        if (turnamen.getStatus() != StatusTurnamen.PENDAFTARAN) {
            throw new AturanTurnamenException("Turnamen sudah dimulai atau selesai.");
        }
        if (turnamen.getDaftarPeserta().size() < 2) {
            throw new AturanTurnamenException("Minimal 2 peserta terdaftar sebelum jadwal dapat disusun.");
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

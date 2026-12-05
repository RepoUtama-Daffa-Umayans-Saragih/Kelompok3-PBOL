package arenaforge.halaman;

import arenaforge.SessionContext;
import arenaforge.Tema;
import arenaforge.dao.PertandinganDAO;
import arenaforge.dao.TeamDAO;
import arenaforge.dao.TurnamenDAO;
import arenaforge.dao.UserDAO;
import arenaforge.model.BarisKlasemen;
import arenaforge.model.FaseTurnamen;
import arenaforge.model.GameProfile;
import arenaforge.model.Pertandingan;
import arenaforge.model.PesertaTurnamen;
import arenaforge.model.StatusTurnamen;
import arenaforge.model.Team;
import arenaforge.model.TeamMember;
import arenaforge.model.TipeFase;
import arenaforge.model.Turnamen;
import arenaforge.model.UserAccount;
import arenaforge.model.skor.AturanSkor;
import arenaforge.service.ArenaTimedEngine;
import arenaforge.service.LobbyPointsEngine;
import arenaforge.service.MatchService;
import arenaforge.service.StageTransitionService;
import arenaforge.service.StandingsService;
import arenaforge.service.SwissPairingService;
import arenaforge.service.TournamentService;
import arenaforge.service.TournamentService.UserBannerInfo;
import arenaforge.ui.DbTask;
import arenaforge.ui.EllipsisLabel;
import arenaforge.ui.EmptyStatePanel;
import arenaforge.ui.Kartu;
import arenaforge.ui.KodeTurnamenPill;
import arenaforge.ui.Lencana;
import arenaforge.ui.PanelGulir;
import arenaforge.ui.PanelStagePipeline;
import arenaforge.ui.Pesan;
import arenaforge.ui.ProgressBarMerah;
import arenaforge.ui.RendererFactory;
import arenaforge.ui.ResponsiveGridPanel;
import arenaforge.ui.ResponsiveHeaderPanel;
import arenaforge.ui.SegmentedControl;
import arenaforge.ui.TabelData;
import arenaforge.ui.TeksBungkus;
import arenaforge.ui.ToastNotification;
import arenaforge.ui.Tombol;
import arenaforge.ui.WrapLayout;
import arenaforge.ui.icons.GameIcons;
import arenaforge.ui.icons.NavIcons;
import arenaforge.ui.icons.StatusIcons;
import arenaforge.user.BannerStatusTim;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

/**
 * Ruang Turnamen Terpadu (Dipakai bersama oleh Panitia, User/Player, dan Penonton):
 * - Banner Status Tim (khusus User yang terdaftar)
 * - Stage Switcher (PanelStagePipeline)
 * - 3 Tab Kontekstual: Jadwal & Bracket/Lobby, Klasemen, Peserta & Roster
 * - Panitia: klik kotak match / kartu lobby langsung input skor + tombol Transisi Fase 1-klik.
 */
public class RuangTurnamenPanel extends JPanel {
    private static final String TAB_BRACKET = "BRACKET";
    private static final String TAB_KLASEMEN = "KLASEMEN";
    private static final String TAB_PESERTA = "PESERTA";

    private int turnamenId;
    private Turnamen turnamen;
    private FaseTurnamen faseTerpilih;
    private Integer userPesertaId;
    private boolean tampilBannerBaruDibuat;

    private final JPanel bannerSlot = new JPanel(new BorderLayout());
    private final JLabel lblGameBadge = new JLabel();
    private final EllipsisLabel lblJudul = EllipsisLabel.bold("Memuat Turnamen...", 22f);
    private final KodeTurnamenPill kodePillHeader = KodeTurnamenPill.header("-");
    private final JPanel badgesHeader = WrapLayout.panel(FlowLayout.RIGHT, 8, 4);
    private final TeksBungkus lblMeta = new TeksBungkus("", 12.5f, Tema.TEKS_REDUP, 1100);
    private final JPanel aksiHeader = WrapLayout.panel(FlowLayout.LEFT, 8, 4);
    private final PanelStagePipeline stageSwitcher = new PanelStagePipeline();

    private final SegmentedControl tabSegment = new SegmentedControl(
            "Jadwal & Bracket / Lobby", "Klasemen", "Peserta & Roster");

    private final CardLayout tabCard = new CardLayout();
    private final JPanel tabPanel = new JPanel(tabCard);
    private final JPanel isiBracket = new JPanel(new BorderLayout());
    private final JPanel isiKlasemen = new JPanel(new BorderLayout());
    private final JPanel isiPeserta = new JPanel(new BorderLayout());

    private record RoomBundle(Turnamen turnamen, UserBannerInfo banner, List<Team> teams, Map<Integer, UserAccount> userMap) {
    }

    public RuangTurnamenPanel(int turnamenId) {
        this(turnamenId, false);
    }

    public RuangTurnamenPanel(int turnamenId, boolean baruDibuat) {
        this(turnamenId, baruDibuat, null, null, null, null);
    }

    public RuangTurnamenPanel(
            Turnamen preloaded,
            boolean baruDibuat,
            List<Team> teams,
            Map<Integer, UserAccount> userMap) {
        this(preloaded.getId(), baruDibuat, preloaded, null, teams, userMap);
    }

    public RuangTurnamenPanel(
            Turnamen preloaded,
            boolean baruDibuat,
            UserBannerInfo preBanner,
            List<Team> teams,
            Map<Integer, UserAccount> userMap) {
        this(preloaded.getId(), baruDibuat, preloaded, preBanner, teams, userMap);
    }

    private RuangTurnamenPanel(
            int turnamenId,
            boolean baruDibuat,
            Turnamen preloaded,
            UserBannerInfo preBanner,
            List<Team> preTeams,
            Map<Integer, UserAccount> preUsers) {
        super(new BorderLayout(0, 12));
        this.turnamenId = turnamenId;
        this.tampilBannerBaruDibuat = baruDibuat;
        setBackground(Tema.HITAM);
        setBorder(Tema.padding(18, 22, 16, 22));

        bannerSlot.setOpaque(false);

        badgesHeader.add(kodePillHeader);
        ResponsiveHeaderPanel judulTopRow = new ResponsiveHeaderPanel(lblJudul, badgesHeader, 12, 4, 240);

        JPanel judulBox = new JPanel(new java.awt.GridBagLayout());
        judulBox.setOpaque(false);
        java.awt.GridBagConstraints jbc = new java.awt.GridBagConstraints();
        jbc.gridx = 0;
        jbc.weightx = 1.0;
        jbc.fill = java.awt.GridBagConstraints.HORIZONTAL;
        jbc.gridy = 0;
        judulBox.add(judulTopRow, jbc);
        jbc.gridy = 1;
        jbc.insets = new java.awt.Insets(4, 0, 0, 0);
        judulBox.add(lblMeta, jbc);

        JPanel titleWithBadge = new JPanel(new BorderLayout(14, 0));
        titleWithBadge.setOpaque(false);
        titleWithBadge.add(lblGameBadge, BorderLayout.WEST);
        titleWithBadge.add(judulBox, BorderLayout.CENTER);

        JScrollPane pipeScroll = Tema.gulir(stageSwitcher);
        pipeScroll.setPreferredSize(new Dimension(200, 92));
        pipeScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);

        tabSegment.setSegmentIcon(0, NavIcons.trophy(14, Tema.TEKS));
        tabSegment.setSegmentIcon(1, NavIcons.sliders(14, Tema.TEKS));
        tabSegment.setSegmentIcon(2, NavIcons.users(14, Tema.TEKS));
        tabSegment.addChangeListener(idx -> {
            if (idx == 0) tabCard.show(tabPanel, TAB_BRACKET);
            else if (idx == 1) tabCard.show(tabPanel, TAB_KLASEMEN);
            else tabCard.show(tabPanel, TAB_PESERTA);
        });

        JPanel tabBar = WrapLayout.panel(FlowLayout.LEFT, 0, 0);
        tabBar.add(tabSegment);

        JPanel northWrap = new JPanel();
        northWrap.setLayout(new BoxLayout(northWrap, BoxLayout.Y_AXIS));
        northWrap.setOpaque(false);
        bannerSlot.setAlignmentX(LEFT_ALIGNMENT);
        titleWithBadge.setAlignmentX(LEFT_ALIGNMENT);
        aksiHeader.setAlignmentX(LEFT_ALIGNMENT);
        pipeScroll.setAlignmentX(LEFT_ALIGNMENT);
        tabBar.setAlignmentX(LEFT_ALIGNMENT);

        northWrap.add(bannerSlot);
        northWrap.add(titleWithBadge);
        northWrap.add(Box.createVerticalStrut(6));
        northWrap.add(aksiHeader);
        northWrap.add(Box.createVerticalStrut(10));
        northWrap.add(pipeScroll);
        northWrap.add(Box.createVerticalStrut(10));
        northWrap.add(tabBar);

        isiBracket.setOpaque(false);
        isiKlasemen.setOpaque(false);
        isiPeserta.setOpaque(false);
        tabPanel.setOpaque(false);
        tabPanel.add(isiBracket, TAB_BRACKET);
        tabPanel.add(isiKlasemen, TAB_KLASEMEN);
        tabPanel.add(isiPeserta, TAB_PESERTA);

        add(northWrap, BorderLayout.NORTH);
        add(tabPanel, BorderLayout.CENTER);

        pilihTab(TAB_BRACKET);
        if (preloaded != null) {
            this.turnamen = preloaded;
            UserBannerInfo banner = preBanner;
            this.userPesertaId = banner != null ? banner.pesertaId() : null;
            renderBundle(new RoomBundle(
                    preloaded,
                    banner,
                    preTeams != null ? preTeams : List.of(),
                    preUsers != null ? preUsers : Map.of()));
        } else {
            muatTurnamen(turnamenId);
        }
    }

    public final void muatTurnamen(int id) {
        this.turnamenId = id;
        DbTask.run(this, () -> {
            Turnamen t = new TurnamenDAO().findByIdLengkap(id);
            if (t == null) {
                return null;
            }
            TournamentService svc = new TournamentService();
            UserBannerInfo banner = SessionContext.isPlayer()
                    ? svc.hitungBannerUser(t, SessionContext.getCurrentUser(), Kerangka.WAKTU)
                    : null;
            List<Team> teams = new TeamDAO().findByGameId(t.getGameId());
            Map<Integer, UserAccount> userMap = new HashMap<>();
            for (UserAccount ua : new UserDAO().findAllPlayers()) {
                userMap.put(ua.getId(), ua);
            }
            return new RoomBundle(t, banner, teams, userMap);
        }, bundle -> {
            if (bundle == null || bundle.turnamen() == null) {
                Pesan.peringatan(this, "Turnamen", "Data turnamen tidak ditemukan.");
                return;
            }
            this.turnamen = bundle.turnamen();
            this.userPesertaId = bundle.banner() != null ? bundle.banner().pesertaId() : null;
            renderBundle(bundle);
        });
    }

    private void renderBundle(RoomBundle bundle) {
        bannerSlot.removeAll();
        if (bundle.banner() != null) {
            bannerSlot.add(new BannerStatusTim(bundle.banner()), BorderLayout.CENTER);
            bannerSlot.setBorder(Tema.padding(0, 0, 12, 0));
        } else if (tampilBannerBaruDibuat && SessionContext.isPanitia()
                && turnamen.getStatus() == StatusTurnamen.PENDAFTARAN) {
            bannerSlot.add(buatBannerBaruDibuat(), BorderLayout.CENTER);
            bannerSlot.setBorder(Tema.padding(0, 0, 12, 0));
        } else {
            bannerSlot.setBorder(null);
        }

        GameProfile gp = turnamen.getGameProfile();
        lblGameBadge.setIcon(GameIcons.badgeIcon(gp != null ? gp.getKodeGame() : "", 46));
        String ringkasKhusus = turnamen.getSistemTurnamen() != null && turnamen.getSistemTurnamen().getAturanKhususRingkas() != null
                ? "  •  " + turnamen.getSistemTurnamen().getAturanKhususRingkas() : "";
        lblJudul.setText(turnamen.getNamaTurnamen());
        kodePillHeader.setKode(turnamen.getKodeTurnamen());
        lblMeta.setText((gp != null ? gp.getNamaGame() : "-") + " (" + turnamen.getLabelModeEfektif()
                + ")  •  " + turnamen.getSistemTurnamen().getNamaSistem()
                + "  •  Peserta: " + turnamen.getDaftarPeserta().size() + "/" + turnamen.getKuotaPeserta() + ringkasKhusus);
        lblMeta.revalidate();

        badgesHeader.removeAll();
        badgesHeader.add(kodePillHeader);
        badgesHeader.add(Lencana.dariStatus(turnamen.getStatus().name()));
        if (turnamen.getJuara() != null) {
            badgesHeader.add(new Lencana("JUARA: " + turnamen.getJuara().getNamaTampilan(),
                    Lencana.Jenis.AKTIF_UTAMA, StatusIcons.crown(13, Tema.TEKS)));
        }

        aksiHeader.removeAll();
        boolean isPanitia = SessionContext.isPanitia();
        if (isPanitia) {
            if (turnamen.getStatus() == StatusTurnamen.PENDAFTARAN) {
                Tombol btnReg = new Tombol("Daftarkan Peserta", Tombol.Jenis.SECONDARY, NavIcons.userPlus(14, Tema.TEKS));
                btnReg.addActionListener(e -> bukaDialogDaftar());
                Tombol btnStart = new Tombol("Mulai & Generate Jadwal", Tombol.Jenis.PRIMARY,
                        null, NavIcons.arrowRight(14, Tema.TEKS));
                String alasanMulai = TournamentService.alasanBelumSiapMulai(turnamen);
                btnStart.setEnabled(alasanMulai == null);
                btnStart.setToolTipText(alasanMulai != null ? alasanMulai : "Susun jadwal fase pertama secara otomatis");
                btnStart.addActionListener(e -> mulaiTurnamen());
                aksiHeader.add(btnReg);
                aksiHeader.add(btnStart);
            } else if (turnamen.getStatus() == StatusTurnamen.BERLANGSUNG) {
                FaseTurnamen aktif = turnamen.getFaseAktif();
                StageTransitionService stSvc = new StageTransitionService();
                if (stSvc.isFaseSiapTransisi(turnamen, aktif)) {
                    boolean adaNext = turnamen.getSistemTurnamen().getFaseBerikutnya(aktif) != null;
                    Tombol btnTrans = new Tombol(
                            adaNext ? "Kunci & Lanjut Fase" : "Selesaikan & Nobatkan Juara",
                            Tombol.Jenis.PRIMARY,
                            null,
                            adaNext ? NavIcons.arrowRight(14, Tema.TEKS) : StatusIcons.crown(14, Tema.TEKS));
                    btnTrans.addActionListener(e -> jalankanTransisiFase(aktif));
                    aksiHeader.add(btnTrans);
                }
            }
        } else if (SessionContext.isPlayer() && turnamen.getStatus() == StatusTurnamen.PENDAFTARAN && userPesertaId == null) {
            Tombol btnJoin = new Tombol("Daftar Turnamen Ini", Tombol.Jenis.PRIMARY, NavIcons.plus(14, Tema.TEKS));
            btnJoin.addActionListener(e -> bukaDialogDaftar());
            aksiHeader.add(btnJoin);
        }
        aksiHeader.setVisible(aksiHeader.getComponentCount() > 0);

        List<FaseTurnamen> stages = turnamen.getSistemTurnamen().getDaftarFase();
        int idxAktif = 0;
        if (faseTerpilih == null || stages.stream().noneMatch(f -> f.getId() == faseTerpilih.getId())) {
            faseTerpilih = turnamen.getFaseAktif();
        }
        for (int i = 0; i < stages.size(); i++) {
            if (faseTerpilih != null && stages.get(i).getId() == faseTerpilih.getId()) {
                idxAktif = i;
                break;
            }
        }
        Map<Integer, String> labelPesertaPerFase = new HashMap<>();
        int regCount = turnamen.getDaftarPeserta().size();
        for (int i = 0; i < stages.size(); i++) {
            FaseTurnamen f = stages.get(i);
            if (i == 0) {
                labelPesertaPerFase.put(f.getId(), regCount + "/" + turnamen.getKuotaPeserta() + " Peserta");
            } else {
                Set<Integer> pesertaUnikFase = new HashSet<>();
                for (Pertandingan m : turnamen.getPertandinganUntukFase(f.getId())) {
                    for (var h : m.getDaftarHasil()) {
                        if (h.getPesertaId() != null) {
                            pesertaUnikFase.add(h.getPesertaId());
                        }
                    }
                }
                labelPesertaPerFase.put(f.getId(), pesertaUnikFase.isEmpty()
                        ? "Slot " + f.getKapasitasFase() + " Peserta"
                        : pesertaUnikFase.size() + "/" + f.getKapasitasFase() + " Peserta");
            }
        }
        stageSwitcher.setStages(stages, idxAktif, labelPesertaPerFase, fase -> {
            this.faseTerpilih = fase;
            renderKontenFase(bundle.teams(), bundle.userMap());
        });

        renderKontenFase(bundle.teams(), bundle.userMap());
        revalidate();
        repaint();
    }

    private Kartu buatBannerBaruDibuat() {
        Kartu b = new Kartu(new BorderLayout())
                .warna(Tema.SURFACE_2, Tema.MERAH)
                .lengkung(12)
                .tebalGaris(1.4f);
        b.setBorder(Tema.padding(12, 18, 12, 16));

        JPanel kiri = new JPanel(new BorderLayout(12, 0));
        kiri.setOpaque(false);
        kiri.add(new JLabel(NavIcons.checkCircle(22, Tema.MERAH)), BorderLayout.WEST);

        JPanel teks = new JPanel(new BorderLayout(0, 2));
        teks.setOpaque(false);
        teks.add(EllipsisLabel.bold("Turnamen Baru Berhasil Dibuat!", 14f), BorderLayout.NORTH);
        teks.add(new TeksBungkus("Bagikan kode " + turnamen.getKodeTurnamen() + " kepada Player untuk bergabung lewat Gabung via Kode, "
                + "atau klik Daftarkan Peserta.", 12f, Tema.TEKS_REDUP, 560), BorderLayout.SOUTH);
        kiri.add(teks, BorderLayout.CENTER);

        Tombol btnSalin = new Tombol("Salin Kode", Tombol.Jenis.SECONDARY, NavIcons.copy(13, Tema.TEKS)).kecil();
        btnSalin.addActionListener(e -> KodeTurnamenPill.salinKeClipboard(this, turnamen.getKodeTurnamen()));

        Tombol btnTutup = new Tombol("", Tombol.Jenis.GHOST, NavIcons.close(13, Tema.TEKS_REDUP)).kecil();
        btnTutup.setPreferredSize(new Dimension(30, 30));
        btnTutup.setToolTipText("Tutup banner");
        btnTutup.addActionListener(e -> {
            tampilBannerBaruDibuat = false;
            bannerSlot.removeAll();
            bannerSlot.setBorder(null);
            revalidate();
            repaint();
        });

        JPanel kanan = WrapLayout.panel(FlowLayout.RIGHT, 8, 2);
        kanan.add(btnSalin);
        kanan.add(btnTutup);

        b.add(new ResponsiveHeaderPanel(kiri, kanan, 16, 8, 280), BorderLayout.CENTER);
        return b;
    }

    private void renderKontenFase(List<Team> teams, Map<Integer, UserAccount> userMap) {
        FaseTurnamen fase = faseTerpilih;
        if (fase == null) {
            return;
        }
        List<Pertandingan> matches = turnamen.getPertandinganUntukFase(fase.getId());
        boolean editable = SessionContext.isPanitia()
                && turnamen.getStatus() == StatusTurnamen.BERLANGSUNG
                && turnamen.getFaseAktif() != null
                && turnamen.getFaseAktif().getId() == fase.getId();

        // Tab 1: Bracket / Lobby / Swiss / Grup
        isiBracket.removeAll();
        if (turnamen.getStatus() == StatusTurnamen.PENDAFTARAN) {
            isiBracket.add(buatPanelOnboardingPendaftaran(fase), BorderLayout.CENTER);
        } else if (matches.isEmpty()) {
            isiBracket.add(new EmptyStatePanel(
                    "Jadwal Fase \"" + fase.getNamaFase() + "\" Belum Dibuat",
                    "Fase ini akan terbuka otomatis setelah fase sebelumnya dikunci.",
                    null, null), BorderLayout.CENTER);
        } else {
            isiBracket.add(RendererFactory.buatKomponenFase(
                    fase,
                    turnamen.getDaftarPeserta(),
                    matches,
                    editable,
                    userPesertaId,
                    m -> {
                        if (editable) {
                            bukaInputSkor(fase, m);
                        }
                    },
                    () -> generateRondeBerikutnya(fase, matches)), BorderLayout.CENTER);
        }

        // Tab 2: Klasemen
        isiKlasemen.removeAll();
        if (fase.getTipeFase() == TipeFase.KNOCKOUT || fase.getTipeFase() == TipeFase.GAUNTLET) {
            isiKlasemen.add(new EmptyStatePanel(
                    "Fase Gugur Berbasis Bracket",
                    "Fase ini menggunakan bagan eliminasi. Lihat alur kemenangan pada tab Jadwal & Bracket.",
                    null, null), BorderLayout.CENTER);
        } else if (matches.isEmpty()) {
            isiKlasemen.add(new EmptyStatePanel(
                    "Klasemen Belum Tersedia",
                    "Klasemen dihitung otomatis setelah pertandingan dimulai.",
                    null, null), BorderLayout.CENTER);
        } else {
            isiKlasemen.add(buatTabKlasemen(fase, matches), BorderLayout.CENTER);
        }

        // Tab 3: Peserta & Roster
        isiPeserta.removeAll();
        isiPeserta.add(buatTabPeserta(teams, userMap), BorderLayout.CENTER);

        revalidate();
        repaint();
    }

    private JScrollPane buatPanelOnboardingPendaftaran(FaseTurnamen fase) {
        int terdaftar = turnamen.getDaftarPeserta().size();
        int kuota = Math.max(1, turnamen.getKuotaPeserta());
        int sisa = Math.max(0, kuota - terdaftar);
        int minMulai = TournamentService.hitungMinimalPesertaMulai(turnamen);
        String alasanMulai = TournamentService.alasanBelumSiapMulai(turnamen);
        boolean isPanitia = SessionContext.isPanitia();

        JPanel stack = new JPanel();
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.setOpaque(false);

        // 1. Indikator Kuota Peserta Card
        Kartu kuotaCard = new Kartu(new BorderLayout(0, 10))
                .warna(Tema.SURFACE_1, Tema.BORDER_HALUS)
                .lengkung(12);
        kuotaCard.setBorder(Tema.padding(16, 20, 16, 20));
        kuotaCard.setAlignmentX(LEFT_ALIGNMENT);

        EllipsisLabel lblKuotaTitle = EllipsisLabel.bold(
                "Persiapan Turnamen — Tahap Pendaftaran (" + fase.getNamaFase() + ")", 15f);
        JLabel lblKuotaAngka = Tema.label(
                "Terdaftar: " + terdaftar + " / " + kuota + " (Min. " + minMulai + ")",
                Font.BOLD, 13f);
        lblKuotaAngka.setForeground(alasanMulai == null ? Tema.TEKS : Tema.MERAH);
        ResponsiveHeaderPanel kuotaHead = new ResponsiveHeaderPanel(lblKuotaTitle, lblKuotaAngka, 12, 4, 240);

        ProgressBarMerah prog = new ProgressBarMerah(terdaftar, kuota).tinggi(10);
        String hintKuota = alasanMulai == null
                ? "Kuota minimum terpenuhi! Anda masih bisa menambah hingga " + kuota + " peserta atau langsung menyusun jadwal."
                : alasanMulai + " Ajak pemain bergabung memakai Kode Turnamen atau daftarkan peserta secara manual.";
        TeksBungkus lblHint = new TeksBungkus(hintKuota, 12.5f, Tema.TEKS_REDUP, 860);

        kuotaCard.add(kuotaHead, BorderLayout.NORTH);
        kuotaCard.add(prog, BorderLayout.CENTER);
        kuotaCard.add(lblHint, BorderLayout.SOUTH);
        stack.add(kuotaCard);
        stack.add(Box.createVerticalStrut(14));

        // 2. Dua Kartu Aksi Berdampingan (otomatis turun ke 1 kolom jika jendela sempit)
        ResponsiveGridPanel gridAksi = new ResponsiveGridPanel(320, 2, 16, 16);
        gridAksi.setAlignmentX(LEFT_ALIGNMENT);

        // Kartu Aksi 1: Undang via Kode Turnamen (pill utama berada di Header, di sini kode + aksi salin ringkas)
        Kartu cardKode = new Kartu(new BorderLayout(0, 12))
                .warna(Tema.SURFACE_1, Tema.CRIMSON)
                .lengkung(12);
        cardKode.setBorder(Tema.padding(18, 20, 18, 20));

        JPanel hdrKode = new JPanel(new BorderLayout(8, 0));
        hdrKode.setOpaque(false);
        hdrKode.add(new JLabel(NavIcons.key(18, Tema.MERAH)), BorderLayout.WEST);
        hdrKode.add(EllipsisLabel.bold(isPanitia ? "1. Undang via Kode Turnamen" : "Kode Turnamen Resmi", 15f),
                BorderLayout.CENTER);

        JPanel bodyKode = new JPanel();
        bodyKode.setLayout(new BoxLayout(bodyKode, BoxLayout.Y_AXIS));
        bodyKode.setOpaque(false);
        EllipsisLabel lblBigKode = new EllipsisLabel(turnamen.getKodeTurnamen(), Font.BOLD, 20f, Tema.TEKS);
        lblBigKode.setFont(Tema.fontKode(20f));
        lblBigKode.setAlignmentX(LEFT_ALIGNMENT);
        TeksBungkus descKode = new TeksBungkus(
                "Bagikan kode di atas ke Player agar mereka bisa bergabung langsung dari menu Gabung via Kode.",
                12.5f, Tema.TEKS_REDUP, 420);
        descKode.setAlignmentX(LEFT_ALIGNMENT);
        bodyKode.add(lblBigKode);
        bodyKode.add(Box.createVerticalStrut(6));
        bodyKode.add(descKode);

        Tombol btnSalinKodeCard = new Tombol("Salin Kode Turnamen", Tombol.Jenis.SECONDARY, NavIcons.copy(14, Tema.TEKS));
        btnSalinKodeCard.addActionListener(e -> KodeTurnamenPill.salinKeClipboard(this, turnamen.getKodeTurnamen()));
        JPanel botKodeBtn = WrapLayout.panel(FlowLayout.LEFT, 0, 0);
        botKodeBtn.add(btnSalinKodeCard);

        cardKode.add(hdrKode, BorderLayout.NORTH);
        cardKode.add(bodyKode, BorderLayout.CENTER);
        cardKode.add(botKodeBtn, BorderLayout.SOUTH);
        gridAksi.add(cardKode);

        // Kartu Aksi 2: Tambah Peserta Manual (Panitia) / Status Pendaftaran (Player)
        Kartu cardAksi2 = new Kartu(new BorderLayout(0, 12))
                .warna(Tema.SURFACE_1, Tema.BORDER_HALUS)
                .lengkung(12);
        cardAksi2.setBorder(Tema.padding(18, 20, 18, 20));

        if (isPanitia) {
            JPanel hdrManual = new JPanel(new BorderLayout(8, 0));
            hdrManual.setOpaque(false);
            hdrManual.add(new JLabel(NavIcons.userPlus(18, Tema.MERAH)), BorderLayout.WEST);
            hdrManual.add(EllipsisLabel.bold("2. Tambahkan Peserta Manual", 15f), BorderLayout.CENTER);

            TeksBungkus descManual = new TeksBungkus(
                    "Pilih banyak pemain atau tim sekaligus melalui daftar checklist cepat (sisa kuota tersedia: "
                            + sisa + " slot). Anda juga dapat mengeluarkan peserta salah daftar di tab Peserta & Roster.",
                    12.5f, Tema.TEKS_REDUP, 420);

            Tombol btnPilihDaftar = new Tombol("+ Pilih & Daftarkan Peserta", Tombol.Jenis.PRIMARY,
                    NavIcons.userPlus(14, Tema.TEKS));
            btnPilihDaftar.setEnabled(sisa > 0);
            if (sisa <= 0) {
                btnPilihDaftar.setToolTipText("Kuota peserta sudah penuh.");
            }
            btnPilihDaftar.addActionListener(e -> bukaDialogDaftar());

            JPanel botBtn = WrapLayout.panel(FlowLayout.LEFT, 0, 0);
            botBtn.add(btnPilihDaftar);

            cardAksi2.add(hdrManual, BorderLayout.NORTH);
            cardAksi2.add(descManual, BorderLayout.CENTER);
            cardAksi2.add(botBtn, BorderLayout.SOUTH);
        } else {
            JPanel hdrUser = new JPanel(new BorderLayout(8, 0));
            hdrUser.setOpaque(false);
            hdrUser.add(new JLabel(NavIcons.ticket(18, Tema.MERAH)), BorderLayout.WEST);
            hdrUser.add(EllipsisLabel.bold("Status Keikutsertaan Anda", 15f), BorderLayout.CENTER);

            String descUserText;
            if (userPesertaId != null) {
                descUserText = "Anda sudah resmi terdaftar pada turnamen ini. Tunggu Panitia mengklik Mulai & Generate Jadwal.";
            } else if (sisa > 0) {
                descUserText = "Turnamen ini masih membuka pendaftaran (" + sisa + " slot tersisa). Klik tombol di bawah untuk mendaftar sekarang.";
            } else {
                descUserText = "Kuota turnamen telah penuh. Anda dapat memantau jadwal setelah turnamen dimulai.";
            }
            TeksBungkus descUser = new TeksBungkus(descUserText, 12.5f, Tema.TEKS_REDUP, 420);

            JPanel botBtn = WrapLayout.panel(FlowLayout.LEFT, 0, 0);
            if (SessionContext.isPlayer() && userPesertaId == null && sisa > 0) {
                Tombol btnGabung = new Tombol("Daftar Turnamen Ini", Tombol.Jenis.PRIMARY, NavIcons.userPlus(14, Tema.TEKS));
                btnGabung.addActionListener(e -> bukaDialogDaftar());
                botBtn.add(btnGabung);
            } else if (userPesertaId != null) {
                botBtn.add(new Lencana("TERDAFTAR DI TURNAMEN", Lencana.Jenis.AKTIF_UTAMA, NavIcons.check(13, Tema.TEKS)));
            }

            cardAksi2.add(hdrUser, BorderLayout.NORTH);
            cardAksi2.add(descUser, BorderLayout.CENTER);
            cardAksi2.add(botBtn, BorderLayout.SOUTH);
        }
        gridAksi.add(cardAksi2);
        stack.add(gridAksi);

        // 3. Footer Aksi Mulai & Generate Jadwal (Panitia)
        if (isPanitia) {
            stack.add(Box.createVerticalStrut(14));
            Kartu startBar = new Kartu(new BorderLayout())
                    .warna(Tema.SURFACE_2, alasanMulai == null ? Tema.MERAH : Tema.BORDER_HALUS)
                    .lengkung(12);
            startBar.setBorder(Tema.padding(14, 20, 14, 20));
            startBar.setAlignmentX(LEFT_ALIGNMENT);

            JPanel infoMulai = new JPanel(new BorderLayout(0, 3));
            infoMulai.setOpaque(false);
            infoMulai.add(EllipsisLabel.bold(alasanMulai == null
                            ? "Siap Dimulai! Susun Jadwal Fase Pertama"
                            : "Tombol Mulai Menunggu Syarat Kuota Minimum",
                    14f), BorderLayout.NORTH);
            infoMulai.add(new TeksBungkus(alasanMulai == null
                            ? "Sistem akan mengunci daftar peserta dan menyusun bagan / pairing / lobby fase \"" + fase.getNamaFase() + "\"."
                            : alasanMulai,
                    12f, alasanMulai == null ? Tema.TEKS_REDUP : Tema.MERAH, 560), BorderLayout.SOUTH);

            Tombol btnMulaiPanel = new Tombol("Mulai & Generate Jadwal", Tombol.Jenis.PRIMARY,
                    null, NavIcons.arrowRight(14, Tema.TEKS));
            btnMulaiPanel.setEnabled(alasanMulai == null);
            btnMulaiPanel.setToolTipText(alasanMulai != null ? alasanMulai : "Susun jadwal fase pertama secara otomatis");
            btnMulaiPanel.addActionListener(e -> mulaiTurnamen());

            startBar.add(new ResponsiveHeaderPanel(infoMulai, btnMulaiPanel, 16, 8, 260), BorderLayout.CENTER);
            stack.add(startBar);
        }

        PanelGulir wrap = new PanelGulir(new BorderLayout());
        wrap.setBackground(Tema.HITAM);
        wrap.setBorder(Tema.padding(2, 2, 24, 2));
        wrap.add(stack, BorderLayout.NORTH);
        return Tema.gulir(wrap);
    }

    private JScrollPane buatTabKlasemen(FaseTurnamen fase, List<Pertandingan> matches) {
        StandingsService stSvc = new StandingsService();
        Map<String, List<BarisKlasemen>> map = stSvc.hitungKlasemenFase(turnamen, fase, turnamen.getDaftarPeserta(), matches);
        AturanSkor aturan = fase.getAturanSkor();

        JPanel stack = new JPanel();
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.setOpaque(false);
        for (Map.Entry<String, List<BarisKlasemen>> e : map.entrySet()) {
            List<BarisKlasemen> rows = e.getValue();
            String[] cols = aturan.kolomKlasemen();
            TabelData tabel = new TabelData(cols).ratakanTengah(0);
            for (int c = 2; c < cols.length; c++) {
                tabel.ratakanTengah(c);
            }
            tabel.lebarKolom(0, 42).lebarKolom(1, 200);
            int cutoff = 0;
            for (int i = 0; i < rows.size(); i++) {
                BarisKlasemen b = rows.get(i);
                tabel.tambah(aturan.ekstrakBarisTabel(i + 1, b));
                if (b.isLolos()) {
                    cutoff++;
                }
            }
            tabel.setSorot(r -> r >= 0 && r < rows.size() && (rows.get(r).isLolos() || rows.get(r).isEligibleKunciJuara()));
            if (userPesertaId != null) {
                tabel.setBarisUser(r -> r >= 0 && r < rows.size() && rows.get(r).getPeserta().getId() == userPesertaId);
            }
            if (cutoff > 0 && cutoff < rows.size()) {
                tabel.setBatasLolos(cutoff);
            }
            Kartu card = Kerangka.kartu(e.getKey() + " (" + aturan.getRingkasanAturan(fase) + ")", Kerangka.tabelPas(tabel));
            card.setAlignmentX(LEFT_ALIGNMENT);
            stack.add(card);
            stack.add(Box.createVerticalStrut(14));
        }
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(Tema.HITAM);
        wrap.setBorder(Tema.padding(2, 2, 28, 2));
        wrap.add(stack, BorderLayout.NORTH);
        return Tema.gulir(wrap);
    }

    private String buatKeteranganPeserta(PesertaTurnamen p, List<Team> teams, Map<Integer, UserAccount> userMap) {
        String info;
        if (turnamen.isSoloEfektif()) {
            UserAccount ua = p.getUserId() != null && userMap != null ? userMap.get(p.getUserId()) : null;
            if (ua != null) {
                info = "@" + ua.getUsername() + " • ELO " + ua.getEloRating()
                        + " • Mode " + turnamen.getLabelModeEfektif();
            } else {
                info = "Solo (" + turnamen.getLabelModeEfektif() + ")";
            }
        } else {
            info = "-";
            if (p.getTeamId() != null) {
                for (Team t : teams) {
                    if (t.getId() == p.getTeamId()) {
                        List<String> names = new ArrayList<>();
                        for (TeamMember tm : t.getRoster()) {
                            names.add(tm.getNicknameIngame() + " (" + tm.getNamaRole() + ")");
                        }
                        String tag = t.getTagTim() != null && !t.getTagTim().isBlank() ? "[" + t.getTagTim() + "] " : "";
                        info = tag + t.getRoster().size() + " Anggota: " + String.join(", ", names);
                        break;
                    }
                }
            }
        }
        if (p.getIngameUid() != null && !p.getIngameUid().isBlank()) {
            info += "  [UID: " + p.getIngameUid()
                    + (p.getServerId() != null && !p.getServerId().isBlank() ? " (" + p.getServerId() + ")" : "") + "]";
        }
        if (p.getPoinHeadstart() > 0) {
            info += "  [Headstart +" + Pertandingan.formatAngka(p.getPoinHeadstart()) + "]";
        }
        return info;
    }

    private JPanel buatTabPeserta(List<Team> teams, Map<Integer, UserAccount> userMap) {
        List<PesertaTurnamen> pesertaList = turnamen.getDaftarPeserta();
        boolean bisaEditPeserta = SessionContext.isPanitia() && turnamen.getStatus() == StatusTurnamen.PENDAFTARAN;

        JPanel headBar = new JPanel(new BorderLayout(10, 0));
        headBar.setOpaque(false);
        headBar.add(EllipsisLabel.bold(
                "Daftar Peserta Turnamen (" + pesertaList.size() + "/" + turnamen.getKuotaPeserta() + ")", 15f),
                BorderLayout.CENTER);

        if (bisaEditPeserta) {
            Tombol btnAdd = new Tombol("+ Tambah Peserta", Tombol.Jenis.PRIMARY, NavIcons.userPlus(13, Tema.TEKS)).kecil();
            btnAdd.setEnabled(pesertaList.size() < turnamen.getKuotaPeserta());
            btnAdd.addActionListener(e -> bukaDialogDaftar());
            headBar.add(btnAdd, BorderLayout.EAST);
        }

        Kartu kartuUtama = new Kartu(new BorderLayout(0, 12))
                .warna(Tema.SURFACE_1, Tema.BORDER_HALUS)
                .lengkung(12);
        kartuUtama.setBorder(Tema.padding(16, 18, 16, 18));
        kartuUtama.add(headBar, BorderLayout.NORTH);

        if (bisaEditPeserta) {
            PanelGulir listPanel = new PanelGulir(null);
            listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
            listPanel.setBackground(Tema.HITAM);
            listPanel.setOpaque(true);
            listPanel.setBorder(Tema.padding(6, 4, 16, 4));

            if (pesertaList.isEmpty()) {
                listPanel.add(new EmptyStatePanel(
                        "Belum Ada Peserta Terdaftar",
                        "Bagikan kode " + turnamen.getKodeTurnamen() + " atau klik + Tambah Peserta untuk mengisi slot turnamen.",
                        "+ Tambah Peserta",
                        this::bukaDialogDaftar));
            } else {
                for (int i = 0; i < pesertaList.size(); i++) {
                    PesertaTurnamen p = pesertaList.get(i);
                    int seed = p.getSeedNomor() > 0 ? p.getSeedNomor() : (i + 1);
                    String detail = buatKeteranganPeserta(p, teams, userMap);

                    Kartu row = new Kartu(new BorderLayout(12, 0))
                            .warna(Tema.SURFACE_2, Tema.BORDER_HALUS)
                            .lengkung(10);
                    row.setBorder(Tema.padding(10, 14, 10, 14));
                    row.setAlignmentX(LEFT_ALIGNMENT);

                    JLabel lblSeed = Tema.label("#" + seed, Font.BOLD, 13f);
                    lblSeed.setFont(Tema.fontKode(13f));
                    lblSeed.setForeground(Tema.MERAH);
                    lblSeed.setPreferredSize(new Dimension(40, 24));

                    JPanel midInfo = new JPanel();
                    midInfo.setLayout(new BoxLayout(midInfo, BoxLayout.Y_AXIS));
                    midInfo.setOpaque(false);
                    EllipsisLabel lblNama = EllipsisLabel.bold(p.getNamaTampilan(), 13.5f);
                    lblNama.setAlignmentX(LEFT_ALIGNMENT);
                    EllipsisLabel lblDet = EllipsisLabel.plain(detail, 11.5f, Tema.TEKS_REDUP);
                    lblDet.setAlignmentX(LEFT_ALIGNMENT);
                    midInfo.add(lblNama);
                    midInfo.add(Box.createVerticalStrut(2));
                    midInfo.add(lblDet);

                    JPanel rightRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
                    rightRow.setOpaque(false);
                    rightRow.add(Lencana.dariStatus(p.getStatusPeserta().name()));
                    Tombol btnKick = new Tombol("Hapus", Tombol.Jenis.DANGER_OUTLINE, NavIcons.trash(13, Tema.MERAH)).kecil();
                    btnKick.setToolTipText("Keluarkan " + p.getNamaTampilan() + " dari turnamen");
                    btnKick.addActionListener(e -> hapusPeserta(p));
                    rightRow.add(btnKick);

                    row.add(lblSeed, BorderLayout.WEST);
                    row.add(midInfo, BorderLayout.CENTER);
                    row.add(rightRow, BorderLayout.EAST);
                    row.setMaximumSize(new Dimension(Integer.MAX_VALUE, Math.max(64, row.getPreferredSize().height)));

                    listPanel.add(row);
                    listPanel.add(Box.createVerticalStrut(8));
                }
            }
            JScrollPane sp = Tema.gulir(listPanel);
            sp.getViewport().setBackground(Tema.HITAM);
            kartuUtama.add(sp, BorderLayout.CENTER);
        } else {
            TabelData tabel = new TabelData("Seed", "Peserta / Tim", "Grup / Pot", "Status", "Roster / Keterangan")
                    .ratakanTengah(0, 3).lebarKolom(0, 60).lebarKolom(1, 200).lebarKolom(2, 120).lebarKolom(3, 120);

            for (int i = 0; i < pesertaList.size(); i++) {
                PesertaTurnamen p = pesertaList.get(i);
                int seed = p.getSeedNomor() > 0 ? p.getSeedNomor() : (i + 1);
                tabel.tambah("#" + seed,
                        p.getNamaTampilan(),
                        p.getGrupAwal() == null ? "-" : p.getGrupAwal(),
                        p.getStatusPeserta().name(),
                        buatKeteranganPeserta(p, teams, userMap));
            }
            if (userPesertaId != null) {
                tabel.setBarisUser(r -> r >= 0 && r < pesertaList.size() && pesertaList.get(r).getId() == userPesertaId);
            }
            JScrollPane sp = Tema.gulir(tabel);
            sp.getViewport().setBackground(Tema.PERMUKAAN);
            kartuUtama.add(sp, BorderLayout.CENTER);
        }

        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);
        panel.add(kartuUtama, BorderLayout.CENTER);
        return panel;
    }

    private void hapusPeserta(PesertaTurnamen target) {
        if (target == null) {
            return;
        }
        if (!Pesan.konfirmasi(this, "Keluarkan Peserta",
                "Keluarkan \"" + target.getNamaTampilan() + "\" dari daftar peserta turnamen?")) {
            return;
        }
        DbTask.run(this, () -> {
            new TournamentService().hapusPesertaDariTurnamen(turnamenId, target.getId());
            return Boolean.TRUE;
        }, ok -> {
            ToastNotification.tampil(this, target.getNamaTampilan() + " dikeluarkan.");
            muatTurnamen(turnamenId);
        }, err -> Pesan.peringatan(this, "Keluarkan Peserta", err.getMessage()));
    }

    public void pilihTabPeserta() {
        pilihTab(TAB_PESERTA);
    }

    private void pilihTab(String tab) {
        tabCard.show(tabPanel, tab);
        int idx = TAB_BRACKET.equals(tab) ? 0 : TAB_KLASEMEN.equals(tab) ? 1 : 2;
        tabSegment.setSelectedIndex(idx);
    }

    private void bukaDialogDaftar() {
        List<PesertaTurnamen> baru = new DialogDaftarTurnamen(SwingUtilities.getWindowAncestor(this), turnamen).tampilkanBanyak();
        if (!baru.isEmpty()) {
            String msg = baru.size() == 1
                    ? baru.get(0).getNamaTampilan() + " berhasil terdaftar!"
                    : baru.size() + " peserta berhasil didaftarkan!";
            ToastNotification.tampil(this, msg);
            muatTurnamen(turnamenId);
        }
    }

    private void mulaiTurnamen() {
        if (!Pesan.konfirmasi(this, "Mulai Turnamen",
                "Generate jadwal fase pertama untuk " + turnamen.getDaftarPeserta().size() + " peserta dan mulai turnamen?")) {
            return;
        }
        DbTask.run(this, () -> {
            new TournamentService().mulaiTurnamen(turnamen);
            return Boolean.TRUE;
        }, ok -> {
            ToastNotification.tampil(this, "Jadwal berhasil dibuat! Turnamen resmi BERLANGSUNG.");
            muatTurnamen(turnamenId);
        }, err -> Pesan.peringatan(this, "Mulai Turnamen", err.getMessage()));
    }

    private void bukaInputSkor(FaseTurnamen fase, Pertandingan m) {
        if (!m.isSiapDimainkan()) {
            Pesan.info(this, "Belum Siap", "Slot peserta untuk pertandingan " + m.getKodeMatch() + " belum lengkap.");
            return;
        }
        boolean saved;
        if (fase.getTipeFase() == TipeFase.LOBBY_POINTS || m.getDaftarHasil().size() > 2) {
            saved = new DialogInputSkorLobby(SwingUtilities.getWindowAncestor(this), turnamen, fase, m).tampilkan();
        } else {
            saved = new DialogInputSkorH2H(SwingUtilities.getWindowAncestor(this), turnamen, fase, m).tampilkan();
        }
        if (saved) {
            ToastNotification.tampil(this, "Skor " + m.getKodeMatch() + " tersimpan ke MariaDB!");
            muatTurnamen(turnamenId);
        }
    }

    private void generateRondeBerikutnya(FaseTurnamen fase, List<Pertandingan> matches) {
        DbTask.run(this, () -> {
            List<Pertandingan> next;
            if (fase.getTipeFase() == TipeFase.LOBBY_POINTS) {
                next = new LobbyPointsEngine().generateNextReseedRound(
                        turnamen, fase, turnamen.getDaftarPeserta(), matches);
            } else if (fase.getTipeFase() == TipeFase.ARENA_TIMED) {
                next = new ArenaTimedEngine().generateNextArenaBatch(
                        turnamen, fase, turnamen.getDaftarPeserta(), matches);
            } else {
                next = new SwissPairingService().generateNextRound(
                        turnamen, fase, turnamen.getDaftarPeserta(), matches);
            }
            new PertandinganDAO().insertPertandinganBatch(next);
            turnamen.getDaftarPertandingan().addAll(next);
            new MatchService().sinkronStatusSwiss3W3L(turnamen, fase);
            return next.size();
        }, count -> {
            ToastNotification.tampil(this, count + " jadwal ronde/sesi berikutnya berhasil dibuat!");
            muatTurnamen(turnamenId);
        }, err -> Pesan.peringatan(this, "Generate Ronde Berikutnya", err.getMessage()));
    }

    private void jalankanTransisiFase(FaseTurnamen aktif) {
        if (!Pesan.konfirmasi(this, "Transisi Fase",
                "Kunci hasil fase \"" + aktif.getNamaFase() + "\" dan lanjutkan peserta lolos?")) {
            return;
        }
        DbTask.run(this, () -> new StageTransitionService().lanjutKeFaseBerikutnya(turnamen, aktif), msg -> {
            ToastNotification.tampil(this, msg);
            faseTerpilih = null;
            muatTurnamen(turnamenId);
        }, err -> Pesan.peringatan(this, "Transisi Fase", err.getMessage()));
    }
}

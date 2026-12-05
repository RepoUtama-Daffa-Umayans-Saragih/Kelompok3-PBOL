package arenaforge.sim;

import arenaforge.LoginDialog;
import arenaforge.SessionContext;
import arenaforge.Tema;
import arenaforge.halaman.BerandaPanel;
import arenaforge.halaman.DaftarTurnamenPanel;
import arenaforge.halaman.DialogDaftarTurnamen;
import arenaforge.halaman.DialogInputSkorH2H;
import arenaforge.halaman.DialogInputSkorLobby;
import arenaforge.halaman.DialogPengaturanDB;
import arenaforge.halaman.GameHubPanel;
import arenaforge.halaman.Kerangka;
import arenaforge.halaman.RuangTurnamenPanel;
import arenaforge.halaman.SystemExplorerPanel;
import arenaforge.halaman.TimDanPlayerPanel;
import arenaforge.halaman.WizardSistemBaru;
import arenaforge.model.AturanEliminasi;
import arenaforge.model.FaseTurnamen;
import arenaforge.model.GameProfile;
import arenaforge.model.GameRole;
import arenaforge.model.HasilPesertaMatch;
import arenaforge.model.KategoriSistem;
import arenaforge.model.Pertandingan;
import arenaforge.model.PesertaTurnamen;
import arenaforge.model.RoleAkun;
import arenaforge.model.SistemTurnamen;
import arenaforge.model.StatusMatch;
import arenaforge.model.StatusTurnamen;
import arenaforge.model.Team;
import arenaforge.model.TeamMember;
import arenaforge.model.TipeFase;
import arenaforge.model.TipePeserta;
import arenaforge.model.TipeSkor;
import arenaforge.model.Turnamen;
import arenaforge.model.UserAccount;
import arenaforge.service.TournamentService.UserBannerInfo;
import arenaforge.ui.BreadcrumbBar;
import arenaforge.ui.CustomTitleBar;
import arenaforge.ui.EllipsisLabel;
import arenaforge.ui.EmptyStatePanel;
import arenaforge.ui.Kartu;
import arenaforge.ui.KodeTurnamenPill;
import arenaforge.ui.Lencana;
import arenaforge.ui.SegmentedControl;
import arenaforge.ui.Tombol;
import arenaforge.ui.icons.ArenaForgeBrand;
import arenaforge.ui.icons.NavIcons;
import arenaforge.ui.icons.StatusIcons;
import arenaforge.user.BannerStatusTim;
import arenaforge.user.DialogGabungKode;
import arenaforge.user.ProfilStatistikPanel;
import arenaforge.user.TurnamenSayaPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.Window;
import java.lang.reflect.InvocationTargetException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.CellRendererPane;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JViewport;
import javax.swing.ScrollPaneConstants;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;

/**
 * Headless & Desktop Layout Collision Detector ArenaForge.
 * Mengaudit seluruh layar utama dan dialog pada viewport:
 * 1024x700 (layar laptop kecil), 1240x760 (standar), dan 1440x900 (lebar).
 * Memastikan:
 * 1. ZERO Sibling Overlap (area irisan > 1px pada non-overlay container)
 * 2. ZERO Button / Badge Clipping (actual < preferred pada Tombol, Lencana, KodeTurnamenPill, SegmentedControl)
 * 3. ZERO Out-of-Bounds Overflow + ZERO raw JLabel text truncation.
 */
public final class VerifyLayoutBounds {
    private static final int[][] VIEWPORTS = {
        {1024, 700},
        {1240, 760},
        {1440, 900}
    };

    private VerifyLayoutBounds() {
    }

    public static void main(String[] args) throws Exception {
        Tema.terapkan();
        final List<String> allViolations = new ArrayList<>();
        Runnable suite = () -> allViolations.addAll(runSuite());
        if (SwingUtilities.isEventDispatchThread()) {
            suite.run();
        } else {
            try {
                SwingUtilities.invokeAndWait(suite);
            } catch (InterruptedException | InvocationTargetException ex) {
                throw new RuntimeException(ex);
            }
        }
        if (!allViolations.isEmpty()) {
            System.err.println("=== LAYOUT COLLISION / CLIPPING VIOLATIONS DETECTED (" + allViolations.size() + ") ===");
            for (String v : allViolations) {
                System.err.println("  [FAIL] " + v);
            }
            System.exit(1);
        }
        System.out.println("=== ALL LAYOUT COLLISION, CLIPPING & OVERFLOW CHECKS PASSED (0 VIOLATIONS) ===");
    }

    private static List<String> runSuite() {
        List<String> totalViolations = new ArrayList<>();
        Fixture fx = buildFixture();
        try {
            SessionContext.setCurrentUser(fx.admin);

            // 1. BerandaPanel
            BerandaPanel beranda = new BerandaPanel(() -> {}, t -> {}, false);
            beranda.tampilkanRingkasanUji(6, 39, 5, 18, fx.tournaments);
            checkPanelAllViewports("BerandaPanel", beranda, totalViolations);

            // 2. BerandaPanel inside 232px Sidebar + 56px Topbar App Shell
            JPanel shellBeranda = wrapInAppShell("Beranda ArenaForge Panjang — Navigation Check", beranda);
            checkPanelAllViewports("Shell(232px)+BerandaPanel", shellBeranda, totalViolations);

            // 3. RuangTurnamenPanel (PENDAFTARAN 0 peserta + Banner Baru Dibuat -> Onboarding + Tab Peserta EmptyState)
            RuangTurnamenPanel roomReg = new RuangTurnamenPanel(fx.turnPendaftaran0, true, fx.teams, fx.userMap);
            checkPanelAllViewports("RuangTurnamenPanel(PENDAFTARAN-Onboarding)", roomReg, totalViolations);

            roomReg.pilihTabPeserta();
            checkPanelAllViewports("RuangTurnamenPanel(PENDAFTARAN-TabPesertaEmpty)", roomReg, totalViolations);

            // 4. RuangTurnamenPanel (PENDAFTARAN 6/8 inside 232px Sidebar Shell -> Tab Peserta filled)
            RuangTurnamenPanel roomFilled = new RuangTurnamenPanel(fx.turnBerlangsung, false, fx.teams, fx.userMap);
            checkPanelAllViewports("RuangTurnamenPanel(BERLANGSUNG)", roomFilled, totalViolations);
            JPanel shellRoom = wrapInAppShell("Turnamen Aktif — " + fx.turnBerlangsung.getNamaTurnamen(), roomFilled);
            checkPanelAllViewports("Shell(232px)+RuangTurnamenPanel", shellRoom, totalViolations);

            // 5. GameHubPanel (6 games)
            GameHubPanel hub = new GameHubPanel(g -> {}, false);
            hub.setDataUji(fx.games, Map.of(1, 2, 2, 1, 5, 3, 6, 1));
            checkPanelAllViewports("GameHubPanel", hub, totalViolations);

            // 6. SystemExplorerPanel
            SystemExplorerPanel sysExp = new SystemExplorerPanel(fx.games.get(0), g -> {}, (g, s) -> {});
            checkPanelAllViewports("SystemExplorerPanel", sysExp, totalViolations);

            // 7. DaftarTurnamenPanel (Panitia)
            DaftarTurnamenPanel daftar = new DaftarTurnamenPanel(null, null, t -> {}, null, null, false);
            daftar.setDaftarUji(fx.tournaments);
            checkPanelAllViewports("DaftarTurnamenPanel(Panitia)", daftar, totalViolations);

            // 8. EmptyStatePanel (+ Tambah Peserta)
            EmptyStatePanel empty = new EmptyStatePanel(
                    "Belum Ada Peserta Terdaftar",
                    "Bagikan kode EFOOTBALL-867Z atau klik + Tambah Peserta untuk mengisi slot turnamen.",
                    "+ Tambah Peserta",
                    () -> {});
            checkPanelAllViewports("EmptyStatePanel(+ Tambah Peserta)", empty, totalViolations);

            // 9. TimDanPlayerPanel
            TimDanPlayerPanel timAdmin = new TimDanPlayerPanel(false);
            timAdmin.setDataUji(fx.teams, fx.games, new ArrayList<>(fx.userMap.values()));
            checkPanelAllViewports("TimDanPlayerPanel", timAdmin, totalViolations);

            // 10. Player Views: TurnamenSayaPanel, BannerStatusTim, ProfilStatistikPanel
            SessionContext.setCurrentUser(fx.user1);
            TurnamenSayaPanel turnSaya = new TurnamenSayaPanel(t -> {}, () -> {}, () -> {}, false);
            turnSaya.setDaftarUji(fx.tournaments);
            checkPanelAllViewports("TurnamenSayaPanel(Player)", turnSaya, totalViolations);

            BannerStatusTim banner = new BannerStatusTim(new UserBannerInfo(
                    1,
                    "[VGD] Vanguard Esports Division Alpha",
                    "SEDANG BERTANDING",
                    "Peringkat #1 Grup A • 3M - 0K (Game Win +6) • Menunggu Upper Final",
                    "[VGD] Vanguard Alpha vs [RRQ] Rex Regum Qeon Hoshi",
                    "Sab 6 Des, 19.30 WIB",
                    false,
                    false));
            checkPanelAllViewports("BannerStatusTim", banner, totalViolations);

            ProfilStatistikPanel profil = new ProfilStatistikPanel(false);
            profil.setStatistikUji(1785, 6, 3, 19, 2, 4);
            checkPanelAllViewports("ProfilStatistikPanel", profil, totalViolations);

            // 11. WizardSistemBaru Steps 0..3
            SessionContext.setCurrentUser(fx.admin);
            WizardSistemBaru wizard = new WizardSistemBaru(fx.games.get(0), (g, s) -> {}, () -> {});
            for (int step = 0; step < 4; step++) {
                wizard.pilihStepUji(step);
                checkPanelAllViewports("WizardSistemBaru(Step" + (step + 1) + ")", wizard, totalViolations);
            }

            // 12. Desktop Dialogs (saat non-headless)
            if (!GraphicsEnvironment.isHeadless()) {
                LoginDialog login = new LoginDialog();
                auditWindow("LoginDialog", login, totalViolations);
                login.dispose();

                DialogPengaturanDB dbDlg = new DialogPengaturanDB(null);
                auditWindow("DialogPengaturanDB", dbDlg, totalViolations);
                dbDlg.dispose();

                DialogInputSkorH2H h2hCatur = new DialogInputSkorH2H(null, fx.turnCaturKo, fx.faseCaturKo, fx.matchCaturKo);
                auditWindow("DialogInputSkorH2H(CaturKO+Armageddon)", h2hCatur, totalViolations);
                h2hCatur.dispose();

                DialogInputSkorH2H h2hSwiss = new DialogInputSkorH2H(null, fx.turnCaturSwiss, fx.faseCaturSwiss, fx.matchCaturKo);
                auditWindow("DialogInputSkorH2H(Catur1Partai)", h2hSwiss, totalViolations);
                h2hSwiss.dispose();

                DialogInputSkorLobby lobbyDlg = new DialogInputSkorLobby(null, fx.turnLobby, fx.faseLobby, fx.matchLobby);
                auditWindow("DialogInputSkorLobby", lobbyDlg, totalViolations);
                lobbyDlg.dispose();

                SessionContext.setCurrentUser(fx.user1);
                DialogGabungKode gabungInit = new DialogGabungKode(null, () -> {});
                auditWindow("DialogGabungKode(Initial)", gabungInit, totalViolations);
                gabungInit.tampilkanPreviewUji(fx.turnPendaftaran4, null, fx.teams);
                auditWindow("DialogGabungKode(Preview)", gabungInit, totalViolations);
                gabungInit.dispose();

                SessionContext.setCurrentUser(fx.admin);
                DialogDaftarTurnamen daftarBatch = new DialogDaftarTurnamen(null, fx.turnPendaftaran0, false);
                daftarBatch.setKandidatSoloUji(new ArrayList<>(fx.userMap.values()));
                auditWindow("DialogDaftarTurnamen(PanitiaMultiSelect)", daftarBatch, totalViolations);
                daftarBatch.dispose();
            } else {
                System.out.println("[INFO] Headless mode: skipping Window/JDialog realization checks (panels & shell fully audited).");
            }
        } finally {
            SessionContext.clear();
        }
        return totalViolations;
    }

    private static void checkPanelAllViewports(String name, Component comp, List<String> allViolations) {
        JPanel host = new JPanel(new BorderLayout());
        host.setBackground(Tema.HITAM);
        host.add(comp, BorderLayout.CENTER);

        for (int[] vp : VIEWPORTS) {
            int vw = vp[0];
            int vh = vp[1];
            host.setSize(vw, vh);
            convergeLayout(host);

            List<String> local = new ArrayList<>();
            auditContainer(host, host, name + "@" + vw + "x" + vh, local);
            if (local.isEmpty()) {
                System.out.println("[LAYOUT PASS] " + name + " @ " + vw + "x" + vh + " (0 violations)");
            } else {
                System.out.println("[LAYOUT FAIL] " + name + " @ " + vw + "x" + vh + " (" + local.size() + " violations)");
                allViolations.addAll(local);
            }
        }
        host.removeAll();
    }

    private static void auditWindow(String name, Window win, List<String> allViolations) {
        convergeLayout(win);
        List<String> local = new ArrayList<>();
        Container root = (win instanceof javax.swing.RootPaneContainer rpc) ? rpc.getContentPane() : win;
        auditContainer(root, root, name + "@" + win.getWidth() + "x" + win.getHeight(), local);
        if (local.isEmpty()) {
            System.out.println("[LAYOUT PASS] " + name + " (" + win.getWidth() + "x" + win.getHeight() + ", 0 violations)");
        } else {
            System.out.println("[LAYOUT FAIL] " + name + " (" + local.size() + " violations)");
            allViolations.addAll(local);
        }
    }

    private static void convergeLayout(Component root) {
        for (int pass = 0; pass < 6; pass++) {
            root.invalidate();
            invalidateContainers(root);
            root.validate();
            doLayoutDown(root);
        }
        root.invalidate();
        invalidateContainers(root);
        root.validate();
    }

    private static void invalidateContainers(Component c) {
        if (c instanceof Container ct) {
            ct.invalidate();
            for (Component child : ct.getComponents()) {
                if (child.isVisible()) {
                    invalidateContainers(child);
                }
            }
        }
    }

    private static void doLayoutDown(Component c) {
        if (c instanceof Container ct) {
            ct.doLayout();
            for (Component child : ct.getComponents()) {
                if (child.isVisible()) {
                    doLayoutDown(child);
                }
            }
        }
    }

    private static void auditContainer(Component root, Container parent, String path, List<String> out) {
        if (!parent.isVisible() || parent instanceof CellRendererPane) {
            return;
        }
        if (parent instanceof JScrollBar || parent instanceof JComboBox<?> || parent instanceof JList<?>) {
            return;
        }
        Component[] children = parent.getComponents();
        List<Component> vis = new ArrayList<>();
        for (Component c : children) {
            if (c.isVisible()) {
                vis.add(c);
            }
        }

        // 1. Sibling overlap check (hanya layer sama bila JLayeredPane, dan non-CardLayout hidden sudah terfilter isVisible)
        for (int i = 0; i < vis.size(); i++) {
            Component a = vis.get(i);
            Rectangle ra = a.getBounds();
            if (ra.width <= 0 || ra.height <= 0 || a instanceof Box.Filler || a instanceof JScrollBar) {
                continue;
            }
            for (int j = i + 1; j < vis.size(); j++) {
                Component b = vis.get(j);
                Rectangle rb = b.getBounds();
                if (rb.width <= 0 || rb.height <= 0 || b instanceof Box.Filler || b instanceof JScrollBar) {
                    continue;
                }
                if (parent instanceof JLayeredPane lp && lp.getLayer(a) != lp.getLayer(b)) {
                    continue;
                }
                Rectangle inter = ra.intersection(rb);
                if (!inter.isEmpty() && inter.width > 1 && inter.height > 1) {
                    out.add(String.format(
                            "%s OVERLAP in %s: [%s %s] intersects [%s %s] overlap=%s",
                            path, shortName(parent), describe(a), rectStr(ra), describe(b), rectStr(rb), rectStr(inter)));
                }
            }
        }

        // 2. Children bounds overflow & component self clipping checks
        for (Component c : vis) {
            if (c instanceof JScrollBar || c instanceof CellRendererPane) {
                continue;
            }
            Rectangle r = c.getBounds();
            boolean insideViewport = parent instanceof JViewport;

            if (!insideViewport) {
                int pw = parent.getWidth();
                int ph = parent.getHeight();
                if (pw > 0 && ph > 0 && !(parent.getLayout() instanceof CardLayout)) {
                    if (r.x < -1 || r.y < -1 || r.x + r.width > pw + 1 || r.y + r.height > ph + 1) {
                        out.add(String.format(
                                "%s OUT_OF_BOUNDS in %s (%dx%d): child [%s %s]",
                                path, shortName(parent), pw, ph, describe(c), rectStr(r)));
                    }
                }
            } else {
                // Di dalam JViewport, izinkan scroll vertikal (dan horizontal bila horizontal scrollbar aktif + tidak tracksViewportWidth),
                // tetapi larang overflow horizontal jika views track viewport width atau horizontal scrollbar NONE
                boolean tracksW = (c instanceof Scrollable sc && sc.getScrollableTracksViewportWidth());
                boolean hNever = parent.getParent() instanceof JScrollPane sp
                        && sp.getHorizontalScrollBarPolicy() == ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER;
                if ((tracksW || hNever) && parent.getWidth() > 0 && r.width > parent.getWidth() + 1) {
                    out.add(String.format(
                            "%s VIEWPORT_HORIZONTAL_OVERFLOW (%d > %d): view [%s]",
                            path, r.width, parent.getWidth(), describe(c)));
                }
            }

            // Button / Badge / Pill / SegmentedControl clipping check
            if (isInteractiveFixedWidget(c)) {
                Dimension pref = c.getPreferredSize();
                if (r.width + 1 < pref.width || r.height + 1 < pref.height) {
                    out.add(String.format(
                            "%s CLIPPED_WIDGET [%s]: actual=%dx%d < pref=%dx%d",
                            path, describe(c), r.width, r.height, pref.width, pref.height));
                }
            }

            // Raw JLabel text truncation check (EllipsisLabel diizinkan memendekkan teks dengan elipsis bersih)
            if (c instanceof JLabel lbl && !(c instanceof EllipsisLabel) && lbl.getText() != null && !lbl.getText().isBlank()) {
                FontMetrics fm = lbl.getFontMetrics(lbl.getFont());
                Insets ins = lbl.getInsets();
                int icW = lbl.getIcon() != null ? lbl.getIcon().getIconWidth() + lbl.getIconTextGap() : 0;
                int needed = ins.left + ins.right + icW + fm.stringWidth(lbl.getText());
                if (r.width + 1 < needed) {
                    out.add(String.format(
                            "%s RAW_LABEL_TRUNCATED [%s]: actualW=%d < neededW=%d (use EllipsisLabel or TeksBungkus)",
                            path, describe(c), r.width, needed));
                }
            }

            if (c instanceof Container childCt && !(c instanceof JTable) && !(c instanceof JComboBox<?>) && !(c instanceof JList<?>)) {
                auditContainer(root, childCt, path + " > " + shortName(c), out);
            }
        }
    }

    private static boolean isInteractiveFixedWidget(Component c) {
        if (c instanceof Tombol || c instanceof Lencana || c instanceof KodeTurnamenPill || c instanceof SegmentedControl) {
            return true;
        }
        return c instanceof JButton && SwingUtilities.getAncestorOfClass(KodeTurnamenPill.class, c) != null;
    }

    private static String shortName(Component c) {
        String s = c.getClass().getSimpleName();
        return s.isEmpty() ? c.getClass().getName() : s;
    }

    private static String describe(Component c) {
        String cls = shortName(c);
        if (c instanceof JButton btn) {
            return cls + "(\"" + btn.getText() + "\")";
        }
        if (c instanceof JLabel lbl) {
            return cls + "(\"" + lbl.getText() + "\")";
        }
        if (c instanceof KodeTurnamenPill kp) {
            return cls + "(\"" + kp.getKode() + "\")";
        }
        return cls;
    }

    private static String rectStr(Rectangle r) {
        return "(" + r.x + "," + r.y + "," + r.width + "x" + r.height + ")";
    }

    private static JPanel wrapInAppShell(String crumbTitle, JComponent content) {
        JPanel shell = new JPanel(new BorderLayout());
        shell.setBackground(Tema.HITAM);
        shell.add(new CustomTitleBar(null, "ArenaForge — Shell Verification", false), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(Tema.HITAM);

        JPanel sidebar = new JPanel(new BorderLayout(0, 12));
        sidebar.setBackground(Tema.SURFACE_1);
        sidebar.setPreferredSize(new Dimension(232, 0));
        sidebar.setBorder(Tema.padding(18, 14, 14, 14));
        JPanel brand = new JPanel(new BorderLayout(10, 0));
        brand.setOpaque(false);
        brand.add(new JLabel(ArenaForgeBrand.emblem(32)), BorderLayout.WEST);
        brand.add(EllipsisLabel.bold("ARENAFORGE", 15f), BorderLayout.CENTER);
        sidebar.add(brand, BorderLayout.NORTH);

        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setOpaque(false);
        for (String m : List.of("Beranda", "Game & Sistem", "Turnamen Aktif", "Data Tim & Player")) {
            Tombol t = new Tombol(m, Tombol.Jenis.MENU, NavIcons.trophy(15, Tema.TEKS));
            t.setAlignmentX(Component.LEFT_ALIGNMENT);
            menu.add(t);
            menu.add(Box.createVerticalStrut(4));
        }
        sidebar.add(menu, BorderLayout.CENTER);
        sidebar.add(new Tombol("Keluar Akun", Tombol.Jenis.DANGER_OUTLINE, NavIcons.logout(13, Tema.MERAH)).kecil().lebarPenuh(),
                BorderLayout.SOUTH);

        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setBackground(Tema.HITAM);
        topBar.setPreferredSize(new Dimension(0, 56));
        topBar.setBorder(Tema.padding(0, 20, 0, 20));
        BreadcrumbBar bc = new BreadcrumbBar();
        bc.setPath(List.of(
                new BreadcrumbBar.Crumb("Beranda", null),
                new BreadcrumbBar.Crumb(crumbTitle, null)));
        topBar.add(bc, BorderLayout.CENTER);
        Kartu dbPill = new Kartu(new FlowLayout(FlowLayout.LEFT, 6, 4)).warna(Tema.SURFACE_1, Tema.BORDER_HALUS).lengkung(14);
        dbPill.setBorder(Tema.padding(2, 10, 2, 10));
        dbPill.add(new JLabel(StatusIcons.liveDot(9)));
        dbPill.add(Tema.label("MariaDB Aktif", Font.BOLD, 11.5f));
        JPanel rightTop = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        rightTop.setOpaque(false);
        rightTop.add(dbPill);
        topBar.add(rightTop, BorderLayout.EAST);

        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.setBackground(Tema.HITAM);
        centerWrap.add(topBar, BorderLayout.NORTH);
        centerWrap.add(content, BorderLayout.CENTER);

        body.add(sidebar, BorderLayout.WEST);
        body.add(centerWrap, BorderLayout.CENTER);
        shell.add(body, BorderLayout.CENTER);
        return shell;
    }

    private static final class Fixture {
        UserAccount admin;
        UserAccount user1;
        Map<Integer, UserAccount> userMap = new LinkedHashMap<>();
        List<GameProfile> games = new ArrayList<>();
        List<Team> teams = new ArrayList<>();
        List<Turnamen> tournaments = new ArrayList<>();
        Turnamen turnPendaftaran0;
        Turnamen turnPendaftaran4;
        Turnamen turnBerlangsung;
        Turnamen turnCaturKo;
        FaseTurnamen faseCaturKo;
        Pertandingan matchCaturKo;
        Turnamen turnCaturSwiss;
        FaseTurnamen faseCaturSwiss;
        Turnamen turnLobby;
        FaseTurnamen faseLobby;
        Pertandingan matchLobby;
    }

    private static Fixture buildFixture() {
        Fixture fx = new Fixture();
        fx.admin = new UserAccount(1, "admin", "Admin Panitia ArenaForge", RoleAkun.PANITIA, 1200);
        fx.user1 = new UserAccount(10, "user1", "Pro Player Nusantara #1", RoleAkun.USER, 1785);
        for (int i = 0; i < 8; i++) {
            UserAccount ua = new UserAccount(10 + i, "user" + (i + 1), "Grandmaster Participant #" + (i + 1), RoleAkun.USER, 1650 + i * 25);
            fx.userMap.put(ua.getId(), ua);
        }

        String[][] defs = {
            {"MLBB", "Mobile Legends: Bang Bang", "5v5 Tim", "TIM"},
            {"FF", "Free Fire", "4v4 Squad", "TIM"},
            {"PUBGM", "PUBG Mobile", "4v4 Squad", "TIM"},
            {"MCGG", "Magic Chess: Go Go", "1v1 Solo", "SOLO"},
            {"CATUR", "Catur Standar / Cepat", "1v1 Solo", "SOLO"},
            {"EFOOTBALL", "eFootball Console/Mobile", "1v1 / 2v2", "SOLO"}
        };
        for (int i = 0; i < defs.length; i++) {
            GameProfile gp = new GameProfile();
            gp.setId(i + 1);
            gp.setKodeGame(defs[i][0]);
            gp.setNamaGame(defs[i][1]);
            gp.setBadgeMode(defs[i][2]);
            gp.setTipePeserta("SOLO".equals(defs[i][3]) ? TipePeserta.SOLO : TipePeserta.TIM);
            gp.setJumlahInti("SOLO".equals(defs[i][3]) ? 1 : ("MLBB".equals(defs[i][0]) ? 5 : 4));
            gp.setMaksCadangan("SOLO".equals(defs[i][3]) ? 0 : 2);
            gp.setDeskripsi("Kompetisi resmi multi-stage & single elimination untuk " + defs[i][1] + ".");
            for (String rName : new String[] {"Kapten / Carry", "Mid / Playmaker", "Roam / Support", "Flex"}) {
                gp.getDaftarRole().add(new GameRole(i * 10 + 1, gp.getId(), rName));
            }
            SistemTurnamen sys = new SistemTurnamen();
            sys.setId(100 + i);
            sys.setGameId(gp.getId());
            sys.setNamaSistem("Pro Series " + defs[i][0] + " Championship Format");
            sys.setKategoriSistem(KategoriSistem.PRO_RESMI);
            sys.setDeskripsi("Sistem resmi multi-fase dengan cutoff playoff dan tiebreaker lengkap.");
            sys.setAturanKhususRingkas("Head-to-Head -> Diff -> Game Win");

            FaseTurnamen f1 = new FaseTurnamen();
            f1.setId(1000 + i * 2);
            f1.setNamaFase("Stage 1 — Group / Swiss");
            f1.setTipeFase("CATUR".equals(defs[i][0]) ? TipeFase.SWISS : ("FF".equals(defs[i][0]) ? TipeFase.LOBBY_POINTS : TipeFase.GROUP_ROBIN));
            f1.setTipeSkor("CATUR".equals(defs[i][0]) ? TipeSkor.SKOR_SWISS_CATUR : ("FF".equals(defs[i][0]) ? TipeSkor.SKOR_BATTLE_ROYALE : TipeSkor.SKOR_BO));
            f1.setKapasitasFase(8);
            f1.setJumlahGrupAtauPot(2);
            f1.setPesertaPerMatch("FF".equals(defs[i][0]) ? 8 : 2);
            f1.setFormatBoAtauRonde("FF".equals(defs[i][0]) ? "6M" : "BO3");
            f1.setBatasLolos(4);
            f1.setAturanEliminasi(AturanEliminasi.CUTOFF_KLASEMEN);

            FaseTurnamen f2 = new FaseTurnamen();
            f2.setId(1001 + i * 2);
            f2.setUrutanFase(2);
            f2.setNamaFase("Knockout Playoffs");
            f2.setTipeFase(TipeFase.KNOCKOUT);
            f2.setTipeSkor("CATUR".equals(defs[i][0]) ? TipeSkor.SKOR_SWISS_CATUR : TipeSkor.SKOR_BO);
            f2.setKapasitasFase(4);
            f2.setBatasLolos(1);
            f2.setFormatBoAtauRonde("BO5");
            f2.setAturanEliminasi(AturanEliminasi.GUGUR_1X);

            sys.setDaftarFase(List.of(f1, f2));
            gp.getDaftarSistem().add(sys);
            fx.games.add(gp);
        }

        // Tim dengan roster lengkap
        GameProfile mlbb = fx.games.get(0);
        for (int t = 1; t <= 4; t++) {
            Team tm = new Team();
            tm.setId(200 + t);
            tm.setGameId(mlbb.getId());
            tm.setNamaGame(mlbb.getNamaGame());
            tm.setNamaTim("Vanguard Esports Squad #" + t);
            tm.setTagTim("VG" + t);
            tm.setKaptenUserId(10 + t - 1);
            for (int r = 1; r <= 5; r++) {
                TeamMember mem = new TeamMember();
                mem.setId(r);
                mem.setNicknameIngame("VG_Player_" + r);
                mem.setNamaRole("Core #" + r);
                tm.getRoster().add(mem);
            }
            fx.teams.add(tm);
        }

        // Turnamen 1: PENDAFTARAN 0 peserta (eFootball kode panjang EFOOTBALL-867Z)
        GameProfile efb = fx.games.get(5);
        fx.turnPendaftaran0 = new Turnamen();
        fx.turnPendaftaran0.setId(501);
        fx.turnPendaftaran0.setKodeTurnamen("EFOOTBALL-867Z");
        fx.turnPendaftaran0.setNamaTurnamen("[SIM] eFootball 2v2 Co-op International Grand Prix Qualifier");
        fx.turnPendaftaran0.setGameProfile(efb);
        fx.turnPendaftaran0.setSistemTurnamen(efb.getDaftarSistem().get(0));
        fx.turnPendaftaran0.setKuotaPeserta(8);
        fx.turnPendaftaran0.setStatus(StatusTurnamen.PENDAFTARAN);
        fx.turnPendaftaran0.setTanggalMulai(LocalDate.now().plusDays(3));

        // Turnamen 2: PENDAFTARAN 4/8 peserta (CATUR-32D5)
        GameProfile catur = fx.games.get(4);
        fx.turnPendaftaran4 = new Turnamen();
        fx.turnPendaftaran4.setId(502);
        fx.turnPendaftaran4.setKodeTurnamen("CATUR-32D5");
        fx.turnPendaftaran4.setNamaTurnamen("Catur Cepat Armageddon Masters Jakarta Open 2026");
        fx.turnPendaftaran4.setGameProfile(catur);
        fx.turnPendaftaran4.setSistemTurnamen(catur.getDaftarSistem().get(0));
        fx.turnPendaftaran4.setKuotaPeserta(8);
        fx.turnPendaftaran4.setStatus(StatusTurnamen.PENDAFTARAN);
        for (int p = 1; p <= 4; p++) {
            PesertaTurnamen pt = new PesertaTurnamen(p, 502, null, 10 + p, "Master Catur #" + p);
            pt.setSeedNomor(p);
            fx.turnPendaftaran4.getDaftarPeserta().add(pt);
        }

        // Turnamen 3: BERLANGSUNG dengan matches (MLBB)
        fx.turnBerlangsung = new Turnamen();
        fx.turnBerlangsung.setId(503);
        fx.turnBerlangsung.setKodeTurnamen("MLBB-2ESQ");
        fx.turnBerlangsung.setNamaTurnamen("[SIM] Mobile Legends: Bang Bang Championship Season 16 — Open Qualifier");
        fx.turnBerlangsung.setGameProfile(mlbb);
        fx.turnBerlangsung.setSistemTurnamen(mlbb.getDaftarSistem().get(0));
        fx.turnBerlangsung.setKuotaPeserta(8);
        fx.turnBerlangsung.setStatus(StatusTurnamen.BERLANGSUNG);
        fx.turnBerlangsung.setFaseAktifId(mlbb.getDaftarSistem().get(0).getDaftarFase().get(0).getId());
        for (int p = 1; p <= 6; p++) {
            PesertaTurnamen pt = new PesertaTurnamen(p, 503, 200 + ((p - 1) % 4) + 1, null, "Tim MLBB Vanguard #" + p);
            pt.setSeedNomor(p);
            pt.setGrupAwal(p <= 3 ? "Grup A" : "Grup B");
            fx.turnBerlangsung.getDaftarPeserta().add(pt);
        }
        int f1Id = fx.turnBerlangsung.getFaseAktif().getId();
        for (int m = 1; m <= 3; m++) {
            Pertandingan pm = new Pertandingan();
            pm.setId(800 + m);
            pm.setFaseSistemId(f1Id);
            pm.setKodeMatch("GA-R" + m);
            pm.setKodeGrupAtauLobby("Grup A");
            pm.setStatusMatch(m == 1 ? StatusMatch.SELESAI : StatusMatch.SIAP);
            HasilPesertaMatch s1 = new HasilPesertaMatch();
            s1.setPesertaId(m); s1.setSlotKe(1); s1.setNamaPeserta("Tim MLBB Vanguard #" + m);
            s1.setSkorUtama(m == 1 ? 2 : 0);
            HasilPesertaMatch s2 = new HasilPesertaMatch();
            s2.setPesertaId(m + 1); s2.setSlotKe(2); s2.setNamaPeserta("Tim MLBB Vanguard #" + (m + 1));
            s2.setSkorUtama(m == 1 ? 1 : 0);
            pm.getDaftarHasil().addAll(List.of(s1, s2));
            fx.turnBerlangsung.getDaftarPertandingan().add(pm);
        }

        // Turnamen 4: SELESAI (FF)
        GameProfile ff = fx.games.get(1);
        Turnamen turnSelesai = new Turnamen();
        turnSelesai.setId(504);
        turnSelesai.setKodeTurnamen("FFWS-99XK");
        turnSelesai.setNamaTurnamen("Free Fire Nusantara Finals Stage (Selesai)");
        turnSelesai.setGameProfile(ff);
        turnSelesai.setSistemTurnamen(ff.getDaftarSistem().get(0));
        turnSelesai.setKuotaPeserta(12);
        turnSelesai.setStatus(StatusTurnamen.SELESAI);
        for (int p = 1; p <= 8; p++) {
            PesertaTurnamen pt = new PesertaTurnamen(p, 504, 201, null, "Squad Blaze #" + p);
            pt.setSeedNomor(p);
            turnSelesai.getDaftarPeserta().add(pt);
        }

        fx.tournaments.addAll(List.of(fx.turnPendaftaran0, fx.turnBerlangsung, fx.turnPendaftaran4, turnSelesai));

        // Catur KO & Swiss fixtures untuk DialogInputSkorH2H
        fx.turnCaturKo = fx.turnPendaftaran4;
        fx.faseCaturKo = new FaseTurnamen();
        fx.faseCaturKo.setNamaFase("KO Armageddon Masters");
        fx.faseCaturKo.setTipeFase(TipeFase.KNOCKOUT);
        fx.faseCaturKo.setTipeSkor(TipeSkor.SKOR_SWISS_CATUR);
        fx.faseCaturKo.setFormatBoAtauRonde("BO3");
        fx.faseCaturKo.setAturanTambahan("ARMAGEDDON");

        fx.turnCaturSwiss = fx.turnPendaftaran4;
        fx.faseCaturSwiss = catur.getDaftarSistem().get(0).getDaftarFase().get(0);

        fx.matchCaturKo = new Pertandingan();
        fx.matchCaturKo.setKodeMatch("SF-1");
        HasilPesertaMatch c1 = new HasilPesertaMatch();
        c1.setPesertaId(1); c1.setSlotKe(1); c1.setNamaPeserta("GM Magnus Carlsen Nusantara");
        HasilPesertaMatch c2 = new HasilPesertaMatch();
        c2.setPesertaId(2); c2.setSlotKe(2); c2.setNamaPeserta("GM Hikaru Nakamura Pro");
        fx.matchCaturKo.getDaftarHasil().addAll(List.of(c1, c2));

        // Lobby fixture untuk DialogInputSkorLobby
        fx.turnLobby = turnSelesai;
        fx.faseLobby = ff.getDaftarSistem().get(0).getDaftarFase().get(0);
        fx.matchLobby = new Pertandingan();
        fx.matchLobby.setKodeMatch("POT-1");
        fx.matchLobby.setKodeGrupAtauLobby("Lobby A");
        for (int i = 1; i <= 6; i++) {
            HasilPesertaMatch h = new HasilPesertaMatch();
            h.setPesertaId(i); h.setSlotKe(i);
            h.setNamaPeserta("Squad Free Fire Long Name #" + i);
            h.setPeringkatLobby(i);
            h.setJumlahKill(Math.max(0, 7 - i));
            fx.matchLobby.getDaftarHasil().add(h);
        }
        return fx;
    }
}

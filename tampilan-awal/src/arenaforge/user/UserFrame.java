package arenaforge.user;

import arenaforge.Main;
import arenaforge.SessionContext;
import arenaforge.Tema;
import arenaforge.db.DatabaseConnection;
import arenaforge.halaman.DaftarTurnamenPanel;
import arenaforge.halaman.GameHubPanel;
import arenaforge.halaman.RuangTurnamenPanel;
import arenaforge.halaman.SystemExplorerPanel;
import arenaforge.model.GameProfile;
import arenaforge.model.SistemTurnamen;
import arenaforge.model.Turnamen;
import arenaforge.model.UserAccount;
import arenaforge.ui.BreadcrumbBar;
import arenaforge.ui.CustomTitleBar;
import arenaforge.ui.DbTask;
import arenaforge.ui.EllipsisLabel;
import arenaforge.ui.Kartu;
import arenaforge.ui.Pesan;
import arenaforge.ui.ToastNotification;
import arenaforge.ui.Tombol;
import arenaforge.ui.WindowResizer;
import arenaforge.ui.icons.ArenaForgeBrand;
import arenaforge.ui.icons.NavIcons;
import arenaforge.ui.icons.StatusIcons;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Jendela Portal Player (Undecorated Dark Chrome + 244px Sidebar + 56px Top Bar + CardLayout):
 * 1. Turnamen Saya | 2. Cari Game & Lomba | 3. Tim & Roster Saya | 4. Profil & Statistik.
 */
public class UserFrame extends JFrame {
    private static final String CARD_MY_TOURNAMENTS = "MY_TOURNAMENTS";
    private static final String CARD_GAME_HUB = "GAME_HUB";
    private static final String CARD_EXPLORER = "EXPLORER";
    private static final String CARD_TOURNAMENT_LIST = "TOURNAMENT_LIST";
    private static final String CARD_ROOM = "ROOM";
    private static final String CARD_MY_TEAMS = "MY_TEAMS";
    private static final String CARD_PROFILE = "PROFILE";

    private final BreadcrumbBar breadcrumb = new BreadcrumbBar();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel konten = new JPanel(cardLayout);
    private final Map<String, JPanel> activeCards = new HashMap<>();
    private final Map<String, Tombol> tombolMenu = new LinkedHashMap<>();

    private final JLabel lblDbDot = new JLabel(StatusIcons.liveDot(9));
    private final JLabel lblDbText = Tema.label("MariaDB Aktif", Font.BOLD, 11.5f);

    public UserFrame() {
        super("ArenaForge — Portal Player");
        setUndecorated(true);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (Pesan.konfirmasi(UserFrame.this, "Tutup Aplikasi", "Tutup aplikasi ArenaForge?")) {
                    System.exit(0);
                }
            }
        });

        ((JComponent) getContentPane()).setBorder(
                BorderFactory.createLineBorder(Tema.alpha(Tema.MARUN, 0.72f), 1));
        getContentPane().setBackground(Tema.HITAM);
        getContentPane().setLayout(new BorderLayout());

        CustomTitleBar titleBar = new CustomTitleBar(this, "ArenaForge — Portal Player", true);
        add(titleBar, BorderLayout.NORTH);
        WindowResizer.install(this, titleBar);

        JPanel appShell = new JPanel(new BorderLayout());
        appShell.setBackground(Tema.HITAM);
        appShell.add(buatSidebar(), BorderLayout.WEST);

        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.setBackground(Tema.HITAM);
        centerWrap.add(buatTopBar(), BorderLayout.NORTH);
        konten.setBackground(Tema.HITAM);
        centerWrap.add(konten, BorderLayout.CENTER);
        appShell.add(centerWrap, BorderLayout.CENTER);

        add(appShell, BorderLayout.CENTER);

        bukaTurnamenSaya();
        cekStatusDbTopBar();
        setSize(1280, 800);
        setMinimumSize(new Dimension(1000, 640));
        setLocationRelativeTo(null);
    }

    private JPanel buatTopBar() {
        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setBackground(Tema.HITAM);
        top.setPreferredSize(new Dimension(0, 56));
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDER_HALUS),
                Tema.padding(0, 20, 0, 20)));

        top.add(breadcrumb, BorderLayout.CENTER);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        right.setOpaque(false);

        Tombol btnGabungTop = new Tombol("Gabung via Kode", Tombol.Jenis.SECONDARY, NavIcons.key(13, Tema.MERAH)).kecil();
        btnGabungTop.addActionListener(e -> {
            Turnamen t = new DialogGabungKode(this, this::bukaTimSaya).tampilkan();
            if (t != null) {
                ToastNotification.tampil(this, "Membuka ruang turnamen " + t.getNamaTurnamen() + " (" + t.getKodeTurnamen() + ")");
                bukaRuangTurnamen(t, "Turnamen Saya", this::bukaTurnamenSaya);
            }
        });

        Kartu dbPill = new Kartu(new FlowLayout(FlowLayout.LEFT, 7, 4))
                .warna(Tema.SURFACE_1, Tema.BORDER_HALUS)
                .lengkung(14);
        dbPill.setBorder(Tema.padding(2, 10, 2, 10));
        StatusIcons.attachPulse(lblDbDot);
        dbPill.add(lblDbDot);
        dbPill.add(lblDbText);

        right.add(btnGabungTop);
        right.add(dbPill);
        top.add(right, BorderLayout.EAST);
        return top;
    }

    private void cekStatusDbTopBar() {
        DbTask.run(this, DatabaseConnection::testConnection, status -> {
            if (status.terhubung()) {
                lblDbText.setText("MariaDB Aktif");
                lblDbText.setForeground(Tema.TEKS);
                lblDbDot.setIcon(StatusIcons.liveDot(9, Tema.MERAH));
            } else {
                lblDbText.setText("DB Terputus");
                lblDbText.setForeground(Tema.MERAH);
                lblDbDot.setIcon(StatusIcons.xCircle(12, Tema.MERAH));
            }
        });
    }

    private JPanel buatSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout(0, 14));
        sidebar.setBackground(Tema.SURFACE_1);
        sidebar.setPreferredSize(new Dimension(232, 0));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Tema.BORDER_HALUS),
                Tema.padding(20, 14, 16, 14)));

        JPanel brandBlock = new JPanel(new BorderLayout(12, 0));
        brandBlock.setOpaque(false);
        brandBlock.setBorder(Tema.padding(0, 4, 12, 4));
        brandBlock.add(new JLabel(ArenaForgeBrand.emblem(34)), BorderLayout.WEST);

        JPanel brandTexts = new JPanel();
        brandTexts.setLayout(new BoxLayout(brandTexts, BoxLayout.Y_AXIS));
        brandTexts.setOpaque(false);
        JLabel lName = new JLabel("ARENAFORGE");
        lName.setFont(Tema.fontTracked(Font.BOLD, 15.5f, 0.06f));
        lName.setForeground(Tema.TEKS);
        JLabel lRole = Tema.labelMicro("PORTAL PLAYER");
        lRole.setForeground(Tema.MERAH);
        brandTexts.add(lName);
        brandTexts.add(Box.createVerticalStrut(2));
        brandTexts.add(lRole);
        brandBlock.add(brandTexts, BorderLayout.CENTER);
        sidebar.add(brandBlock, BorderLayout.NORTH);

        JPanel menuStack = new JPanel();
        menuStack.setLayout(new BoxLayout(menuStack, BoxLayout.Y_AXIS));
        menuStack.setOpaque(false);

        JLabel lblNav = Tema.labelMicro("MENU KOMPETISI");
        lblNav.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblNav.setBorder(Tema.padding(4, 10, 8, 0));
        menuStack.add(lblNav);

        tambahMenu(menuStack, "Turnamen Saya", NavIcons.trophy(16, Tema.TEKS), this::bukaTurnamenSaya);
        tambahMenu(menuStack, "Cari Game & Lomba", NavIcons.gamepad(16, Tema.TEKS), this::bukaGameHub);
        tambahMenu(menuStack, "Tim & Roster Saya", NavIcons.users(16, Tema.TEKS), this::bukaTimSaya);
        tambahMenu(menuStack, "Profil & Statistik", NavIcons.user(16, Tema.TEKS), this::bukaProfil);
        sidebar.add(menuStack, BorderLayout.CENTER);

        UserAccount u = SessionContext.getCurrentUser();
        String nama = u != null ? u.getNamaLengkap() : "Player";
        String userTag = u != null ? "@" + u.getUsername() : "@player";

        Kartu profileCard = new Kartu(new BorderLayout(0, 10))
                .warna(Tema.SURFACE_2, Tema.BORDER_HALUS)
                .lengkung(12);
        profileCard.setBorder(Tema.padding(12, 12, 12, 12));

        JPanel profTop = new JPanel(new BorderLayout(10, 0));
        profTop.setOpaque(false);
        profTop.add(new AvatarBulat(nama, 36), BorderLayout.WEST);

        JPanel profInfo = new JPanel();
        profInfo.setLayout(new BoxLayout(profInfo, BoxLayout.Y_AXIS));
        profInfo.setOpaque(false);
        EllipsisLabel lNama = EllipsisLabel.bold(nama, 12.5f);
        lNama.setAlignmentX(Component.LEFT_ALIGNMENT);
        EllipsisLabel lSub = EllipsisLabel.plain(userTag, 11f, Tema.TEKS_REDUP);
        lSub.setAlignmentX(Component.LEFT_ALIGNMENT);
        profInfo.add(lNama);
        profInfo.add(Box.createVerticalStrut(2));
        profInfo.add(lSub);
        profTop.add(profInfo, BorderLayout.CENTER);

        Tombol btnKeluar = new Tombol("Keluar Akun", Tombol.Jenis.DANGER_OUTLINE, NavIcons.logout(14, Tema.MERAH)).kecil().lebarPenuh();
        btnKeluar.addActionListener(e -> {
            if (Pesan.konfirmasi(this, "Keluar Akun", "Keluar dari Portal Player?")) {
                SessionContext.clear();
                dispose();
                Main.mulai();
            }
        });

        profileCard.add(profTop, BorderLayout.CENTER);
        profileCard.add(btnKeluar, BorderLayout.SOUTH);
        sidebar.add(profileCard, BorderLayout.SOUTH);
        return sidebar;
    }

    private void tambahMenu(JPanel sidebar, String nama, Icon icon, Runnable aksi) {
        Tombol t = new Tombol(nama, Tombol.Jenis.MENU, icon);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        t.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        t.addActionListener(e -> aksi.run());
        tombolMenu.put(nama, t);
        sidebar.add(t);
        sidebar.add(Box.createVerticalStrut(5));
    }

    private void setMenuAktif(String nama) {
        tombolMenu.forEach((k, v) -> v.setAktif(k.equals(nama)));
    }

    private void tampilkanCard(String name, JPanel panel) {
        JPanel lama = activeCards.put(name, panel);
        if (lama != null) {
            konten.remove(lama);
        }
        konten.add(panel, name);
        cardLayout.show(konten, name);
        konten.revalidate();
        konten.repaint();
    }

    private void bukaTurnamenSaya() {
        setMenuAktif("Turnamen Saya");
        breadcrumb.setPath(List.of(new BreadcrumbBar.Crumb("Turnamen Saya", null)));
        tampilkanCard(CARD_MY_TOURNAMENTS, new TurnamenSayaPanel(
                t -> bukaRuangTurnamen(t, "Turnamen Saya", this::bukaTurnamenSaya),
                this::bukaGameHub,
                this::bukaTimSaya));
    }

    private void bukaGameHub() {
        setMenuAktif("Cari Game & Lomba");
        breadcrumb.setPath(List.of(new BreadcrumbBar.Crumb("Pilih Game", null)));
        tampilkanCard(CARD_GAME_HUB, new GameHubPanel(this::bukaSystemExplorer));
    }

    private void bukaSystemExplorer(GameProfile game) {
        setMenuAktif("Cari Game & Lomba");
        breadcrumb.setPath(List.of(
                new BreadcrumbBar.Crumb("Pilih Game", this::bukaGameHub),
                new BreadcrumbBar.Crumb(game.getNamaGame(), null)));
        tampilkanCard(CARD_EXPLORER, new SystemExplorerPanel(
                game,
                null,
                this::bukaDaftarTurnamenSistem));
    }

    private void bukaDaftarTurnamenSistem(GameProfile game, SistemTurnamen sistem) {
        setMenuAktif("Cari Game & Lomba");
        breadcrumb.setPath(List.of(
                new BreadcrumbBar.Crumb("Pilih Game", this::bukaGameHub),
                new BreadcrumbBar.Crumb(game.getNamaGame(), () -> bukaSystemExplorer(game)),
                new BreadcrumbBar.Crumb("Sistem: " + sistem.getNamaSistem(), null)));
        tampilkanCard(CARD_TOURNAMENT_LIST, new DaftarTurnamenPanel(
                game, sistem,
                t -> bukaRuangTurnamen(t, "Cari Game & Lomba", () -> bukaDaftarTurnamenSistem(game, sistem)),
                null,
                this::bukaTimSaya));
    }

    private void bukaRuangTurnamen(Turnamen t, String menuInduk, Runnable backAction) {
        setMenuAktif(menuInduk);
        breadcrumb.setPath(List.of(
                new BreadcrumbBar.Crumb(menuInduk, backAction),
                new BreadcrumbBar.Crumb(t.getNamaTurnamen(), null)));
        tampilkanCard(CARD_ROOM, new RuangTurnamenPanel(t.getId()));
    }

    private void bukaTimSaya() {
        setMenuAktif("Tim & Roster Saya");
        breadcrumb.setPath(List.of(new BreadcrumbBar.Crumb("Tim & Roster Saya", null)));
        tampilkanCard(CARD_MY_TEAMS, new TimSayaPanel());
    }

    private void bukaProfil() {
        setMenuAktif("Profil & Statistik");
        breadcrumb.setPath(List.of(new BreadcrumbBar.Crumb("Profil & Statistik", null)));
        tampilkanCard(CARD_PROFILE, new ProfilStatistikPanel());
    }

    private static final class AvatarBulat extends JComponent {
        private final String inisial;
        private final int size;

        AvatarBulat(String nama, int size) {
            this.size = size;
            String trim = nama == null ? "PL" : nama.trim();
            String[] parts = trim.split("\\s+");
            if (parts.length >= 2) {
                this.inisial = (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase(Locale.ROOT);
            } else {
                this.inisial = trim.substring(0, Math.min(2, trim.length())).toUpperCase(Locale.ROOT);
            }
            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
            setMaximumSize(new Dimension(size, size));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.enableAA(g);
            g.setColor(Tema.MARUN);
            g.fillOval(0, 0, size - 1, size - 1);
            g.setColor(Tema.MERAH);
            g.drawOval(0, 0, size - 1, size - 1);
            g.setFont(Tema.font(Font.BOLD, size * 0.36f));
            g.setColor(Tema.TEKS);
            FontMetrics fm = g.getFontMetrics();
            int x = (size - fm.stringWidth(inisial)) / 2;
            int y = (size + fm.getAscent() - fm.getDescent()) / 2;
            g.drawString(inisial, x, y);
            g.dispose();
        }
    }
}
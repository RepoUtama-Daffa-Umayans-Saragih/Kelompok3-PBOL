package arenaforge;

import arenaforge.dao.GameDAO;
import arenaforge.halaman.BerandaPanel;
import arenaforge.halaman.DaftarTurnamenPanel;
import arenaforge.halaman.DialogBuatTurnamen;
import arenaforge.halaman.GameHubPanel;
import arenaforge.halaman.RuangTurnamenPanel;
import arenaforge.halaman.SystemExplorerPanel;
import arenaforge.halaman.TimDanPlayerPanel;
import arenaforge.halaman.WizardSistemBaru;
import arenaforge.model.GameProfile;
import arenaforge.model.SistemTurnamen;
import arenaforge.model.Turnamen;
import arenaforge.model.UserAccount;
import arenaforge.ui.BreadcrumbBar;
import arenaforge.ui.DbTask;
import arenaforge.ui.Pesan;
import arenaforge.ui.ToastNotification;
import arenaforge.ui.Tombol;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Jendela Utama Panitia & Penonton (4 Menu Sidebar + Breadcrumb + CardLayout):
 * 1. Beranda | 2. Game & Sistem | 3. Turnamen Aktif | 4. Data Tim & Player.
 */
public class MainFrame extends JFrame {
    private static final String CARD_BERANDA = "BERANDA";
    private static final String CARD_GAME_HUB = "GAME_HUB";
    private static final String CARD_EXPLORER = "EXPLORER";
    private static final String CARD_WIZARD = "WIZARD";
    private static final String CARD_TOURNAMENTS = "TOURNAMENTS";
    private static final String CARD_ROOM = "ROOM";
    private static final String CARD_TEAMS = "TEAMS";

    private final BreadcrumbBar breadcrumb = new BreadcrumbBar();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel konten = new JPanel(cardLayout);
    private final Map<String, JPanel> activeCards = new HashMap<>();
    private final Map<String, Tombol> tombolMenu = new LinkedHashMap<>();

    public MainFrame() {
        super("ArenaForge — Game Tournament Manager");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (Pesan.konfirmasi(MainFrame.this, "Tutup Aplikasi", "Tutup aplikasi ArenaForge?")) {
                    System.exit(0);
                }
            }
        });

        getContentPane().setBackground(Tema.HITAM);
        add(buatHeader(), BorderLayout.NORTH);
        add(buatSidebar(), BorderLayout.WEST);

        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.setBackground(Tema.HITAM);
        centerWrap.add(breadcrumb, BorderLayout.NORTH);
        konten.setBackground(Tema.HITAM);
        centerWrap.add(konten, BorderLayout.CENTER);
        add(centerWrap, BorderLayout.CENTER);

        bukaBeranda();
        setSize(1280, 800);
        setMinimumSize(new Dimension(1040, 660));
        setLocationRelativeTo(null);
    }

    private JPanel buatHeader() {
        UserAccount u = SessionContext.getCurrentUser();
        String nama = u != null ? u.getNamaLengkap() + " (" + u.getRoleAkun().name() + ")" : "Penonton";
        JLabel lblPeran = Tema.label("Masuk sebagai: " + nama, Font.PLAIN, 13f);
        Tombol btnKeluar = new Tombol("Keluar Akun", Tombol.Jenis.KEDUA);
        btnKeluar.addActionListener(e -> {
            if (Pesan.konfirmasi(this, "Keluar Akun", "Keluar dari sesi saat ini?")) {
                SessionContext.clear();
                dispose();
                Main.mulai();
            }
        });

        JPanel kanan = new JPanel();
        kanan.setLayout(new BoxLayout(kanan, BoxLayout.X_AXIS));
        kanan.setOpaque(false);
        kanan.add(lblPeran);
        kanan.add(Box.createHorizontalStrut(12));
        kanan.add(btnKeluar);

        JPanel header = Tema.header("ArenaForge", "Tournament Architecture & Live Bracket Engine");
        header.add(kanan, BorderLayout.EAST);
        return header;
    }

    private JPanel buatSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Tema.PERMUKAAN);
        sidebar.setPreferredSize(new Dimension(218, 0));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Tema.GARIS), Tema.padding(18, 12, 16, 12)));

        JLabel lblNav = Tema.redup(SessionContext.isPanitia() ? "PANEL PANITIA" : "MODE PENONTON", Font.BOLD, 11f);
        lblNav.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblNav.setBorder(Tema.padding(0, 14, 8, 0));
        sidebar.add(lblNav);

        tambahMenu(sidebar, "Beranda", this::bukaBeranda);
        tambahMenu(sidebar, "Game & Sistem", this::bukaGameHub);
        tambahMenu(sidebar, "Turnamen Aktif", this::bukaDaftarTurnamen);
        tambahMenu(sidebar, "Data Tim & Player", this::bukaDataTim);

        sidebar.add(Box.createVerticalGlue());
        return sidebar;
    }

    private void tambahMenu(JPanel sidebar, String nama, Runnable aksi) {
        Tombol t = new Tombol(nama, Tombol.Jenis.MENU);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        t.addActionListener(e -> aksi.run());
        tombolMenu.put(nama, t);
        sidebar.add(t);
        sidebar.add(Box.createVerticalStrut(4));
    }

    private void setMenuAktif(String nama) {
        tombolMenu.forEach((k, v) -> v.setAktif(k.equals(nama)));
    }

    private void tampilkanCard(String cardName, JPanel panel) {
        JPanel lama = activeCards.put(cardName, panel);
        if (lama != null) {
            konten.remove(lama);
        }
        konten.add(panel, cardName);
        cardLayout.show(konten, cardName);
        konten.revalidate();
        konten.repaint();
    }

    private void bukaBeranda() {
        setMenuAktif("Beranda");
        breadcrumb.setPath(List.of(new BreadcrumbBar.Crumb("Beranda", null)));
        tampilkanCard(CARD_BERANDA, new BerandaPanel(
                this::bukaGameHub,
                t -> bukaRuangTurnamen(t, "Beranda", this::bukaBeranda)));
    }

    private void bukaGameHub() {
        setMenuAktif("Game & Sistem");
        breadcrumb.setPath(List.of(new BreadcrumbBar.Crumb("Pilih Game", null)));
        tampilkanCard(CARD_GAME_HUB, new GameHubPanel(this::bukaSystemExplorer));
    }

    private void bukaSystemExplorer(GameProfile game) {
        setMenuAktif("Game & Sistem");
        breadcrumb.setPath(List.of(
                new BreadcrumbBar.Crumb("Pilih Game", this::bukaGameHub),
                new BreadcrumbBar.Crumb(game.getNamaGame(), null)));
        tampilkanCard(CARD_EXPLORER, new SystemExplorerPanel(
                game,
                this::bukaWizardSistem,
                this::aksiDariExplorer));
    }

    private void bukaWizardSistem(GameProfile preselect) {
        setMenuAktif("Game & Sistem");
        breadcrumb.setPath(List.of(
                new BreadcrumbBar.Crumb("Pilih Game", this::bukaGameHub),
                new BreadcrumbBar.Crumb(preselect != null ? preselect.getNamaGame() : "Game",
                        preselect != null ? () -> bukaSystemExplorer(preselect) : this::bukaGameHub),
                new BreadcrumbBar.Crumb("Wizard Sistem Baru", null)));
        tampilkanCard(CARD_WIZARD, new WizardSistemBaru(
                preselect,
                (gp, savedSistem) -> DbTask.run(this, () -> new GameDAO().findByIdLengkap(gp.getId()), freshGame -> {
                    GameProfile target = freshGame != null ? freshGame : gp;
                    bukaSystemExplorer(target);
                    ToastNotification.tampil(this, "Sistem \"" + savedSistem.getNamaSistem() + "\" aktif di System Explorer!");
                }),
                () -> {
                    if (preselect != null) {
                        bukaSystemExplorer(preselect);
                    } else {
                        bukaGameHub();
                    }
                }));
    }

    private void aksiDariExplorer(GameProfile game, SistemTurnamen sistem) {
        if (SessionContext.isPanitia()) {
            DbTask.run(this, () -> new GameDAO().findAllLengkap(), games -> {
                Turnamen baru = new DialogBuatTurnamen(this, games, game, sistem).tampilkan();
                if (baru != null) {
                    ToastNotification.tampil(this, "Turnamen \"" + baru.getNamaTurnamen() + "\" berhasil dibuat!");
                    bukaRuangTurnamen(baru, "Turnamen Aktif", this::bukaDaftarTurnamen);
                }
            });
        } else {
            setMenuAktif("Game & Sistem");
            breadcrumb.setPath(List.of(
                    new BreadcrumbBar.Crumb("Pilih Game", this::bukaGameHub),
                    new BreadcrumbBar.Crumb(game.getNamaGame(), () -> bukaSystemExplorer(game)),
                    new BreadcrumbBar.Crumb("Sistem: " + sistem.getNamaSistem(), null)));
            tampilkanCard(CARD_TOURNAMENTS, new DaftarTurnamenPanel(
                    game, sistem,
                    t -> bukaRuangTurnamen(t, "Game & Sistem", () -> aksiDariExplorer(game, sistem))));
        }
    }

    private void bukaDaftarTurnamen() {
        setMenuAktif("Turnamen Aktif");
        breadcrumb.setPath(List.of(new BreadcrumbBar.Crumb("Turnamen Aktif", null)));
        tampilkanCard(CARD_TOURNAMENTS, new DaftarTurnamenPanel(
                null, null,
                t -> bukaRuangTurnamen(t, "Turnamen Aktif", this::bukaDaftarTurnamen)));
    }

    private void bukaRuangTurnamen(Turnamen t, String menuInduk, Runnable backAction) {
        setMenuAktif(menuInduk);
        breadcrumb.setPath(List.of(
                new BreadcrumbBar.Crumb(menuInduk, backAction),
                new BreadcrumbBar.Crumb(t.getNamaTurnamen(), null)));
        tampilkanCard(CARD_ROOM, new RuangTurnamenPanel(t.getId()));
    }

    private void bukaDataTim() {
        setMenuAktif("Data Tim & Player");
        breadcrumb.setPath(List.of(new BreadcrumbBar.Crumb("Data Tim & Player", null)));
        tampilkanCard(CARD_TEAMS, new TimDanPlayerPanel());
    }
}

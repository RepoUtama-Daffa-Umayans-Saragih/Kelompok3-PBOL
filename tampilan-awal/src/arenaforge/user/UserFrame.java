package arenaforge.user;

import arenaforge.Main;
import arenaforge.SessionContext;
import arenaforge.Tema;
import arenaforge.halaman.DaftarTurnamenPanel;
import arenaforge.halaman.GameHubPanel;
import arenaforge.halaman.RuangTurnamenPanel;
import arenaforge.halaman.SystemExplorerPanel;
import arenaforge.model.GameProfile;
import arenaforge.model.SistemTurnamen;
import arenaforge.model.Turnamen;
import arenaforge.model.UserAccount;
import arenaforge.ui.BreadcrumbBar;
import arenaforge.ui.Pesan;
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
 * Jendela Portal Player (4 Menu Sidebar + Breadcrumb + CardLayout):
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

    public UserFrame() {
        super("ArenaForge — Portal Player");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (Pesan.konfirmasi(UserFrame.this, "Tutup Aplikasi", "Tutup aplikasi ArenaForge?")) {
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

        bukaTurnamenSaya();
        setSize(1240, 780);
        setMinimumSize(new Dimension(1020, 640));
        setLocationRelativeTo(null);
    }

    private JPanel buatHeader() {
        UserAccount u = SessionContext.getCurrentUser();
        String labelUser = u != null ? u.getNamaLengkap() + " (@" + u.getUsername() + ")" : "Player";
        JLabel lblPlayer = Tema.label("Player: " + labelUser, Font.PLAIN, 13f);
        Tombol btnKeluar = new Tombol("Keluar Akun", Tombol.Jenis.KEDUA);
        btnKeluar.addActionListener(e -> {
            if (Pesan.konfirmasi(this, "Keluar Akun", "Keluar dari Portal Player?")) {
                SessionContext.clear();
                dispose();
                Main.mulai();
            }
        });

        JPanel kanan = new JPanel();
        kanan.setLayout(new BoxLayout(kanan, BoxLayout.X_AXIS));
        kanan.setOpaque(false);
        kanan.add(lblPlayer);
        kanan.add(Box.createHorizontalStrut(12));
        kanan.add(btnKeluar);

        JPanel header = Tema.header("ArenaForge", "Portal Player");
        header.add(kanan, BorderLayout.EAST);
        return header;
    }

    private JPanel buatSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Tema.PERMUKAAN);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Tema.GARIS), Tema.padding(18, 12, 16, 12)));

        JLabel lblNav = Tema.redup("PORTAL PLAYER", Font.BOLD, 11f);
        lblNav.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblNav.setBorder(Tema.padding(0, 14, 8, 0));
        sidebar.add(lblNav);

        tambahMenu(sidebar, "Turnamen Saya", this::bukaTurnamenSaya);
        tambahMenu(sidebar, "Cari Game & Lomba", this::bukaGameHub);
        tambahMenu(sidebar, "Tim & Roster Saya", this::bukaTimSaya);
        tambahMenu(sidebar, "Profil & Statistik", this::bukaProfil);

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
                this::bukaGameHub));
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
                t -> bukaRuangTurnamen(t, "Cari Game & Lomba", () -> bukaDaftarTurnamenSistem(game, sistem))));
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
}

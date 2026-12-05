package arenaforge.user;

import arenaforge.SessionContext;
import arenaforge.Tema;
import arenaforge.dao.TurnamenDAO;
import arenaforge.halaman.Kerangka;
import arenaforge.model.Turnamen;
import arenaforge.model.UserAccount;
import arenaforge.ui.DbTask;
import arenaforge.ui.EllipsisLabel;
import arenaforge.ui.EmptyStatePanel;
import arenaforge.ui.Kartu;
import arenaforge.ui.KodeTurnamenPill;
import arenaforge.ui.Lencana;
import arenaforge.ui.PanelGulir;
import arenaforge.ui.ProgressBarMerah;
import arenaforge.ui.ResponsiveGridPanel;
import arenaforge.ui.ToastNotification;
import arenaforge.ui.Tombol;
import arenaforge.ui.WrapLayout;
import arenaforge.ui.icons.GameIcons;
import arenaforge.ui.icons.NavIcons;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * Menu 1 Portal User: "Turnamen Saya"
 * Mengambil turnamen yang diikuti user langsung dari MariaDB (Single Source of Truth)
 * dan menyediakan aksi cepat Gabung via Kode Turnamen.
 */
public class TurnamenSayaPanel extends JPanel {
    private final Consumer<Turnamen> onOpenRoom;
    private final Runnable onExploreGames;
    private final Runnable onGoTimSaya;
    private final PanelGulir wadahGrid = new PanelGulir(new BorderLayout());

    public TurnamenSayaPanel(Consumer<Turnamen> onOpenRoom, Runnable onExploreGames) {
        this(onOpenRoom, onExploreGames, null);
    }

    public TurnamenSayaPanel(Consumer<Turnamen> onOpenRoom, Runnable onExploreGames, Runnable onGoTimSaya) {
        this(onOpenRoom, onExploreGames, onGoTimSaya, true);
    }

    public TurnamenSayaPanel(Consumer<Turnamen> onOpenRoom, Runnable onExploreGames, Runnable onGoTimSaya, boolean autoLoad) {
        super(new BorderLayout(0, 18));
        this.onOpenRoom = onOpenRoom;
        this.onExploreGames = onExploreGames;
        this.onGoTimSaya = onGoTimSaya;
        setBackground(Tema.HITAM);
        setBorder(Tema.padding(20, 22, 18, 22));

        Tombol btnGabungKode = new Tombol("Gabung via Kode", Tombol.Jenis.PRIMARY, NavIcons.key(14, Tema.TEKS));
        btnGabungKode.addActionListener(e -> bukaGabungKode());

        Tombol btnCari = new Tombol("Cari Lomba Baru", Tombol.Jenis.SECONDARY,
                NavIcons.gamepad(14, Tema.TEKS), NavIcons.arrowRight(14, Tema.TEKS));
        btnCari.addActionListener(e -> {
            if (this.onExploreGames != null) {
                this.onExploreGames.run();
            }
        });
        Tombol btnRefresh = new Tombol("Segarkan", Tombol.Jenis.GHOST, NavIcons.refresh(14, Tema.TEKS));
        btnRefresh.addActionListener(e -> muatData());

        UserAccount u = SessionContext.getCurrentUser();
        String nama = u != null ? u.getNamaLengkap() : "Player";
        add(Kerangka.kepala(
                "Turnamen Saya — " + nama,
                "Masuk ke ruang turnamen untuk melihat posisi bracket, klasemen, status tim, atau gabung langsung memakai Kode Turnamen.",
                Kerangka.barisTombol(btnRefresh, btnCari, btnGabungKode)), BorderLayout.NORTH);

        wadahGrid.setOpaque(false);
        add(Tema.gulir(wadahGrid), BorderLayout.CENTER);
        if (autoLoad) {
            muatData();
        }
    }

    public final void setDaftarUji(List<Turnamen> list) {
        renderCards(list == null ? List.of() : list);
    }

    private void bukaGabungKode() {
        Turnamen joined = new DialogGabungKode(SwingUtilities.getWindowAncestor(this), onGoTimSaya).tampilkan();
        if (joined != null) {
            ToastNotification.tampil(this, "Membuka ruang turnamen " + joined.getNamaTurnamen() + " (" + joined.getKodeTurnamen() + ")");
            if (onOpenRoom != null) {
                onOpenRoom.accept(joined);
            } else {
                muatData();
            }
        }
    }

    public final void muatData() {
        UserAccount u = SessionContext.getCurrentUser();
        if (u == null) {
            return;
        }
        wadahGrid.removeAll();
        wadahGrid.add(new EmptyStatePanel("Memuat Turnamen...", "Mengambil data turnamen Anda dari MariaDB.", null, null),
                BorderLayout.CENTER);
        wadahGrid.revalidate();
        wadahGrid.repaint();

        DbTask.run(this, () -> new TurnamenDAO().findByUserId(u.getId()), this::renderCards);
    }

    private void renderCards(List<Turnamen> list) {
        wadahGrid.removeAll();
        if (list.isEmpty()) {
            wadahGrid.add(new EmptyStatePanel(
                    "Belum Ada Turnamen Diikuti",
                    "Jelajahi 6 game di menu Cari Game & Lomba lalu daftarkan tim atau akun solo Anda.",
                    "Cari Game & Lomba",
                    onExploreGames), BorderLayout.CENTER);
        } else {
            ResponsiveGridPanel grid = new ResponsiveGridPanel(340, 2, 16, 16);
            for (Turnamen t : list) {
                grid.add(buatKartu(t));
            }
            JPanel wrap = new JPanel(new BorderLayout());
            wrap.setOpaque(false);
            wrap.setBorder(Tema.padding(2, 2, 28, 2));
            wrap.add(grid, BorderLayout.NORTH);
            wadahGrid.add(wrap, BorderLayout.CENTER);
        }
        wadahGrid.revalidate();
        wadahGrid.repaint();
    }

    private Kartu buatKartu(Turnamen t) {
        Kartu card = new Kartu(new BorderLayout(0, 10))
                .warna(Tema.SURFACE_1, Tema.BORDER_HALUS)
                .lengkung(12)
                .interaktif(true);
        card.setBorder(Tema.padding(16, 18, 16, 18));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        String kodeGame = t.getGameProfile() != null ? t.getGameProfile().getKodeGame() : "";
        String gNama = t.getGameProfile() != null ? t.getGameProfile().getNamaGame() : "-";
        String sNama = t.getSistemTurnamen() != null ? t.getSistemTurnamen().getNamaSistem() : "-";

        JPanel titleStack = new JPanel();
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
        titleStack.setOpaque(false);
        EllipsisLabel lblNama = EllipsisLabel.bold(t.getNamaTurnamen(), 16.5f);
        lblNama.setAlignmentX(LEFT_ALIGNMENT);
        EllipsisLabel lblSub = EllipsisLabel.plain(gNama + " • " + sNama, 12.5f, Tema.TEKS_REDUP);
        lblSub.setAlignmentX(LEFT_ALIGNMENT);
        titleStack.add(lblNama);
        titleStack.add(Box.createVerticalStrut(3));
        titleStack.add(lblSub);

        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setOpaque(false);
        top.add(GameIcons.badge(kodeGame, 38), BorderLayout.WEST);
        top.add(titleStack, BorderLayout.CENTER);

        JPanel badges = WrapLayout.panel(FlowLayout.LEFT, 6, 4);
        badges.setAlignmentX(LEFT_ALIGNMENT);
        badges.add(new Lencana(kodeGame.isBlank() ? "GAME" : kodeGame, Lencana.Jenis.LOLOS));
        badges.add(new Lencana(t.getLabelModeEfektif(), Lencana.Jenis.MENUNGGU));
        badges.add(Lencana.dariStatus(t.getStatus().name()));
        badges.add(KodeTurnamenPill.kompak(t.getKodeTurnamen()));

        JPanel mid = new JPanel();
        mid.setLayout(new BoxLayout(mid, BoxLayout.Y_AXIS));
        mid.setOpaque(false);
        EllipsisLabel lblInfo = EllipsisLabel.plain(
                "Peserta terdaftar: " + t.getDaftarPeserta().size() + "/" + t.getKuotaPeserta(),
                12f, Tema.TEKS_REDUP);
        lblInfo.setAlignmentX(LEFT_ALIGNMENT);
        ProgressBarMerah prog = new ProgressBarMerah(t.getDaftarPeserta().size(), Math.max(1, t.getKuotaPeserta())).tinggi(5);
        prog.setAlignmentX(LEFT_ALIGNMENT);
        prog.setMaximumSize(new Dimension(Integer.MAX_VALUE, 6));

        mid.add(badges);
        mid.add(Box.createVerticalStrut(6));
        mid.add(lblInfo);
        mid.add(Box.createVerticalStrut(8));
        mid.add(prog);

        JPanel bot = new JPanel(new BorderLayout());
        bot.setOpaque(false);
        EllipsisLabel lblGo = new EllipsisLabel("Masuk Ruang Turnamen & Lihat Highlight Tim", Font.BOLD, 12.5f, Tema.MERAH);
        lblGo.setIcon(NavIcons.arrowRight(13, Tema.MERAH));
        lblGo.setHorizontalTextPosition(SwingConstants.LEADING);
        lblGo.setIconTextGap(6);
        bot.add(lblGo, BorderLayout.CENTER);

        card.add(top, BorderLayout.NORTH);
        card.add(mid, BorderLayout.CENTER);
        card.add(bot, BorderLayout.SOUTH);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (onOpenRoom != null) {
                    onOpenRoom.accept(t);
                }
            }
        });
        return card;
    }
}
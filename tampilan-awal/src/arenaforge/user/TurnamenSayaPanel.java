package arenaforge.user;

import arenaforge.SessionContext;
import arenaforge.Tema;
import arenaforge.dao.TurnamenDAO;
import arenaforge.halaman.Kerangka;
import arenaforge.model.Turnamen;
import arenaforge.model.UserAccount;
import arenaforge.ui.DbTask;
import arenaforge.ui.EmptyStatePanel;
import arenaforge.ui.Kartu;
import arenaforge.ui.Lencana;
import arenaforge.ui.Tombol;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/**
 * Menu 1 Portal User: "Turnamen Saya"
 * Mengambil turnamen yang diikuti user langsung dari MariaDB (Single Source of Truth).
 */
public class TurnamenSayaPanel extends JPanel {
    private final Consumer<Turnamen> onOpenRoom;
    private final Runnable onExploreGames;
    private final JPanel wadahGrid = new JPanel(new BorderLayout());

    public TurnamenSayaPanel(Consumer<Turnamen> onOpenRoom, Runnable onExploreGames) {
        super(new BorderLayout(0, 16));
        this.onOpenRoom = onOpenRoom;
        this.onExploreGames = onExploreGames;
        setBackground(Tema.HITAM);
        setBorder(Tema.padding(22, 26, 22, 26));

        Tombol btnCari = new Tombol("Cari Lomba Baru →", Tombol.Jenis.UTAMA);
        btnCari.addActionListener(e -> {
            if (this.onExploreGames != null) {
                this.onExploreGames.run();
            }
        });
        Tombol btnRefresh = new Tombol("Segarkan", Tombol.Jenis.KEDUA);
        btnRefresh.addActionListener(e -> muatData());

        UserAccount u = SessionContext.getCurrentUser();
        String nama = u != null ? u.getNamaLengkap() : "Player";
        add(Kerangka.kepala(
                "Turnamen Saya — " + nama,
                "Masuk ke ruang turnamen untuk melihat posisi bracket, klasemen, status tim, dan highlight #FF0000.",
                Kerangka.barisTombol(btnRefresh, btnCari)), BorderLayout.NORTH);

        wadahGrid.setOpaque(false);
        add(Tema.gulir(wadahGrid), BorderLayout.CENTER);
        muatData();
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
            JPanel grid = new JPanel(new GridLayout(0, 2, 16, 16));
            grid.setOpaque(false);
            for (Turnamen t : list) {
                grid.add(buatKartu(t));
            }
            JPanel wrap = new JPanel(new BorderLayout());
            wrap.setOpaque(false);
            wrap.add(grid, BorderLayout.NORTH);
            wadahGrid.add(wrap, BorderLayout.CENTER);
        }
        wadahGrid.revalidate();
        wadahGrid.repaint();
    }

    private Kartu buatKartu(Turnamen t) {
        Kartu card = new Kartu(new BorderLayout(0, 10));
        card.setBorder(Tema.padding(16, 18, 16, 18));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JPanel badges = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        badges.setOpaque(false);
        badges.add(new Lencana(t.getGameProfile() != null ? t.getGameProfile().getKodeGame() : "GAME", Lencana.Jenis.LOLOS));
        badges.add(new Lencana(t.getLabelModeEfektif(), Lencana.Jenis.MENUNGGU));
        badges.add(Lencana.dariStatus(t.getStatus().name()));
        top.add(badges, BorderLayout.WEST);

        JLabel lblKode = Tema.label(t.getKodeTurnamen(), Font.BOLD, 12f);
        lblKode.setFont(Tema.fontKode(12f));
        lblKode.setForeground(Tema.TEKS_REDUP);
        top.add(lblKode, BorderLayout.EAST);

        JPanel mid = new JPanel();
        mid.setLayout(new BoxLayout(mid, BoxLayout.Y_AXIS));
        mid.setOpaque(false);
        JLabel lblNama = Tema.label(t.getNamaTurnamen(), Font.BOLD, 17f);
        lblNama.setAlignmentX(LEFT_ALIGNMENT);
        String gNama = t.getGameProfile() != null ? t.getGameProfile().getNamaGame() : "-";
        String sNama = t.getSistemTurnamen() != null ? t.getSistemTurnamen().getNamaSistem() : "-";
        JLabel lblSub = Tema.redup(gNama + " • " + sNama, Font.PLAIN, 12.5f);
        lblSub.setAlignmentX(LEFT_ALIGNMENT);
        JLabel lblInfo = Tema.redup("Peserta terdaftar: " + t.getDaftarPeserta().size() + "/" + t.getKuotaPeserta(), Font.PLAIN, 12f);
        lblInfo.setAlignmentX(LEFT_ALIGNMENT);
        mid.add(lblNama);
        mid.add(Box.createVerticalStrut(4));
        mid.add(lblSub);
        mid.add(Box.createVerticalStrut(4));
        mid.add(lblInfo);

        JPanel bot = new JPanel(new BorderLayout());
        bot.setOpaque(false);
        JLabel lblGo = Tema.label("Masuk Ruang Turnamen & Lihat Highlight Tim →", Font.BOLD, 12f);
        lblGo.setForeground(Tema.MERAH);
        bot.add(lblGo, BorderLayout.WEST);

        card.add(top, BorderLayout.NORTH);
        card.add(mid, BorderLayout.CENTER);
        card.add(bot, BorderLayout.SOUTH);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.warna(Tema.KARTU_HOVER, Tema.MERAH).tebalGaris(1.6f);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.warna(Tema.KARTU_NORMAL, Tema.BORDER_NORMAL).tebalGaris(1f);
            }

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

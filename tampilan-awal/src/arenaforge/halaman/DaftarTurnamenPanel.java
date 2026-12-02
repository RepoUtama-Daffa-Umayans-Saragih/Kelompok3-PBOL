package arenaforge.halaman;

import arenaforge.SessionContext;
import arenaforge.Tema;
import arenaforge.dao.GameDAO;
import arenaforge.dao.TurnamenDAO;
import arenaforge.model.GameProfile;
import arenaforge.model.SistemTurnamen;
import arenaforge.model.Turnamen;
import arenaforge.ui.DbTask;
import arenaforge.ui.EmptyStatePanel;
import arenaforge.ui.Kartu;
import arenaforge.ui.Lencana;
import arenaforge.ui.Pesan;
import arenaforge.ui.ToastNotification;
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
import javax.swing.SwingUtilities;

/**
 * Daftar Turnamen Aktif / Terfilter berdasarkan Game atau Sistem Turnamen.
 */
public class DaftarTurnamenPanel extends JPanel {
    private final GameProfile filterGame;
    private final SistemTurnamen filterSistem;
    private final Consumer<Turnamen> onOpenRoom;
    private final JPanel wadahGrid = new JPanel(new BorderLayout());

    public DaftarTurnamenPanel(GameProfile filterGame, SistemTurnamen filterSistem, Consumer<Turnamen> onOpenRoom) {
        super(new BorderLayout(0, 16));
        this.filterGame = filterGame;
        this.filterSistem = filterSistem;
        this.onOpenRoom = onOpenRoom;
        setBackground(Tema.HITAM);
        setBorder(Tema.padding(22, 26, 22, 26));

        String judul = filterSistem != null
                ? "Turnamen — " + filterSistem.getNamaSistem()
                : filterGame != null ? "Turnamen — " + filterGame.getNamaGame() : "Daftar Turnamen Aktif";
        String sub = "Klik salah satu kartu untuk masuk ke Ruang Turnamen (Bracket, Klasemen, Lobby, & Input Skor).";

        Tombol btnBuat = null;
        if (SessionContext.isPanitia()) {
            btnBuat = new Tombol("+ Buat Turnamen", Tombol.Jenis.UTAMA);
            btnBuat.addActionListener(e -> buatTurnamen());
        }
        Tombol btnRefresh = new Tombol("Segarkan", Tombol.Jenis.KEDUA);
        btnRefresh.addActionListener(e -> muatData());

        add(Kerangka.kepala(judul, sub, Kerangka.barisTombol(btnRefresh, btnBuat)), BorderLayout.NORTH);

        wadahGrid.setOpaque(false);
        JScrollPane gulir = Tema.gulir(wadahGrid);
        add(gulir, BorderLayout.CENTER);
        muatData();
    }

    public final void muatData() {
        wadahGrid.removeAll();
        wadahGrid.add(new EmptyStatePanel("Memuat Turnamen...", "Mengambil daftar turnamen dari MariaDB.", null, null),
                BorderLayout.CENTER);
        wadahGrid.revalidate();
        wadahGrid.repaint();

        DbTask.run(this, () -> {
            TurnamenDAO dao = new TurnamenDAO();
            if (filterSistem != null) {
                return dao.findBySistemId(filterSistem.getId());
            }
            if (filterGame != null) {
                return dao.findByGameId(filterGame.getId());
            }
            return dao.findAll();
        }, this::renderDaftar);
    }

    private void renderDaftar(List<Turnamen> list) {
        wadahGrid.removeAll();
        if (list.isEmpty()) {
            wadahGrid.add(new EmptyStatePanel(
                    "Belum Ada Turnamen",
                    SessionContext.isPanitia()
                            ? "Buat turnamen baru memakai salah satu sistem pertandingan yang tersedia."
                            : "Belum ada turnamen aktif pada filter ini.",
                    SessionContext.isPanitia() ? "+ Buat Turnamen" : null,
                    SessionContext.isPanitia() ? this::buatTurnamen : null), BorderLayout.CENTER);
        } else {
            JPanel grid = new JPanel(new GridLayout(0, 2, 16, 16));
            grid.setOpaque(false);
            for (Turnamen t : list) {
                grid.add(buatKartuTurnamen(t));
            }
            JPanel wrap = new JPanel(new BorderLayout());
            wrap.setOpaque(false);
            wrap.add(grid, BorderLayout.NORTH);
            wadahGrid.add(wrap, BorderLayout.CENTER);
        }
        wadahGrid.revalidate();
        wadahGrid.repaint();
    }

    private Kartu buatKartuTurnamen(Turnamen t) {
        Kartu card = new Kartu(new BorderLayout(0, 10));
        card.setBorder(Tema.padding(16, 18, 16, 18));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JPanel badges = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        badges.setOpaque(false);
        badges.add(new Lencana(t.getGameProfile() != null ? t.getGameProfile().getKodeGame() : "GAME", Lencana.Jenis.LOLOS));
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
        String namaSis = t.getSistemTurnamen() != null ? t.getSistemTurnamen().getNamaSistem() : "-";
        JLabel lblSis = Tema.redup("Sistem: " + namaSis, Font.PLAIN, 12.5f);
        lblSis.setAlignmentX(LEFT_ALIGNMENT);
        JLabel lblPeserta = Tema.redup("Peserta: " + t.getDaftarPeserta().size() + " / " + t.getKuotaPeserta()
                + "  •  Mulai: " + t.getTanggalMulai(), Font.PLAIN, 12f);
        lblPeserta.setAlignmentX(LEFT_ALIGNMENT);

        mid.add(lblNama);
        mid.add(Box.createVerticalStrut(4));
        mid.add(lblSis);
        mid.add(Box.createVerticalStrut(4));
        mid.add(lblPeserta);

        JPanel bot = new JPanel(new BorderLayout());
        bot.setOpaque(false);
        JLabel lblMasuk = Tema.label("Buka Ruang Turnamen →", Font.BOLD, 12f);
        lblMasuk.setForeground(Tema.MERAH);
        bot.add(lblMasuk, BorderLayout.WEST);

        if (SessionContext.isPanitia()) {
            Tombol btnHapus = new Tombol("Hapus", Tombol.Jenis.KEDUA);
            btnHapus.addActionListener(e -> hapusTurnamen(t));
            bot.add(btnHapus, BorderLayout.EAST);
        }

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

    private void buatTurnamen() {
        DbTask.run(this, () -> new GameDAO().findAllLengkap(), games -> {
            Turnamen baru = new DialogBuatTurnamen(
                    SwingUtilities.getWindowAncestor(this), games, filterGame, filterSistem).tampilkan();
            if (baru != null) {
                ToastNotification.tampil(this, "Turnamen \"" + baru.getNamaTurnamen() + "\" berhasil dibuat!");
                muatData();
            }
        });
    }

    private void hapusTurnamen(Turnamen t) {
        if (!Pesan.konfirmasi(this, "Hapus Turnamen", "Hapus turnamen \"" + t.getNamaTurnamen() + "\"?")) {
            return;
        }
        DbTask.run(this, () -> {
            new TurnamenDAO().deleteTurnamen(t.getId());
            return Boolean.TRUE;
        }, ok -> {
            ToastNotification.tampil(this, "Turnamen dihapus.");
            muatData();
        });
    }
}

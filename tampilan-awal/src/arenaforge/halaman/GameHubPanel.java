package arenaforge.halaman;

import arenaforge.SessionContext;
import arenaforge.Tema;
import arenaforge.dao.GameDAO;
import arenaforge.dao.TurnamenDAO;
import arenaforge.model.GameProfile;
import arenaforge.ui.DbTask;
import arenaforge.ui.EmptyStatePanel;
import arenaforge.ui.KartuGame;
import arenaforge.ui.ToastNotification;
import arenaforge.ui.Tombol;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

/**
 * Layar Game Hub (Tahap 1 UX "Game-First"):
 * Menampilkan 6 game wajib dalam grid kartu 3x2 (MLBB, Free Fire, PUBG Mobile, MCGG, Catur, eFootball).
 */
public class GameHubPanel extends JPanel {
    private final Consumer<GameProfile> onSelectGame;
    private final JPanel gridContainer = new JPanel(new BorderLayout());

    private record HubData(List<GameProfile> games, Map<Integer, Integer> aktifCounts) {
    }

    public GameHubPanel(Consumer<GameProfile> onSelectGame) {
        super(new BorderLayout(0, 16));
        this.onSelectGame = onSelectGame;
        setBackground(Tema.HITAM);
        setBorder(Tema.padding(22, 26, 22, 26));

        Tombol btnTambah = null;
        if (SessionContext.isPanitia()) {
            btnTambah = new Tombol("+ Tambah Game", Tombol.Jenis.UTAMA);
            btnTambah.addActionListener(e -> tambahGame());
        }
        Tombol btnRefresh = new Tombol("Segarkan", Tombol.Jenis.KEDUA);
        btnRefresh.addActionListener(e -> muatData());

        add(Kerangka.kepala(
                "Pilih Cabang Game",
                "Pilih game untuk menjelajahi aturan roster, sistem pertandingan, dan preview bracket secara langsung.",
                Kerangka.barisTombol(btnRefresh, btnTambah)), BorderLayout.NORTH);

        gridContainer.setOpaque(false);
        JScrollPane gulir = Tema.gulir(gridContainer);
        add(gulir, BorderLayout.CENTER);
        muatData();
    }

    public final void muatData() {
        gridContainer.removeAll();
        gridContainer.add(new EmptyStatePanel("Memuat Game Hub...", "Mengambil profil game dan sistem turnamen dari MariaDB.", null, null),
                BorderLayout.CENTER);
        gridContainer.revalidate();
        gridContainer.repaint();

        DbTask.run(this, () -> {
            List<GameProfile> games = new GameDAO().findAllLengkap();
            Map<Integer, Integer> counts = new TurnamenDAO().countAktifByGameId();
            return new HubData(games, counts);
        }, data -> tampilkanGrid(data));
    }

    private void tampilkanGrid(HubData data) {
        gridContainer.removeAll();
        if (data.games().isEmpty()) {
            gridContainer.add(new EmptyStatePanel(
                    "Belum Ada Game",
                    "Impor database/seed.sql atau tambahkan game baru.",
                    SessionContext.isPanitia() ? "+ Tambah Game" : null,
                    SessionContext.isPanitia() ? this::tambahGame : null), BorderLayout.CENTER);
        } else {
            JPanel grid = new JPanel(new GridLayout(0, 3, 16, 16));
            grid.setOpaque(false);
            for (GameProfile g : data.games()) {
                int aktif = data.aktifCounts().getOrDefault(g.getId(), 0);
                grid.add(new KartuGame(g, aktif, onSelectGame));
            }
            JPanel wrap = new JPanel(new BorderLayout());
            wrap.setOpaque(false);
            wrap.add(grid, BorderLayout.NORTH);
            gridContainer.add(wrap, BorderLayout.CENTER);
        }
        gridContainer.revalidate();
        gridContainer.repaint();
    }

    private void tambahGame() {
        GameProfile baru = new DialogTambahGame(SwingUtilities.getWindowAncestor(this)).tampilkan();
        if (baru != null) {
            ToastNotification.tampil(this, "Game " + baru.getNamaGame() + " berhasil ditambahkan ke MariaDB.");
            muatData();
        }
    }
}

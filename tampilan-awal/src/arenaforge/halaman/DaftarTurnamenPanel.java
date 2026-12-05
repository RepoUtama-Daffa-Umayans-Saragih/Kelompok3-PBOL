package arenaforge.halaman;

import arenaforge.SessionContext;
import arenaforge.Tema;
import arenaforge.dao.GameDAO;
import arenaforge.dao.TurnamenDAO;
import arenaforge.model.GameProfile;
import arenaforge.model.SistemTurnamen;
import arenaforge.model.StatusTurnamen;
import arenaforge.model.Turnamen;
import arenaforge.ui.DbTask;
import arenaforge.ui.EllipsisLabel;
import arenaforge.ui.EmptyStatePanel;
import arenaforge.ui.Isian;
import arenaforge.ui.Kartu;
import arenaforge.ui.KodeTurnamenPill;
import arenaforge.ui.Lencana;
import arenaforge.ui.PanelGulir;
import arenaforge.ui.Pesan;
import arenaforge.ui.ProgressBarMerah;
import arenaforge.ui.ResponsiveGridPanel;
import arenaforge.ui.ResponsiveHeaderPanel;
import arenaforge.ui.SegmentedControl;
import arenaforge.ui.ToastNotification;
import arenaforge.ui.Tombol;
import arenaforge.ui.WrapLayout;
import arenaforge.ui.icons.GameIcons;
import arenaforge.ui.icons.NavIcons;
import arenaforge.user.DialogGabungKode;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Daftar Turnamen Aktif / Terfilter berdasarkan Game atau Sistem Turnamen,
 * dilengkapi SegmentedControl status, pencarian instan, progress kuota, dan GameIcons.
 */
public class DaftarTurnamenPanel extends JPanel {
    private final GameProfile filterGame;
    private final SistemTurnamen filterSistem;
    private final Consumer<Turnamen> onOpenRoom;
    private final Consumer<Turnamen> onCreatedRoom;
    private final Runnable onGoTimSaya;
    private final PanelGulir wadahGrid = new PanelGulir(new BorderLayout());
    private final SegmentedControl filterStatus = new SegmentedControl("Semua", "Berlangsung", "Pendaftaran", "Selesai");
    private final JTextField tfCari = Isian.teksDenganIkon(18, "Cari turnamen, game, atau kode...", NavIcons.search(14, Tema.TEKS_REDUP));
    private List<Turnamen> cachedList = List.of();

    public DaftarTurnamenPanel(GameProfile filterGame, SistemTurnamen filterSistem, Consumer<Turnamen> onOpenRoom) {
        this(filterGame, filterSistem, onOpenRoom, null, null);
    }

    public DaftarTurnamenPanel(
            GameProfile filterGame,
            SistemTurnamen filterSistem,
            Consumer<Turnamen> onOpenRoom,
            Consumer<Turnamen> onCreatedRoom,
            Runnable onGoTimSaya) {
        this(filterGame, filterSistem, onOpenRoom, onCreatedRoom, onGoTimSaya, true);
    }

    public DaftarTurnamenPanel(
            GameProfile filterGame,
            SistemTurnamen filterSistem,
            Consumer<Turnamen> onOpenRoom,
            Consumer<Turnamen> onCreatedRoom,
            Runnable onGoTimSaya,
            boolean autoLoad) {
        super(new BorderLayout(0, 16));
        this.filterGame = filterGame;
        this.filterSistem = filterSistem;
        this.onOpenRoom = onOpenRoom;
        this.onCreatedRoom = onCreatedRoom;
        this.onGoTimSaya = onGoTimSaya;
        setBackground(Tema.HITAM);
        setBorder(Tema.padding(20, 22, 18, 22));

        String judul = filterSistem != null
                ? "Turnamen — " + filterSistem.getNamaSistem()
                : filterGame != null ? "Turnamen — " + filterGame.getNamaGame() : "Daftar Turnamen Aktif";
        String sub = "Klik salah satu kartu untuk masuk ke Ruang Turnamen (Bracket, Klasemen, Lobby, & Input Skor).";

        Tombol btnAksiUtama = null;
        if (SessionContext.isPanitia()) {
            btnAksiUtama = new Tombol("Buat Turnamen", Tombol.Jenis.PRIMARY, NavIcons.plus(14, Tema.TEKS));
            btnAksiUtama.addActionListener(e -> buatTurnamen());
        } else if (SessionContext.isPlayer()) {
            btnAksiUtama = new Tombol("Gabung via Kode", Tombol.Jenis.PRIMARY, NavIcons.key(14, Tema.TEKS));
            btnAksiUtama.addActionListener(e -> bukaGabungKode());
        }
        Tombol btnRefresh = new Tombol("Segarkan", Tombol.Jenis.SECONDARY, NavIcons.refresh(14, Tema.TEKS));
        btnRefresh.addActionListener(e -> muatData());

        tfCari.setPreferredSize(new Dimension(240, 38));
        ResponsiveHeaderPanel filterBar = new ResponsiveHeaderPanel(
                filterStatus, tfCari, 12, 8, filterStatus.getPreferredSize().width);

        JPanel topStack = new JPanel(new BorderLayout(0, 14));
        topStack.setOpaque(false);
        topStack.add(Kerangka.kepala(judul, sub, Kerangka.barisTombol(btnRefresh, btnAksiUtama)), BorderLayout.NORTH);
        topStack.add(filterBar, BorderLayout.SOUTH);
        add(topStack, BorderLayout.NORTH);

        filterStatus.addChangeListener(idx -> terapkanFilter());
        tfCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { terapkanFilter(); }
            @Override public void removeUpdate(DocumentEvent e) { terapkanFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { terapkanFilter(); }
        });

        wadahGrid.setOpaque(false);
        JScrollPane gulir = Tema.gulir(wadahGrid);
        add(gulir, BorderLayout.CENTER);
        if (autoLoad) {
            muatData();
        }
    }

    public final void setDaftarUji(List<Turnamen> list) {
        this.cachedList = list == null ? List.of() : new ArrayList<>(list);
        terapkanFilter();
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
        }, list -> {
            this.cachedList = list == null ? List.of() : new ArrayList<>(list);
            terapkanFilter();
        });
    }

    private void terapkanFilter() {
        String kw = tfCari.getText() == null ? "" : tfCari.getText().trim().toLowerCase(Locale.ROOT);
        int tab = filterStatus.getSelectedIndex();

        List<Turnamen> filtered = new ArrayList<>();
        for (Turnamen t : cachedList) {
            if (tab == 1 && t.getStatus() != StatusTurnamen.BERLANGSUNG) continue;
            if (tab == 2 && t.getStatus() != StatusTurnamen.PENDAFTARAN) continue;
            if (tab == 3 && t.getStatus() != StatusTurnamen.SELESAI) continue;
            if (!kw.isEmpty()) {
                String gNama = t.getGameProfile() != null ? t.getGameProfile().getNamaGame() : "";
                String sNama = t.getSistemTurnamen() != null ? t.getSistemTurnamen().getNamaSistem() : "";
                String gab = (t.getNamaTurnamen() + " " + t.getKodeTurnamen() + " " + gNama + " " + sNama).toLowerCase(Locale.ROOT);
                if (!gab.contains(kw)) continue;
            }
            filtered.add(t);
        }
        renderDaftar(filtered);
    }

    private void renderDaftar(List<Turnamen> list) {
        wadahGrid.removeAll();
        if (list.isEmpty()) {
            wadahGrid.add(new EmptyStatePanel(
                    "Belum Ada Turnamen",
                    SessionContext.isPanitia()
                            ? "Tidak ada turnamen yang cocok, atau buat turnamen baru memakai sistem pertandingan tersedia."
                            : "Belum ada turnamen aktif pada filter ini.",
                    SessionContext.isPanitia() ? "Buat Turnamen" : null,
                    SessionContext.isPanitia() ? this::buatTurnamen : null), BorderLayout.CENTER);
        } else {
            ResponsiveGridPanel grid = new ResponsiveGridPanel(340, 2, 16, 16);
            for (Turnamen t : list) {
                grid.add(buatKartuTurnamen(t));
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

    private Kartu buatKartuTurnamen(Turnamen t) {
        Kartu card = new Kartu(new BorderLayout(0, 10))
                .warna(Tema.SURFACE_1, Tema.BORDER_HALUS)
                .lengkung(12)
                .interaktif(true);
        card.setBorder(Tema.padding(16, 18, 16, 18));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        String kodeGame = t.getGameProfile() != null ? t.getGameProfile().getKodeGame() : "";
        String namaSis = t.getSistemTurnamen() != null ? t.getSistemTurnamen().getNamaSistem() : "-";

        JPanel titleStack = new JPanel();
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
        titleStack.setOpaque(false);
        EllipsisLabel lblNama = EllipsisLabel.bold(t.getNamaTurnamen(), 16.5f);
        lblNama.setAlignmentX(LEFT_ALIGNMENT);
        EllipsisLabel lblSis = EllipsisLabel.plain("Sistem: " + namaSis, 12.5f, Tema.TEKS_REDUP);
        lblSis.setAlignmentX(LEFT_ALIGNMENT);
        titleStack.add(lblNama);
        titleStack.add(Box.createVerticalStrut(3));
        titleStack.add(lblSis);

        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setOpaque(false);
        top.add(GameIcons.badge(kodeGame, 38), BorderLayout.WEST);
        top.add(titleStack, BorderLayout.CENTER);

        JPanel chipsRow = WrapLayout.panel(FlowLayout.LEFT, 6, 4);
        chipsRow.setAlignmentX(LEFT_ALIGNMENT);
        chipsRow.add(new Lencana(kodeGame.isBlank() ? "GAME" : kodeGame, Lencana.Jenis.LOLOS));
        chipsRow.add(Lencana.dariStatus(t.getStatus().name()));
        chipsRow.add(KodeTurnamenPill.kompak(t.getKodeTurnamen()));

        JPanel mid = new JPanel();
        mid.setLayout(new BoxLayout(mid, BoxLayout.Y_AXIS));
        mid.setOpaque(false);
        EllipsisLabel lblPeserta = EllipsisLabel.plain("Peserta: " + t.getDaftarPeserta().size() + " / " + t.getKuotaPeserta()
                + "  •  Mulai: " + t.getTanggalMulai(), 12f, Tema.TEKS_REDUP);
        lblPeserta.setAlignmentX(LEFT_ALIGNMENT);

        ProgressBarMerah prog = new ProgressBarMerah(t.getDaftarPeserta().size(), Math.max(1, t.getKuotaPeserta())).tinggi(5);
        prog.setAlignmentX(LEFT_ALIGNMENT);
        prog.setMaximumSize(new Dimension(Integer.MAX_VALUE, 6));

        mid.add(chipsRow);
        mid.add(Box.createVerticalStrut(6));
        mid.add(lblPeserta);
        mid.add(Box.createVerticalStrut(8));
        mid.add(prog);

        JPanel bot = new JPanel(new BorderLayout(8, 0));
        bot.setOpaque(false);
        EllipsisLabel lblMasuk = new EllipsisLabel("Buka Ruang Turnamen", Font.BOLD, 12.5f, Tema.MERAH);
        lblMasuk.setIcon(NavIcons.arrowRight(13, Tema.MERAH));
        lblMasuk.setHorizontalTextPosition(javax.swing.SwingConstants.LEADING);
        lblMasuk.setIconTextGap(6);
        bot.add(lblMasuk, BorderLayout.CENTER);

        if (SessionContext.isPanitia()) {
            Tombol btnHapus = new Tombol("Hapus", Tombol.Jenis.DANGER_OUTLINE, NavIcons.trash(13, Tema.MERAH)).kecil();
            btnHapus.addActionListener(e -> hapusTurnamen(t));
            bot.add(btnHapus, BorderLayout.EAST);
        }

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

    private void buatTurnamen() {
        DbTask.run(this, () -> new GameDAO().findAllLengkap(), games -> {
            Turnamen baru = new DialogBuatTurnamen(
                    SwingUtilities.getWindowAncestor(this), games, filterGame, filterSistem).tampilkan();
            if (baru != null) {
                ToastNotification.tampil(this,
                        "Turnamen \"" + baru.getNamaTurnamen() + "\" (" + baru.getKodeTurnamen() + ") berhasil dibuat!");
                if (onCreatedRoom != null) {
                    onCreatedRoom.accept(baru);
                } else if (onOpenRoom != null) {
                    onOpenRoom.accept(baru);
                } else {
                    muatData();
                }
            }
        });
    }

    private void bukaGabungKode() {
        Turnamen joined = new DialogGabungKode(SwingUtilities.getWindowAncestor(this), onGoTimSaya).tampilkan();
        if (joined != null) {
            ToastNotification.tampil(this,
                    "Membuka ruang turnamen " + joined.getNamaTurnamen() + " (" + joined.getKodeTurnamen() + ")");
            if (onOpenRoom != null) {
                onOpenRoom.accept(joined);
            } else {
                muatData();
            }
        }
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
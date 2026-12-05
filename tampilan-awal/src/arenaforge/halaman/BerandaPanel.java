package arenaforge.halaman;

import arenaforge.SessionContext;
import arenaforge.Tema;
import arenaforge.dao.GameDAO;
import arenaforge.dao.TeamDAO;
import arenaforge.dao.TurnamenDAO;
import arenaforge.model.GameProfile;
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
import arenaforge.ui.ProgressBarMerah;
import arenaforge.ui.ResponsiveGridPanel;
import arenaforge.ui.ResponsiveHeaderPanel;
import arenaforge.ui.SegmentedControl;
import arenaforge.ui.TeksBungkus;
import arenaforge.ui.ToastNotification;
import arenaforge.ui.Tombol;
import arenaforge.ui.icons.GameIcons;
import arenaforge.ui.icons.NavIcons;
import arenaforge.user.DialogGabungKode;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Halaman Beranda Panitia/Penonton: 4 kartu KPI interaktif MariaDB, filter SegmentedControl,
 * pencarian instan, progress slot, dan pintasan cepat menuju Game Hub / Turnamen Aktif.
 */
public class BerandaPanel extends JPanel {
    private final JLabel lblGame = Tema.labelKpi("0");
    private final JLabel lblSistem = Tema.labelKpi("0");
    private final JLabel lblTurnamen = Tema.labelKpi("0");
    private final JLabel lblTim = Tema.labelKpi("0");

    private final SegmentedControl filterStatus = new SegmentedControl("Semua", "Berlangsung", "Pendaftaran", "Selesai");
    private final JTextField tfCari = Isian.teksDenganIkon(16, "Cari nama turnamen atau game...", NavIcons.search(14, Tema.TEKS_REDUP));
    private final PanelGulir listTurnamenBox = new PanelGulir(null);
    private final Consumer<Turnamen> onOpenTurnamen;
    private final Runnable onGoGameHub;

    private List<Turnamen> cachedTurns = List.of();

    private record SummaryData(int jmlGame, int jmlSistem, int jmlTurnamenAktif, int jmlTim, List<Turnamen> turnamenList) {
    }

    public BerandaPanel(Runnable onGoGameHub, Consumer<Turnamen> onOpenTurnamen) {
        this(onGoGameHub, onOpenTurnamen, true);
    }

    public BerandaPanel(Runnable onGoGameHub, Consumer<Turnamen> onOpenTurnamen, boolean autoLoad) {
        super(new BorderLayout(0, 18));
        this.onGoGameHub = onGoGameHub;
        this.onOpenTurnamen = onOpenTurnamen;
        setBackground(Tema.HITAM);
        setBorder(Tema.padding(20, 22, 18, 22));

        Tombol btnMulai = new Tombol("Jelajahi Game & Sistem", Tombol.Jenis.PRIMARY,
                NavIcons.gamepad(15, Tema.TEKS), NavIcons.arrowRight(14, Tema.TEKS));
        btnMulai.addActionListener(e -> {
            if (this.onGoGameHub != null) {
                this.onGoGameHub.run();
            }
        });
        Tombol btnGabung = null;
        if (SessionContext.isPlayer()) {
            btnGabung = new Tombol("Gabung via Kode", Tombol.Jenis.SECONDARY, NavIcons.key(14, Tema.TEKS));
            btnGabung.addActionListener(e -> {
                Turnamen joined = new DialogGabungKode(javax.swing.SwingUtilities.getWindowAncestor(this), null).tampilkan();
                if (joined != null) {
                    ToastNotification.tampil(this, "Membuka ruang " + joined.getNamaTurnamen() + " (" + joined.getKodeTurnamen() + ")");
                    if (this.onOpenTurnamen != null) {
                        this.onOpenTurnamen.accept(joined);
                    }
                }
            });
        }
        String role = SessionContext.isPanitia() ? "Panitia" : "Penonton";
        add(Kerangka.kepala("Beranda ArenaForge (" + role + ")",
                "Single Source of Truth terhubung ke MariaDB. Semua perubahan langsung sinkron ke Portal User.",
                Kerangka.barisTombol(btnGabung, btnMulai)), BorderLayout.NORTH);

        ResponsiveGridPanel kpiGrid = new ResponsiveGridPanel(170, 4, 14, 14);
        kpiGrid.add(kpiCard("CABANG GAME", lblGame, "Game aktif dengan role resmi", NavIcons.gamepad(16, Tema.MERAH)));
        kpiGrid.add(kpiCard("SISTEM TURNAMEN", lblSistem, "Blueprint bawaan & buatan admin", NavIcons.sliders(16, Tema.MERAH)));
        kpiGrid.add(kpiCard("TURNAMEN AKTIF", lblTurnamen, "Pendaftaran & sedang berlangsung", NavIcons.trophy(16, Tema.MERAH)));
        kpiGrid.add(kpiCard("TIM TERDAFTAR", lblTim, "Tim dengan roster terstruktur", NavIcons.users(16, Tema.MERAH)));

        Kartu panelTurnamen = new Kartu(new BorderLayout(0, 14))
                .warna(Tema.SURFACE_1, Tema.BORDER_HALUS)
                .lengkung(12);
        panelTurnamen.setBorder(Tema.padding(18, 20, 16, 20));

        // Header Daftar Turnamen dipisah menjadi 2 baris bersih (judul di atas, kontrol di bawah) agar tidak pernah bertabrakan
        JPanel kiriHead = new JPanel();
        kiriHead.setLayout(new BoxLayout(kiriHead, BoxLayout.Y_AXIS));
        kiriHead.setOpaque(false);
        JLabel lblSecTitle = Tema.labelSeksi("Turnamen Terbaru di MariaDB");
        lblSecTitle.setAlignmentX(LEFT_ALIGNMENT);
        TeksBungkus lblSecSub = new TeksBungkus(
                "Klik Buka Ruang untuk memantau bracket, klasemen, dan pertandingan langsung.",
                12f, Tema.TEKS_REDUP, 840);
        lblSecSub.setAlignmentX(LEFT_ALIGNMENT);
        kiriHead.add(lblSecTitle);
        kiriHead.add(Box.createVerticalStrut(3));
        kiriHead.add(lblSecSub);

        tfCari.setPreferredSize(new Dimension(220, 38));
        ResponsiveHeaderPanel controlsBar = new ResponsiveHeaderPanel(
                filterStatus, tfCari, 12, 8, filterStatus.getPreferredSize().width);

        JPanel headTurnamen = new JPanel(new BorderLayout(0, 12));
        headTurnamen.setOpaque(false);
        headTurnamen.add(kiriHead, BorderLayout.NORTH);
        headTurnamen.add(controlsBar, BorderLayout.SOUTH);
        panelTurnamen.add(headTurnamen, BorderLayout.NORTH);

        listTurnamenBox.setLayout(new BoxLayout(listTurnamenBox, BoxLayout.Y_AXIS));
        listTurnamenBox.setOpaque(false);
        listTurnamenBox.setBorder(Tema.padding(2, 2, 28, 2));
        JScrollPane gulir = Tema.gulir(listTurnamenBox);
        gulir.getViewport().setBackground(Tema.SURFACE_1);
        panelTurnamen.add(gulir, BorderLayout.CENTER);

        JPanel tengah = new JPanel(new BorderLayout(0, 16));
        tengah.setOpaque(false);
        tengah.add(kpiGrid, BorderLayout.NORTH);
        tengah.add(panelTurnamen, BorderLayout.CENTER);
        add(tengah, BorderLayout.CENTER);

        filterStatus.addChangeListener(idx -> renderDaftarTurnamen());
        tfCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { renderDaftarTurnamen(); }
            @Override public void removeUpdate(DocumentEvent e) { renderDaftarTurnamen(); }
            @Override public void changedUpdate(DocumentEvent e) { renderDaftarTurnamen(); }
        });

        if (autoLoad) {
            muatRingkasan();
        }
    }

    public final void muatRingkasan() {
        DbTask.run(this, () -> {
            List<GameProfile> games = new GameDAO().findAllLengkap();
            int totalSis = games.stream().mapToInt(g -> g.getDaftarSistem().size()).sum();
            List<Turnamen> turns = new TurnamenDAO().findAll();
            int aktif = (int) turns.stream().filter(t -> t.getStatus() != StatusTurnamen.SELESAI).count();
            int jmlTim = new TeamDAO().findAll().size();
            return new SummaryData(games.size(), totalSis, aktif, jmlTim, turns);
        }, this::terapkanRingkasan);
    }

    public final void tampilkanRingkasanUji(int jmlGame, int jmlSistem, int jmlAktif, int jmlTim, List<Turnamen> turns) {
        terapkanRingkasan(new SummaryData(jmlGame, jmlSistem, jmlAktif, jmlTim, turns));
    }

    private void terapkanRingkasan(SummaryData data) {
        lblGame.setText(String.valueOf(data.jmlGame()));
        lblSistem.setText(String.valueOf(data.jmlSistem()));
        lblTurnamen.setText(String.valueOf(data.jmlTurnamenAktif()));
        lblTim.setText(String.valueOf(data.jmlTim()));
        this.cachedTurns = data.turnamenList() == null ? List.of() : new ArrayList<>(data.turnamenList());
        renderDaftarTurnamen();
    }

    private void renderDaftarTurnamen() {
        listTurnamenBox.removeAll();
        String kw = tfCari.getText() == null ? "" : tfCari.getText().trim().toLowerCase(Locale.ROOT);
        int tab = filterStatus.getSelectedIndex();

        int shown = 0;
        for (Turnamen t : cachedTurns) {
            if (tab == 1 && t.getStatus() != StatusTurnamen.BERLANGSUNG) continue;
            if (tab == 2 && t.getStatus() != StatusTurnamen.PENDAFTARAN) continue;
            if (tab == 3 && t.getStatus() != StatusTurnamen.SELESAI) continue;

            String gNama = t.getGameProfile() != null ? t.getGameProfile().getNamaGame() : "-";
            String gKode = t.getGameProfile() != null ? t.getGameProfile().getKodeGame() : "";
            String sNama = t.getSistemTurnamen() != null ? t.getSistemTurnamen().getNamaSistem() : "-";
            if (!kw.isEmpty() && !t.getNamaTurnamen().toLowerCase(Locale.ROOT).contains(kw)
                    && !(t.getKodeTurnamen() != null && t.getKodeTurnamen().toLowerCase(Locale.ROOT).contains(kw))
                    && !gNama.toLowerCase(Locale.ROOT).contains(kw)
                    && !sNama.toLowerCase(Locale.ROOT).contains(kw)) {
                continue;
            }

            Kartu row = new Kartu(new BorderLayout(12, 0))
                    .warna(Tema.SURFACE_2, Tema.BORDER_HALUS)
                    .lengkung(10)
                    .interaktif(true);
            row.setBorder(Tema.padding(11, 14, 11, 14));

            JPanel leftInfo = new JPanel(new BorderLayout(12, 0));
            leftInfo.setOpaque(false);
            leftInfo.add(GameIcons.badge(gKode, 40), BorderLayout.WEST);

            JPanel textStack = new JPanel();
            textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));
            textStack.setOpaque(false);
            EllipsisLabel lNama = EllipsisLabel.bold(t.getNamaTurnamen(), 14f);
            lNama.setAlignmentX(LEFT_ALIGNMENT);
            EllipsisLabel lSub = EllipsisLabel.plain(gNama + "  •  " + sNama, 12f, Tema.TEKS_REDUP);
            lSub.setAlignmentX(LEFT_ALIGNMENT);
            textStack.add(lNama);
            textStack.add(Box.createVerticalStrut(3));
            textStack.add(lSub);
            leftInfo.add(textStack, BorderLayout.CENTER);

            int reg = t.getDaftarPeserta().size();
            int kuota = Math.max(1, t.getKuotaPeserta());

            JPanel slotBox = new JPanel(new BorderLayout(0, 4));
            slotBox.setOpaque(false);
            slotBox.setPreferredSize(new Dimension(70, 28));
            slotBox.setMinimumSize(new Dimension(70, 28));
            JLabel lblSlot = Tema.redup(reg + "/" + kuota, Font.BOLD, 11f);
            lblSlot.setHorizontalAlignment(SwingConstants.CENTER);
            ProgressBarMerah prog = new ProgressBarMerah(reg, kuota).tinggi(5);
            prog.setPreferredSize(new Dimension(70, 6));
            slotBox.add(lblSlot, BorderLayout.NORTH);
            slotBox.add(prog, BorderLayout.SOUTH);

            KodeTurnamenPill pillKode = KodeTurnamenPill.kompakSeragam(t.getKodeTurnamen(), 162);
            Lencana badgeStatus = Lencana.dariStatus(t.getStatus().name()).lebarTetap(126);
            Tombol btnBuka = new Tombol("Buka Ruang", Tombol.Jenis.SECONDARY, null, NavIcons.arrowRight(13, Tema.TEKS)).kecil();
            Dimension bukPref = btnBuka.getPreferredSize();
            btnBuka.setPreferredSize(new Dimension(Math.max(128, bukPref.width), Math.max(32, bukPref.height)));
            btnBuka.addActionListener(e -> {
                if (onOpenTurnamen != null) {
                    onOpenTurnamen.accept(t);
                }
            });

            JPanel kanan = new JPanel(new GridBagLayout());
            kanan.setOpaque(false);
            GridBagConstraints kc = new GridBagConstraints();
            kc.gridy = 0;
            kc.anchor = GridBagConstraints.CENTER;
            kc.insets = new Insets(0, 0, 0, 8);
            kc.gridx = 0; kanan.add(pillKode, kc);
            kc.gridx = 1; kanan.add(slotBox, kc);
            kc.gridx = 2; kanan.add(badgeStatus, kc);
            kc.gridx = 3; kc.insets = new Insets(0, 0, 0, 0); kanan.add(btnBuka, kc);

            row.add(leftInfo, BorderLayout.CENTER);
            row.add(kanan, BorderLayout.EAST);
            row.setAlignmentX(LEFT_ALIGNMENT);
            int rowH = Math.max(72, row.getPreferredSize().height);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, rowH));
            listTurnamenBox.add(row);
            listTurnamenBox.add(Box.createVerticalStrut(10));
            shown++;
        }

        if (shown == 0) {
            listTurnamenBox.add(new EmptyStatePanel(
                    "Tidak Ada Turnamen Cocok",
                    "Ubah filter status atau kata kunci pencarian, atau buat turnamen baru melalui menu Game & Sistem.",
                    "Buka Game & Sistem",
                    onGoGameHub));
        }
        listTurnamenBox.revalidate();
        listTurnamenBox.repaint();
    }

    private Kartu kpiCard(String title, JLabel val, String sub, Icon icon) {
        Kartu k = new Kartu(new BorderLayout(0, 8))
                .warna(Tema.SURFACE_1, Tema.BORDER_HALUS)
                .lengkung(12)
                .interaktif(true);
        k.setBorder(Tema.padding(16, 18, 16, 18));

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        EllipsisLabel t = EllipsisLabel.micro(title);

        Kartu iconBox = new Kartu(new GridBagLayout())
                .warna(Tema.alpha(Tema.MARUN, 0.35f), Tema.BORDER_AKTIF)
                .lengkung(8);
        iconBox.setPreferredSize(new Dimension(32, 32));
        iconBox.add(new JLabel(icon));

        top.add(t, BorderLayout.CENTER);
        top.add(iconBox, BorderLayout.EAST);

        k.add(top, BorderLayout.NORTH);
        k.add(val, BorderLayout.CENTER);
        k.add(EllipsisLabel.plain(sub, 11.5f, Tema.TEKS_REDUP), BorderLayout.SOUTH);
        return k;
    }
}
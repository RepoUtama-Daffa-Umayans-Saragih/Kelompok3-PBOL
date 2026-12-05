package arenaforge.halaman;

import arenaforge.SessionContext;
import arenaforge.Tema;
import arenaforge.dao.GameDAO;
import arenaforge.dao.SistemTurnamenDAO;
import arenaforge.model.FaseTurnamen;
import arenaforge.model.GameProfile;
import arenaforge.model.GameRole;
import arenaforge.model.HasilPesertaMatch;
import arenaforge.model.KategoriSistem;
import arenaforge.model.Pertandingan;
import arenaforge.model.PesertaTurnamen;
import arenaforge.model.SistemTurnamen;
import arenaforge.service.StageEngine;
import arenaforge.service.StageEngineFactory;
import arenaforge.ui.ComboGelap;
import arenaforge.ui.DbTask;
import arenaforge.ui.EllipsisLabel;
import arenaforge.ui.EmptyStatePanel;
import arenaforge.ui.Isian;
import arenaforge.ui.Kartu;
import arenaforge.ui.Lencana;
import arenaforge.ui.PanelStagePipeline;
import arenaforge.ui.Pesan;
import arenaforge.ui.RendererFactory;
import arenaforge.ui.ResponsiveGridPanel;
import arenaforge.ui.ResponsiveHeaderPanel;
import arenaforge.ui.TeksBungkus;
import arenaforge.ui.ToastNotification;
import arenaforge.ui.Tombol;
import arenaforge.ui.WrapLayout;
import arenaforge.ui.icons.GameIcons;
import arenaforge.ui.icons.NavIcons;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javax.swing.DefaultListModel;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Layar System Explorer (Tahap 2 UX: Split-View Kiri 32% : Kanan 68%):
 * - Kiri: Ringkasan Game, kapsul Role, daftar Sistem Turnamen (indikator aktif 4px #FF0000), & tombol + Buat Sistem Baru.
 * - Kanan: 4 Metrik Aturan, Stage Pipeline horizontal interaktif, Live Preview Bracket/Klasemen/Lobby/Swiss, & CTA Utama.
 */
public class SystemExplorerPanel extends JPanel {
    private GameProfile game;
    private final Consumer<GameProfile> onOpenWizard;
    private final BiConsumer<GameProfile, SistemTurnamen> onActionSistem;

    private final DefaultListModel<SistemTurnamen> listModel = new DefaultListModel<>();
    private final JList<SistemTurnamen> listSistem = new JList<>(listModel);
    private final JTextField tfCariSistem = Isian.teksDenganIkon(14, "Cari sistem, mode, atau aturan...", NavIcons.search(14, Tema.TEKS_REDUP));
    private final ComboGelap<String> cbKategoriFilter = new ComboGelap<>();
    private final JPanel panelKiriInfo = new JPanel(new BorderLayout(0, 12));
    private final JPanel panelKanan = new JPanel(new BorderLayout(0, 14));
    private final PanelStagePipeline pipeline = new PanelStagePipeline();
    private final JPanel previewHolder = new JPanel(new BorderLayout());
    private final ResponsiveGridPanel metricsGrid = new ResponsiveGridPanel(145, 4, 10, 10);
    private final JLabel lblGameBadgeKanan = new JLabel();
    private final EllipsisLabel lblNamaSistem = EllipsisLabel.bold("Pilih Sistem", 19f);
    private final TeksBungkus lblDescSistem = new TeksBungkus("", 12.5f, Tema.TEKS_REDUP, 640);
    private final TeksBungkus lblAturanSistem = new TeksBungkus("", 12f, Tema.MERAH, 640);
    private Tombol btnHapusSistem;
    private Tombol btnAksiUtama;

    public SystemExplorerPanel(
            GameProfile game,
            Consumer<GameProfile> onOpenWizard,
            BiConsumer<GameProfile, SistemTurnamen> onActionSistem) {
        super(new GridBagLayout());
        this.game = game;
        this.onOpenWizard = onOpenWizard;
        this.onActionSistem = onActionSistem;
        setBackground(Tema.HITAM);
        setBorder(Tema.padding(18, 22, 18, 22));

        // Split-View proporsional tepat 32% : 68%
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.gridy = 0;
        gbc.weighty = 1.0;

        JPanel panelKiri = buatPanelKiri();
        panelKiri.setMinimumSize(new Dimension(240, 200));
        gbc.gridx = 0;
        gbc.weightx = 0.32;
        gbc.insets = new Insets(0, 0, 0, 14);
        add(panelKiri, gbc);

        JPanel panelKananReady = buatPanelKanan();
        panelKananReady.setMinimumSize(new Dimension(420, 200));
        gbc.gridx = 1;
        gbc.weightx = 0.68;
        gbc.insets = new Insets(0, 0, 0, 0);
        add(panelKananReady, gbc);

        muatGame(game);
    }

    public void reloadDariDatabase(int selectSistemId) {
        if (game == null) {
            return;
        }
        DbTask.run(this, () -> new GameDAO().findByIdLengkap(game.getId()), fresh -> {
            if (fresh != null) {
                muatGame(fresh);
                if (selectSistemId > 0) {
                    for (int i = 0; i < listModel.size(); i++) {
                        if (listModel.get(i).getId() == selectSistemId) {
                            listSistem.setSelectedIndex(i);
                            break;
                        }
                    }
                }
            }
        });
    }

    public final void muatGame(GameProfile gp) {
        this.game = gp;
        panelKiriInfo.removeAll();
        if (gp != null) {
            lblGameBadgeKanan.setIcon(GameIcons.badgeIcon(gp.getKodeGame(), 40));
            Kartu info = new Kartu(new BorderLayout(10, 8))
                    .warna(Tema.SURFACE_1, Tema.BORDER_HALUS)
                    .lengkung(12);
            info.setBorder(Tema.padding(14, 16, 14, 16));
            JPanel head = new JPanel(new BorderLayout(10, 0));
            head.setOpaque(false);
            EllipsisLabel lGame = EllipsisLabel.bold(gp.getNamaGame(), 16f);
            head.add(new JLabel(GameIcons.badgeIcon(gp.getKodeGame(), 34)), BorderLayout.WEST);
            head.add(lGame, BorderLayout.CENTER);

            JPanel caps = WrapLayout.panel(FlowLayout.LEFT, 6, 4);
            caps.add(new Lencana(gp.getBadgeMode(), Lencana.Jenis.LOLOS));
            for (GameRole r : gp.getDaftarRole()) {
                caps.add(new Lencana(r.getNamaRole(), Lencana.Jenis.MENUNGGU));
            }
            info.add(head, BorderLayout.NORTH);
            info.add(EllipsisLabel.plain("Roster: " + gp.deskripsiRoster(), 12.5f, Tema.TEKS_REDUP), BorderLayout.CENTER);
            info.add(caps, BorderLayout.SOUTH);
            panelKiriInfo.add(info, BorderLayout.CENTER);
        }
        panelKiriInfo.revalidate();
        panelKiriInfo.repaint();

        terapkanFilterSistem();
    }

    private void terapkanFilterSistem() {
        SistemTurnamen prevSelected = listSistem.getSelectedValue();
        int prevId = prevSelected != null ? prevSelected.getId() : -1;
        String keyword = tfCariSistem.getText() == null ? "" : tfCariSistem.getText().trim().toLowerCase(Locale.ROOT);
        String kategoriDipilih = cbKategoriFilter.getSelectedItem() != null
                ? cbKategoriFilter.getSelectedItem().toString() : "Semua Kategori";

        listModel.clear();
        if (game != null) {
            for (SistemTurnamen s : game.getDaftarSistem()) {
                boolean matchKat = "Semua Kategori".equals(kategoriDipilih)
                        || s.getKategoriSistem().getLabel().equalsIgnoreCase(kategoriDipilih);
                if (!matchKat) {
                    continue;
                }
                if (!keyword.isEmpty()) {
                    String gabungan = (s.getNamaSistem() + " " + s.getDeskripsi() + " "
                            + (s.getAturanKhususRingkas() == null ? "" : s.getAturanKhususRingkas()) + " "
                            + (s.getLabelModeOverride() == null ? "" : s.getLabelModeOverride())).toLowerCase(Locale.ROOT);
                    if (!gabungan.contains(keyword)) {
                        continue;
                    }
                }
                listModel.addElement(s);
            }
        }
        if (!listModel.isEmpty()) {
            int idxToSelect = 0;
            if (prevId > 0) {
                for (int i = 0; i < listModel.size(); i++) {
                    if (listModel.get(i).getId() == prevId) {
                        idxToSelect = i;
                        break;
                    }
                }
            }
            listSistem.setSelectedIndex(idxToSelect);
        } else {
            tampilkanSistem(null);
        }
    }

    private JPanel buatPanelKiri() {
        JPanel kiri = new JPanel(new BorderLayout(0, 12));
        kiri.setOpaque(false);
        panelKiriInfo.setOpaque(false);
        kiri.add(panelKiriInfo, BorderLayout.NORTH);

        cbKategoriFilter.addItem("Semua Kategori");
        for (KategoriSistem ks : KategoriSistem.values()) {
            cbKategoriFilter.addItem(ks.getLabel());
        }
        cbKategoriFilter.addActionListener(e -> terapkanFilterSistem());

        tfCariSistem.setToolTipText("Cari nama sistem, mode, atau aturan...");
        tfCariSistem.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                terapkanFilterSistem();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                terapkanFilterSistem();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                terapkanFilterSistem();
            }
        });

        JPanel filterPanel = new JPanel(new GridLayout(2, 1, 0, 6));
        filterPanel.setOpaque(false);
        filterPanel.add(cbKategoriFilter);
        filterPanel.add(tfCariSistem);

        listSistem.setBackground(Tema.PERMUKAAN);
        listSistem.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listSistem.setCellRenderer(new SistemCellRenderer());
        listSistem.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                tampilkanSistem(listSistem.getSelectedValue());
            }
        });
        JScrollPane gulir = Tema.gulir(listSistem);
        gulir.getViewport().setBackground(Tema.PERMUKAAN);
        gulir.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        JPanel listWrap = new JPanel(new BorderLayout(0, 8));
        listWrap.setOpaque(false);
        listWrap.add(filterPanel, BorderLayout.NORTH);
        listWrap.add(gulir, BorderLayout.CENTER);

        Kartu cardList = Kerangka.kartu("Sistem Pertandingan", listWrap);
        kiri.add(cardList, BorderLayout.CENTER);

        if (SessionContext.isPanitia()) {
            Tombol btnBaru = new Tombol("Buat Sistem Baru", Tombol.Jenis.PRIMARY, NavIcons.plus(14, Tema.TEKS));
            btnBaru.addActionListener(e -> {
                if (onOpenWizard != null) {
                    onOpenWizard.accept(game);
                }
            });
            btnHapusSistem = new Tombol("Hapus", Tombol.Jenis.DANGER_OUTLINE, NavIcons.trash(13, Tema.MERAH)).kecil();
            btnHapusSistem.addActionListener(e -> hapusSistemTerpilih());

            JPanel bawah = WrapLayout.panel(FlowLayout.LEFT, 8, 4);
            bawah.add(btnBaru);
            bawah.add(btnHapusSistem);
            kiri.add(bawah, BorderLayout.SOUTH);
        }
        return kiri;
    }

    private JPanel buatPanelKanan() {
        panelKanan.setOpaque(false);

        JPanel teks = new JPanel(new BorderLayout(0, 4));
        teks.setOpaque(false);
        teks.add(lblNamaSistem, BorderLayout.NORTH);
        teks.add(lblDescSistem, BorderLayout.CENTER);
        lblAturanSistem.setFont(Tema.font(Font.BOLD, 12f));
        teks.add(lblAturanSistem, BorderLayout.SOUTH);

        JPanel leftTitle = new JPanel(new BorderLayout(12, 0));
        leftTitle.setOpaque(false);
        leftTitle.add(lblGameBadgeKanan, BorderLayout.WEST);
        leftTitle.add(teks, BorderLayout.CENTER);

        String ctaLabel = SessionContext.isPanitia() ? "Gunakan Sistem Ini" : "Lihat Turnamen";
        btnAksiUtama = new Tombol(ctaLabel, Tombol.Jenis.PRIMARY, null, NavIcons.arrowRight(14, Tema.TEKS));
        btnAksiUtama.addActionListener(e -> {
            SistemTurnamen sel = listSistem.getSelectedValue();
            if (sel != null && onActionSistem != null) {
                onActionSistem.accept(game, sel);
            }
        });
        ResponsiveHeaderPanel judulBox = new ResponsiveHeaderPanel(leftTitle, btnAksiUtama, 12, 8, 240);

        metricsGrid.setOpaque(false);

        JScrollPane pipeScroll = Tema.gulir(pipeline);
        pipeScroll.setPreferredSize(new Dimension(200, 96));
        pipeScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);

        JPanel atas = new JPanel(new BorderLayout(0, 12));
        atas.setOpaque(false);
        atas.add(judulBox, BorderLayout.NORTH);
        atas.add(metricsGrid, BorderLayout.CENTER);
        atas.add(pipeScroll, BorderLayout.SOUTH);

        previewHolder.setOpaque(false);
        Kartu previewCard = Kerangka.kartu("Live Preview Visual Fase", previewHolder);

        panelKanan.add(atas, BorderLayout.NORTH);
        panelKanan.add(previewCard, BorderLayout.CENTER);
        return panelKanan;
    }

    private void tampilkanSistem(SistemTurnamen s) {
        btnAksiUtama.setEnabled(s != null);
        if (btnHapusSistem != null) {
            btnHapusSistem.setEnabled(s != null && !s.isBawaan());
        }
        if (s == null) {
            lblNamaSistem.setText("Belum Ada Sistem");
            lblDescSistem.setText("Ubah filter atau buat sistem pertandingan baru untuk game ini.");
            lblAturanSistem.setText("");
            lblAturanSistem.setVisible(false);
            metricsGrid.removeAll();
            pipeline.setStages(List.of(), 0, null);
            previewHolder.removeAll();
            previewHolder.add(new EmptyStatePanel("Pilih Sistem", "Pilih salah satu sistem di kiri untuk melihat preview.", null, null),
                    BorderLayout.CENTER);
            revalidate();
            repaint();
            return;
        }

        lblNamaSistem.setText(s.getNamaSistem() + "  [" + s.getKategoriSistem().getLabel() + "]");
        lblDescSistem.setText(s.getDeskripsi() + "  •  Mode: " + s.getLabelModeEfektif(game)
                + " (" + s.deskripsiRosterEfektif(game) + ")");
        String ringkas = s.getAturanKhususRingkas();
        if (ringkas != null && !ringkas.isBlank()) {
            lblAturanSistem.setText("Aturan Khusus: " + ringkas);
            lblAturanSistem.setVisible(true);
        } else {
            lblAturanSistem.setText("");
            lblAturanSistem.setVisible(false);
        }
        pipeline.setStages(s.getDaftarFase(), 0, this::tampilkanPreviewFase);
        if (!s.getDaftarFase().isEmpty()) {
            tampilkanPreviewFase(s.getDaftarFase().get(0));
        }
    }

    private void tampilkanPreviewFase(FaseTurnamen fase) {
        metricsGrid.removeAll();
        metricsGrid.add(buatMetrik("FORMAT MATCH", fase.getPesertaPerMatch() + " Peserta / " + fase.getFormatBoAtauRonde()));
        metricsGrid.add(buatMetrik("RUMUS SKOR", fase.getAturanSkor().getRingkasanAturan(fase)));
        metricsGrid.add(buatMetrik("TIE-BREAKER", fase.getAturanTiebreaker()));
        metricsGrid.add(buatMetrik("SISTEM ELIMINASI", fase.getAturanEliminasi().getLabel()));
        metricsGrid.revalidate();
        metricsGrid.repaint();

        previewHolder.removeAll();
        StageEngine engine = StageEngineFactory.dariTipe(fase.getTipeFase());
        List<Pertandingan> previewMatches = engine.generatePreviewMatches(fase);
        List<PesertaTurnamen> previewPeserta = ekstrakPesertaPreview(previewMatches);
        JComponent comp = RendererFactory.buatKomponenFase(
                fase, previewPeserta, previewMatches, false, null, null, null);
        previewHolder.add(comp, BorderLayout.CENTER);
        previewHolder.revalidate();
        previewHolder.repaint();
    }

    public static List<PesertaTurnamen> ekstrakPesertaPreview(List<Pertandingan> matches) {
        Map<Integer, PesertaTurnamen> map = new LinkedHashMap<>();
        for (Pertandingan m : matches) {
            for (HasilPesertaMatch h : m.getDaftarHasil()) {
                if (h.getPesertaId() != null && !map.containsKey(h.getPesertaId())) {
                    map.put(h.getPesertaId(), new PesertaTurnamen(h.getPesertaId(), 0, null, null, h.getNamaTampilan()));
                }
            }
        }
        return new ArrayList<>(map.values());
    }

    private Kartu buatMetrik(String judul, String isi) {
        Kartu k = new Kartu(new BorderLayout(0, 4)).lengkung(10);
        k.setBorder(Tema.padding(10, 12, 10, 12));
        EllipsisLabel lblJ = new EllipsisLabel(judul, Font.BOLD, 10.5f, Tema.MERAH);
        k.add(lblJ, BorderLayout.NORTH);
        k.add(new TeksBungkus(isi, 11.5f, Tema.TEKS, 180), BorderLayout.CENTER);
        return k;
    }

    private void hapusSistemTerpilih() {
        SistemTurnamen s = listSistem.getSelectedValue();
        if (s == null || s.isBawaan()) {
            return;
        }
        if (!Pesan.konfirmasi(this, "Hapus Sistem", "Hapus sistem buatan \"" + s.getNamaSistem() + "\"?")) {
            return;
        }
        DbTask.run(this, () -> {
            new SistemTurnamenDAO().deleteSistem(s.getId());
            return Boolean.TRUE;
        }, ok -> {
            ToastNotification.tampil(this, "Sistem \"" + s.getNamaSistem() + "\" dihapus.");
            reloadDariDatabase(0);
        });
    }

    private static final class SistemItemPanel extends JPanel {
        private boolean selected;

        SistemItemPanel() {
            super(new BorderLayout(0, 3));
            setBorder(Tema.padding(10, 14, 10, 12));
        }

        void setSelected(boolean selected) {
            this.selected = selected;
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            if (selected) {
                Graphics2D g = (Graphics2D) g0.create();
                try {
                    Tema.enableAA(g);
                    g.setColor(Tema.MERAH);
                    g.fillRoundRect(0, 5, 4, getHeight() - 10, 2, 2);
                } finally {
                    g.dispose();
                }
            }
        }
    }

    private static final class SistemCellRenderer implements ListCellRenderer<SistemTurnamen> {
        private final SistemItemPanel panel = new SistemItemPanel();
        private final EllipsisLabel lblJudul = EllipsisLabel.bold("", 13.5f);
        private final EllipsisLabel lblSub = EllipsisLabel.plain("", 11.5f, Tema.TEKS_REDUP);

        SistemCellRenderer() {
            panel.add(lblJudul, BorderLayout.NORTH);
            panel.add(lblSub, BorderLayout.SOUTH);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends SistemTurnamen> list, SistemTurnamen value,
                                                      int index, boolean isSelected, boolean cellHasFocus) {
            lblJudul.setText(value.getNamaSistem());
            String tag = value.isBawaan() ? "Bawaan" : "Custom";
            lblSub.setText(value.getKategoriSistem().getLabel() + " • " + value.getDaftarFase().size()
                    + " Fase • " + tag + " • Kuota " + value.getKuotaAwal());
            panel.setBackground(isSelected ? Tema.SURFACE_2 : Tema.SURFACE_1);
            panel.setSelected(isSelected);
            lblJudul.setForeground(isSelected ? Tema.TEKS : Tema.TEKS_REDUP);
            return panel;
        }
    }
}

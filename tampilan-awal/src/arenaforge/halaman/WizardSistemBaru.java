package arenaforge.halaman;

import arenaforge.SessionContext;
import arenaforge.Tema;
import arenaforge.dao.GameDAO;
import arenaforge.dao.SistemTurnamenDAO;
import arenaforge.model.AturanEliminasi;
import arenaforge.model.AturanPoinPeringkat;
import arenaforge.model.FaseTurnamen;
import arenaforge.model.GameProfile;
import arenaforge.model.KategoriSistem;
import arenaforge.model.ModeKunciJuara;
import arenaforge.model.ModeReseed;
import arenaforge.model.Pertandingan;
import arenaforge.model.PesertaTurnamen;
import arenaforge.model.SistemTurnamen;
import arenaforge.model.TipeFase;
import arenaforge.model.TipePeserta;
import arenaforge.model.TipeSkor;
import arenaforge.model.skor.SkorBattleRoyale;
import arenaforge.service.StageEngineFactory;
import arenaforge.ui.ComboGelap;
import arenaforge.ui.DbTask;
import arenaforge.ui.Formulir;
import arenaforge.ui.Isian;
import arenaforge.ui.Kartu;
import arenaforge.ui.PanelStagePipeline;
import arenaforge.ui.Pesan;
import arenaforge.ui.RendererFactory;
import arenaforge.ui.TeksBungkus;
import arenaforge.ui.ToastNotification;
import arenaforge.ui.Tombol;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.JTable;

/**
 * Wizard Admin 4 Langkah (CardLayout) untuk merancang dan menyimpan Sistem Pertandingan Baru ke MariaDB:
 * Step 1: Identitas Sistem -> Step 2: Susun Fase -> Step 3: Aturan Skor & Poin Lobby -> Step 4: Live Preview & Simpan.
 */
public class WizardSistemBaru extends JPanel {
    private static final String[] STEP_NAMES = {"STEP1", "STEP2", "STEP3", "STEP4"};
    private static final String[] STEP_LABELS = {
        "1. Identitas Sistem", "2. Susun Fase", "3. Skor & Eliminasi", "4. Live Preview & Simpan"
    };

    private final BiConsumer<GameProfile, SistemTurnamen> onSaved;
    private final Runnable onCancel;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private final JLabel lblStepIndicator = Tema.label("", Font.BOLD, 13f);
    private final Tombol btnPrev = new Tombol("← Kembali", Tombol.Jenis.KEDUA);
    private final Tombol btnNext = new Tombol("Lanjut →", Tombol.Jenis.UTAMA);
    private int currentStep = 0;

    // Step 1
    private final ComboGelap<GameProfile> cbGame = new ComboGelap<>();
    private final JTextField tfNamaSistem = Isian.teks(24);
    private final JTextField tfDeskripsi = Isian.teks(32);
    private final ComboGelap<KategoriSistem> cbKategori = new ComboGelap<>(KategoriSistem.values());
    private final ComboGelap<String> cbModeOverride = new ComboGelap<>(new String[] {"Default Game", "TIM", "SOLO"});
    private final JSpinner spIntiOvr = new JSpinner(new SpinnerNumberModel(0, 0, 10, 1));
    private final JSpinner spCadOvr = new JSpinner(new SpinnerNumberModel(0, 0, 10, 1));
    private final JTextField tfLabelModeOvr = Isian.teks(16);
    private final JTextField tfAturanKhusus = Isian.teks(28);

    // Step 2 (Multi-stage composer)
    private final DefaultListModel<FaseTurnamen> faseListModel = new DefaultListModel<>();
    private final JList<FaseTurnamen> listFase = new JList<>(faseListModel);
    private final JTextField tfNamaFase = Isian.teks(18);
    private final ComboGelap<TipeFase> cbTipeFase = new ComboGelap<>(TipeFase.values());
    private final JSpinner spKapasitas = new JSpinner(new SpinnerNumberModel(8, 2, 64, 1));
    private final JSpinner spPerMatch = new JSpinner(new SpinnerNumberModel(2, 2, 64, 1));
    private final JSpinner spJmlGrup = new JSpinner(new SpinnerNumberModel(2, 1, 16, 1));
    private final JTextField tfFormat = Isian.teks(12);
    private final JSpinner spJmlRonde = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
    private final JSpinner spBatasLolos = new JSpinner(new SpinnerNumberModel(4, 1, 64, 1));
    private final JSpinner spJumlahLeg = new JSpinner(new SpinnerNumberModel(1, 1, 2, 1));
    private final JTextField tfFormatGF = Isian.teks(10);
    private final ComboGelap<ModeReseed> cbModeReseed = new ComboGelap<>(ModeReseed.values());
    private final JSpinner spDurasiMenit = new JSpinner(new SpinnerNumberModel(0, 0, 360, 5));

    // Step 3 (Aturan Skor & Poin Lobby)
    private final ComboGelap<FaseTurnamen> cbPilihFaseSkor = new ComboGelap<>();
    private final ComboGelap<TipeSkor> cbTipeSkor = new ComboGelap<>(TipeSkor.values());
    private final ComboGelap<AturanEliminasi> cbEliminasi = new ComboGelap<>(AturanEliminasi.values());
    private final JTextField tfTieBreaker = Isian.teks(26);
    private final JSpinner spKillPoint = new JSpinner(new SpinnerNumberModel(1.0, 0.0, 10.0, 0.5));
    private final JSpinner spPoinMenangGrup = new JSpinner(new SpinnerNumberModel(3.0, 0.0, 5.0, 0.5));
    private final JSpinner spTargetMenangLolos = new JSpinner(new SpinnerNumberModel(0, 0, 7, 1));
    private final JSpinner spBatasKalahGugur = new JSpinner(new SpinnerNumberModel(0, 0, 7, 1));
    private final ComboGelap<ModeKunciJuara> cbModeKunciJuara = new ComboGelap<>(ModeKunciJuara.values());
    private final JSpinner spAmbangKunci = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 200.0, 1.0));
    private final JSpinner spMaksMatchKunci = new JSpinner(new SpinnerNumberModel(0, 0, 20, 1));
    private final JTextField tfAturanTambahan = Isian.teks(24);
    private final DefaultTableModel modelPoin = new DefaultTableModel(new Object[] {"Peringkat", "Poin Placement"}, 0) {
        @Override
        public boolean isCellEditable(int row, int col) {
            return col == 1;
        }
    };
    private final JTable tblPoin = new JTable(modelPoin);
    private final JPanel panelPlacementBox = new JPanel(new BorderLayout(0, 8));

    // Step 4 (Live Preview)
    private final PanelStagePipeline previewPipeline = new PanelStagePipeline();
    private final JPanel previewCanvasBox = new JPanel(new BorderLayout());
    private boolean updatingForm;

    public WizardSistemBaru(GameProfile preselectedGame, BiConsumer<GameProfile, SistemTurnamen> onSaved, Runnable onCancel) {
        super(new BorderLayout(0, 16));
        this.onSaved = onSaved;
        this.onCancel = onCancel;
        setBackground(Tema.HITAM);
        setBorder(Tema.padding(20, 26, 20, 26));

        add(Kerangka.kepala("Wizard Pembuat Sistem Turnamen",
                "Rancang alur multi-fase, aturan skor, dan sistem eliminasi kustom lalu simpan permanen ke MariaDB.",
                lblStepIndicator), BorderLayout.NORTH);

        cards.setOpaque(false);
        cards.add(buatStep1(), STEP_NAMES[0]);
        cards.add(buatStep2(), STEP_NAMES[1]);
        cards.add(buatStep3(), STEP_NAMES[2]);
        cards.add(buatStep4(), STEP_NAMES[3]);
        add(cards, BorderLayout.CENTER);

        Tombol btnBatal = new Tombol("Batalkan", Tombol.Jenis.KEDUA);
        btnBatal.addActionListener(e -> {
            if (onCancel != null) {
                onCancel.run();
            }
        });
        btnPrev.addActionListener(e -> pindahStep(currentStep - 1));
        btnNext.addActionListener(e -> aksiLanjut());

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(btnBatal, BorderLayout.WEST);
        footer.add(Kerangka.barisTombol(btnPrev, btnNext), BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);

        // Seed default 1 fase awal agar tidak kosong
        FaseTurnamen awal = new FaseTurnamen();
        awal.setUrutanFase(1);
        awal.setNamaFase("Fase Grup");
        awal.setTipeFase(TipeFase.GROUP_ROBIN);
        awal.setTipeSkor(TipeSkor.SKOR_BO);
        awal.setPesertaPerMatch(2);
        awal.setKapasitasFase(8);
        awal.setJumlahGrupAtauPot(2);
        awal.setFormatBoAtauRonde("BO3");
        awal.setJumlahRonde(1);
        awal.setBatasLolos(4);
        awal.setAturanEliminasi(AturanEliminasi.CUTOFF_KLASEMEN);
        awal.setAturanTiebreaker("Match Point -> Net Game Win");
        faseListModel.addElement(awal);
        listFase.setSelectedIndex(0);

        muatDaftarGame(preselectedGame);
        pindahStep(0);
    }

    private void muatDaftarGame(GameProfile preselect) {
        DbTask.run(this, () -> new GameDAO().findAllLengkap(), games -> {
            cbGame.removeAllItems();
            for (GameProfile g : games) {
                cbGame.addItem(g);
            }
            if (preselect != null) {
                for (int i = 0; i < cbGame.getItemCount(); i++) {
                    if (cbGame.getItemAt(i).getId() == preselect.getId()) {
                        cbGame.setSelectedIndex(i);
                        break;
                    }
                }
            }
        });
    }

    private JPanel buatStep1() {
        spIntiOvr.setToolTipText("0 = ikuti default jumlah pemain inti game");
        spCadOvr.setToolTipText("0 = ikuti default batas cadangan game");
        tfLabelModeOvr.setToolTipText("Misal: 2v2 Duos, 1v1 By One, 4 Papan Beregu (kosong = default)");
        tfAturanKhusus.setToolTipText("Ringkasan aturan spesial sistem (tampil di Explorer & Ruang Turnamen)");
        Formulir form = new Formulir()
                .tambah("Pilih Game", cbGame)
                .tambah("Nama Sistem Baru", tfNamaSistem)
                .tambah("Kategori Sistem", cbKategori)
                .tambah("Deskripsi Sistem", tfDeskripsi)
                .tambah("Mode Peserta Override", cbModeOverride)
                .tambah("Jml Inti Override (0=Def)", spIntiOvr)
                .tambah("Maks Cadangan Ovr (0=Def)", spCadOvr)
                .tambah("Label Mode Override", tfLabelModeOvr)
                .tambah("Ringkasan Aturan Khusus", tfAturanKhusus)
                .tambahLebar(new TeksBungkus(
                        "Contoh: \"MPL Hybrid + Bracket Reset\", \"Free Fire Lone Wolf 1v1\", atau \"Catur Olympiad 4 Papan\".",
                        12.5f, Tema.TEKS_REDUP, 540));
        Kartu card = Kerangka.kartu("Langkah 1 — Identitas & Mode Sistem Pertandingan", form);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(Tema.gulir(card), BorderLayout.CENTER);
        return wrap;
    }

    private JPanel buatStep2() {
        listFase.setBackground(Tema.PERMUKAAN);
        listFase.setForeground(Tema.TEKS);
        listFase.setSelectionBackground(Tema.MARUN);
        listFase.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listFase.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                muatFaseKeForm(listFase.getSelectedValue());
            }
        });

        Tombol btnAddFase = new Tombol("+ Tambah Fase", Tombol.Jenis.UTAMA);
        Tombol btnDelFase = new Tombol("Hapus", Tombol.Jenis.KEDUA);
        btnAddFase.addActionListener(e -> tambahFaseBaru());
        btnDelFase.addActionListener(e -> hapusFaseTerpilih());

        JPanel kiri = new JPanel(new BorderLayout(0, 10));
        kiri.setOpaque(false);
        kiri.setPreferredSize(new Dimension(260, 0));
        kiri.add(Tema.gulir(listFase), BorderLayout.CENTER);
        kiri.add(Kerangka.barisTombol(btnDelFase, btnAddFase), BorderLayout.SOUTH);

        tfFormat.setText("BO3");
        tfFormatGF.setToolTipText("Format khusus Grand Final (misal: BO7), kosongkan jika sama");
        spDurasiMenit.setToolTipText("Durasi Timed Arena dalam menit (0 untuk engine non-Arena)");
        Formulir form = new Formulir()
                .tambah("Nama Fase", tfNamaFase)
                .tambah("Engine Fase", cbTipeFase)
                .tambah("Kapasitas Peserta", spKapasitas)
                .tambah("Peserta per Match", spPerMatch)
                .tambah("Jumlah Grup / Pot", spJmlGrup)
                .tambah("Format (BO3 / FT15 / 6M)", tfFormat)
                .tambah("Format Grand Final", tfFormatGF)
                .tambah("Jumlah Leg (1 atau 2)", spJumlahLeg)
                .tambah("Jumlah Ronde / Match", spJmlRonde)
                .tambah("Mode Reseed Lobby", cbModeReseed)
                .tambah("Durasi Arena (Menit)", spDurasiMenit)
                .tambah("Batas Lolos (Cutoff)", spBatasLolos);

        Tombol btnTerapkan = new Tombol("Terapkan Perubahan Fase", Tombol.Jenis.KEDUA);
        btnTerapkan.addActionListener(e -> simpanFormKeFaseTerpilih());

        JPanel kanan = new JPanel(new BorderLayout(0, 12));
        kanan.setOpaque(false);
        kanan.add(Tema.gulir(form), BorderLayout.CENTER);
        kanan.add(Kerangka.barisTombol(btnTerapkan), BorderLayout.SOUTH);

        JPanel split = new JPanel(new BorderLayout(16, 0));
        split.setOpaque(false);
        split.add(Kerangka.kartu("Daftar Urutan Fase", kiri), BorderLayout.WEST);
        split.add(Kerangka.kartu("Konfigurasi Fase Terpilih", kanan), BorderLayout.CENTER);
        return split;
    }

    private JPanel buatStep3() {
        cbPilihFaseSkor.addActionListener(e -> {
            if (!updatingForm) {
                muatSkorFase((FaseTurnamen) cbPilihFaseSkor.getSelectedItem());
            }
        });
        cbTipeSkor.addActionListener(e -> {
            if (!updatingForm) {
                toggleTabelPlacement();
            }
        });

        Tombol btnTerapkanSkor = new Tombol("Simpan Aturan Fase Ini", Tombol.Jenis.UTAMA);
        btnTerapkanSkor.addActionListener(e -> terapkanSkorKeFase());

        spPoinMenangGrup.setToolTipText("3.0 untuk Liga/FIFAe standar, 1.0 untuk MPL ID 1-Match-Point");
        spTargetMenangLolos.setToolTipText("Target menang Swiss 3W/3L (contoh: 3), 0 jika tidak dipakai");
        spBatasKalahGugur.setToolTipText("Batas kalah Swiss 3W/3L (contoh: 3), 0 jika tidak dipakai");
        spAmbangKunci.setToolTipText("Ambang poin Champion Rush / Smash Rule / Checkmate");
        spMaksMatchKunci.setToolTipText("Batas match maksimal Match Point sebelum tiebreak poin");
        tfAturanTambahan.setToolTipText("Token dipisah ';': ARMAGEDDON, GOLDEN_GOAL, TIEBREAK_FIFAE_H2H_FIRST, TIEBREAK_SB_FIRST");

        Formulir form = new Formulir()
                .tambah("Konfigurasi untuk Fase", cbPilihFaseSkor)
                .tambah("Strategi Skor", cbTipeSkor)
                .tambah("Aturan Eliminasi", cbEliminasi)
                .tambah("Urutan Tie-Breaker", tfTieBreaker)
                .tambah("Poin per Kill (BR)", spKillPoint)
                .tambah("Poin Menang Grup", spPoinMenangGrup)
                .tambah("Target Menang Lolos", spTargetMenangLolos)
                .tambah("Batas Kalah Gugur", spBatasKalahGugur)
                .tambah("Mode Kunci Juara", cbModeKunciJuara)
                .tambah("Ambang Kunci Juara", spAmbangKunci)
                .tambah("Maks Match Kunci Juara", spMaksMatchKunci)
                .tambah("Token Aturan Tambahan", tfAturanTambahan);

        tblPoin.setBackground(Tema.PERMUKAAN);
        tblPoin.setForeground(Tema.TEKS);
        tblPoin.setRowHeight(24);
        tblPoin.getTableHeader().setBackground(Tema.MARUN);
        tblPoin.getTableHeader().setForeground(Tema.TEKS);

        Tombol btnPreFF = new Tombol("FFWS (12T)", Tombol.Jenis.KEDUA);
        Tombol btnPrePubg = new Tombol("S.U.P.E.R (16T)", Tombol.Jenis.KEDUA);
        Tombol btnPreMcgg = new Tombol("MCGG (8P)", Tombol.Jenis.KEDUA);
        Tombol btnPreFfSolo = new Tombol("FF Solo (48P)", Tombol.Jenis.KEDUA);
        Tombol btnPrePubgSolo = new Tombol("PUBG Solo (60P)", Tombol.Jenis.KEDUA);
        btnPreFF.addActionListener(e -> isiPresetPlacement(new double[] {12, 9, 8, 7, 6, 5, 4, 3, 2, 1, 0, 0}, 1.0));
        btnPrePubg.addActionListener(e -> isiPresetPlacement(new double[] {10, 6, 5, 4, 3, 2, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0}, 1.0));
        btnPreMcgg.addActionListener(e -> isiPresetPlacement(new double[] {8, 7, 6, 5, 4, 3, 2, 1}, 0.0));
        btnPreFfSolo.addActionListener(e -> isiPresetSoloBR(48));
        btnPrePubgSolo.addActionListener(e -> isiPresetSoloBR(60));

        JPanel presetBar = new JPanel(new java.awt.GridLayout(0, 2, 6, 6));
        presetBar.setOpaque(false);
        presetBar.add(btnPreFF);
        presetBar.add(btnPrePubg);
        presetBar.add(btnPreMcgg);
        presetBar.add(btnPreFfSolo);
        presetBar.add(btnPrePubgSolo);

        panelPlacementBox.setOpaque(false);
        panelPlacementBox.add(presetBar, BorderLayout.NORTH);
        JScrollPane spPoin = Tema.gulir(tblPoin);
        spPoin.setPreferredSize(new Dimension(290, 180));
        panelPlacementBox.add(spPoin, BorderLayout.CENTER);

        JPanel isi = new JPanel(new BorderLayout(16, 0));
        isi.setOpaque(false);
        JPanel kiri = new JPanel(new BorderLayout(0, 10));
        kiri.setOpaque(false);
        kiri.add(Tema.gulir(form), BorderLayout.CENTER);
        kiri.add(Kerangka.barisTombol(btnTerapkanSkor), BorderLayout.SOUTH);

        isi.add(Kerangka.kartu("Aturan Skor & Eliminasi", kiri), BorderLayout.CENTER);
        isi.add(Kerangka.kartu("Tabel Placement Point (Khusus Lobby)", panelPlacementBox), BorderLayout.EAST);
        return isi;
    }

    private JPanel buatStep4() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);
        JScrollPane pipeScroll = Tema.gulir(previewPipeline);
        pipeScroll.setPreferredSize(new Dimension(200, 96));
        pipeScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);

        previewCanvasBox.setOpaque(false);
        panel.add(pipeScroll, BorderLayout.NORTH);
        panel.add(Kerangka.kartu("Simulasi Live Preview Bracket / Klasemen", previewCanvasBox), BorderLayout.CENTER);
        return panel;
    }

    private void tambahFaseBaru() {
        int idx = faseListModel.size() + 1;
        FaseTurnamen f = new FaseTurnamen();
        f.setUrutanFase(idx);
        f.setNamaFase("Playoff Fase " + idx);
        f.setTipeFase(TipeFase.KNOCKOUT);
        f.setTipeSkor(TipeSkor.SKOR_BO);
        f.setPesertaPerMatch(2);
        f.setKapasitasFase(4);
        f.setJumlahGrupAtauPot(1);
        f.setFormatBoAtauRonde("BO5");
        f.setJumlahRonde(1);
        f.setBatasLolos(1);
        f.setAturanEliminasi(AturanEliminasi.GUGUR_1X);
        f.setAturanTiebreaker("Pemenang Seri BO5");
        faseListModel.addElement(f);
        listFase.setSelectedIndex(faseListModel.size() - 1);
    }

    private void hapusFaseTerpilih() {
        int idx = listFase.getSelectedIndex();
        if (idx < 0 || faseListModel.size() <= 1) {
            Pesan.peringatan(this, "Hapus Fase", "Minimal harus ada 1 fase di dalam sistem turnamen.");
            return;
        }
        faseListModel.remove(idx);
        for (int i = 0; i < faseListModel.size(); i++) {
            faseListModel.get(i).setUrutanFase(i + 1);
        }
        listFase.setSelectedIndex(0);
    }

    private void muatFaseKeForm(FaseTurnamen f) {
        if (f == null) {
            return;
        }
        updatingForm = true;
        tfNamaFase.setText(f.getNamaFase());
        cbTipeFase.setSelectedItem(f.getTipeFase());
        spKapasitas.setValue(f.getKapasitasFase());
        spPerMatch.setValue(f.getPesertaPerMatch());
        spJmlGrup.setValue(f.getJumlahGrupAtauPot());
        tfFormat.setText(f.getFormatBoAtauRonde());
        tfFormatGF.setText(f.getFormatGrandFinal() != null ? f.getFormatGrandFinal() : "");
        spJumlahLeg.setValue(Math.max(1, Math.min(2, f.getJumlahLeg())));
        spJmlRonde.setValue(f.getJumlahRonde());
        cbModeReseed.setSelectedItem(f.getModeReseed());
        spDurasiMenit.setValue(Math.max(0, Math.min(360, f.getDurasiMenit())));
        spBatasLolos.setValue(f.getBatasLolos());
        updatingForm = false;
    }

    private void simpanFormKeFaseTerpilih() {
        FaseTurnamen f = listFase.getSelectedValue();
        if (f == null) {
            return;
        }
        f.setNamaFase(tfNamaFase.getText().isBlank() ? "Fase " + f.getUrutanFase() : tfNamaFase.getText().trim());
        f.setTipeFase((TipeFase) cbTipeFase.getSelectedItem());
        f.setKapasitasFase((Integer) spKapasitas.getValue());
        f.setPesertaPerMatch((Integer) spPerMatch.getValue());
        f.setJumlahGrupAtauPot((Integer) spJmlGrup.getValue());
        f.setFormatBoAtauRonde(tfFormat.getText());
        f.setFormatGrandFinal(tfFormatGF.getText());
        f.setJumlahLeg((Integer) spJumlahLeg.getValue());
        f.setJumlahRonde((Integer) spJmlRonde.getValue());
        f.setModeReseed((ModeReseed) cbModeReseed.getSelectedItem());
        f.setDurasiMenit((Integer) spDurasiMenit.getValue());
        f.setBatasLolos((Integer) spBatasLolos.getValue());
        listFase.repaint();
        ToastNotification.tampil(this, "Konfigurasi " + f.getNamaFase() + " diperbarui.");
    }

    private void muatStep3DariFaseList() {
        updatingForm = true;
        cbPilihFaseSkor.removeAllItems();
        for (int i = 0; i < faseListModel.size(); i++) {
            cbPilihFaseSkor.addItem(faseListModel.get(i));
        }
        updatingForm = false;
        if (cbPilihFaseSkor.getItemCount() > 0) {
            cbPilihFaseSkor.setSelectedIndex(0);
            muatSkorFase(cbPilihFaseSkor.getItemAt(0));
        }
    }

    private void muatSkorFase(FaseTurnamen f) {
        if (f == null) {
            return;
        }
        updatingForm = true;
        cbTipeSkor.setSelectedItem(f.getTipeSkor());
        cbEliminasi.setSelectedItem(f.getAturanEliminasi());
        tfTieBreaker.setText(f.getAturanTiebreaker());
        spKillPoint.setValue(f.getBobotKill());
        spPoinMenangGrup.setValue(f.getPoinMenangGrup());
        spTargetMenangLolos.setValue(Math.max(0, Math.min(7, f.getTargetMenangLolos())));
        spBatasKalahGugur.setValue(Math.max(0, Math.min(7, f.getBatasKalahGugur())));
        cbModeKunciJuara.setSelectedItem(f.getModeKunciJuara());
        spAmbangKunci.setValue(Math.max(0.0, Math.min(200.0, f.getAmbangKunciJuara())));
        spMaksMatchKunci.setValue(Math.max(0, Math.min(20, f.getMaksMatchKunci())));
        tfAturanTambahan.setText(f.getAturanTambahan() != null ? f.getAturanTambahan() : "");
        modelPoin.setRowCount(0);
        if (f.getDaftarPoinPeringkat().isEmpty()) {
            int n = Math.max(8, f.getPesertaPerMatch());
            for (int r = 1; r <= n; r++) {
                modelPoin.addRow(new Object[] {r, Math.max(0.0, (double) (n - r + 1))});
            }
        } else {
            for (AturanPoinPeringkat a : f.getDaftarPoinPeringkat()) {
                modelPoin.addRow(new Object[] {a.getPeringkat(), a.getPoinPlacement()});
            }
        }
        updatingForm = false;
        toggleTabelPlacement();
    }

    private void toggleTabelPlacement() {
        TipeSkor ts = (TipeSkor) cbTipeSkor.getSelectedItem();
        boolean lobby = ts == TipeSkor.SKOR_BATTLE_ROYALE || ts == TipeSkor.SKOR_SOLO_LOBBY;
        spKillPoint.setEnabled(ts == TipeSkor.SKOR_BATTLE_ROYALE);
        panelPlacementBox.setVisible(lobby);
        panelPlacementBox.revalidate();
    }

    private void isiPresetPlacement(double[] poin, double killPts) {
        modelPoin.setRowCount(0);
        for (int i = 0; i < poin.length; i++) {
            modelPoin.addRow(new Object[] {i + 1, poin[i]});
        }
        spKillPoint.setValue(killPts);
        terapkanSkorKeFase();
    }

    private void isiPresetSoloBR(int jumlahPemain) {
        FaseTurnamen dummy = new FaseTurnamen();
        dummy.setPesertaPerMatch(jumlahPemain);
        double[] poin = new double[jumlahPemain];
        for (int r = 1; r <= jumlahPemain; r++) {
            poin[r - 1] = SkorBattleRoyale.hitungPlacementDefault(dummy, r);
        }
        isiPresetPlacement(poin, 1.0);
    }

    private boolean terapkanSkorKeFase() {
        if (tblPoin.isEditing() && tblPoin.getCellEditor() != null) {
            tblPoin.getCellEditor().stopCellEditing();
        }
        FaseTurnamen f = (FaseTurnamen) cbPilihFaseSkor.getSelectedItem();
        if (f == null) {
            return true;
        }
        f.setTipeSkor((TipeSkor) cbTipeSkor.getSelectedItem());
        f.setAturanEliminasi((AturanEliminasi) cbEliminasi.getSelectedItem());
        f.setAturanTiebreaker(tfTieBreaker.getText());
        f.setPoinMenangGrup(((Number) spPoinMenangGrup.getValue()).doubleValue());
        f.setTargetMenangLolos((Integer) spTargetMenangLolos.getValue());
        f.setBatasKalahGugur((Integer) spBatasKalahGugur.getValue());
        f.setModeKunciJuara((ModeKunciJuara) cbModeKunciJuara.getSelectedItem());
        f.setAmbangKunciJuara(((Number) spAmbangKunci.getValue()).doubleValue());
        f.setMaksMatchKunci((Integer) spMaksMatchKunci.getValue());
        f.setAturanTambahan(tfAturanTambahan.getText());
        if (f.getTipeSkor() == TipeSkor.SKOR_BATTLE_ROYALE || f.getTipeSkor() == TipeSkor.SKOR_SOLO_LOBBY) {
            double kp = f.getTipeSkor() == TipeSkor.SKOR_BATTLE_ROYALE ? ((Number) spKillPoint.getValue()).doubleValue() : 0.0;
            List<AturanPoinPeringkat> list = new ArrayList<>();
            for (int i = 0; i < modelPoin.getRowCount(); i++) {
                try {
                    int rank = Integer.parseInt(String.valueOf(modelPoin.getValueAt(i, 0)).trim());
                    double pts = Double.parseDouble(String.valueOf(modelPoin.getValueAt(i, 1)).trim());
                    if (pts < 0) {
                        throw new NumberFormatException("Negatif");
                    }
                    list.add(new AturanPoinPeringkat(rank, pts, kp));
                } catch (NumberFormatException ex) {
                    Pesan.peringatan(this, "Tabel Poin Tidak Valid",
                            "Nilai poin placement pada baris peringkat ke-" + (i + 1) + " harus berupa angka >= 0.");
                    return false;
                }
            }
            f.setDaftarPoinPeringkat(list);
        } else {
            f.getDaftarPoinPeringkat().clear();
        }
        ToastNotification.tampil(this, "Aturan skor untuk " + f.getNamaFase() + " disimpan.");
        return true;
    }

    private void muatPreviewStep4() {
        List<FaseTurnamen> stages = kumpulkanFase();
        previewPipeline.setStages(stages, 0, this::renderPreviewFase);
        if (!stages.isEmpty()) {
            renderPreviewFase(stages.get(0));
        }
    }

    private void renderPreviewFase(FaseTurnamen fase) {
        previewCanvasBox.removeAll();
        List<Pertandingan> previewMatches = StageEngineFactory.dariTipe(fase.getTipeFase()).generatePreviewMatches(fase);
        List<PesertaTurnamen> previewPeserta = SystemExplorerPanel.ekstrakPesertaPreview(previewMatches);
        previewCanvasBox.add(RendererFactory.buatKomponenFase(
                fase, previewPeserta, previewMatches, false, null, null, null), BorderLayout.CENTER);
        previewCanvasBox.revalidate();
        previewCanvasBox.repaint();
    }

    private List<FaseTurnamen> kumpulkanFase() {
        List<FaseTurnamen> list = new ArrayList<>();
        for (int i = 0; i < faseListModel.size(); i++) {
            FaseTurnamen f = faseListModel.get(i);
            f.setUrutanFase(i + 1);
            list.add(f);
        }
        return list;
    }

    private void pindahStep(int step) {
        currentStep = Math.max(0, Math.min(3, step));
        cardLayout.show(cards, STEP_NAMES[currentStep]);
        lblStepIndicator.setText(STEP_LABELS[currentStep]);
        lblStepIndicator.setForeground(Tema.MERAH);
        btnPrev.setEnabled(currentStep > 0);
        btnNext.setText(currentStep == 3 ? "Simpan Sistem ke MariaDB" : "Lanjut →");
        if (currentStep == 2) {
            muatStep3DariFaseList();
        } else if (currentStep == 3) {
            muatPreviewStep4();
        }
    }

    private void aksiLanjut() {
        if (currentStep == 0) {
            if (cbGame.getSelectedItem() == null || tfNamaSistem.getText().isBlank()) {
                Pesan.peringatan(this, "Identitas Sistem", "Pilih Game dan isi Nama Sistem terlebih dahulu.");
                return;
            }
            pindahStep(1);
        } else if (currentStep == 1) {
            simpanFormKeFaseTerpilih();
            pindahStep(2);
        } else if (currentStep == 2) {
            if (terapkanSkorKeFase()) {
                pindahStep(3);
            }
        } else {
            simpanSistemKeDatabase();
        }
    }

    private void simpanSistemKeDatabase() {
        GameProfile gp = (GameProfile) cbGame.getSelectedItem();
        if (gp == null) {
            return;
        }
        SistemTurnamen sistem = new SistemTurnamen();
        sistem.setGameId(gp.getId());
        sistem.setNamaSistem(tfNamaSistem.getText().trim());
        sistem.setDeskripsi(tfDeskripsi.getText().trim());
        sistem.setKategoriSistem((KategoriSistem) cbKategori.getSelectedItem());
        String modeSel = (String) cbModeOverride.getSelectedItem();
        if ("TIM".equals(modeSel)) {
            sistem.setModePesertaOverride(TipePeserta.TIM);
        } else if ("SOLO".equals(modeSel)) {
            sistem.setModePesertaOverride(TipePeserta.SOLO);
        }
        int intiOvr = (Integer) spIntiOvr.getValue();
        int cadOvr = (Integer) spCadOvr.getValue();
        if (intiOvr > 0) {
            sistem.setJmlIntiOverride(intiOvr);
        }
        if (cadOvr > 0) {
            sistem.setMaksCadanganOverride(cadOvr);
        }
        sistem.setLabelModeOverride(tfLabelModeOvr.getText());
        sistem.setAturanKhususRingkas(tfAturanKhusus.getText());
        sistem.setDibuatOleh(SessionContext.getCurrentUser() != null ? SessionContext.getCurrentUser().getId() : null);
        sistem.setBawaan(false);
        sistem.setDaftarFase(kumpulkanFase());

        DbTask.run(this, () -> new SistemTurnamenDAO().insertSistemLengkap(sistem), saved -> {
            ToastNotification.tampil(this, "Sistem \"" + saved.getNamaSistem() + "\" berhasil disimpan ke MariaDB!");
            if (onSaved != null) {
                onSaved.accept(gp, saved);
            }
        });
    }
}

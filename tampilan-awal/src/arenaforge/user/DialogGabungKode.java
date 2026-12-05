package arenaforge.user;

import arenaforge.SessionContext;
import arenaforge.Tema;
import arenaforge.dao.TeamDAO;
import arenaforge.model.GameProfile;
import arenaforge.model.PesertaTurnamen;
import arenaforge.model.StatusTurnamen;
import arenaforge.model.Team;
import arenaforge.model.Turnamen;
import arenaforge.model.UserAccount;
import arenaforge.service.TournamentService;
import arenaforge.ui.ComboGelap;
import arenaforge.ui.DbTask;
import arenaforge.ui.EllipsisLabel;
import arenaforge.ui.EmptyStatePanel;
import arenaforge.ui.FormDialog;
import arenaforge.ui.Formulir;
import arenaforge.ui.Isian;
import arenaforge.ui.Kartu;
import arenaforge.ui.KodeTurnamenPill;
import arenaforge.ui.Lencana;
import arenaforge.ui.PanelGulir;
import arenaforge.ui.Pesan;
import arenaforge.ui.ProgressBarMerah;
import arenaforge.ui.TeksBungkus;
import arenaforge.ui.Tombol;
import arenaforge.ui.WrapLayout;
import arenaforge.ui.icons.GameIcons;
import arenaforge.ui.icons.NavIcons;
import arenaforge.ui.icons.StatusIcons;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.HeadlessException;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Dialog Portal Player: "Gabung via Kode Turnamen"
 * Langkah 1: Ketik atau Tempel kode -> Langkah 2: Preview real-time via DbTask -> Langkah 3: Konfirmasi Solo / Tim -> Buka Ruang Turnamen.
 */
public class DialogGabungKode extends FormDialog {
    private final Runnable onGoBuatTim;
    private final JTextField tfKode = Isian.teksDenganIkon(18, "Contoh: CATUR-32D5", NavIcons.key(15, Tema.MERAH));
    private final JPanel previewBox = new JPanel(new BorderLayout());
    private final Tombol btnAksi = new Tombol("Gabung Turnamen", Tombol.Jenis.PRIMARY,
            null, NavIcons.arrowRight(14, Tema.TEKS));

    private final ComboGelap<Team> cbTeam = new ComboGelap<>();
    private final JTextField tfUid = Isian.teks(16);
    private final JTextField tfServerId = Isian.teks(10);

    private Turnamen turnamenDitemukan;
    private boolean bukaRuangLangsung;
    private Turnamen hasil;

    private record LookupBundle(Turnamen turnamen, PesertaTurnamen pesertaMilik, List<Team> gameTeams) {
    }

    public DialogGabungKode(Window owner, Runnable onGoBuatTim) {
        super(owner, "Gabung via Kode Turnamen");
        this.onGoBuatTim = onGoBuatTim;

        tfKode.setFont(Tema.fontKode(14f));
        tfKode.addActionListener(e -> cariTurnamen());

        Tombol btnTempel = new Tombol("Tempel", Tombol.Jenis.SECONDARY, NavIcons.clipboard(13, Tema.TEKS)).kecil();
        btnTempel.setToolTipText("Tempel kode turnamen dari clipboard");
        btnTempel.addActionListener(e -> aksiTempel());

        Tombol btnCari = new Tombol("Cari Turnamen", Tombol.Jenis.PRIMARY, NavIcons.search(14, Tema.TEKS));
        btnCari.addActionListener(e -> cariTurnamen());

        JPanel inputRow = new JPanel(new BorderLayout(8, 0));
        inputRow.setOpaque(false);
        inputRow.add(tfKode, BorderLayout.CENTER);
        JPanel kananCari = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2));
        kananCari.setOpaque(false);
        kananCari.add(btnTempel);
        kananCari.add(btnCari);
        inputRow.add(kananCari, BorderLayout.EAST);

        Kartu cardCari = new Kartu(new BorderLayout(0, 8))
                .warna(Tema.SURFACE_1, Tema.BORDER_HALUS)
                .lengkung(10);
        cardCari.setBorder(Tema.padding(12, 16, 12, 16));
        cardCari.add(Tema.label("1. Masukkan Kode Turnamen dari Panitia", Font.BOLD, 13f), BorderLayout.NORTH);
        cardCari.add(inputRow, BorderLayout.CENTER);

        previewBox.setOpaque(false);
        tampilkanPlaceholderAwal();

        JPanel isi = new JPanel(new BorderLayout(0, 14));
        isi.setOpaque(false);
        isi.setBorder(Tema.padding(16, 22, 8, 22));
        isi.add(cardCari, BorderLayout.NORTH);
        isi.add(previewBox, BorderLayout.CENTER);

        Tombol btnBatal = new Tombol("Tutup", Tombol.Jenis.GHOST);
        btnBatal.addActionListener(e -> dispose());
        btnAksi.setEnabled(false);
        btnAksi.addActionListener(e -> jalankanAksiUtama());

        add(Tema.header("Gabung Turnamen via Kode",
                "Temukan turnamen langsung memakai kode unik resmi (mis. CATUR-32D5)"), BorderLayout.NORTH);
        add(isi, BorderLayout.CENTER);
        add(barisTombol(btnBatal, btnAksi), BorderLayout.SOUTH);

        setSize(660, 580);
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    public void tampilkanPreviewUji(Turnamen t, PesertaTurnamen existing, List<Team> teams) {
        renderPreviewTurnamen(new LookupBundle(t, existing, teams != null ? teams : List.of()));
    }

    public Turnamen tampilkan() {
        setVisible(true);
        return hasil;
    }

    private void tampilkanPlaceholderAwal() {
        previewBox.removeAll();
        previewBox.add(new EmptyStatePanel(
                "Cari Kode Turnamen",
                "Ketik atau klik Tempel lalu tekan Cari Turnamen untuk melihat informasi kuota dan syarat roster.",
                null, null), BorderLayout.CENTER);
        previewBox.revalidate();
        previewBox.repaint();
    }

    private void aksiTempel() {
        try {
            Object raw = Toolkit.getDefaultToolkit().getSystemClipboard().getData(DataFlavor.stringFlavor);
            if (raw instanceof String s && !s.isBlank()) {
                tfKode.setText(s.trim().toUpperCase(Locale.ROOT));
                cariTurnamen();
                return;
            }
        } catch (HeadlessException | UnsupportedFlavorException | IOException | IllegalStateException ignored) {
        }
        Pesan.peringatan(this, "Clipboard Kosong", "Tidak ada teks kode turnamen di clipboard.");
    }

    private void cariTurnamen() {
        String kode = tfKode.getText() == null ? "" : tfKode.getText().trim().toUpperCase(Locale.ROOT);
        tfKode.setText(kode);
        if (kode.isEmpty()) {
            tampilkanError("Masukkan kode turnamen terlebih dahulu (contoh: CATUR-32D5).");
            return;
        }
        btnAksi.setEnabled(false);
        previewBox.removeAll();
        previewBox.add(new EmptyStatePanel("Mencari Turnamen...", "Memeriksa kode " + kode + " di MariaDB.", null, null),
                BorderLayout.CENTER);
        previewBox.revalidate();
        previewBox.repaint();

        UserAccount me = SessionContext.getCurrentUser();
        DbTask.run(this, () -> {
            TournamentService svc = new TournamentService();
            Turnamen t = svc.cariByKode(kode);
            if (t == null) {
                return new LookupBundle(null, null, List.of());
            }
            PesertaTurnamen pm = svc.cariPesertaMilikUser(t, me);
            List<Team> myTeams = List.of();
            if (me != null && me.getId() > 0) {
                myTeams = new TeamDAO().findByUserId(me.getId()).stream()
                        .filter(tm -> tm.getGameId() == t.getGameId())
                        .toList();
            }
            return new LookupBundle(t, pm, myTeams);
        }, bundle -> {
            if (bundle.turnamen() == null) {
                this.turnamenDitemukan = null;
                tampilkanError("Kode turnamen tidak ditemukan. Periksa kembali kode dari panitia.");
            } else {
                renderPreviewTurnamen(bundle);
            }
        }, err -> {
            this.turnamenDitemukan = null;
            tampilkanError("Gagal mencari turnamen: " + err.getMessage());
        });
    }

    private void tampilkanError(String pesan) {
        btnAksi.setEnabled(false);
        previewBox.removeAll();
        Kartu errCard = new Kartu(new BorderLayout(12, 6))
                .warna(Tema.SURFACE_2, Tema.MERAH)
                .lengkung(10);
        errCard.setBorder(Tema.padding(16, 18, 16, 18));
        errCard.add(new JLabel(StatusIcons.xCircle(22, Tema.MERAH)), BorderLayout.WEST);
        JPanel teks = new JPanel(new BorderLayout(0, 4));
        teks.setOpaque(false);
        teks.add(Tema.label("Turnamen Tidak Ditemukan", Font.BOLD, 14f), BorderLayout.NORTH);
        teks.add(new TeksBungkus(pesan, 12.5f, Tema.TEKS_REDUP, 440), BorderLayout.CENTER);
        errCard.add(teks, BorderLayout.CENTER);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(errCard, BorderLayout.NORTH);
        previewBox.add(wrap, BorderLayout.CENTER);
        previewBox.revalidate();
        previewBox.repaint();
    }

    private void renderPreviewTurnamen(LookupBundle bundle) {
        Turnamen t = bundle.turnamen();
        PesertaTurnamen sudahTerdaftar = bundle.pesertaMilik();
        this.turnamenDitemukan = t;
        this.bukaRuangLangsung = false;

        GameProfile gp = t.getGameProfile();
        String kodeGame = gp != null ? gp.getKodeGame() : "";
        String namaGame = gp != null ? gp.getNamaGame() : "-";
        String namaSis = t.getSistemTurnamen() != null ? t.getSistemTurnamen().getNamaSistem() : "-";
        int reg = t.getDaftarPeserta().size();
        int kuota = Math.max(1, t.getKuotaPeserta());
        boolean penuh = reg >= kuota;
        boolean buka = t.getStatus() == StatusTurnamen.PENDAFTARAN;

        Kartu card = new Kartu(new BorderLayout(0, 12))
                .warna(Tema.SURFACE_1, Tema.BORDER_AKTIF)
                .lengkung(12);
        card.setBorder(Tema.padding(16, 18, 16, 18));

        // Top info (dipisah baris agar nama turnamen panjang tidak bertabrakan dengan kode & badge)
        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setOpaque(false);
        top.add(GameIcons.badge(kodeGame, 42), BorderLayout.WEST);

        JPanel infoTengah = new JPanel();
        infoTengah.setLayout(new BoxLayout(infoTengah, BoxLayout.Y_AXIS));
        infoTengah.setOpaque(false);
        EllipsisLabel lNama = EllipsisLabel.bold(t.getNamaTurnamen(), 16f);
        lNama.setAlignmentX(LEFT_ALIGNMENT);
        EllipsisLabel lSub = EllipsisLabel.plain(namaGame + " (" + t.getLabelModeEfektif() + ")  •  " + namaSis,
                12f, Tema.TEKS_REDUP);
        lSub.setAlignmentX(LEFT_ALIGNMENT);
        infoTengah.add(lNama);
        infoTengah.add(Box.createVerticalStrut(3));
        infoTengah.add(lSub);
        top.add(infoTengah, BorderLayout.CENTER);

        JPanel badgeRow = WrapLayout.panel(FlowLayout.LEFT, 8, 4);
        badgeRow.add(KodeTurnamenPill.kompak(t.getKodeTurnamen()));
        badgeRow.add(Lencana.dariStatus(t.getStatus().name()));

        // Kuota strip
        JPanel kuotaBox = new JPanel(new BorderLayout(0, 5));
        kuotaBox.setOpaque(false);
        kuotaBox.add(EllipsisLabel.plain(
                "Kuota Peserta: " + reg + " / " + kuota + "  •  Tanggal Mulai: " + t.getTanggalMulai(),
                12f, Tema.TEKS_REDUP), BorderLayout.NORTH);
        kuotaBox.add(new ProgressBarMerah(reg, kuota).tinggi(7), BorderLayout.SOUTH);

        // Body Langkah 3
        JPanel step3Panel = new JPanel(new BorderLayout(0, 8));
        step3Panel.setOpaque(false);

        if (sudahTerdaftar != null) {
            Kartu okBox = new Kartu(new BorderLayout(10, 0))
                    .warna(Tema.SURFACE_2, Tema.CRIMSON)
                    .lengkung(8);
            okBox.setBorder(Tema.padding(10, 14, 10, 14));
            okBox.add(new JLabel(NavIcons.checkCircle(18, Tema.MERAH)), BorderLayout.WEST);
            okBox.add(new TeksBungkus("Kamu sudah terdaftar di turnamen ini sebagai \"" + sudahTerdaftar.getNamaTampilan() + "\".",
                    12.5f, Tema.TEKS, 430), BorderLayout.CENTER);
            step3Panel.add(okBox, BorderLayout.CENTER);

            bukaRuangLangsung = true;
            btnAksi.setText("Buka Ruang Turnamen");
            btnAksi.setEnabled(true);
        } else if (!buka || penuh) {
            String alasan = !buka
                    ? "Pendaftaran ditutup karena turnamen sedang berstatus " + t.getStatus().name() + "."
                    : "Kuota " + kuota + " peserta sudah penuh.";
            Kartu infoBox = new Kartu(new BorderLayout(10, 0))
                    .warna(Tema.SURFACE_2, Tema.MERAH)
                    .lengkung(8);
            infoBox.setBorder(Tema.padding(10, 14, 10, 14));
            infoBox.add(new JLabel(StatusIcons.xCircle(18, Tema.MERAH)), BorderLayout.WEST);
            infoBox.add(new TeksBungkus(alasan, 12.5f, Tema.TEKS, 430), BorderLayout.CENTER);
            step3Panel.add(infoBox, BorderLayout.CENTER);

            bukaRuangLangsung = true;
            btnAksi.setText("Lihat Ruang Turnamen");
            btnAksi.setEnabled(true);
        } else {
            UserAccount me = SessionContext.getCurrentUser();
            boolean butuhUid = TournamentService.isUidServerRequired(t);
            tfUid.setText("");
            tfServerId.setText("");

            Formulir form = new Formulir();
            if (t.isSoloEfektif()) {
                String playerInfo = me != null
                        ? me.getNamaLengkap() + " (@" + me.getUsername() + ")  •  ELO " + me.getEloRating()
                        : "Akun Player";
                form.tambah("Akun Peserta", Tema.label(playerInfo, Font.BOLD, 12.5f));
                form.tambah(butuhUid ? "In-Game UID (Wajib)" : "In-Game UID (opsional)", tfUid);
                form.tambah(butuhUid ? "Server / Zone ID (Wajib)" : "Server / Zone ID (opsional)", tfServerId);
                btnAksi.setText("Gabung Turnamen");
                btnAksi.setEnabled(true);
            } else {
                List<Team> myTeams = bundle.gameTeams();
                cbTeam.removeAllItems();
                for (Team tm : myTeams) {
                    cbTeam.addItem(tm);
                }
                if (myTeams.isEmpty()) {
                    Kartu noTeam = new Kartu(new BorderLayout(10, 8))
                            .warna(Tema.SURFACE_2, Tema.MERAH)
                            .lengkung(8);
                    noTeam.setBorder(Tema.padding(12, 14, 12, 14));
                    noTeam.add(new TeksBungkus(
                            "Kamu belum memiliki tim untuk " + namaGame + " (syarat: " + t.deskripsiRosterEfektif() + ").",
                            12.5f, Tema.TEKS, 440), BorderLayout.CENTER);
                    if (onGoBuatTim != null) {
                        Tombol btnBuatTim = new Tombol("Buat Tim Dulu", Tombol.Jenis.SECONDARY, NavIcons.users(14, Tema.TEKS));
                        btnBuatTim.addActionListener(e -> {
                            dispose();
                            onGoBuatTim.run();
                        });
                        JPanel pWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
                        pWrap.setOpaque(false);
                        pWrap.add(btnBuatTim);
                        noTeam.add(pWrap, BorderLayout.SOUTH);
                    }
                    step3Panel.add(noTeam, BorderLayout.CENTER);
                    btnAksi.setText("Gabung Turnamen");
                    btnAksi.setEnabled(false);
                } else {
                    form.tambah("Pilih Tim (" + namaGame + ")", cbTeam);
                    form.tambahLebar(new TeksBungkus("Syarat roster: " + t.deskripsiRosterEfektif(),
                            11.5f, Tema.TEKS_REDUP, 430));
                    form.tambah(butuhUid ? "In-Game UID (Wajib)" : "In-Game UID (opsional)", tfUid);
                    form.tambah(butuhUid ? "Server / Zone ID (Wajib)" : "Server / Zone ID (opsional)", tfServerId);
                    btnAksi.setText("Gabung Turnamen");
                    btnAksi.setEnabled(true);
                }
            }
            if (step3Panel.getComponentCount() == 0) {
                step3Panel.add(form, BorderLayout.CENTER);
            }
        }

        JPanel northWrap = new JPanel(new BorderLayout(0, 8));
        northWrap.setOpaque(false);
        northWrap.add(top, BorderLayout.NORTH);
        northWrap.add(badgeRow, BorderLayout.SOUTH);

        JPanel centerBody = new JPanel(new BorderLayout(0, 12));
        centerBody.setOpaque(false);
        centerBody.add(kuotaBox, BorderLayout.NORTH);
        centerBody.add(step3Panel, BorderLayout.CENTER);

        card.add(northWrap, BorderLayout.NORTH);
        card.add(centerBody, BorderLayout.CENTER);

        PanelGulir scrollWrap = new PanelGulir(new BorderLayout());
        scrollWrap.setOpaque(false);
        scrollWrap.add(card, BorderLayout.NORTH);

        previewBox.removeAll();
        previewBox.add(Tema.gulir(scrollWrap), BorderLayout.CENTER);
        previewBox.revalidate();
        previewBox.repaint();
    }

    private void jalankanAksiUtama() {
        if (turnamenDitemukan == null) {
            return;
        }
        if (bukaRuangLangsung) {
            this.hasil = turnamenDitemukan;
            dispose();
            return;
        }
        String uid = tfUid.getText() == null || tfUid.getText().isBlank() ? null : tfUid.getText().trim();
        String srv = tfServerId.getText() == null || tfServerId.getText().isBlank() ? null : tfServerId.getText().trim();
        TournamentService svc = new TournamentService();
        btnAksi.setEnabled(false);

        if (turnamenDitemukan.isSoloEfektif()) {
            UserAccount me = SessionContext.getCurrentUser();
            DbTask.run(this, () -> svc.daftarSoloKeTurnamen(turnamenDitemukan, me, uid, srv), p -> {
                this.hasil = turnamenDitemukan;
                dispose();
            }, err -> {
                btnAksi.setEnabled(true);
                Pesan.peringatan(this, "Pendaftaran Ditolak", err.getMessage());
            });
        } else {
            Team tim = (Team) cbTeam.getSelectedItem();
            DbTask.run(this, () -> svc.daftarTimKeTurnamen(turnamenDitemukan, tim, uid, srv), p -> {
                this.hasil = turnamenDitemukan;
                dispose();
            }, err -> {
                btnAksi.setEnabled(true);
                Pesan.peringatan(this, "Validasi Roster / Pendaftaran", err.getMessage());
            });
        }
    }
}

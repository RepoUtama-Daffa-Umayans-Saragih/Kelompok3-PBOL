package arenaforge;

import arenaforge.db.DatabaseConnection;
import arenaforge.db.DatabaseSyncService;
import arenaforge.db.DatabaseSyncService.ModeSync;
import arenaforge.db.DatabaseSyncService.StatusSync;
import arenaforge.halaman.DialogPengaturanDB;
import arenaforge.model.RoleAkun;
import arenaforge.model.UserAccount;
import arenaforge.service.AuthService;
import arenaforge.ui.DbTask;
import arenaforge.ui.EllipsisLabel;
import arenaforge.ui.FormDialog;
import arenaforge.ui.Formulir;
import arenaforge.ui.Isian;
import arenaforge.ui.Kartu;
import arenaforge.ui.Pesan;
import arenaforge.ui.SegmentedControl;
import arenaforge.ui.TeksBungkus;
import arenaforge.ui.ToastNotification;
import arenaforge.ui.Tombol;
import arenaforge.ui.icons.ArenaForgeBrand;
import arenaforge.ui.icons.NavIcons;
import arenaforge.ui.icons.StatusIcons;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagLayout;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Arrays;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Dialog Login Split-Screen ArenaForge (100% Native Swing Graphics2D):
 * - Panel Kiri (44%): Ambient Forge Backdrop, vector crest emblem, ringkasan fitur, & Live DB status + Auto-Sync
 * - Panel Kanan (56%): Segmented role selector, input ikon modern + toggle password, CTA & Daftar Player
 */
public class LoginDialog extends FormDialog {
    private final SegmentedControl segRole = new SegmentedControl("Panitia", "Player", "Penonton");
    private final JTextField tfUsername = Isian.teksDenganIkon(20, "Masukkan username akun", NavIcons.user(14, Tema.TEKS_REDUP));
    private final Isian.PasswordInput pfPassword = Isian.sandiModern(20, "Masukkan kata sandi", NavIcons.lock(14, Tema.TEKS_REDUP));
    private final EllipsisLabel lblDbStatus = EllipsisLabel.plain("Memeriksa koneksi MariaDB...", 12f, Tema.TEKS_REDUP);
    private final JLabel lblDbDot = new JLabel(StatusIcons.liveDot(9));
    private final Tombol btnSyncQuick = new Tombol("Sync DB", Tombol.Jenis.SECONDARY, NavIcons.refresh(13, Tema.TEKS)).kecil();
    private final Tombol btnMasuk = new Tombol("Masuk ke ArenaForge", Tombol.Jenis.PRIMARY, null, NavIcons.arrowRight(15, Tema.TEKS)).lebarPenuh();

    private Kartu dbBar;
    private UserAccount loggedUser;
    private StatusSync statusSyncTerakhir;
    private boolean syncPromptSudahDitampilkan;
    private boolean sedangSync;

    public LoginDialog() {
        super((Frame) null, "ArenaForge — Masuk");

        segRole.setSegmentIcon(0, NavIcons.shield(14, Tema.TEKS));
        segRole.setSegmentIcon(1, NavIcons.user(14, Tema.TEKS));
        segRole.setSegmentIcon(2, NavIcons.eye(14, Tema.TEKS));
        segRole.addChangeListener(idx -> aturInputAkun());

        JPanel rootSplit = new JPanel(new BorderLayout());
        rootSplit.setBackground(Tema.HITAM);
        rootSplit.setPreferredSize(new Dimension(940, 566));
        rootSplit.add(buatPanelKiriBrand(), BorderLayout.WEST);
        rootSplit.add(buatPanelKananAuth(), BorderLayout.CENTER);

        add(rootSplit, BorderLayout.CENTER);
        getRootPane().setDefaultButton(btnMasuk);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                tawarkanSyncJikaPerlu();
            }
        });
        selesaiDisusun();
        cekKoneksiDatabase();
    }

    public UserAccount tampilkan() {
        setVisible(true);
        return loggedUser;
    }

    private JPanel buatPanelKiriBrand() {
        ArenaForgeBrand.AmbientBackdropPanel kiri = new ArenaForgeBrand.AmbientBackdropPanel(new BorderLayout(0, 18));
        kiri.setPreferredSize(new Dimension(412, 566));
        kiri.setBorder(Tema.padding(32, 32, 24, 30));

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);

        JLabel logo = new JLabel(ArenaForgeBrand.emblem(64));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(logo);
        top.add(Box.createVerticalStrut(16));

        JLabel lblBrand = new JLabel("ARENAFORGE");
        lblBrand.setFont(Tema.fontTracked(Font.BOLD, 25f, 0.08f));
        lblBrand.setForeground(Tema.TEKS);
        lblBrand.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(lblBrand);
        top.add(Box.createVerticalStrut(6));

        TeksBungkus lblSub = new TeksBungkus(
                "Sistem Manajemen Turnamen Esports & Multi-Disiplin",
                12.5f, Tema.TEKS_REDUP, 340);
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(lblSub);
        kiri.add(top, BorderLayout.NORTH);

        JPanel features = new JPanel();
        features.setLayout(new BoxLayout(features, BoxLayout.Y_AXIS));
        features.setOpaque(false);
        features.add(Box.createVerticalStrut(6));
        features.add(barisFitur(NavIcons.trophy(15, Tema.MERAH), "6 Cabang Game & 36 Sistem Resmi",
                "Bracket, Swiss, GSL, Lobby Poin, hingga Timed Arena."));
        features.add(Box.createVerticalStrut(14));
        features.add(barisFitur(NavIcons.sliders(15, Tema.MERAH), "8 Engine Fase & 7 Strategi Skor",
                "Pemetaan otomatis tie-breaker dan cutoff peserta lolos."));
        features.add(Box.createVerticalStrut(14));
        features.add(barisFitur(NavIcons.shield(15, Tema.MERAH), "Single Source of Truth MariaDB",
                "Sinkronisasi real-time antara Admin Builder & Portal Player."));
        features.add(Box.createVerticalGlue());
        kiri.add(features, BorderLayout.CENTER);

        dbBar = new Kartu(new BorderLayout(8, 0))
                .warna(Tema.SURFACE_1, Tema.BORDER_HALUS)
                .lengkung(10);
        dbBar.setBorder(Tema.padding(8, 12, 8, 10));

        JPanel dbLeft = new JPanel(new BorderLayout(8, 0));
        dbLeft.setOpaque(false);
        StatusIcons.attachPulse(lblDbDot);
        dbLeft.add(lblDbDot, BorderLayout.WEST);
        dbLeft.add(lblDbStatus, BorderLayout.CENTER);

        btnSyncQuick.setVisible(false);
        btnSyncQuick.setToolTipText("Sinkronkan schema & data MariaDB terbaru dari Git");
        btnSyncQuick.addActionListener(e -> jalankanSinkronisasi());

        Tombol btnDb = new Tombol("", Tombol.Jenis.GHOST, NavIcons.settings(15, Tema.TEKS_REDUP)).kecil();
        btnDb.setToolTipText("Pengaturan Koneksi MariaDB & Sinkronisasi Tim");
        btnDb.setPreferredSize(new Dimension(30, 30));
        btnDb.addActionListener(e -> {
            if (new DialogPengaturanDB(this).tampilkan()) {
                syncPromptSudahDitampilkan = false;
                cekKoneksiDatabase();
            }
        });

        JPanel dbRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        dbRight.setOpaque(false);
        dbRight.add(btnSyncQuick);
        dbRight.add(btnDb);

        dbBar.add(dbLeft, BorderLayout.CENTER);
        dbBar.add(dbRight, BorderLayout.EAST);
        kiri.add(dbBar, BorderLayout.SOUTH);
        return kiri;
    }

    private JPanel barisFitur(Icon icon, String judul, String deskripsi) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        Kartu iconBox = new Kartu(new GridBagLayout())
                .warna(Tema.alpha(Tema.MARUN, 0.35f), Tema.BORDER_AKTIF)
                .lengkung(9);
        iconBox.setPreferredSize(new Dimension(34, 34));
        iconBox.add(new JLabel(icon));

        JPanel boxWrap = new JPanel(new BorderLayout());
        boxWrap.setOpaque(false);
        boxWrap.add(iconBox, BorderLayout.NORTH);

        JPanel teks = new JPanel();
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        teks.setOpaque(false);
        JLabel lJudul = Tema.label(judul, Font.BOLD, 12.5f);
        lJudul.setAlignmentX(Component.LEFT_ALIGNMENT);
        TeksBungkus lDesc = new TeksBungkus(deskripsi, 11.5f, Tema.TEKS_REDUP, 296);
        lDesc.setAlignmentX(Component.LEFT_ALIGNMENT);
        teks.add(lJudul);
        teks.add(Box.createVerticalStrut(3));
        teks.add(lDesc);

        row.add(boxWrap, BorderLayout.WEST);
        row.add(teks, BorderLayout.CENTER);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        return row;
    }

    private JPanel buatPanelKananAuth() {
        JPanel kanan = new JPanel(new BorderLayout(0, 16));
        kanan.setOpaque(true);
        kanan.setBackground(Tema.SURFACE_1);
        kanan.setBorder(Tema.padding(28, 36, 24, 36));

        JPanel head = new JPanel();
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        head.setOpaque(false);

        JLabel title = Tema.labelJudulHalaman("Masuk ke Ruang Kerja");
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel sub = Tema.redup("Pilih peran akses dan masuk dengan akun terdaftar Anda.", Font.PLAIN, 12.5f);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        head.add(title);
        head.add(Box.createVerticalStrut(4));
        head.add(sub);
        kanan.add(head, BorderLayout.NORTH);

        JPanel formCol = new JPanel();
        formCol.setLayout(new BoxLayout(formCol, BoxLayout.Y_AXIS));
        formCol.setOpaque(false);

        JLabel lblPeran = Tema.labelMicro("PERAN AKSES");
        lblPeran.setAlignmentX(Component.LEFT_ALIGNMENT);
        segRole.setAlignmentX(Component.LEFT_ALIGNMENT);
        segRole.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        JLabel lblUser = Tema.labelMicro("USERNAME");
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);
        tfUsername.setAlignmentX(Component.LEFT_ALIGNMENT);
        tfUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JLabel lblPass = Tema.labelMicro("KATA SANDI");
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);
        pfPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        pfPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        btnMasuk.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnMasuk.setPreferredSize(new Dimension(240, 42));
        btnMasuk.addActionListener(e -> prosesLogin());

        JPanel secActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        secActions.setOpaque(false);
        secActions.setAlignmentX(Component.LEFT_ALIGNMENT);
        Tombol btnDaftar = new Tombol("Daftar Akun Player", Tombol.Jenis.SECONDARY, NavIcons.plus(14, Tema.TEKS));
        Tombol btnBatal = new Tombol("Keluar", Tombol.Jenis.GHOST, NavIcons.close(14, Tema.TEKS_REDUP));
        secActions.setMaximumSize(new Dimension(Integer.MAX_VALUE, Math.max(42, btnDaftar.getPreferredSize().height + 4)));
        btnDaftar.addActionListener(e -> bukaDaftarUser());
        btnBatal.addActionListener(e -> dispose());
        secActions.add(btnDaftar);
        secActions.add(Box.createHorizontalStrut(10));
        secActions.add(btnBatal);

        formCol.add(lblPeran);
        formCol.add(Box.createVerticalStrut(6));
        formCol.add(segRole);
        formCol.add(Box.createVerticalStrut(16));
        formCol.add(lblUser);
        formCol.add(Box.createVerticalStrut(6));
        formCol.add(tfUsername);
        formCol.add(Box.createVerticalStrut(12));
        formCol.add(lblPass);
        formCol.add(Box.createVerticalStrut(6));
        formCol.add(pfPassword);
        formCol.add(Box.createVerticalStrut(18));
        formCol.add(btnMasuk);
        formCol.add(Box.createVerticalStrut(12));
        formCol.add(secActions);
        formCol.add(Box.createVerticalGlue());
        kanan.add(formCol, BorderLayout.CENTER);

        Kartu hintCard = new Kartu(new BorderLayout())
                .warna(Tema.SURFACE_2, Tema.BORDER_HALUS)
                .lengkung(10);
        hintCard.setBorder(Tema.padding(10, 14, 10, 14));
        hintCard.add(new TeksBungkus(
                "Akun seed: Panitia (admin / admin)  |  Player (player / player)  |  Uji (user1 / user1). Penonton masuk langsung.",
                11.5f, Tema.TEKS_REDUP, 430), BorderLayout.CENTER);
        kanan.add(hintCard, BorderLayout.SOUTH);
        return kanan;
    }

    private void cekKoneksiDatabase() {
        lblDbStatus.setText("Memeriksa koneksi MariaDB...");
        lblDbStatus.setForeground(Tema.TEKS_REDUP);
        lblDbDot.setIcon(StatusIcons.liveDot(9, Tema.CRIMSON));
        btnSyncQuick.setVisible(false);

        DbTask.run(this, () -> new DatabaseSyncService().cekStatusSync(), status -> {
            if (!isDisplayable()) {
                return;
            }
            this.statusSyncTerakhir = status;
            if (status.isServerMati()) {
                lblDbStatus.setText("Belum terhubung (atur koneksi)");
                lblDbStatus.setForeground(Tema.MERAH);
                lblDbDot.setIcon(StatusIcons.xCircle(13, Tema.MERAH));
                btnSyncQuick.setVisible(false);
            } else if (status.isDbBelumAda()) {
                lblDbStatus.setText("DB belum dibuat — klik Sync DB");
                lblDbStatus.setForeground(Tema.MERAH);
                lblDbDot.setIcon(StatusIcons.liveDot(9, Tema.CRIMSON));
                btnSyncQuick.setVisible(true);
            } else if (status.isPerluUpdate()) {
                lblDbStatus.setText("Pembaruan DB Git tersedia");
                lblDbStatus.setForeground(Tema.MERAH);
                lblDbDot.setIcon(StatusIcons.liveDot(9, Tema.CRIMSON));
                btnSyncQuick.setVisible(true);
            } else {
                lblDbStatus.setText("MariaDB Terhubung (Terbaru)");
                lblDbStatus.setForeground(Tema.TEKS);
                lblDbDot.setIcon(StatusIcons.liveDot(9, Tema.MERAH));
                btnSyncQuick.setVisible(false);
            }
            if (dbBar != null) {
                dbBar.revalidate();
                dbBar.repaint();
            }
            tawarkanSyncJikaPerlu();
        }, err -> {
            if (!isDisplayable()) {
                return;
            }
            lblDbStatus.setText("Belum terhubung (atur koneksi)");
            lblDbStatus.setForeground(Tema.MERAH);
            lblDbDot.setIcon(StatusIcons.xCircle(13, Tema.MERAH));
            btnSyncQuick.setVisible(false);
        });
    }

    private void tawarkanSyncJikaPerlu() {
        if (!isDisplayable() || !isShowing() || syncPromptSudahDitampilkan || sedangSync || statusSyncTerakhir == null) {
            return;
        }
        if (statusSyncTerakhir.isPerluUpdate() || statusSyncTerakhir.isDbBelumAda()) {
            syncPromptSudahDitampilkan = true;
            if (new DialogPembaruanSync(this, statusSyncTerakhir).tampilkan()) {
                jalankanSinkronisasi();
            }
        }
    }

    private void jalankanSinkronisasi() {
        if (sedangSync) {
            return;
        }
        sedangSync = true;
        btnMasuk.setEnabled(false);
        btnSyncQuick.setEnabled(false);
        lblDbStatus.setText("Menyinkronkan MariaDB...");
        lblDbStatus.setForeground(Tema.TEKS_REDUP);
        lblDbDot.setIcon(StatusIcons.clock(13, Tema.TEKS_REDUP));

        DbTask.run(this, () -> new DatabaseSyncService().sinkronkan(ModeSync.AUTO), hasil -> {
            sedangSync = false;
            btnMasuk.setEnabled(true);
            btnSyncQuick.setEnabled(true);
            if (!isDisplayable()) {
                return;
            }
            btnSyncQuick.setVisible(false);
            lblDbStatus.setText("MariaDB Terhubung (Terbaru)");
            lblDbStatus.setForeground(Tema.TEKS);
            lblDbDot.setIcon(StatusIcons.liveDot(9, Tema.MERAH));
            if (dbBar != null) {
                dbBar.revalidate();
                dbBar.repaint();
            }
            ToastNotification.tampil(this,
                    "Database disinkronkan (" + hasil.sumberData() + ", " + hasil.jumlahStatement() + " SQL)");
        }, err -> {
            sedangSync = false;
            btnMasuk.setEnabled(true);
            btnSyncQuick.setEnabled(true);
            if (!isDisplayable()) {
                return;
            }
            lblDbStatus.setText("Sinkronisasi DB gagal");
            lblDbStatus.setForeground(Tema.MERAH);
            lblDbDot.setIcon(StatusIcons.xCircle(13, Tema.MERAH));
            btnSyncQuick.setVisible(true);
            Pesan.galat(this, "Sinkronisasi Database Gagal", DatabaseConnection.pesanErrorRamah(err));
        });
    }

    private void aturInputAkun() {
        boolean perlu = segRole.getSelectedIndex() != 2;
        tfUsername.setEnabled(perlu);
        pfPassword.setEnabled(perlu);
    }

    private void prosesLogin() {
        int idx = segRole.getSelectedIndex();
        RoleAkun targetRole = idx == 2 ? RoleAkun.PENONTON
                : idx == 1 ? RoleAkun.USER : RoleAkun.PANITIA;
        String username = tfUsername.getText().trim();
        char[] pass = pfPassword.getPassword();

        btnMasuk.setEnabled(false);
        DbTask.run(this, () -> {
            try {
                return new AuthService().login(username, pass, targetRole);
            } finally {
                Arrays.fill(pass, '\0');
            }
        }, account -> {
            btnMasuk.setEnabled(true);
            this.loggedUser = account;
            dispose();
        }, err -> {
            btnMasuk.setEnabled(true);
            String msg = err instanceof arenaforge.model.AturanTurnamenException
                    ? err.getMessage()
                    : DatabaseConnection.pesanErrorRamah(err);
            Pesan.galat(this, "Gagal Masuk", msg);
            pfPassword.setText("");
            pfPassword.requestFocusInWindow();
        });
    }

    private void bukaDaftarUser() {
        UserAccount baru = new DialogDaftarUser(this).tampilkan();
        if (baru != null) {
            segRole.setSelectedIndex(1);
            tfUsername.setText(baru.getUsername());
            pfPassword.requestFocusInWindow();
            Pesan.info(this, "Akun Dibuat", "Akun @" + baru.getUsername() + " siap digunakan untuk login sebagai Player.");
        }
    }

    /** Modal gelap kustom untuk menawarkan sinkronisasi otomatis saat ada update SQL dari Git. */
    private static final class DialogPembaruanSync extends FormDialog {
        private boolean setuju;

        DialogPembaruanSync(Window owner, StatusSync st) {
            super(owner, "Pembaruan Database Terdeteksi");

            String judulTeks = st.isDbBelumAda()
                    ? "Database ArenaForge belum diinisialisasi"
                    : "Pembaruan database terbaru terdeteksi dari Git";
            String detailTeks = st.isDbBelumAda()
                    ? "Server MariaDB sudah aktif, tetapi database/tabel ArenaForge belum tersedia.\n"
                            + "Sumber SQL aktif: " + st.sumberRepo() + "\n"
                            + "Klik 'Sinkronkan DB Sekarang' untuk membuat database dan mengimpor skema + data via JDBC."
                    : "Skrip SQL terbaru di folder database/ berbeda dengan versi database lokal Anda.\n"
                            + "Sumber Git: " + st.sumberRepo() + "\n"
                            + "Versi Repo: " + ringkasHash(st.checksumRepo())
                            + "   |   Versi Lokal: " + ringkasHash(st.checksumLokal());

            JPanel headRow = new JPanel(new BorderLayout(10, 0));
            headRow.setOpaque(false);
            headRow.add(new JLabel(NavIcons.database(22, Tema.MERAH)), BorderLayout.WEST);
            headRow.add(EllipsisLabel.bold(judulTeks, 15.5f), BorderLayout.CENTER);

            JPanel body = new JPanel(new BorderLayout(0, 12));
            body.setOpaque(false);
            body.setBorder(Tema.padding(18, 24, 10, 24));
            body.add(headRow, BorderLayout.NORTH);
            body.add(new TeksBungkus(detailTeks, 12.5f, Tema.TEKS_REDUP, 430), BorderLayout.CENTER);

            Tombol btnNanti = new Tombol("Nanti Saja", Tombol.Jenis.SECONDARY);
            Tombol btnSyncSekarang = new Tombol(
                    "Sinkronkan DB Sekarang",
                    Tombol.Jenis.PRIMARY,
                    NavIcons.refresh(14, Tema.TEKS));
            btnNanti.addActionListener(e -> dispose());
            btnSyncSekarang.addActionListener(e -> {
                setuju = true;
                dispose();
            });

            add(body, BorderLayout.CENTER);
            add(barisTombol(btnNanti, btnSyncSekarang), BorderLayout.SOUTH);
            getRootPane().setDefaultButton(btnSyncSekarang);
            selesaiDisusun();
        }

        boolean tampilkan() {
            setVisible(true);
            return setuju;
        }

        private static String ringkasHash(String hash) {
            if (hash == null || hash.isEmpty()) {
                return "belum tercatat";
            }
            return hash.length() > 12 ? hash.substring(0, 12) + "..." : hash;
        }
    }

    private static final class DialogDaftarUser extends FormDialog {
        private final JTextField tfUser = Isian.teksDenganIkon(18, "contoh: proplayer_id", NavIcons.user(14, Tema.TEKS_REDUP));
        private final JTextField tfNama = Isian.teks(18, "Nama tampilan tim/pemain");
        private final Isian.PasswordInput pfSand = Isian.sandiModern(18, "Minimal 4 karakter", NavIcons.lock(14, Tema.TEKS_REDUP));
        private UserAccount created;

        DialogDaftarUser(Window owner) {
            super(owner, "Daftar Akun Player Baru");
            Formulir form = new Formulir()
                    .tambah("Username", tfUser)
                    .tambah("Nama Lengkap", tfNama)
                    .tambah("Password", pfSand);
            JPanel isi = new JPanel(new BorderLayout());
            isi.setOpaque(false);
            isi.setBorder(Tema.padding(16, 22, 8, 22));
            isi.add(form, BorderLayout.CENTER);

            Tombol btnDaftar = new Tombol("Daftar Akun", Tombol.Jenis.PRIMARY, NavIcons.check(14, Tema.TEKS));
            Tombol btnBatal = new Tombol("Batal", Tombol.Jenis.GHOST);
            btnBatal.addActionListener(e -> dispose());
            btnDaftar.addActionListener(e -> {
                String u = tfUser.getText().trim();
                String n = tfNama.getText().trim();
                String p = new String(pfSand.getPassword());
                DbTask.run(this, () -> new AuthService().registerPlayer(u, p, n), acc -> {
                    this.created = acc;
                    dispose();
                }, err -> Pesan.peringatan(this, "Registrasi Gagal", err.getMessage()));
            });

            add(Tema.header("Registrasi Player", "Buat akun baru di MariaDB"), BorderLayout.NORTH);
            add(isi, BorderLayout.CENTER);
            add(barisTombol(btnBatal, btnDaftar), BorderLayout.SOUTH);
            selesaiDisusun();
        }

        UserAccount tampilkan() {
            setVisible(true);
            return created;
        }
    }
}

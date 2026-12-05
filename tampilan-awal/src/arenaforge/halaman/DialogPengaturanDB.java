package arenaforge.halaman;

import arenaforge.Tema;
import arenaforge.db.DatabaseConfig;
import arenaforge.db.DatabaseConnection;
import arenaforge.db.DatabaseSyncService;
import arenaforge.db.DatabaseSyncService.ModeSync;
import arenaforge.ui.DbTask;
import arenaforge.ui.EllipsisLabel;
import arenaforge.ui.FormDialog;
import arenaforge.ui.Formulir;
import arenaforge.ui.Isian;
import arenaforge.ui.Kartu;
import arenaforge.ui.Pesan;
import arenaforge.ui.TeksBungkus;
import arenaforge.ui.ToastNotification;
import arenaforge.ui.Tombol;
import arenaforge.ui.WrapLayout;
import arenaforge.ui.icons.NavIcons;
import arenaforge.ui.icons.StatusIcons;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.io.IOException;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Dialog pengaturan host, port, nama database, username, password, dan sinkronisasi tim MariaDB. */
public class DialogPengaturanDB extends FormDialog {
    private final JTextField tfHost = Isian.teksDenganIkon(20, "localhost / IP", NavIcons.database(14, Tema.TEKS_REDUP));
    private final JTextField tfPort = Isian.teks(10, "3306");
    private final JTextField tfDb = Isian.teks(20, "arenaforge");
    private final JTextField tfUser = Isian.teksDenganIkon(20, "root", NavIcons.user(14, Tema.TEKS_REDUP));
    private final Isian.PasswordInput pfPass = Isian.sandiModern(20, "Kata sandi (opsional)", NavIcons.lock(14, Tema.TEKS_REDUP));
    private final JLabel lblIconHasil = new JLabel(StatusIcons.clock(13, Tema.TEKS_REDUP));
    private final EllipsisLabel lblHasilTest = EllipsisLabel.plain(
            "Klik Uji Koneksi untuk memastikan MariaDB aktif.", 12f, Tema.TEKS_REDUP);

    private final Tombol btnSync = new Tombol("Sinkronkan DB Terbaru", Tombol.Jenis.SECONDARY, NavIcons.refresh(14, Tema.TEKS));
    private final Tombol btnExport = new Tombol("Ekspor Snapshot Tim", Tombol.Jenis.SECONDARY, NavIcons.database(14, Tema.TEKS));
    private final Tombol btnTest = new Tombol("Uji Koneksi", Tombol.Jenis.SECONDARY, NavIcons.refresh(14, Tema.TEKS));
    private final Tombol btnSimpan = new Tombol("Simpan", Tombol.Jenis.PRIMARY, NavIcons.check(14, Tema.TEKS));
    private final Tombol btnBatal = new Tombol("Batal", Tombol.Jenis.GHOST);

    private boolean tersimpan;

    public DialogPengaturanDB(Window owner) {
        super(owner, "Pengaturan Koneksi MariaDB");
        tfHost.setText(DatabaseConfig.getHost());
        tfPort.setText(DatabaseConfig.getPort());
        tfDb.setText(DatabaseConfig.getDatabase());
        tfUser.setText(DatabaseConfig.getUser());
        pfPass.setText(DatabaseConfig.getPassword());

        JPanel statusRow = new JPanel(new BorderLayout(8, 0));
        statusRow.setOpaque(false);
        statusRow.add(lblIconHasil, BorderLayout.WEST);
        statusRow.add(lblHasilTest, BorderLayout.CENTER);

        Kartu kartuSync = new Kartu(new BorderLayout(0, 8))
                .warna(Tema.SURFACE_1, Tema.BORDER_HALUS)
                .lengkung(10);
        kartuSync.setBorder(Tema.padding(12, 14, 12, 14));

        JPanel syncHead = new JPanel();
        syncHead.setLayout(new BoxLayout(syncHead, BoxLayout.Y_AXIS));
        syncHead.setOpaque(false);
        EllipsisLabel lblSyncJudul = EllipsisLabel.bold("Sinkronisasi & Snapshot Database Tim", 12.5f);
        lblSyncJudul.setAlignmentX(LEFT_ALIGNMENT);
        TeksBungkus lblSyncSub = new TeksBungkus(
                "Pengaturan disimpan lokal ke db.local.properties (aman dari konflik Git). "
                        + "Sinkronkan DB setelah git pull, atau ekspor snapshot tim sebelum git push.",
                11.5f, Tema.TEKS_REDUP, 410);
        lblSyncSub.setAlignmentX(LEFT_ALIGNMENT);
        syncHead.add(lblSyncJudul);
        syncHead.add(Box.createVerticalStrut(4));
        syncHead.add(lblSyncSub);

        JPanel aksiSync = WrapLayout.panel(FlowLayout.LEFT, 10, 6);
        btnSync.addActionListener(e -> sinkronkanDbTerbaru());
        btnExport.addActionListener(e -> eksporSnapshotTim());
        aksiSync.add(btnSync);
        aksiSync.add(btnExport);

        kartuSync.add(syncHead, BorderLayout.NORTH);
        kartuSync.add(aksiSync, BorderLayout.CENTER);

        Formulir form = new Formulir()
                .tambah("Host", tfHost)
                .tambah("Port", tfPort)
                .tambah("Database", tfDb)
                .tambah("Username", tfUser)
                .tambah("Password", pfPass)
                .tambahLebar(statusRow)
                .tambahLebar(kartuSync);

        JPanel tengah = new JPanel(new BorderLayout());
        tengah.setOpaque(false);
        tengah.setBorder(Tema.padding(16, 22, 8, 22));
        tengah.add(form, BorderLayout.CENTER);

        btnTest.addActionListener(e -> ujiKoneksi());
        btnSimpan.addActionListener(e -> simpan());
        btnBatal.addActionListener(e -> dispose());

        add(Tema.header("MariaDB JDBC", "Konfigurasi koneksi & sinkronisasi tim ArenaForge"), BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
        add(barisTombol(btnTest, btnBatal, btnSimpan), BorderLayout.SOUTH);
        selesaiDisusun();
    }

    public boolean tampilkan() {
        setVisible(true);
        return tersimpan;
    }

    private void terapkanInputKeConfig() {
        DatabaseConfig.update(
                tfHost.getText(),
                tfPort.getText(),
                tfDb.getText(),
                tfUser.getText(),
                new String(pfPass.getPassword()));
    }

    private void setKontrolAktif(boolean aktif) {
        btnTest.setEnabled(aktif);
        btnSimpan.setEnabled(aktif);
        btnBatal.setEnabled(aktif);
        btnSync.setEnabled(aktif);
        btnExport.setEnabled(aktif);
    }

    private void ujiKoneksi() {
        terapkanInputKeConfig();
        lblIconHasil.setIcon(StatusIcons.clock(13, Tema.TEKS_REDUP));
        lblHasilTest.setText("Menguji koneksi ke MariaDB...");
        lblHasilTest.setForeground(Tema.TEKS_REDUP);
        setKontrolAktif(false);
        DbTask.run(this, DatabaseConnection::testConnection, status -> {
            setKontrolAktif(true);
            if (status.terhubung()) {
                lblIconHasil.setIcon(StatusIcons.checkCircle(14, Tema.TEKS));
                lblHasilTest.setText(status.pesan());
                lblHasilTest.setForeground(Tema.TEKS);
            } else {
                lblIconHasil.setIcon(StatusIcons.xCircle(14, Tema.MERAH));
                lblHasilTest.setText("Gagal terhubung ke server.");
                lblHasilTest.setForeground(Tema.MERAH);
                Pesan.peringatan(this, "Uji Koneksi Gagal", status.pesan());
            }
        }, err -> {
            setKontrolAktif(true);
            lblIconHasil.setIcon(StatusIcons.xCircle(14, Tema.MERAH));
            lblHasilTest.setText("Gagal terhubung ke server.");
            lblHasilTest.setForeground(Tema.MERAH);
            Pesan.peringatan(this, "Uji Koneksi Gagal", DatabaseConnection.pesanErrorRamah(err));
        });
    }

    private void sinkronkanDbTerbaru() {
        terapkanInputKeConfig();
        if (!Pesan.konfirmasi(
                this,
                "Sinkronkan Database Terbaru",
                "Database \"" + DatabaseConfig.getDatabase()
                        + "\" akan disinkronkan dari schema.sql dan team_snapshot.sql/seed.sql. Lanjutkan?")) {
            return;
        }
        lblIconHasil.setIcon(StatusIcons.clock(13, Tema.TEKS_REDUP));
        lblHasilTest.setText("Menyinkronkan skrip SQL ke MariaDB...");
        lblHasilTest.setForeground(Tema.TEKS_REDUP);
        setKontrolAktif(false);

        DbTask.run(this, () -> new DatabaseSyncService().sinkronkan(ModeSync.AUTO), hasil -> {
            setKontrolAktif(true);
            tersimpan = true;
            lblIconHasil.setIcon(StatusIcons.checkCircle(14, Tema.TEKS));
            lblHasilTest.setText("Sinkronisasi selesai (" + hasil.sumberData() + ")");
            lblHasilTest.setForeground(Tema.TEKS);
            ToastNotification.tampil(this,
                    "DB disinkronkan: " + hasil.sumberData() + " (" + hasil.jumlahStatement() + " SQL)");
        }, err -> {
            setKontrolAktif(true);
            lblIconHasil.setIcon(StatusIcons.xCircle(14, Tema.MERAH));
            lblHasilTest.setText("Sinkronisasi database gagal.");
            lblHasilTest.setForeground(Tema.MERAH);
            Pesan.galat(this, "Sinkronisasi DB Gagal", DatabaseConnection.pesanErrorRamah(err));
        });
    }

    private void eksporSnapshotTim() {
        terapkanInputKeConfig();
        lblIconHasil.setIcon(StatusIcons.clock(13, Tema.TEKS_REDUP));
        lblHasilTest.setText("Mengekspor data ke database/team_snapshot.sql...");
        lblHasilTest.setForeground(Tema.TEKS_REDUP);
        setKontrolAktif(false);

        DbTask.run(this, () -> new DatabaseSyncService().eksporKeTeamSnapshot(), hasil -> {
            setKontrolAktif(true);
            lblIconHasil.setIcon(StatusIcons.checkCircle(14, Tema.TEKS));
            lblHasilTest.setText("Snapshot diekspor (" + hasil.jumlahTabel() + " tabel, " + hasil.jumlahBaris() + " baris)");
            lblHasilTest.setForeground(Tema.TEKS);
            ToastNotification.tampil(this,
                    "Snapshot disimpan: database/team_snapshot.sql (" + hasil.jumlahBaris() + " baris)");
        }, err -> {
            setKontrolAktif(true);
            lblIconHasil.setIcon(StatusIcons.xCircle(14, Tema.MERAH));
            lblHasilTest.setText("Ekspor snapshot tim gagal.");
            lblHasilTest.setForeground(Tema.MERAH);
            Pesan.galat(this, "Ekspor Snapshot Gagal", DatabaseConnection.pesanErrorRamah(err));
        });
    }

    private void simpan() {
        terapkanInputKeConfig();
        try {
            DatabaseConfig.saveToFile();
            tersimpan = true;
            dispose();
        } catch (IOException ex) {
            Pesan.peringatan(this, "Simpan Konfigurasi", "Gagal menyimpan db.local.properties: " + ex.getMessage());
        }
    }
}

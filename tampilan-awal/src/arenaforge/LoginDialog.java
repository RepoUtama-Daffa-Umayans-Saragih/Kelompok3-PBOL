package arenaforge;

import arenaforge.db.DatabaseConnection;
import arenaforge.halaman.DialogPengaturanDB;
import arenaforge.model.RoleAkun;
import arenaforge.model.UserAccount;
import arenaforge.service.AuthService;
import arenaforge.ui.DbTask;
import arenaforge.ui.FormDialog;
import arenaforge.ui.Formulir;
import arenaforge.ui.IkonPilihan;
import arenaforge.ui.Isian;
import arenaforge.ui.Pesan;
import arenaforge.ui.TeksBungkus;
import arenaforge.ui.Tombol;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Window;
import java.util.Arrays;
import javax.swing.Box;
import javax.swing.ButtonGroup;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JTextField;

/**
 * Dialog Login MariaDB ArenaForge:
 * Mendukung autentikasi Panitia/User via SwingWorker, akses langsung Penonton,
 * tombol Pengaturan DB, dan pendaftaran akun Player baru.
 */
public class LoginDialog extends FormDialog {
    private final JRadioButton rbPanitia = IkonPilihan.gayai(new JRadioButton("Panitia", true), true);
    private final JRadioButton rbPlayer = IkonPilihan.gayai(new JRadioButton("Player"), true);
    private final JRadioButton rbPenonton = IkonPilihan.gayai(new JRadioButton("Penonton"), true);
    private final JTextField tfUsername = Isian.teks(18);
    private final JPasswordField pfPassword = Isian.sandi(18);
    private final JCheckBox cbTampilPass = IkonPilihan.gayai(new JCheckBox("Tampilkan password"), false);
    private final JLabel lblDbStatus = Tema.redup("Memeriksa koneksi MariaDB...", Font.PLAIN, 12f);
    private final Tombol btnMasuk = new Tombol("Masuk", Tombol.Jenis.UTAMA);
    private final char echoChar = pfPassword.getEchoChar();

    private UserAccount loggedUser;

    public LoginDialog() {
        super((Frame) null, "ArenaForge — Masuk");
        add(Tema.header("ArenaForge", "Game Tournament Manager (MariaDB)"), BorderLayout.NORTH);
        add(buatForm(), BorderLayout.CENTER);
        add(buatBawah(), BorderLayout.SOUTH);
        selesaiDisusun();
        cekKoneksiDatabase();
    }

    public UserAccount tampilkan() {
        setVisible(true);
        return loggedUser;
    }

    private JPanel buatForm() {
        ButtonGroup grup = new ButtonGroup();
        grup.add(rbPanitia);
        grup.add(rbPlayer);
        grup.add(rbPenonton);

        JPanel pilihan = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pilihan.setOpaque(false);
        pilihan.add(rbPanitia);
        pilihan.add(Box.createHorizontalStrut(14));
        pilihan.add(rbPlayer);
        pilihan.add(Box.createHorizontalStrut(14));
        pilihan.add(rbPenonton);

        Formulir form = new Formulir()
                .tambah("Masuk sebagai", pilihan)
                .tambah("Username", tfUsername)
                .tambah("Password", pfPassword)
                .tambah("", cbTampilPass)
                .tambah("Status DB", lblDbStatus);

        JPanel isi = new JPanel(new BorderLayout());
        isi.setOpaque(false);
        isi.setBorder(Tema.padding(16, 22, 6, 22));
        isi.add(form, BorderLayout.CENTER);

        rbPanitia.addItemListener(e -> aturInputAkun());
        rbPlayer.addItemListener(e -> aturInputAkun());
        rbPenonton.addItemListener(e -> aturInputAkun());
        cbTampilPass.addItemListener(e -> pfPassword.setEchoChar(cbTampilPass.isSelected() ? (char) 0 : echoChar));
        return isi;
    }

    private JPanel buatBawah() {
        Tombol btnDb = new Tombol("Pengaturan DB", Tombol.Jenis.KEDUA);
        Tombol btnDaftar = new Tombol("Daftar Akun Player", Tombol.Jenis.KEDUA);
        Tombol btnBatal = new Tombol("Keluar", Tombol.Jenis.KEDUA);

        btnDb.addActionListener(e -> {
            if (new DialogPengaturanDB(this).tampilkan()) {
                cekKoneksiDatabase();
            }
        });
        btnDaftar.addActionListener(e -> bukaDaftarUser());
        btnMasuk.addActionListener(e -> prosesLogin());
        btnBatal.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(btnMasuk);

        JPanel baris = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        baris.setOpaque(false);
        baris.add(btnDb);
        baris.add(btnDaftar);
        baris.add(btnBatal);
        baris.add(btnMasuk);

        JPanel bawah = new JPanel(new BorderLayout(0, 10));
        bawah.setOpaque(false);
        bawah.setBorder(Tema.padding(8, 22, 18, 22));
        bawah.add(new TeksBungkus("Akun seed: Panitia admin / admin | Player player / player. Penonton masuk langsung.",
                12f, Tema.TEKS_REDUP, 430), BorderLayout.NORTH);
        bawah.add(baris, BorderLayout.SOUTH);
        return bawah;
    }

    private void cekKoneksiDatabase() {
        lblDbStatus.setText("Memeriksa koneksi MariaDB...");
        lblDbStatus.setForeground(Tema.TEKS_REDUP);
        DbTask.run(this, DatabaseConnection::testConnection, status -> {
            if (status.terhubung()) {
                lblDbStatus.setText("Terhubung ke MariaDB");
                lblDbStatus.setForeground(Tema.TEKS);
            } else {
                lblDbStatus.setText("Belum terhubung (klik Pengaturan DB)");
                lblDbStatus.setForeground(Tema.MERAH);
            }
        });
    }

    private void aturInputAkun() {
        boolean perlu = !rbPenonton.isSelected();
        tfUsername.setEnabled(perlu);
        pfPassword.setEnabled(perlu);
        cbTampilPass.setEnabled(perlu);
    }

    private void prosesLogin() {
        RoleAkun targetRole = rbPenonton.isSelected() ? RoleAkun.PENONTON
                : rbPlayer.isSelected() ? RoleAkun.USER : RoleAkun.PANITIA;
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
            rbPlayer.setSelected(true);
            tfUsername.setText(baru.getUsername());
            pfPassword.requestFocusInWindow();
            Pesan.info(this, "Akun Dibuat", "Akun @" + baru.getUsername() + " siap digunakan untuk login sebagai Player.");
        }
    }

    private static final class DialogDaftarUser extends FormDialog {
        private final JTextField tfUser = Isian.teks(18);
        private final JTextField tfNama = Isian.teks(18);
        private final JPasswordField pfSand = Isian.sandi(18);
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

            Tombol btnDaftar = new Tombol("Daftar", Tombol.Jenis.UTAMA);
            Tombol btnBatal = new Tombol("Batal", Tombol.Jenis.KEDUA);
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

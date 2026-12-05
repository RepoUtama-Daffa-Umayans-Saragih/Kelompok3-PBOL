package arenaforge.halaman;

import arenaforge.Tema;
import arenaforge.db.DatabaseConfig;
import arenaforge.db.DatabaseConnection;
import arenaforge.ui.DbTask;
import arenaforge.ui.FormDialog;
import arenaforge.ui.Formulir;
import arenaforge.ui.Isian;
import arenaforge.ui.Pesan;
import arenaforge.ui.TeksBungkus;
import arenaforge.ui.Tombol;
import arenaforge.ui.icons.NavIcons;
import arenaforge.ui.icons.StatusIcons;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.Window;
import java.io.IOException;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Dialog pengaturan host, port, nama database, username, dan password MariaDB. */
public class DialogPengaturanDB extends FormDialog {
    private final JTextField tfHost = Isian.teksDenganIkon(18, "localhost / IP", NavIcons.database(14, Tema.TEKS_REDUP));
    private final JTextField tfPort = Isian.teks(8, "3306");
    private final JTextField tfDb = Isian.teks(18, "arenaforge");
    private final JTextField tfUser = Isian.teksDenganIkon(18, "root", NavIcons.user(14, Tema.TEKS_REDUP));
    private final Isian.PasswordInput pfPass = Isian.sandiModern(18, "Kata sandi (opsional)", NavIcons.lock(14, Tema.TEKS_REDUP));
    private final JLabel lblHasilTest = Tema.redup("Klik Uji Koneksi untuk memastikan MariaDB aktif.", Font.PLAIN, 12f);
    private boolean tersimpan;

    public DialogPengaturanDB(Window owner) {
        super(owner, "Pengaturan Koneksi MariaDB");
        tfHost.setText(DatabaseConfig.getHost());
        tfPort.setText(DatabaseConfig.getPort());
        tfDb.setText(DatabaseConfig.getDatabase());
        tfUser.setText(DatabaseConfig.getUser());
        pfPass.setText(DatabaseConfig.getPassword());

        lblHasilTest.setIcon(StatusIcons.clock(13, Tema.TEKS_REDUP));
        lblHasilTest.setIconTextGap(6);

        Formulir form = new Formulir()
                .tambah("Host", tfHost)
                .tambah("Port", tfPort)
                .tambah("Database", tfDb)
                .tambah("Username", tfUser)
                .tambah("Password", pfPass)
                .tambahLebar(lblHasilTest)
                .tambahLebar(new TeksBungkus(
                        "Pastikan database arenaforge sudah dibuat dan schema.sql + seed.sql telah diimpor ke MariaDB.",
                        12f, Tema.TEKS_GUGUR, 390));

        JPanel tengah = new JPanel(new BorderLayout());
        tengah.setOpaque(false);
        tengah.setBorder(Tema.padding(16, 22, 8, 22));
        tengah.add(form, BorderLayout.CENTER);

        Tombol btnTest = new Tombol("Uji Koneksi", Tombol.Jenis.SECONDARY, NavIcons.refresh(14, Tema.TEKS));
        Tombol btnSimpan = new Tombol("Simpan", Tombol.Jenis.PRIMARY, NavIcons.check(14, Tema.TEKS));
        Tombol btnBatal = new Tombol("Batal", Tombol.Jenis.GHOST);
        btnTest.addActionListener(e -> ujiKoneksi());
        btnSimpan.addActionListener(e -> simpan());
        btnBatal.addActionListener(e -> dispose());

        add(Tema.header("MariaDB JDBC", "Konfigurasi koneksi database ArenaForge"), BorderLayout.NORTH);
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

    private void ujiKoneksi() {
        terapkanInputKeConfig();
        lblHasilTest.setIcon(StatusIcons.clock(13, Tema.TEKS_REDUP));
        lblHasilTest.setText("Menguji koneksi ke MariaDB...");
        lblHasilTest.setForeground(Tema.TEKS_REDUP);
        DbTask.run(this, DatabaseConnection::testConnection, status -> {
            if (status.terhubung()) {
                lblHasilTest.setIcon(StatusIcons.checkCircle(14, Tema.TEKS));
                lblHasilTest.setText(status.pesan());
                lblHasilTest.setForeground(Tema.TEKS);
            } else {
                lblHasilTest.setIcon(StatusIcons.xCircle(14, Tema.MERAH));
                lblHasilTest.setText("Gagal terhubung ke server.");
                lblHasilTest.setForeground(Tema.MERAH);
                Pesan.peringatan(this, "Uji Koneksi Gagal", status.pesan());
            }
        });
    }

    private void simpan() {
        terapkanInputKeConfig();
        try {
            DatabaseConfig.saveToFile();
            tersimpan = true;
            dispose();
        } catch (IOException ex) {
            Pesan.peringatan(this, "Simpan Konfigurasi", "Gagal menyimpan db.properties: " + ex.getMessage());
        }
    }
}
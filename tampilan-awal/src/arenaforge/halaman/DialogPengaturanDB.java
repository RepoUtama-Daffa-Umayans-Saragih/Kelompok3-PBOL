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
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.Window;
import java.io.IOException;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** Dialog pengaturan host, port, nama database, username, dan password MariaDB. */
public class DialogPengaturanDB extends FormDialog {
    private final JTextField tfHost = Isian.teks(18);
    private final JTextField tfPort = Isian.teks(8);
    private final JTextField tfDb = Isian.teks(18);
    private final JTextField tfUser = Isian.teks(18);
    private final JPasswordField pfPass = Isian.sandi(18);
    private final JLabel lblHasilTest = Tema.redup("Klik Uji Koneksi untuk memastikan MariaDB aktif.", Font.PLAIN, 12f);
    private boolean tersimpan;

    public DialogPengaturanDB(Window owner) {
        super(owner, "Pengaturan Koneksi MariaDB");
        tfHost.setText(DatabaseConfig.getHost());
        tfPort.setText(DatabaseConfig.getPort());
        tfDb.setText(DatabaseConfig.getDatabase());
        tfUser.setText(DatabaseConfig.getUser());
        pfPass.setText(DatabaseConfig.getPassword());

        Formulir form = new Formulir()
                .tambah("Host", tfHost)
                .tambah("Port", tfPort)
                .tambah("Database", tfDb)
                .tambah("Username", tfUser)
                .tambah("Password", pfPass)
                .tambahLebar(lblHasilTest)
                .tambahLebar(new TeksBungkus(
                        "Pastikan database arenaforge sudah dibuat dan schema.sql + seed.sql telah diimpor ke MariaDB.",
                        12f, Tema.TEKS_GUGUR, 380));

        JPanel tengah = new JPanel(new BorderLayout());
        tengah.setOpaque(false);
        tengah.setBorder(Tema.padding(16, 22, 8, 22));
        tengah.add(form, BorderLayout.CENTER);

        Tombol btnTest = new Tombol("Uji Koneksi", Tombol.Jenis.KEDUA);
        Tombol btnSimpan = new Tombol("Simpan", Tombol.Jenis.UTAMA);
        Tombol btnBatal = new Tombol("Batal", Tombol.Jenis.KEDUA);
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
        lblHasilTest.setText("Menguji koneksi ke MariaDB...");
        lblHasilTest.setForeground(Tema.TEKS_REDUP);
        DbTask.run(this, DatabaseConnection::testConnection, status -> {
            lblHasilTest.setText(status.terhubung() ? status.pesan() : "Gagal terhubung.");
            lblHasilTest.setForeground(status.terhubung() ? Tema.TEKS : Tema.MERAH);
            if (!status.terhubung()) {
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

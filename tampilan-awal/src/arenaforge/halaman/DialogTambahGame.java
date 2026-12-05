package arenaforge.halaman;

import arenaforge.Tema;
import arenaforge.dao.GameDAO;
import arenaforge.model.GameProfile;
import arenaforge.model.TipePeserta;
import arenaforge.ui.ComboGelap;
import arenaforge.ui.DbTask;
import arenaforge.ui.FormDialog;
import arenaforge.ui.Formulir;
import arenaforge.ui.Isian;
import arenaforge.ui.Pesan;
import arenaforge.ui.StepperAngka;
import arenaforge.ui.Tombol;
import arenaforge.ui.icons.NavIcons;
import java.awt.BorderLayout;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Dialog Panitia untuk menambahkan master Game baru beserta daftar Role ke MariaDB. */
public class DialogTambahGame extends FormDialog {
    private final JTextField tfKode = Isian.teks(10);
    private final JTextField tfNama = Isian.teks(20);
    private final ComboGelap<TipePeserta> cbTipe = new ComboGelap<>(TipePeserta.values());
    private final StepperAngka stInti = StepperAngka.bilanganBulat(5, 1, 10);
    private final StepperAngka stCadangan = StepperAngka.bilanganBulat(2, 0, 5);
    private final JTextField tfBadge = Isian.teks(16);
    private final JTextField tfRoles = Isian.teks(24);
    private final JTextField tfDeskripsi = Isian.teks(24);

    private GameProfile hasil;

    public DialogTambahGame(Window owner) {
        super(owner, "Tambah Game Baru");
        tfBadge.setText("5v5 Tim");
        tfRoles.setText("EXP, Jungle, Mid, Gold, Roam");

        cbTipe.addActionListener(e -> {
            boolean solo = cbTipe.getSelectedItem() == TipePeserta.SOLO;
            stInti.setValue(solo ? 1 : 5);
            stCadangan.setValue(solo ? 0 : 2);
            stInti.setEnabled(!solo);
            stCadangan.setEnabled(!solo);
            tfBadge.setText(solo ? "1v1 Solo" : "5v5 Tim");
            if (solo) {
                tfRoles.setText("Pemain (Solo)");
            }
        });

        Formulir form = new Formulir()
                .tambah("Kode Game", tfKode)
                .tambah("Nama Game", tfNama)
                .tambah("Mode Peserta", cbTipe)
                .tambah("Pemain Inti", stInti)
                .tambah("Maks Cadangan", stCadangan)
                .tambah("Badge Mode", tfBadge)
                .tambah("Role (pisah koma)", tfRoles)
                .tambah("Deskripsi", tfDeskripsi);

        JPanel isi = new JPanel(new BorderLayout());
        isi.setOpaque(false);
        isi.setBorder(Tema.padding(16, 22, 8, 22));
        isi.add(form, BorderLayout.CENTER);

        Tombol btnSimpan = new Tombol("Simpan ke DB", Tombol.Jenis.PRIMARY, NavIcons.check(14, Tema.TEKS));
        Tombol btnBatal = new Tombol("Batal", Tombol.Jenis.GHOST);
        btnSimpan.addActionListener(e -> simpan());
        btnBatal.addActionListener(e -> dispose());

        add(Tema.header("Master Game", "Tambah cabang game e-sports baru"), BorderLayout.NORTH);
        add(isi, BorderLayout.CENTER);
        add(barisTombol(btnBatal, btnSimpan), BorderLayout.SOUTH);
        selesaiDisusun();
    }

    public GameProfile tampilkan() {
        setVisible(true);
        return hasil;
    }

    private void simpan() {
        String kode = tfKode.getText().trim().toUpperCase();
        String nama = tfNama.getText().trim();
        String badge = tfBadge.getText().trim();
        if (kode.isEmpty() || nama.isEmpty()) {
            Pesan.peringatan(this, "Validasi", "Kode dan Nama Game wajib diisi.");
            return;
        }
        List<String> roles = new ArrayList<>();
        for (String r : tfRoles.getText().split(",")) {
            if (!r.isBlank()) {
                roles.add(r.trim());
            }
        }
        if (roles.isEmpty()) {
            Pesan.peringatan(this, "Validasi", "Minimal satu role harus diisi.");
            return;
        }

        GameProfile gp = new GameProfile();
        gp.setKodeGame(kode);
        gp.setNamaGame(nama);
        gp.setTipePeserta((TipePeserta) cbTipe.getSelectedItem());
        gp.setJumlahInti(stInti.getIntValue());
        gp.setMaksCadangan(stCadangan.getIntValue());
        gp.setBadgeMode(badge.isEmpty() ? gp.deskripsiRoster() : badge);
        gp.setDeskripsi(tfDeskripsi.getText().trim());

        DbTask.run(this, () -> new GameDAO().insertGameWithRoles(gp, roles), saved -> {
            this.hasil = saved;
            dispose();
        });
    }
}

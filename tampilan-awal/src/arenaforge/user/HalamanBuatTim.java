package arenaforge.user;

import static arenaforge.user.PortalPlayer.jarak;
import static arenaforge.user.PortalPlayer.judulBagian;
import static arenaforge.user.PortalPlayer.kiri;

import arenaforge.DataSementara;
import arenaforge.Tema;
import arenaforge.model.Game;
import arenaforge.ui.ComboGelap;
import arenaforge.ui.Formulir;
import arenaforge.ui.Isian;
import arenaforge.ui.Kartu;
import arenaforge.ui.PanelGulir;
import arenaforge.ui.TeksBungkus;
import arenaforge.ui.Tombol;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import javax.swing.AbstractAction;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;

/**
 * Halaman buat tim, dibuka dari Ikut lomba setelah kode cocok.
 * Jumlah pemain inti dan cadangan mengikuti aturan pembuat lomba. Inti selalu wajib lengkap,
 * cadangan wajib hanya kalau pembuat lomba memilih "cadangan wajib".
 */
class HalamanBuatTim extends PanelGulir {
    private final Lomba lomba;
    private final String namaPlayer;
    private final Runnable bukaDashboard;
    private final List<String> daftarRole;

    private final JTextField tfNamaTim = Isian.teks(24);
    private final ComboGelap<String> cbRoleSaya;
    private final List<JTextField> nickInti = new ArrayList<>();
    private final List<ComboGelap<String>> roleInti = new ArrayList<>();
    private final List<JTextField> nickCadangan = new ArrayList<>();
    private final List<ComboGelap<String>> roleCadangan = new ArrayList<>();

    private final PanelGulir halaman;
    private final JPanel wadahForm = new JPanel();
    private final JPanel wadahPesan = new JPanel(new BorderLayout());

    HalamanBuatTim(Lomba lomba, String namaPlayer, Runnable kembali, Runnable bukaDashboard) {
        super(new BorderLayout());
        this.lomba = lomba;
        this.namaPlayer = namaPlayer;
        this.bukaDashboard = bukaDashboard;
        Game game = DataSementara.cariGame(lomba.game());
        this.daftarRole = game == null ? List.of("Pemain") : game.getRole();
        this.cbRoleSaya = new ComboGelap<>(daftarRole.toArray(new String[0]));

        halaman = PortalPlayer.halaman("Buat tim untuk " + lomba.nama(),
                lomba.game() + ", " + lomba.format() + ". Aturan tim dari penyelenggara: " + lomba.aturanRoster() + ".");
        add(halaman, BorderLayout.CENTER);

        Tombol btnKembali = new Tombol("Kembali ke Ikut lomba", Tombol.Jenis.KEDUA);
        btnKembali.addActionListener(e -> kembali.run());
        halaman.add(kiri(btnKembali), 0);
        halaman.add(jarak(18), 1);
        pasangEsc(kembali);

        wadahForm.setLayout(new BoxLayout(wadahForm, BoxLayout.Y_AXIS));
        wadahForm.setOpaque(false);
        wadahPesan.setOpaque(false);
        isiForm();

        halaman.add(jarak(24));
        halaman.add(kiri(wadahForm));
    }

    private void isiForm() {
        Formulir dasar = new Formulir()
                .tambah("Nama tim", tfNamaTim)
                .tambah("Role kamu (" + namaPlayer + ")", cbRoleSaya);
        dasar.setMaximumSize(new Dimension(560, dasar.getPreferredSize().height));
        wadahForm.add(kiri(dasar));

        // Kamu sendiri sudah mengisi satu slot inti
        if (lomba.inti() > 1) {
            wadahForm.add(jarak(22));
            wadahForm.add(judulBagian("Pemain inti (wajib)"));
            wadahForm.add(jarak(4));
            wadahForm.add(kiri(Tema.redup("Kamu terhitung sebagai pemain inti ke-1. Isi " + (lomba.inti() - 1)
                    + " pemain inti lainnya.")));
            wadahForm.add(jarak(6));
            wadahForm.add(kiri(barisAnggota("Inti", 2, lomba.inti(), nickInti, roleInti)));
        }
        if (lomba.cadangan() > 0) {
            wadahForm.add(jarak(22));
            wadahForm.add(judulBagian("Cadangan (" + (lomba.cadanganWajib() ? "wajib" : "boleh kosong") + ")"));
            wadahForm.add(jarak(4));
            wadahForm.add(kiri(Tema.redup(lomba.cadanganWajib()
                    ? "Penyelenggara mewajibkan " + lomba.cadangan() + " cadangan."
                    : "Boleh diisi 0 sampai " + lomba.cadangan() + " cadangan.")));
            wadahForm.add(jarak(6));
            wadahForm.add(kiri(barisAnggota("Cadangan", 1, lomba.cadangan(), nickCadangan, roleCadangan)));
        }

        Tombol btnDaftar = new Tombol("Daftarkan tim", Tombol.Jenis.UTAMA);
        btnDaftar.addActionListener(e -> daftarkan());
        tfNamaTim.addActionListener(e -> daftarkan());
        JPanel barisTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        barisTombol.setOpaque(false);
        barisTombol.add(btnDaftar);
        barisTombol.setMaximumSize(new Dimension(Integer.MAX_VALUE, barisTombol.getPreferredSize().height));

        wadahForm.add(jarak(22));
        wadahForm.add(kiri(barisTombol));
        wadahForm.add(jarak(8));
        wadahForm.add(kiri(wadahPesan));
    }

    /** Satu baris per pemain: label, kolom nickname, dan pilihan role. */
    private Formulir barisAnggota(String jenis, int nomorAwal, int nomorAkhir,
                                  List<JTextField> nick, List<ComboGelap<String>> role) {
        Formulir form = new Formulir();
        for (int nomor = nomorAwal; nomor <= nomorAkhir; nomor++) {
            JTextField tf = Isian.teks(16);
            tf.getAccessibleContext().setAccessibleName("Nickname " + jenis.toLowerCase(Locale.ROOT) + " ke-" + nomor);
            ComboGelap<String> cb = new ComboGelap<>(daftarRole.toArray(new String[0]));
            cb.getAccessibleContext().setAccessibleName("Role " + jenis.toLowerCase(Locale.ROOT) + " ke-" + nomor);
            tf.addActionListener(e -> daftarkan());
            nick.add(tf);
            role.add(cb);

            JPanel baris = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            baris.setOpaque(false);
            baris.add(tf);
            baris.add(Box.createHorizontalStrut(10));
            baris.add(cb);
            form.tambah(jenis + " " + nomor, baris);
        }
        form.setMaximumSize(new Dimension(560, form.getPreferredSize().height));
        return form;
    }

    private void daftarkan() {
        String namaTim = tfNamaTim.getText().trim();
        if (namaTim.isEmpty()) {
            galat("Nama tim wajib diisi.", tfNamaTim);
            return;
        }
        if (namaTim.length() < 3) {
            galat("Nama tim minimal 3 huruf.", tfNamaTim);
            return;
        }

        List<Anggota> roster = new ArrayList<>();
        roster.add(new Anggota(namaPlayer, (String) cbRoleSaya.getSelectedItem(), true));
        Set<String> dipakai = new HashSet<>();
        dipakai.add(namaPlayer.toLowerCase(Locale.ROOT));

        for (int i = 0; i < nickInti.size(); i++) {
            String nick = nickInti.get(i).getText().trim();
            if (nick.isEmpty()) {
                galat("Nickname pemain inti ke-" + (i + 2) + " wajib diisi.", nickInti.get(i));
                return;
            }
            if (!dipakai.add(nick.toLowerCase(Locale.ROOT))) {
                galat("Nickname " + nick + " dipakai lebih dari sekali. Setiap pemain harus berbeda.", nickInti.get(i));
                return;
            }
            roster.add(new Anggota(nick, (String) roleInti.get(i).getSelectedItem(), true));
        }
        for (int i = 0; i < nickCadangan.size(); i++) {
            String nick = nickCadangan.get(i).getText().trim();
            if (nick.isEmpty()) {
                if (lomba.cadanganWajib()) {
                    galat("Nickname cadangan ke-" + (i + 1) + " wajib diisi, karena lomba ini mewajibkan cadangan.",
                            nickCadangan.get(i));
                    return;
                }
                continue;
            }
            if (!dipakai.add(nick.toLowerCase(Locale.ROOT))) {
                galat("Nickname " + nick + " dipakai lebih dari sekali. Setiap pemain harus berbeda.", nickCadangan.get(i));
                return;
            }
            roster.add(new Anggota(nick, (String) roleCadangan.get(i).getSelectedItem(), false));
        }

        String gagal = DataPortal.daftarkanTim(lomba, namaTim, (String) cbRoleSaya.getSelectedItem(), roster);
        if (gagal != null) {
            galat(gagal, null);
            return;
        }
        tampilkanBerhasil(namaTim, roster.size());
    }

    private void tampilkanBerhasil(String namaTim, int jumlahPemain) {
        JPanel isi = new JPanel();
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setOpaque(false);
        isi.add(kiri(Tema.redup("Tim terdaftar", Font.BOLD, 12f)));
        isi.add(jarak(4));
        isi.add(kiri(Tema.label(namaTim, Font.BOLD, 20f)));
        isi.add(jarak(4));
        isi.add(kiri(Tema.label(jumlahPemain + " pemain terdaftar di " + lomba.nama() + ".", Font.PLAIN, 13f)));
        isi.add(jarak(4));
        isi.add(kiri(new TeksBungkus("Jadwal pertandingan menyusul dari penyelenggara. Lombanya sudah muncul di Dashboard.",
                13f, Tema.TEKS_REDUP, 500)));
        isi.add(jarak(14));
        Tombol btnDashboard = new Tombol("Lihat di Dashboard", Tombol.Jenis.UTAMA);
        btnDashboard.addActionListener(e -> bukaDashboard.run());
        isi.add(kiri(btnDashboard));

        Kartu panel = new Kartu(new BorderLayout()).warna(Tema.PERMUKAAN, Tema.MARUN);
        panel.add(isi, BorderLayout.CENTER);
        panel.setMaximumSize(new Dimension(560, Integer.MAX_VALUE));

        wadahForm.removeAll();
        wadahForm.add(kiri(panel));
        wadahForm.revalidate();
        wadahForm.repaint();
        btnDashboard.requestFocusInWindow();
    }

    /** Tampilkan pesan kesalahan di bawah tombol dan pindahkan fokus ke isian yang bermasalah. */
    private void galat(String teks, JComponent isian) {
        wadahPesan.removeAll();
        wadahPesan.add(new TeksBungkus(teks, 13f, Tema.MERAH), BorderLayout.CENTER);
        wadahPesan.revalidate();
        wadahPesan.repaint();
        if (isian != null) {
            isian.requestFocusInWindow();
        }
    }

    /** Tombol Esc kembali ke halaman Ikut lomba. */
    private void pasangEsc(Runnable kembali) {
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "kembali");
        getActionMap().put("kembali", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                kembali.run();
            }
        });
    }
}

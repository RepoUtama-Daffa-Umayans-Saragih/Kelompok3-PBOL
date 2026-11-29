package arenaforge.user;

import static arenaforge.user.PortalPlayer.bannerLaga;
import static arenaforge.user.PortalPlayer.jalur;
import static arenaforge.user.PortalPlayer.jarak;
import static arenaforge.user.PortalPlayer.judulBagian;
import static arenaforge.user.PortalPlayer.kiri;
import static arenaforge.user.PortalPlayer.kosong;
import static arenaforge.user.PortalPlayer.lencanaStatus;
import static arenaforge.user.PortalPlayer.namaFase;

import arenaforge.Tema;
import arenaforge.ui.Formulir;
import arenaforge.ui.JalurTurnamen;
import arenaforge.ui.Kartu;
import arenaforge.ui.PanelGulir;
import arenaforge.ui.TabelData;
import arenaforge.ui.TeksBungkus;
import arenaforge.ui.Tombol;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.AbstractAction;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;

/**
 * Detail satu lomba untuk player, dibuka dari Dashboard: tab Jadwal &amp; Bracket, Klasemen, dan Status Tim.
 * Tombol "Kembali ke Dashboard" atau tombol Esc kembali ke Dashboard.
 */
class DetailLomba extends PanelGulir {
    private static final String TAB_JADWAL = "Jadwal & Bracket";
    private static final String TAB_KLASEMEN = "Klasemen";
    private static final String TAB_STATUS = "Status Tim";

    private final Turnamen turnamen;
    private final String namaPlayer;
    private final Map<String, Tombol> tab = new LinkedHashMap<>();
    private final JPanel isiTab = new JPanel(new BorderLayout());

    DetailLomba(Turnamen turnamen, String namaPlayer, Runnable kembali) {
        super(new BorderLayout());
        this.turnamen = turnamen;
        this.namaPlayer = namaPlayer;

        PanelGulir halaman = new PanelGulir(null);
        halaman.setLayout(new BoxLayout(halaman, BoxLayout.Y_AXIS));
        halaman.setBackground(Tema.HITAM);
        halaman.setBorder(Tema.padding(20, 32, 36, 32));
        add(halaman, BorderLayout.CENTER);

        Tombol btnKembali = new Tombol("Kembali ke Dashboard", Tombol.Jenis.KEDUA);
        btnKembali.addActionListener(e -> kembali.run());

        // Judul lomba dan lencana status sejajar di tengah secara vertikal
        JPanel barisJudul = new JPanel();
        barisJudul.setLayout(new BoxLayout(barisJudul, BoxLayout.X_AXIS));
        barisJudul.setOpaque(false);
        JLabel judul = Tema.label(turnamen.getNama(), Font.BOLD, 26f);
        judul.setAlignmentY(0.5f);
        JComponent lencana = lencanaStatus(turnamen.statusTim());
        lencana.setAlignmentY(0.5f);
        barisJudul.add(judul);
        barisJudul.add(Box.createHorizontalStrut(14));
        barisJudul.add(lencana);
        barisJudul.setMaximumSize(new Dimension(Integer.MAX_VALUE, barisJudul.getPreferredSize().height));

        JalurTurnamen jalur = jalur(turnamen);
        jalur.setMaximumSize(new Dimension(560, 34));

        halaman.add(kiri(btnKembali));
        halaman.add(jarak(18));
        halaman.add(kiri(barisJudul));
        halaman.add(jarak(6));
        halaman.add(kiri(new TeksBungkus(turnamen.getGame() + ", " + turnamen.getTimSaya() + ", kamu sebagai "
                + turnamen.getRoleSaya() + ". Format: " + turnamen.getFormat() + ".", 13f, Tema.TEKS_REDUP, 720)));
        halaman.add(jarak(14));
        halaman.add(jalur);
        halaman.add(jarak(22));
        halaman.add(kiri(buatBarisTab()));
        halaman.add(kiri(garis()));
        halaman.add(jarak(22));
        isiTab.setOpaque(false);
        halaman.add(kiri(isiTab));

        pasangEsc(kembali);
        bukaTab(TAB_JADWAL);
    }

    // ---------------- Tab ----------------

    private JPanel buatBarisTab() {
        JPanel baris = new JPanel();
        baris.setLayout(new BoxLayout(baris, BoxLayout.X_AXIS));
        baris.setOpaque(false);
        for (String nama : List.of(TAB_JADWAL, TAB_KLASEMEN, TAB_STATUS)) {
            Tombol t = new Tombol(nama, Tombol.Jenis.MENU) {
                @Override
                public Dimension getMaximumSize() {
                    return getPreferredSize();
                }
            };
            t.addActionListener(e -> bukaTab(nama));
            tab.put(nama, t);
            baris.add(t);
            baris.add(Box.createHorizontalStrut(6));
        }
        baris.setMaximumSize(new Dimension(Integer.MAX_VALUE, baris.getPreferredSize().height));
        return baris;
    }

    private void bukaTab(String nama) {
        tab.forEach((judul, tombol) -> tombol.setAktif(judul.equals(nama)));
        isiTab.removeAll();
        isiTab.add(switch (nama) {
            case TAB_KLASEMEN -> tabKlasemen();
            case TAB_STATUS -> tabStatus();
            default -> tabJadwal();
        }, BorderLayout.NORTH);
        isiTab.revalidate();
        isiTab.repaint();
    }

    // ---------------- Tab Jadwal & Bracket ----------------

    private JPanel tabJadwal() {
        JPanel isi = kolom();
        Laga berikut = turnamen.lagaBerikutnya();
        isi.add(berikut != null
                ? bannerLaga(berikut, "Laga berikutnya", namaFase(berikut))
                : kosong("Belum ada laga berikutnya untuk timmu.", "Jadwal muncul setelah penyelenggara menyusunnya."));

        // Pilihan "Laga timku" / "Semua laga"
        JPanel daftar = kolom();
        Tombol timku = tombolSegmen("Laga timku");
        Tombol semua = tombolSegmen("Semua laga");
        timku.addActionListener(e -> isiJadwal(daftar, true, timku, semua));
        semua.addActionListener(e -> isiJadwal(daftar, false, timku, semua));

        JPanel kepala = new JPanel(new BorderLayout());
        kepala.setOpaque(false);
        kepala.add(Tema.label("Jadwal", Font.BOLD, 17f), BorderLayout.WEST);
        JPanel segmen = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        segmen.setOpaque(false);
        segmen.add(timku);
        segmen.add(semua);
        kepala.add(segmen, BorderLayout.EAST);
        kepala.setMaximumSize(new Dimension(Integer.MAX_VALUE, kepala.getPreferredSize().height));

        isi.add(jarak(28));
        isi.add(kiri(kepala));
        isi.add(jarak(8));
        isi.add(kiri(daftar));
        isiJadwal(daftar, true, timku, semua);

        isi.add(jarak(28));
        isi.add(judulBagian("Bracket"));
        if (turnamen.getFormatLomba().equals(Lomba.LIGA)) {
            isi.add(jarak(8));
            isi.add(kosong("Lomba ini memakai format liga, jadi tidak ada bracket.",
                    "Juara ditentukan dari klasemen akhir. Lihat tab Klasemen."));
        } else if (turnamen.faseKnockout().isEmpty()) {
            isi.add(jarak(8));
            isi.add(kosong("Bagan knockout belum dibuat.", turnamen.getFormatLomba().equals(Lomba.KNOCKOUT)
                    ? "Bagan muncul setelah penyelenggara mengundi peserta."
                    : "Bagan muncul setelah fase grup selesai."));
        } else {
            isi.add(jarak(4));
            isi.add(kiri(Tema.redup("Bingkai merah menandai laga timmu. Garis merah tebal adalah jalur kemenangan timmu.")));
            isi.add(jarak(10));
            isi.add(kiri(new BaganPortal(turnamen)));
        }
        return isi;
    }

    private static Tombol tombolSegmen(String teks) {
        return new Tombol(teks, Tombol.Jenis.MENU) {
            @Override
            public Dimension getMaximumSize() {
                return getPreferredSize();
            }
        };
    }

    private void isiJadwal(JPanel daftar, boolean hanyaTimku, Tombol timku, Tombol semua) {
        timku.setAktif(hanyaTimku);
        semua.setAktif(!hanyaTimku);
        daftar.removeAll();
        String tim = turnamen.getTimSaya();
        Laga berikut = turnamen.lagaBerikutnya();

        List<Laga> urutan = new ArrayList<>();
        for (String grup : turnamen.getNamaGrup()) {
            urutan.addAll(turnamen.lagaGrup(grup));
        }
        for (String fase : turnamen.faseKnockout()) {
            urutan.addAll(turnamen.lagaFase(fase));
        }

        String bagianSebelumnya = null;
        for (Laga laga : urutan) {
            if (hanyaTimku && !laga.melibatkan(tim)) {
                continue;
            }
            String bagian = namaFase(laga);
            if (!bagian.equals(bagianSebelumnya)) {
                daftar.add(jarak(bagianSebelumnya == null ? 0 : 12));
                daftar.add(kiri(Tema.redup(bagian, Font.BOLD, 12f)));
                daftar.add(jarak(6));
                bagianSebelumnya = bagian;
            }
            daftar.add(barisLaga(laga, laga == berikut, !hanyaTimku && laga.melibatkan(tim)));
            daftar.add(jarak(6));
        }
        if (urutan.isEmpty()) {
            daftar.add(kosong("Jadwal belum disusun.", "Pertandingan muncul di sini setelah penyelenggara menyusun jadwal."));
        } else if (bagianSebelumnya == null) {
            daftar.add(kosong("Belum ada laga untuk timmu di lomba ini.",
                    "Pilih \"Semua laga\" untuk melihat jadwal tim lain."));
        }
        daftar.revalidate();
        daftar.repaint();
    }

    private Kartu barisLaga(Laga laga, boolean berikutnya, boolean tandaiTimku) {
        JPanel tengah = new JPanel();
        tengah.setLayout(new BoxLayout(tengah, BoxLayout.X_AXIS));
        tengah.setOpaque(false);
        tengah.add(lebar(Tema.redup(PortalPlayer.WAKTU_PENDEK.format(laga.waktu())), 140, SwingConstants.LEFT));
        tengah.add(lebar(namaTim(laga, laga.timA()), 170, SwingConstants.RIGHT));
        tengah.add(lebar(laga.selesai()
                ? Tema.label(laga.skorA() + " - " + laga.skorB(), Font.BOLD, 15f)
                : Tema.redup("vs"), 64, SwingConstants.CENTER));
        tengah.add(lebar(namaTim(laga, laga.timB()), 170, SwingConstants.LEFT));

        JLabel status = berikutnya ? Tema.label("Berikutnya", Font.BOLD, 12f)
                : Tema.redup(laga.selesai() ? "Selesai" : "Belum main");
        if (berikutnya) {
            status.setForeground(Tema.MERAH);
        }

        Kartu baris = new Kartu(new BorderLayout(12, 0))
                .warna(tandaiTimku ? Tema.PERMUKAAN_TERANG : Tema.PERMUKAAN, tandaiTimku ? Tema.MERAH : null)
                .lengkung(12);
        baris.setBorder(Tema.padding(10, 16, 10, 16));
        baris.add(tengah, BorderLayout.CENTER);
        baris.add(status, BorderLayout.EAST);
        baris.setMaximumSize(new Dimension(Integer.MAX_VALUE, baris.getPreferredSize().height));
        return kiri(baris);
    }

    /** Nama tim: tebal kalau menang, redup kalau kalah, miring kalau belum ditentukan. */
    private JLabel namaTim(Laga laga, String tim) {
        if (!turnamen.isTimTerdaftar(tim)) {
            JLabel l = Tema.label(tim, Font.ITALIC, 13f);
            l.setForeground(Tema.TEKS_TBD);
            return l;
        }
        String pemenang = laga.pemenang();
        if (tim.equals(pemenang)) {
            return Tema.label(tim, Font.BOLD, 13f);
        }
        return pemenang != null ? Tema.redup(tim) : Tema.label(tim, Font.PLAIN, 13f);
    }

    // ---------------- Tab Klasemen ----------------

    private JPanel tabKlasemen() {
        JPanel isi = kolom();
        List<String> grup = new ArrayList<>(turnamen.getNamaGrup());
        if (grup.isEmpty()) {
            isi.add(kosong("Klasemen belum ada.", "Klasemen muncul setelah penyelenggara menyusun jadwal."));
            return isi;
        }
        // Grup timmu ditaruh paling depan karena paling sering dicek
        String grupSaya = turnamen.grupDari(turnamen.getTimSaya());
        if (grupSaya != null) {
            Collections.swap(grup, 0, grup.indexOf(grupSaya));
            Collections.sort(grup.subList(1, grup.size()));
        }

        List<String> knockout = turnamen.faseKnockout();
        String faseLanjut = knockout.isEmpty() ? "babak berikutnya" : knockout.get(0);
        isi.add(kiri(new TeksBungkus("Menang 3 poin, seri 1 poin. Urutan memakai poin, lalu selisih skor (+/-). "
                + turnamen.getLolosPerGrup() + " tim teratas tiap grup lolos ke " + faseLanjut
                + ". M = menang, S = seri, K = kalah. Baris tebal adalah timmu.", 13f, Tema.TEKS_REDUP, 720)));

        for (String g : grup) {
            isi.add(jarak(16));
            isi.add(kartuKlasemen(g, g.equals(grupSaya)));
        }
        return isi;
    }

    private Kartu kartuKlasemen(String grup, boolean grupSaya) {
        List<BarisKlasemen> klasemen = turnamen.klasemen(grup);
        boolean grupSelesai = turnamen.lagaGrup(grup).stream().allMatch(Laga::selesai)
                && !turnamen.lagaGrup(grup).isEmpty();

        TabelData tabel = new TabelData("#", "Tim", "Main", "M", "S", "K", "+/-", "Poin", "Keterangan")
                .ratakanTengah(0, 2, 3, 4, 5, 6, 7).lebarKolom(0, 36).lebarKolom(1, 190).lebarKolom(8, 110);
        int barisSaya = -1;
        for (int i = 0; i < klasemen.size(); i++) {
            BarisKlasemen b = klasemen.get(i);
            boolean zonaLolos = i < turnamen.getLolosPerGrup();
            String ket = zonaLolos ? (grupSelesai ? "Lolos" : "Zona lolos") : (grupSelesai ? "Tersingkir" : "");
            tabel.tambah(i + 1, b.getTim(), b.getMain(), b.getMenang(), b.getSeri(), b.getKalah(),
                    b.getSelisih() > 0 ? "+" + b.getSelisih() : String.valueOf(b.getSelisih()), b.getPoin(), ket);
            if (b.getTim().equals(turnamen.getTimSaya())) {
                barisSaya = i;
            }
        }
        int sorot = barisSaya;
        tabel.setSorot(baris -> baris == sorot);

        Kartu kartu = new Kartu(new BorderLayout(0, 10)).warna(Tema.PERMUKAAN, grupSaya ? Tema.MERAH : Tema.GARIS);
        kartu.setBorder(Tema.padding(14, 16, 14, 16));
        kartu.add(Tema.label(grupSaya ? grup + " (grup timmu)" : grup, Font.BOLD, 15f), BorderLayout.NORTH);
        kartu.add(tabelPas(tabel), BorderLayout.CENTER);
        kartu.setMaximumSize(new Dimension(760, kartu.getPreferredSize().height));
        return kiri(kartu);
    }

    // ---------------- Tab Status Tim ----------------

    private JPanel tabStatus() {
        JPanel isi = kolom();
        String tim = turnamen.getTimSaya();
        List<String> performa = turnamen.performaTim();
        BarisKlasemen posisi = turnamen.barisKlasemen(tim);
        Laga berikut = turnamen.lagaBerikutnya();

        Formulir fakta = new Formulir()
                .tambah("Status", nilai(turnamen.statusTim()))
                .tambah("Posisi grup", nilai(posisi == null ? "Belum masuk grup"
                        : posisi.getMain() == 0 ? turnamen.grupDari(tim) + ", belum main"
                        : "Peringkat " + turnamen.peringkat(tim) + " di " + turnamen.grupDari(tim) + ", "
                                + posisi.getPoin() + " poin dari " + posisi.getMain() + " laga"))
                .tambah("Rekor semua fase", nilai(hitung(performa, "M") + " menang, " + hitung(performa, "S")
                        + " seri, " + hitung(performa, "K") + " kalah"))
                .tambah("Laga berikutnya", nilai(berikut == null ? "Belum ada jadwal"
                        : "vs " + berikut.lawan(tim) + ", " + namaFase(berikut) + ", "
                                + PortalPlayer.WAKTU_PENDEK.format(berikut.waktu())));
        fakta.setMaximumSize(new Dimension(720, fakta.getPreferredSize().height));

        isi.add(kiri(Tema.label(tim, Font.BOLD, 24f)));
        isi.add(jarak(4));
        isi.add(kiri(Tema.redup(turnamen.getNama() + ", " + turnamen.getGame())));
        isi.add(jarak(10));
        isi.add(kiri(fakta));

        isi.add(jarak(26));
        isi.add(judulBagian("Performa"));
        isi.add(jarak(8));
        if (performa.isEmpty()) {
            isi.add(kiri(Tema.redup("Timmu belum memainkan laga.")));
        } else {
            JPanel chip = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            chip.setOpaque(false);
            for (int i = 0; i < performa.size(); i++) {
                if (i > 0) {
                    chip.add(Box.createHorizontalStrut(6));
                }
                chip.add(chipHasil(performa.get(i)));
            }
            chip.setMaximumSize(new Dimension(Integer.MAX_VALUE, chip.getPreferredSize().height));
            isi.add(kiri(chip));
        }
        isi.add(jarak(8));
        isi.add(kiri(Tema.redup("Urut dari laga pertama. M = menang, S = seri, K = kalah.")));

        isi.add(jarak(26));
        isi.add(judulBagian("Roster"));
        isi.add(jarak(10));
        if (turnamen.getRoster().isEmpty()) {
            isi.add(kosong("Roster belum diisi.", "Kapten tim melengkapi roster saat mendaftarkan tim."));
        } else {
            TabelData roster = new TabelData("Nickname", "Role", "Inti / cadangan")
                    .lebarKolom(0, 200).lebarKolom(1, 150).lebarKolom(2, 130);
            int barisSaya = -1;
            for (int i = 0; i < turnamen.getRoster().size(); i++) {
                Anggota a = turnamen.getRoster().get(i);
                boolean kamu = a.nickname().equals(namaPlayer);
                roster.tambah(a.nickname() + (kamu ? " (kamu)" : ""), a.role(), a.inti() ? "Inti" : "Cadangan");
                if (kamu) {
                    barisSaya = i;
                }
            }
            int sorot = barisSaya;
            roster.setSorot(baris -> baris == sorot);
            JPanel tabel = tabelPas(roster);
            tabel.setMaximumSize(new Dimension(520, tabel.getPreferredSize().height));
            isi.add(kiri(tabel));
        }
        return isi;
    }

    private static JLabel nilai(String teks) {
        return Tema.label(teks, Font.BOLD, 13f);
    }

    /** Kotak kecil M / S / K. Huruf tetap tertulis, jadi tidak bergantung pada warna saja. */
    private static JLabel chipHasil(String hasil) {
        JLabel chip = Tema.label(hasil, Font.BOLD, 13f);
        chip.setHorizontalAlignment(SwingConstants.CENTER);
        chip.setOpaque(true);
        Color latar = switch (hasil) {
            case "M" -> Tema.MERAH_TUA;
            case "S" -> Tema.MARUN;
            default -> Tema.ABU;
        };
        chip.setBackground(latar);
        if (hasil.equals("K")) {
            chip.setForeground(Tema.TEKS_REDUP);
        }
        chip.setToolTipText(hasil.equals("M") ? "Menang" : hasil.equals("S") ? "Seri" : "Kalah");
        chip.setPreferredSize(new Dimension(32, 32));
        return chip;
    }

    // ---------------- Bantuan ----------------

    private static JPanel kolom() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        return p;
    }

    private static JComponent garis() {
        JPanel garis = new JPanel();
        garis.setBackground(Tema.GARIS);
        garis.setPreferredSize(new Dimension(10, 1));
        garis.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return garis;
    }

    private static JLabel lebar(JLabel label, int lebar, int rata) {
        Dimension d = new Dimension(lebar, label.getPreferredSize().height);
        label.setPreferredSize(d);
        label.setMinimumSize(d);
        label.setMaximumSize(d);
        label.setHorizontalAlignment(rata);
        return label;
    }

    /** Tabel dengan kepalanya, tanpa scroll sendiri, tingginya pas dengan jumlah baris. */
    private static JPanel tabelPas(TabelData tabel) {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(super.getPreferredSize().width,
                        tabel.getTableHeader().getPreferredSize().height + tabel.getRowCount() * tabel.getRowHeight());
            }
        };
        panel.setOpaque(false);
        panel.add(tabel.getTableHeader(), BorderLayout.NORTH);
        panel.add(tabel, BorderLayout.CENTER);
        return panel;
    }

    private static long hitung(List<String> performa, String hasil) {
        return performa.stream().filter(hasil::equals).count();
    }

    /** Tombol Esc kembali ke Dashboard. */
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

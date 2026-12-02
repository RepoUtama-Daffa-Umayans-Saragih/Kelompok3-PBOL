package arenaforge.halaman;

import arenaforge.Tema;
import arenaforge.ui.Kartu;
import arenaforge.ui.TabelData;
import arenaforge.ui.Tombol;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.JComponent;
import javax.swing.JPanel;

/** Utilitas layout dan komponen bersama untuk semua halaman ArenaForge. */
public final class Kerangka {
    public static final DateTimeFormatter WAKTU = DateTimeFormatter.ofPattern("EEE d MMM, HH.mm", Locale.forLanguageTag("id-ID"));

    private Kerangka() {
    }

    public static JPanel halaman() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setBackground(Tema.HITAM);
        p.setBorder(Tema.padding(22, 26, 22, 26));
        return p;
    }

    public static JPanel kepala(String judul, String penjelasan, JComponent aksi) {
        JPanel kepala = new JPanel(new BorderLayout(16, 0));
        kepala.setOpaque(false);
        kepala.add(Tema.kepalaHalaman(judul, penjelasan), BorderLayout.CENTER);
        if (aksi != null) {
            JPanel wadah = new JPanel(new BorderLayout());
            wadah.setOpaque(false);
            wadah.add(aksi, BorderLayout.NORTH);
            kepala.add(wadah, BorderLayout.EAST);
        }
        return kepala;
    }

    public static JPanel barisTombol(Tombol... tombol) {
        JPanel baris = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        baris.setOpaque(false);
        for (Tombol t : tombol) {
            if (t != null) {
                baris.add(t);
            }
        }
        return baris;
    }

    public static Kartu kartu(String judul, JComponent isi) {
        Kartu kartu = new Kartu(new BorderLayout(0, 10));
        kartu.setBorder(Tema.padding(14, 16, 14, 16));
        if (judul != null) {
            kartu.add(Tema.label(judul, Font.BOLD, 15f), BorderLayout.NORTH);
        }
        kartu.add(isi, BorderLayout.CENTER);
        return kartu;
    }

    public static JPanel tabelPas(TabelData tabel) {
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
}

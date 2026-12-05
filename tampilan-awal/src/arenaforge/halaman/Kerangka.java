package arenaforge.halaman;

import arenaforge.Tema;
import arenaforge.ui.Kartu;
import arenaforge.ui.ResponsiveHeaderPanel;
import arenaforge.ui.TabelData;
import arenaforge.ui.Tombol;
import arenaforge.ui.WrapLayout;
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
        JPanel p = new JPanel(new BorderLayout(0, 18));
        p.setBackground(Tema.HITAM);
        p.setBorder(Tema.padding(24, 28, 24, 28));
        return p;
    }

    public static JPanel kepala(String judul, String penjelasan, JComponent aksi) {
        JPanel kiri = Tema.kepalaHalaman(judul, penjelasan);
        if (aksi == null) {
            return kiri;
        }
        return new ResponsiveHeaderPanel(kiri, aksi, 16, 8, 280);
    }

    public static JPanel barisTombol(Tombol... tombol) {
        JPanel baris = WrapLayout.panel(FlowLayout.RIGHT, 8, 4);
        for (Tombol t : tombol) {
            if (t != null) {
                baris.add(t);
            }
        }
        return baris;
    }

    public static Kartu kartu(String judul, JComponent isi) {
        Kartu kartu = new Kartu(new BorderLayout(0, 12))
                .warna(Tema.SURFACE_1, Tema.BORDER_HALUS)
                .lengkung(12);
        kartu.setBorder(Tema.padding(16, 18, 16, 18));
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
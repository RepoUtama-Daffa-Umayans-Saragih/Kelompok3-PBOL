package arenaforge.ui;

import arenaforge.Tema;
import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Tampilan Empty State terpusat saat daftar data kosong, dilengkapi ikon vektor dan tombol aksi opsional. */
public class EmptyStatePanel extends JPanel {

    public EmptyStatePanel(String judul, String keterangan, String labelTombol, Runnable aksi) {
        super(new GridBagLayout());
        setOpaque(false);

        Kartu card = new Kartu(null);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(Tema.padding(28, 36, 28, 36));
        card.warna(Tema.KARTU_NORMAL, Tema.BORDER_NORMAL);

        JComponent ikon = new JComponent() {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(48, 48);
            }

            @Override
            public Dimension getMaximumSize() {
                return getPreferredSize();
            }

            @Override
            protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                Tema.enableAA(g);
                g.setColor(Tema.KARTU_HOVER);
                g.fillOval(2, 2, 44, 44);
                g.setColor(Tema.CRIMSON);
                g.setStroke(new BasicStroke(2f));
                g.drawOval(2, 2, 44, 44);
                g.setColor(Tema.MERAH);
                g.drawLine(16, 24, 32, 24);
                g.drawLine(24, 16, 24, 32);
                g.dispose();
            }
        };
        ikon.setAlignmentX(CENTER_ALIGNMENT);

        JLabel lblJudul = Tema.label(judul, Font.BOLD, 17f);
        lblJudul.setAlignmentX(CENTER_ALIGNMENT);
        TeksBungkus txtKet = new TeksBungkus(keterangan, 13f, Tema.TEKS_REDUP, 400);
        txtKet.setAlignmentX(CENTER_ALIGNMENT);

        card.add(ikon);
        card.add(Box.createVerticalStrut(12));
        card.add(lblJudul);
        card.add(Box.createVerticalStrut(6));
        card.add(txtKet);

        if (labelTombol != null && aksi != null) {
            Tombol btn = new Tombol(labelTombol, Tombol.Jenis.UTAMA);
            btn.setAlignmentX(CENTER_ALIGNMENT);
            btn.addActionListener(e -> aksi.run());
            card.add(Box.createVerticalStrut(16));
            card.add(btn);
        }
        add(card);
    }
}

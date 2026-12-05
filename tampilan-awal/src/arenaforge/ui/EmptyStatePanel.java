package arenaforge.ui;

import arenaforge.Tema;
import arenaforge.ui.icons.NavIcons;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RadialGradientPaint;
import java.awt.geom.Point2D;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Tampilan Empty State modern dengan emblem vektor geometris dan radial glow halus. */
public class EmptyStatePanel extends JPanel {

    public EmptyStatePanel(String judul, String keterangan, String labelTombol, Runnable aksi) {
        this(judul, keterangan, labelTombol, aksi, NavIcons.shield(24, Tema.MERAH));
    }

    public EmptyStatePanel(String judul, String keterangan, String labelTombol, Runnable aksi, Icon icon) {
        super(new GridBagLayout());
        setOpaque(false);

        Kartu card = new Kartu(null);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(Tema.padding(24, 30, 24, 30));
        card.warna(Tema.SURFACE_1, Tema.BORDER_HALUS);

        JComponent badge = new JComponent() {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(58, 58);
            }

            @Override
            public Dimension getMaximumSize() {
                return getPreferredSize();
            }

            @Override
            protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                try {
                    Tema.enableAA(g);
                    int w = getWidth();
                    int h = getHeight();
                    RadialGradientPaint glow = new RadialGradientPaint(
                            new Point2D.Float(w / 2f, h / 2f), w * 0.5f,
                            new float[] {0f, 1f},
                            new Color[] {Tema.alpha(Tema.CRIMSON, 0.30f), Tema.alpha(Tema.HITAM, 0f)});
                    g.setPaint(glow);
                    g.fillOval(0, 0, w, h);

                    g.setColor(Tema.alpha(Tema.MARUN, 0.32f));
                    g.fillOval(5, 5, w - 10, h - 10);
                    g.setColor(Tema.alpha(Tema.CRIMSON, 0.75f));
                    g.setStroke(new BasicStroke(1.3f));
                    g.drawOval(5, 5, w - 10, h - 10);

                    if (icon != null) {
                        icon.paintIcon(this, g, (w - icon.getIconWidth()) / 2, (h - icon.getIconHeight()) / 2);
                    }
                } finally {
                    g.dispose();
                }
            }
        };
        badge.setAlignmentX(CENTER_ALIGNMENT);

        EllipsisLabel lblJudul = EllipsisLabel.bold(judul, 17f);
        lblJudul.setHorizontalAlignment(SwingConstants.CENTER);
        lblJudul.setAlignmentX(CENTER_ALIGNMENT);
        TeksBungkus txtKet = new TeksBungkus(keterangan, 13f, Tema.TEKS_REDUP, 410);
        txtKet.setAlignmentX(CENTER_ALIGNMENT);

        card.add(badge);
        card.add(Box.createVerticalStrut(14));
        card.add(lblJudul);
        card.add(Box.createVerticalStrut(6));
        card.add(txtKet);

        if (labelTombol != null && aksi != null) {
            Tombol btn = new Tombol(labelTombol, Tombol.Jenis.PRIMARY, NavIcons.plus(14));
            btn.addActionListener(e -> aksi.run());
            JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
            btnWrap.setOpaque(false);
            btnWrap.setAlignmentX(CENTER_ALIGNMENT);
            btnWrap.add(btn);
            btnWrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, btn.getPreferredSize().height + 8));
            card.add(Box.createVerticalStrut(18));
            card.add(btnWrap);
        }
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 12, 8, 12);
        add(card, gbc);
    }
}

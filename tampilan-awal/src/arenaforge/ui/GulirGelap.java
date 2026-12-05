package arenaforge.ui;

import arenaforge.Tema;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.plaf.basic.BasicScrollBarUI;

/** JScrollPane bertema gelap modern: scrollbar ramping 7px dengan thumb pill marun -> crimson. */
public final class GulirGelap {
    private GulirGelap() {
    }

    public static JScrollPane bungkus(Component isi) {
        JScrollPane gulir = new JScrollPane(isi);
        gulir.setBorder(BorderFactory.createEmptyBorder());
        gulir.setOpaque(false);
        gulir.getViewport().setBackground(Tema.HITAM);
        gulir.setBackground(Tema.HITAM);
        gulir.getVerticalScrollBar().setUI(new UiScrollbar());
        gulir.getHorizontalScrollBar().setUI(new UiScrollbar());
        gulir.getVerticalScrollBar().setOpaque(false);
        gulir.getHorizontalScrollBar().setOpaque(false);
        gulir.getVerticalScrollBar().setPreferredSize(new Dimension(7, 0));
        gulir.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 7));
        gulir.getVerticalScrollBar().setUnitIncrement(20);
        gulir.getHorizontalScrollBar().setUnitIncrement(20);
        return gulir;
    }

    private static final class UiScrollbar extends BasicScrollBarUI {
        @Override
        protected JButton createDecreaseButton(int orientation) {
            return tombolKosong();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return tombolKosong();
        }

        private static JButton tombolKosong() {
            JButton tombol = new JButton();
            tombol.setPreferredSize(new Dimension(0, 0));
            tombol.setBorder(null);
            return tombol;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, java.awt.Rectangle batas) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setColor(Tema.HITAM);
                g2.fillRect(batas.x, batas.y, batas.width, batas.height);
            } finally {
                g2.dispose();
            }
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, java.awt.Rectangle batas) {
            if (batas.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                Tema.enableAA(g2);
                Color warna = isDragging || isThumbRollover() ? Tema.CRIMSON : Tema.alpha(Tema.MARUN, 0.60f);
                g2.setColor(warna);
                int arc = Math.min(batas.width, batas.height);
                g2.fillRoundRect(batas.x + 1, batas.y + 1, Math.max(2, batas.width - 2),
                        Math.max(2, batas.height - 2), arc, arc);
            } finally {
                g2.dispose();
            }
        }
    }

    public static void gayai(JScrollBar bar) {
        bar.setUI(new UiScrollbar());
    }
}

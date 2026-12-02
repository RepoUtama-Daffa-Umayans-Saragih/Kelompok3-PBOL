package arenaforge.ui;

import arenaforge.Tema;
import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.RootPaneContainer;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Notifikasi Toast mengambang di pojok kanan bawah jendela memakai JLayeredPane + Swing Timer 2,5 detik.
 */
public final class ToastNotification {
    private ToastNotification() {
    }

    public static void tampil(Component anchor, String pesan) {
        tampil(anchor, pesan, false);
    }

    public static void tampil(Component anchor, String pesan, boolean isError) {
        if (anchor == null || pesan == null) {
            return;
        }
        java.awt.Window win = anchor instanceof java.awt.Window w ? w : SwingUtilities.getWindowAncestor(anchor);
        if (!(win instanceof RootPaneContainer rpc)) {
            return;
        }
        JLayeredPane layered = rpc.getLayeredPane();
        ToastPanel toast = new ToastPanel(pesan, isError);
        Dimension d = toast.getPreferredSize();
        int margin = 22;
        int x = Math.max(margin, layered.getWidth() - d.width - margin);
        int y = Math.max(margin, layered.getHeight() - d.height - 40);
        toast.setBounds(x, y, d.width, d.height);
        layered.add(toast, JLayeredPane.POPUP_LAYER);
        layered.revalidate();
        layered.repaint();

        Timer timer = new Timer(2600, e -> {
            layered.remove(toast);
            layered.revalidate();
            layered.repaint();
        });
        timer.setRepeats(false);
        timer.start();
    }

    private static final class ToastPanel extends JComponent {
        private final String teks;
        private final boolean error;

        ToastPanel(String teks, boolean error) {
            this.teks = teks;
            this.error = error;
            setFont(Tema.font(Font.BOLD, 13f));
            setOpaque(false);
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            int w = Math.min(540, Math.max(220, fm.stringWidth(teks) + 46));
            return new Dimension(w, 44);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.enableAA(g);
            int w = getWidth();
            int h = getHeight();
            g.setColor(Tema.PERMUKAAN_TERANG);
            g.fillRoundRect(0, 0, w, h, 12, 12);
            g.setColor(error ? Tema.MERAH : Tema.CRIMSON);
            g.setStroke(new BasicStroke(1.5f));
            g.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);

            g.setColor(Tema.MERAH);
            g.fillRoundRect(0, 6, 4, h - 12, 3, 3);

            g.setFont(getFont());
            g.setColor(Tema.TEKS);
            FontMetrics fm = g.getFontMetrics();
            String draw = teks;
            while (fm.stringWidth(draw) > w - 32 && draw.length() > 6) {
                draw = draw.substring(0, draw.length() - 2) + "…";
            }
            g.drawString(draw, 16, (h + fm.getAscent() - fm.getDescent()) / 2);
            g.dispose();
        }
    }
}

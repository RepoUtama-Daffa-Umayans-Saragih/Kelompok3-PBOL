package arenaforge.ui.icons;

import arenaforge.Tema;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import javax.swing.Icon;
import javax.swing.JPanel;

/**
 * Identitas visual ArenaForge berbasis vektor murni Graphics2D:
 * - Emblem perisai tajam + bilah huruf "A" bergradasi crimson -> merah terang
 * - AmbientBackdropPanel: pola grid tipis + radial crimson glow untuk latar editorial web.
 */
public final class ArenaForgeBrand {
    private ArenaForgeBrand() {
    }

    public static Icon emblem(int size) {
        return new BrandEmblemIcon(size);
    }

    private static final class BrandEmblemIcon implements Icon {
        private final int size;

        BrandEmblemIcon(int size) {
            this.size = Math.max(14, size);
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(java.awt.Component c, Graphics g0, int x, int y) {
            Graphics2D g = (Graphics2D) g0.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g.translate(x, y);

            double k = size / 32.0;

            // Cahaya radial lembut di balik perisai
            RadialGradientPaint halo = new RadialGradientPaint(
                    new Point2D.Double(16 * k, 15 * k),
                    (float) (15.5 * k),
                    new float[] {0f, 0.72f, 1f},
                    new Color[] {Tema.alpha(Tema.MERAH, 0.24f), Tema.alpha(Tema.CRIMSON, 0.10f), Tema.alpha(Tema.HITAM, 0f)});
            g.setPaint(halo);
            g.fillOval(0, 0, size, size);

            // Lapisan perisai luar heksagonal runcing
            Path2D.Double shield = new Path2D.Double();
            shield.moveTo(16 * k, 2.0 * k);
            shield.lineTo(28.5 * k, 7.2 * k);
            shield.lineTo(26.2 * k, 20.5 * k);
            shield.lineTo(16 * k, 29.8 * k);
            shield.lineTo(5.8 * k, 20.5 * k);
            shield.lineTo(3.5 * k, 7.2 * k);
            shield.closePath();

            g.setPaint(new GradientPaint(0f, (float) (2 * k), Tema.blend(Tema.MARUN, 0.45f),
                    size, size, Tema.HITAM));
            g.fill(shield);

            g.setColor(Tema.CRIMSON);
            g.setStroke(new BasicStroke((float) Math.max(1.2, 1.4 * k), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(shield);

            // Motif huruf "A" tempa geometris bergradasi crimson -> merah terang
            Path2D.Double bladeA = new Path2D.Double();
            bladeA.moveTo(16 * k, 6.2 * k);
            bladeA.lineTo(24.0 * k, 22.8 * k);
            bladeA.lineTo(20.1 * k, 22.8 * k);
            bladeA.lineTo(16 * k, 13.6 * k);
            bladeA.lineTo(11.9 * k, 22.8 * k);
            bladeA.lineTo(8.0 * k, 22.8 * k);
            bladeA.closePath();

            g.setPaint(new GradientPaint((float) (8 * k), (float) (6 * k), Tema.MERAH,
                    (float) (24 * k), (float) (23 * k), Tema.CRIMSON));
            g.fill(bladeA);

            // Inti belah ketupat palang tengah "A"
            Path2D.Double crossbar = new Path2D.Double();
            crossbar.moveTo(16 * k, 16.5 * k);
            crossbar.lineTo(19.4 * k, 19.3 * k);
            crossbar.lineTo(16 * k, 21.8 * k);
            crossbar.lineTo(12.6 * k, 19.3 * k);
            crossbar.closePath();
            g.setColor(Tema.TEKS);
            g.fill(crossbar);
            } finally {
                g.dispose();
            }
        }
    }

    /**
     * Latar ornamen geometris halus ala website SaaS/Esports modern di atas #000000:
     * garis grid #700000 alpha 12% + radial glow crimson di sudut kiri atas & kanan bawah.
     */
    public static class AmbientBackdropPanel extends JPanel {
        public AmbientBackdropPanel(java.awt.LayoutManager layout) {
            super(layout);
            setOpaque(true);
            setBackground(Tema.HITAM);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            try {
                Tema.enableAA(g);
                int w = getWidth();
                int h = getHeight();

                g.setColor(Tema.HITAM);
                g.fillRect(0, 0, w, h);

                if (w > 20 && h > 20) {
                    // Radial glow kiri atas
                    RadialGradientPaint glowTL = new RadialGradientPaint(
                            new Point2D.Float(w * 0.16f, h * 0.18f),
                            Math.max(120f, Math.max(w, h) * 0.72f),
                            new float[] {0f, 0.55f, 1f},
                            new Color[] {Tema.alpha(Tema.CRIMSON, 0.16f), Tema.alpha(Tema.MARUN, 0.08f), Tema.alpha(Tema.HITAM, 0f)});
                    g.setPaint(glowTL);
                    g.fillRect(0, 0, w, h);

                    // Radial glow kanan bawah
                    RadialGradientPaint glowBR = new RadialGradientPaint(
                            new Point2D.Float(w * 0.88f, h * 0.85f),
                            Math.max(100f, Math.max(w, h) * 0.55f),
                            new float[] {0f, 0.65f, 1f},
                            new Color[] {Tema.alpha(Tema.MERAH, 0.10f), Tema.alpha(Tema.MARUN, 0.05f), Tema.alpha(Tema.HITAM, 0f)});
                    g.setPaint(glowBR);
                    g.fillRect(0, 0, w, h);

                    // Pola grid geometris tipis
                    int step = 32;
                    g.setColor(Tema.alpha(Tema.MARUN, 0.12f));
                    g.setStroke(new BasicStroke(1f));
                    for (int gx = step; gx < w; gx += step) {
                        g.drawLine(gx, 0, gx, h);
                    }
                    for (int gy = step; gy < h; gy += step) {
                        g.drawLine(0, gy, w, gy);
                    }

                    // Garis aksen diagonal tempa tipis di sudut bawah
                    g.setColor(Tema.alpha(Tema.CRIMSON, 0.12f));
                    g.drawLine(0, h - 110, 140, h);
                    g.drawLine(0, h - 84, 108, h);
                }
            } finally {
                g.dispose();
            }
        }
    }
}

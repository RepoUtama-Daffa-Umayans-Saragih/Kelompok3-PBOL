package arenaforge.ui.icons;

import arenaforge.Tema;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.util.Locale;
import javax.swing.JComponent;

/**
 * Emblem vektor geometris unik untuk ke-6 cabang game ArenaForge (MLBB, FF, PUBGM, MCGG, CATUR, EFOOTBALL)
 * serta fallback trofi esports untuk cabang kustom admin.
 */
public final class GameIcons {
    private GameIcons() {
    }

    public static VectorIcon forGame(String kodeGame, int size) {
        return forGame(kodeGame, size, Tema.MERAH);
    }

    public static VectorIcon forGame(String kodeGame, int size, Color color) {
        return new GameEmblemIcon(kodeGame, size, color);
    }

    public static JComponent badge(String kodeGame, int boxSize) {
        return new GameBadge(kodeGame, boxSize);
    }

    public static VectorIcon badgeIcon(String kodeGame, int boxSize) {
        return new GameBadgeIcon(kodeGame, boxSize);
    }

    private static final class GameBadgeIcon extends VectorIcon {
        private final String kode;

        GameBadgeIcon(String kode, int boxSize) {
            super(Math.max(28, boxSize), Tema.MERAH, 1.1f);
            this.kode = kode == null ? "" : kode;
        }

        @Override
        public VectorIcon withColor(Color newColor) {
            return new GameBadgeIcon(kode, size);
        }

        @Override
        protected void paintVector(Graphics2D g, int s) {
            int arc = Math.min(14, Math.max(8, s / 3));
            g.setColor(Tema.alpha(Tema.MARUN, 0.25f));
            g.fillRoundRect(0, 0, s, s, arc, arc);

            RadialGradientPaint glow = new RadialGradientPaint(
                    new Point2D.Float(s / 2f, s / 2f),
                    Math.max(8f, s * 0.65f),
                    new float[] {0f, 1f},
                    new Color[] {Tema.alpha(Tema.CRIMSON, 0.24f), Tema.alpha(Tema.HITAM, 0f)});
            g.setPaint(glow);
            g.fillRoundRect(0, 0, s, s, arc, arc);

            g.setColor(Tema.alpha(Tema.CRIMSON, 0.55f));
            g.setStroke(new BasicStroke(1.1f));
            g.drawRoundRect(0, 0, s - 1, s - 1, arc, arc);

            VectorIcon icon = forGame(kode, Math.max(16, s * 3 / 5), Tema.MERAH);
            icon.paintIcon(null, g, (s - icon.getIconWidth()) / 2, (s - icon.getIconHeight()) / 2);
        }
    }

    private static final class GameBadge extends JComponent {
        private final String kode;
        private final int boxSize;

        GameBadge(String kode, int boxSize) {
            this.kode = kode == null ? "" : kode;
            this.boxSize = Math.max(28, boxSize);
            setOpaque(false);
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(boxSize, boxSize);
        }

        @Override
        public Dimension getMinimumSize() {
            return getPreferredSize();
        }

        @Override
        public Dimension getMaximumSize() {
            return getPreferredSize();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.enableAA(g);
            int s = Math.max(28, Math.min(getWidth(), getHeight()));
            badgeIcon(kode, s).paintIcon(this, g, (getWidth() - s) / 2, (getHeight() - s) / 2);
            g.dispose();
        }
    }

    private static final class GameEmblemIcon extends VectorIcon {
        private final String kodeUp;

        GameEmblemIcon(String kodeGame, int size, Color color) {
            super(size, color, Math.max(1.45f, size / 12.0f));
            this.kodeUp = kodeGame == null ? "" : kodeGame.trim().toUpperCase(Locale.ROOT);
        }

        @Override
        public VectorIcon withColor(Color newColor) {
            return new GameEmblemIcon(kodeUp, size, newColor);
        }

        @Override
        protected void paintVector(Graphics2D g, int s) {
            double k = s / 24.0;
            if (kodeUp.contains("MLBB") || kodeUp.contains("MOBILE")) {
                // Pedang bersilang + kristal Mid Lane
                g.draw(new Line2D.Double(4 * k, 20 * k, 18.5 * k, 5.5 * k));
                g.draw(new Line2D.Double(20 * k, 20 * k, 5.5 * k, 5.5 * k));
                g.draw(new Line2D.Double(4.5 * k, 15.5 * k, 8.5 * k, 19.5 * k));
                g.draw(new Line2D.Double(19.5 * k, 15.5 * k, 15.5 * k, 19.5 * k));
                Path2D.Double crystal = new Path2D.Double();
                crystal.moveTo(12 * k, 3 * k);
                crystal.lineTo(15 * k, 7 * k);
                crystal.lineTo(12 * k, 11 * k);
                crystal.lineTo(9 * k, 7 * k);
                crystal.closePath();
                g.setColor(Tema.TEKS);
                g.fill(crystal);
            } else if (kodeUp.equals("FF") || kodeUp.contains("FREE")) {
                // Api tajam + cincin bidikan
                Path2D.Double flame = new Path2D.Double();
                flame.moveTo(12 * k, 2.5 * k);
                flame.quadTo(19.5 * k, 8.8 * k, 17.5 * k, 15.5 * k);
                flame.quadTo(15.6 * k, 21 * k, 12 * k, 21.2 * k);
                flame.quadTo(8.4 * k, 21 * k, 6.5 * k, 15.5 * k);
                flame.quadTo(4.8 * k, 10.2 * k, 9.2 * k, 6.2 * k);
                flame.quadTo(9.8 * k, 9.2 * k, 12 * k, 2.5 * k);
                flame.closePath();
                g.draw(flame);
                g.draw(new Ellipse2D.Double(9.2 * k, 12.2 * k, 5.6 * k, 5.6 * k));
                g.setColor(Tema.TEKS);
                g.fill(new Ellipse2D.Double(11 * k, 14 * k, 2 * k, 2 * k));
            } else if (kodeUp.contains("PUBG")) {
                // Helm Level-3 + Visor Taktis
                Path2D.Double helm = new Path2D.Double();
                helm.moveTo(4.2 * k, 12 * k);
                helm.quadTo(4.5 * k, 3.8 * k, 12 * k, 3.8 * k);
                helm.quadTo(19.5 * k, 3.8 * k, 19.8 * k, 12 * k);
                helm.lineTo(19.2 * k, 19.5 * k);
                helm.lineTo(4.8 * k, 19.5 * k);
                helm.closePath();
                g.draw(helm);
                g.setColor(Tema.TEKS);
                g.fillRect((int) Math.round(7.4 * k), (int) Math.round(10.5 * k),
                        (int) Math.max(4, Math.round(9.2 * k)), (int) Math.max(2, Math.round(2.4 * k)));
                g.setColor(color);
                g.draw(new Line2D.Double(12 * k, 15 * k, 12 * k, 19.5 * k));
            } else if (kodeUp.contains("MCGG") || kodeUp.contains("MAGIC")) {
                // Heksagon + Mahkota 3 puncak
                Path2D.Double hex = new Path2D.Double();
                hex.moveTo(12 * k, 2.4 * k);
                hex.lineTo(20.4 * k, 7.2 * k);
                hex.lineTo(20.4 * k, 16.8 * k);
                hex.lineTo(12 * k, 21.6 * k);
                hex.lineTo(3.6 * k, 16.8 * k);
                hex.lineTo(3.6 * k, 7.2 * k);
                hex.closePath();
                g.draw(hex);
                Path2D.Double crown = new Path2D.Double();
                crown.moveTo(7 * k, 15.5 * k);
                crown.lineTo(7 * k, 9.5 * k);
                crown.lineTo(9.8 * k, 12.2 * k);
                crown.lineTo(12 * k, 8.2 * k);
                crown.lineTo(14.2 * k, 12.2 * k);
                crown.lineTo(17 * k, 9.5 * k);
                crown.lineTo(17 * k, 15.5 * k);
                crown.closePath();
                g.setColor(Tema.TEKS);
                g.draw(crown);
            } else if (kodeUp.contains("CATUR") || kodeUp.contains("CHESS")) {
                // Siluet Bidak Benteng / Kuda minimalis modern
                Path2D.Double knight = new Path2D.Double();
                knight.moveTo(6.5 * k, 20 * k);
                knight.lineTo(17.5 * k, 20 * k);
                knight.lineTo(16.2 * k, 17.2 * k);
                knight.quadTo(17.2 * k, 9.2 * k, 13.5 * k, 4.4 * k);
                knight.lineTo(11.4 * k, 5.8 * k);
                knight.lineTo(6.5 * k, 9.2 * k);
                knight.lineTo(8.5 * k, 11.8 * k);
                knight.lineTo(11.8 * k, 10.6 * k);
                knight.quadTo(10.5 * k, 14.5 * k, 7.8 * k, 17.2 * k);
                knight.closePath();
                g.draw(knight);
                g.setColor(Tema.TEKS);
                g.draw(new Line2D.Double(6 * k, 20 * k, 18 * k, 20 * k));
            } else if (kodeUp.contains("FOOTBALL") || kodeUp.contains("FIFA") || kodeUp.contains("EF")) {
                // Bola geometris + garis tengah lapangan
                g.draw(new Ellipse2D.Double(3.4 * k, 3.4 * k, 17.2 * k, 17.2 * k));
                Path2D.Double pent = new Path2D.Double();
                pent.moveTo(12 * k, 7.8 * k);
                pent.lineTo(15.6 * k, 10.5 * k);
                pent.lineTo(14.2 * k, 14.8 * k);
                pent.lineTo(9.8 * k, 14.8 * k);
                pent.lineTo(8.4 * k, 10.5 * k);
                pent.closePath();
                g.setColor(Tema.TEKS);
                g.draw(pent);
                g.setColor(color);
                g.draw(new Line2D.Double(12 * k, 3.6 * k, 12 * k, 7.8 * k));
                g.draw(new Line2D.Double(15.6 * k, 10.5 * k, 19.8 * k, 9.2 * k));
                g.draw(new Line2D.Double(8.4 * k, 10.5 * k, 4.2 * k, 9.2 * k));
            } else {
                // Fallback trofi esports
                NavIcons.trophy(s, color).paintVector(g, s);
            }
        }
    }
}

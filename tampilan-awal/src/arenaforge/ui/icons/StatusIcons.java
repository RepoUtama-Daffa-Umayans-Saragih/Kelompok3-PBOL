package arenaforge.ui.icons;

import arenaforge.Tema;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;
import javax.swing.JComponent;
import javax.swing.Timer;

/**
 * Koleksi ikon status kompetitif termasuk LiveDotIcon berdenyut (45ms Swing Timer bersama).
 */
public final class StatusIcons {
    private static final Map<JComponent, Boolean> PULSE_SUBSCRIBERS = new WeakHashMap<>();
    private static float pulsePhase = 0.5f;
    private static final Timer PULSE_TIMER = new Timer(45, e -> {
        pulsePhase += 0.055f;
        if (pulsePhase > 1.0f) {
            pulsePhase = 0.0f;
        }
        boolean anyShowing = false;
        Iterator<Map.Entry<JComponent, Boolean>> it = PULSE_SUBSCRIBERS.entrySet().iterator();
        while (it.hasNext()) {
            JComponent comp = it.next().getKey();
            if (comp == null) {
                it.remove();
                continue;
            }
            if (!comp.isDisplayable()) {
                it.remove();
                continue;
            }
            if (comp.isShowing()) {
                anyShowing = true;
                comp.repaint();
            }
        }
        if (!anyShowing) {
            ((Timer) e.getSource()).stop();
        }
    });

    static {
        PULSE_TIMER.setRepeats(true);
    }

    private StatusIcons() {
    }

    public static void attachPulse(JComponent comp) {
        if (comp == null) {
            return;
        }
        PULSE_SUBSCRIBERS.put(comp, Boolean.TRUE);
        if (!PULSE_TIMER.isRunning()) {
            PULSE_TIMER.start();
        }
    }

    public static VectorIcon liveDot(int size) {
        return new LiveDotIcon(size, Tema.MERAH);
    }

    public static VectorIcon liveDot(int size, Color color) {
        return new LiveDotIcon(size, color);
    }

    public static VectorIcon clock(int size, Color c) { return create(Kind.CLOCK, size, c); }
    public static VectorIcon arrowUp(int size, Color c) { return create(Kind.ARROW_UP, size, c); }
    public static VectorIcon arrowDown(int size, Color c) { return create(Kind.ARROW_DOWN, size, c); }
    public static VectorIcon crown(int size, Color c) { return create(Kind.CROWN, size, c); }
    public static VectorIcon bolt(int size, Color c) { return create(Kind.BOLT, size, c); }
    public static VectorIcon checkCircle(int size, Color c) { return create(Kind.CHECK_CIRCLE, size, c); }
    public static VectorIcon xCircle(int size, Color c) { return create(Kind.X_CIRCLE, size, c); }

    public enum Kind { CLOCK, ARROW_UP, ARROW_DOWN, CROWN, BOLT, CHECK_CIRCLE, X_CIRCLE }

    public static VectorIcon create(Kind kind, int size, Color color) {
        return new SimpleStatusIcon(kind, size, color);
    }

    public static final class LiveDotIcon extends VectorIcon {
        LiveDotIcon(int size, Color color) {
            super(size, color, 1.3f);
        }

        @Override
        public VectorIcon withColor(Color newColor) {
            return new LiveDotIcon(size, newColor);
        }

        @Override
        protected void paintVector(Graphics2D g, int s) {
            float center = s / 2f;
            float maxR = s * 0.44f;
            float haloR = maxR * (0.55f + 0.45f * pulsePhase);
            g.setColor(Tema.alpha(color, Math.max(0.06f, 0.36f * (1f - pulsePhase))));
            g.fill(new Ellipse2D.Float(center - haloR, center - haloR, haloR * 2f, haloR * 2f));

            float coreR = Math.max(2.2f, s * 0.24f);
            g.setColor(color);
            g.fill(new Ellipse2D.Float(center - coreR, center - coreR, coreR * 2f, coreR * 2f));
        }
    }

    private static final class SimpleStatusIcon extends VectorIcon {
        private final Kind kind;

        SimpleStatusIcon(Kind kind, int size, Color color) {
            super(size, color, Math.max(1.35f, size / 11.2f));
            this.kind = kind;
        }

        @Override
        public VectorIcon withColor(Color newColor) {
            return new SimpleStatusIcon(kind, size, newColor);
        }

        @Override
        protected void paintVector(Graphics2D g, int s) {
            double k = s / 24.0;
            switch (kind) {
                case CLOCK -> {
                    g.draw(new Ellipse2D.Double(3.5 * k, 3.5 * k, 17 * k, 17 * k));
                    g.draw(new Line2D.Double(12 * k, 7.2 * k, 12 * k, 12.2 * k));
                    g.draw(new Line2D.Double(12 * k, 12.2 * k, 15.5 * k, 14.2 * k));
                }
                case ARROW_UP -> {
                    g.draw(new Line2D.Double(12 * k, 19 * k, 12 * k, 5 * k));
                    Path2D.Double p = new Path2D.Double();
                    p.moveTo(6.5 * k, 10.5 * k);
                    p.lineTo(12 * k, 5 * k);
                    p.lineTo(17.5 * k, 10.5 * k);
                    g.draw(p);
                }
                case ARROW_DOWN -> {
                    g.draw(new Line2D.Double(12 * k, 5 * k, 12 * k, 19 * k));
                    Path2D.Double p = new Path2D.Double();
                    p.moveTo(6.5 * k, 13.5 * k);
                    p.lineTo(12 * k, 19 * k);
                    p.lineTo(17.5 * k, 13.5 * k);
                    g.draw(p);
                }
                case CROWN -> {
                    Path2D.Double p = new Path2D.Double();
                    p.moveTo(3.8 * k, 18 * k);
                    p.lineTo(3.8 * k, 8 * k);
                    p.lineTo(8.5 * k, 12.2 * k);
                    p.lineTo(12 * k, 5.5 * k);
                    p.lineTo(15.5 * k, 12.2 * k);
                    p.lineTo(20.2 * k, 8 * k);
                    p.lineTo(20.2 * k, 18 * k);
                    p.closePath();
                    g.draw(p);
                }
                case BOLT -> {
                    Path2D.Double p = new Path2D.Double();
                    p.moveTo(13.2 * k, 3 * k);
                    p.lineTo(5.6 * k, 13.5 * k);
                    p.lineTo(11.6 * k, 13.5 * k);
                    p.lineTo(10.5 * k, 21 * k);
                    p.lineTo(18.4 * k, 10.5 * k);
                    p.lineTo(12.4 * k, 10.5 * k);
                    p.closePath();
                    g.fill(p);
                }
                case CHECK_CIRCLE -> {
                    g.draw(new Ellipse2D.Double(3.5 * k, 3.5 * k, 17 * k, 17 * k));
                    Path2D.Double p = new Path2D.Double();
                    p.moveTo(8 * k, 12.2 * k);
                    p.lineTo(10.8 * k, 15 * k);
                    p.lineTo(16.2 * k, 9 * k);
                    g.draw(p);
                }
                case X_CIRCLE -> {
                    g.draw(new Ellipse2D.Double(3.5 * k, 3.5 * k, 17 * k, 17 * k));
                    g.draw(new Line2D.Double(9 * k, 9 * k, 15 * k, 15 * k));
                    g.draw(new Line2D.Double(15 * k, 9 * k, 9 * k, 15 * k));
                }
            }
        }
    }
}

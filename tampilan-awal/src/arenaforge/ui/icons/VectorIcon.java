package arenaforge.ui.icons;

import arenaforge.Tema;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Icon;

/**
 * Kelas dasar abstrak untuk seluruh ikon vektor murni Graphics2D ArenaForge.
 * Tajam pada segala ukuran & skala DPI tanpa ketergantungan gambar eksternal atau SVG/CSS.
 */
public abstract class VectorIcon implements Icon {
    protected final int size;
    protected final Color color;
    protected final float strokeWidth;

    protected VectorIcon(int size, Color color) {
        this(size, color, Math.max(1.4f, size / 11.5f));
    }

    protected VectorIcon(int size, Color color, float strokeWidth) {
        this.size = Math.max(8, size);
        this.color = color != null ? color : Tema.TEKS;
        this.strokeWidth = strokeWidth;
    }

    public abstract VectorIcon withColor(Color newColor);

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }

    @Override
    public void paintIcon(Component c, Graphics g0, int x, int y) {
        Graphics2D g = (Graphics2D) g0.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.translate(x, y);
            g.setColor(color);
            g.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            paintVector(g, size);
        } finally {
            g.dispose();
        }
    }

    /** Gambar bentuk vektor pada bidang persegi (0..s, 0..s). */
    protected abstract void paintVector(Graphics2D g, int s);
}

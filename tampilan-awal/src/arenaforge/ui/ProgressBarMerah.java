package arenaforge.ui;

import arenaforge.Tema;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

/**
 * Bilah progres kapasitif tipis (tinggi 5px, pill bulat) untuk slot peserta & rasio kemenangan.
 */
public class ProgressBarMerah extends JComponent {
    private int value;
    private int max;
    private int barHeight = 5;

    public ProgressBarMerah(int value, int max) {
        this.value = Math.max(0, value);
        this.max = Math.max(1, max);
        setOpaque(false);
        setPreferredSize(new Dimension(110, 8));
        setMinimumSize(new Dimension(60, 8));
    }

    public void setProgress(int value, int max) {
        this.value = Math.max(0, value);
        this.max = Math.max(1, max);
        repaint();
    }

    public ProgressBarMerah tinggi(int height) {
        this.barHeight = Math.max(4, height);
        setPreferredSize(new Dimension(getPreferredSize().width, this.barHeight + 2));
        repaint();
        return this;
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.enableAA(g);
        int w = getWidth();
        int h = Math.min(barHeight, Math.max(4, getHeight()));
        int y = (getHeight() - h) / 2;
        int arc = h;

        g.setColor(Tema.alpha(Tema.MARUN, 0.32f));
        g.fillRoundRect(0, y, w, h, arc, arc);

        float ratio = Math.min(1f, Math.max(0f, (float) value / max));
        int fw = Math.round(w * ratio);
        if (fw > 0) {
            int drawW = Math.max(h, fw);
            g.setPaint(new GradientPaint(0, y, Tema.CRIMSON, Math.max(1, drawW), y, Tema.MERAH));
            g.fillRoundRect(0, y, Math.min(w, drawW), h, arc, arc);
        }
        g.dispose();
    }
}

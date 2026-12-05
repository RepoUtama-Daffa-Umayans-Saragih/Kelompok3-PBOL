package arenaforge.ui;

import arenaforge.Tema;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Panel kartu modern bertonal elevasi (radius seragam 14px):
 * Surface marun transparan di atas #000000 + top sheen 1px + hairline border + opsi hover elevation 60 FPS.
 */
public class Kartu extends JPanel {
    private Color isi = Tema.SURFACE_1;
    private Color garis = Tema.BORDER_HALUS;
    private int lengkung = 14;
    private float tebalGaris = 1f;
    private boolean interaktif;
    private float hoverAlpha = 0f;
    private Timer hoverTimer;

    public Kartu(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        setBorder(Tema.padding(16, 18, 16, 18));
    }

    public Kartu warna(Color isi, Color garis) {
        this.isi = isi;
        this.garis = garis;
        repaint();
        return this;
    }

    public Kartu lengkung(int lengkung) {
        this.lengkung = lengkung;
        repaint();
        return this;
    }

    public Kartu tebalGaris(float tebal) {
        this.tebalGaris = tebal;
        repaint();
        return this;
    }

    public Kartu interaktif(boolean aktif) {
        if (aktif && !this.interaktif) {
            MouseAdapter ma = new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    animateHover(true);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    animateHover(false);
                }
            };
            addMouseListener(ma);
        }
        this.interaktif = aktif;
        return this;
    }

    private void animateHover(boolean enter) {
        float target = enter ? 1f : 0f;
        if (!isShowing()) {
            hoverAlpha = target;
            repaint();
            return;
        }
        if (hoverTimer != null && hoverTimer.isRunning()) {
            hoverTimer.stop();
        }
        hoverTimer = new Timer(16, e -> {
            if (!isDisplayable() || !isShowing()) {
                hoverAlpha = target;
                ((Timer) e.getSource()).stop();
                return;
            }
            hoverAlpha += (target - hoverAlpha) * 0.25f;
            if (Math.abs(target - hoverAlpha) < 0.03f) {
                hoverAlpha = target;
                ((Timer) e.getSource()).stop();
            }
            repaint();
        });
        hoverTimer.start();
    }

    @Override
    public void removeNotify() {
        if (hoverTimer != null) {
            hoverTimer.stop();
        }
        super.removeNotify();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        try {
            Tema.enableAA(g);
            int w = getWidth();
            int h = getHeight();

            if (interaktif && hoverAlpha > 0.04f) {
                g.setColor(Tema.alpha(Tema.MERAH, 0.08f * hoverAlpha));
                g.fillRoundRect(0, 0, w, h, lengkung + 2, lengkung + 2);
            }

            Color fill = isi;
            if (interaktif && hoverAlpha > 0.01f && isi != null) {
                fill = Tema.lerp(isi, Tema.SURFACE_2, hoverAlpha);
            }
            if (fill != null) {
                g.setColor(fill);
                g.fillRoundRect(1, 1, w - 2, h - 2, lengkung, lengkung);
            }

            g.setColor(Tema.TOP_SHEEN);
            g.drawLine(lengkung / 2 + 2, 2, Math.max(lengkung / 2 + 2, w - lengkung / 2 - 3), 2);

            Color border = garis;
            if (interaktif && hoverAlpha > 0.01f && garis != null) {
                border = Tema.lerp(garis, Tema.BORDER_AKTIF, hoverAlpha);
            }
            if (border != null) {
                g.setColor(border);
                g.setStroke(new BasicStroke(interaktif && hoverAlpha > 0.4f ? Math.max(tebalGaris, 1.3f) : tebalGaris));
                g.drawRoundRect(1, 1, w - 3, h - 3, lengkung, lengkung);
            }
        } finally {
            g.dispose();
        }
    }
}

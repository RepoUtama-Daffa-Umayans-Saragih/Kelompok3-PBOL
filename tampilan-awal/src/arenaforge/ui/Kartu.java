package arenaforge.ui;

import arenaforge.Tema;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import javax.swing.JPanel;

/** Panel kartu dengan radius 12px dan lapisan transparansi marun di atas latar hitam. */
public class Kartu extends JPanel {
    private Color isi = Tema.KARTU_NORMAL;
    private Color garis = Tema.BORDER_NORMAL;
    private int lengkung = 12;
    private float tebalGaris = 1f;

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

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.enableAA(g);
        if (isi != null) {
            g.setColor(isi);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), lengkung, lengkung);
        }
        if (garis != null) {
            g.setColor(garis);
            g.setStroke(new BasicStroke(tebalGaris));
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, lengkung, lengkung);
        }
        g.dispose();
        super.paintComponent(g0);
    }
}

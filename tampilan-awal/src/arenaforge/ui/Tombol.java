package arenaforge.ui;

import arenaforge.Tema;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import javax.swing.ButtonModel;
import javax.swing.JButton;
import javax.swing.SwingConstants;

/**
 * Tombol kustom Graphics2D sesuai palet terkunci ArenaForge (#000000, #700000, #C00000, #FF0000).
 */
public class Tombol extends JButton {
    public enum Jenis { UTAMA, KEDUA, MENU }

    private static boolean lewatKeyboard;

    static {
        java.awt.Toolkit.getDefaultToolkit().addAWTEventListener(e -> {
            if (e instanceof java.awt.event.KeyEvent ke && ke.getID() == java.awt.event.KeyEvent.KEY_PRESSED) {
                lewatKeyboard = true;
            } else if (e instanceof java.awt.event.MouseEvent me && me.getID() == java.awt.event.MouseEvent.MOUSE_PRESSED) {
                lewatKeyboard = false;
            }
        }, java.awt.AWTEvent.KEY_EVENT_MASK | java.awt.AWTEvent.MOUSE_EVENT_MASK);
    }

    private final Jenis jenis;
    private boolean aktif;

    public static boolean fokusKeyboard() {
        return lewatKeyboard;
    }

    public Tombol(String teks, Jenis jenis) {
        super(teks);
        this.jenis = jenis;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setMargin(new Insets(0, 0, 0, 0));
        setFont(Tema.font(jenis == Jenis.UTAMA ? Font.BOLD : Font.PLAIN, jenis == Jenis.MENU ? 14f : 13f));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (jenis == Jenis.MENU) {
            setHorizontalAlignment(SwingConstants.LEFT);
        }
    }

    public Tombol(String teks) {
        this(teks, Jenis.UTAMA);
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
        repaint();
    }

    public boolean isAktif() {
        return aktif;
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int lebarTeks = fm.stringWidth(getText() == null ? "" : getText());
        return jenis == Jenis.MENU
                ? new Dimension(lebarTeks + 32, fm.getHeight() + 20)
                : new Dimension(lebarTeks + 34, fm.getHeight() + 14);
    }

    @Override
    public Dimension getMaximumSize() {
        return jenis == Jenis.MENU ? new Dimension(Integer.MAX_VALUE, getPreferredSize().height) : super.getMaximumSize();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.enableAA(g);

        ButtonModel m = getModel();
        boolean nyala = isEnabled();
        Color isi = null;
        Color garis = null;
        Color teks = Tema.TEKS;
        switch (jenis) {
            case UTAMA -> {
                isi = !nyala ? Tema.PADAM : m.isPressed() ? Tema.MARUN : m.isRollover() ? Tema.CRIMSON : Tema.CRIMSON;
                if (nyala && m.isRollover()) {
                    garis = Tema.MERAH;
                } else if (!nyala) {
                    garis = Tema.BORDER_GUGUR;
                }
                teks = nyala ? Tema.TEKS : Tema.TEKS_GUGUR;
            }
            case KEDUA -> {
                isi = !nyala ? Tema.KARTU_GUGUR : aktif ? Tema.CRIMSON : m.isPressed() ? Tema.MARUN : m.isRollover() ? Tema.KARTU_HOVER : Tema.KARTU_NORMAL;
                garis = !nyala ? Tema.BORDER_GUGUR : (aktif || m.isRollover()) ? Tema.MERAH : Tema.BORDER_NORMAL;
                teks = nyala ? Tema.TEKS : Tema.TEKS_GUGUR;
            }
            case MENU -> {
                isi = aktif ? Tema.KARTU_HOVER : !nyala ? null : m.isRollover() ? Tema.KARTU_NORMAL : null;
                teks = !nyala ? Tema.TEKS_GUGUR : aktif || m.isRollover() ? Tema.TEKS : Tema.TEKS_REDUP;
            }
        }

        int w = getWidth();
        int h = getHeight();
        if (isi != null) {
            g.setColor(isi);
            g.fillRoundRect(0, 0, w, h, 10, 10);
        }
        if (garis != null) {
            g.setColor(garis);
            g.setStroke(new BasicStroke(m.isRollover() && nyala ? 1.5f : 1f));
            g.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);
        }
        if (jenis == Jenis.MENU && aktif) {
            g.setColor(Tema.MERAH);
            g.fillRoundRect(0, 6, 3, Math.max(8, h - 12), 2, 2);
        }
        if (hasFocus() && nyala && lewatKeyboard) {
            g.setColor(Tema.MERAH);
            g.setStroke(new BasicStroke(2f));
            g.drawRoundRect(1, 1, w - 3, h - 3, 10, 10);
        }

        g.setFont(jenis == Jenis.MENU && aktif ? getFont().deriveFont(Font.BOLD) : getFont());
        FontMetrics fm = g.getFontMetrics();
        String label = getText() == null ? "" : getText();
        int x = getHorizontalAlignment() == SwingConstants.LEFT ? 16 : (w - fm.stringWidth(label)) / 2;
        int y = (h + fm.getAscent() - fm.getDescent()) / 2;
        g.setColor(teks);
        g.drawString(label, x, y);
        g.dispose();
    }
}

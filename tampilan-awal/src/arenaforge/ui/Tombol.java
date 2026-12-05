package arenaforge.ui;

import arenaforge.Tema;
import arenaforge.ui.icons.VectorIcon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import javax.swing.ButtonModel;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.SwingConstants;
import javax.swing.Timer;

/**
 * Tombol modern Graphics2D ArenaForge dengan animasi transisi 60 FPS (javax.swing.Timer):
 * Mendukung 4 varian hirarki (PRIMARY/UTAMA, SECONDARY/KEDUA, GHOST, DANGER_OUTLINE) + MENU sidebar,
 * ikon vektor leading/trailing, serta padding lega tanpa teks mepet.
 */
public class Tombol extends JButton {
    public enum Jenis {
        UTAMA, KEDUA, MENU,
        PRIMARY, SECONDARY, GHOST, DANGER_OUTLINE
    }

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
    private boolean ukuranKecil;
    private boolean lebarPenuh;
    private Icon leadingIcon;
    private Icon trailingIcon;

    private float hoverAlpha = 0f;
    private Timer hoverTimer;

    public static boolean fokusKeyboard() {
        return lewatKeyboard;
    }

    public Tombol(String teks) {
        this(teks, Jenis.PRIMARY);
    }

    public Tombol(String teks, Jenis jenis) {
        this(teks, jenis, null, null);
    }

    public Tombol(String teks, Jenis jenis, Icon leadingIcon) {
        this(teks, jenis, leadingIcon, null);
    }

    public Tombol(String teks, Jenis jenis, Icon leadingIcon, Icon trailingIcon) {
        super(teks);
        this.jenis = normalisasi(jenis);
        this.leadingIcon = leadingIcon;
        this.trailingIcon = trailingIcon;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setMargin(new Insets(0, 0, 0, 0));
        boolean bold = this.jenis == Jenis.PRIMARY;
        setFont(Tema.font(bold ? Font.BOLD : Font.PLAIN, this.jenis == Jenis.MENU ? 13.5f : 13f));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (this.jenis == Jenis.MENU) {
            setHorizontalAlignment(SwingConstants.LEFT);
        }

        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                animateHover(true);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                animateHover(false);
            }
        });
    }

    private static Jenis normalisasi(Jenis j) {
        if (j == null || j == Jenis.UTAMA) return Jenis.PRIMARY;
        if (j == Jenis.KEDUA) return Jenis.SECONDARY;
        return j;
    }

    public Tombol kecil() {
        this.ukuranKecil = true;
        setFont(Tema.font(jenis == Jenis.PRIMARY ? Font.BOLD : Font.PLAIN, 12f));
        revalidate();
        repaint();
        return this;
    }

    public Tombol lebarPenuh() {
        this.lebarPenuh = true;
        revalidate();
        return this;
    }

    public Tombol setLeadingIcon(Icon icon) {
        this.leadingIcon = icon;
        revalidate();
        repaint();
        return this;
    }

    public Tombol setTrailingIcon(Icon icon) {
        this.trailingIcon = icon;
        revalidate();
        repaint();
        return this;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
        repaint();
    }

    public boolean isAktif() {
        return aktif;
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
            hoverAlpha += (target - hoverAlpha) * 0.28f;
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

    private Dimension hitungUkuranAlami() {
        Font measureFont = (jenis == Jenis.MENU) ? getFont().deriveFont(Font.BOLD) : getFont();
        FontMetrics fm = getFontMetrics(measureFont);
        String label = getText() == null ? "" : getText();
        int teksW = label.isEmpty() ? 0 : fm.stringWidth(label);
        int leadW = leadingIcon != null ? leadingIcon.getIconWidth() + (teksW > 0 ? 8 : 0) : 0;
        int trailW = trailingIcon != null ? trailingIcon.getIconWidth() + (teksW > 0 ? 8 : 0) : 0;
        if (teksW == 0) {
            int pad = ukuranKecil ? 12 : 16;
            int h = ukuranKecil ? 28 : 36;
            int iconH = Math.max(
                    leadingIcon != null ? leadingIcon.getIconHeight() : 0,
                    trailingIcon != null ? trailingIcon.getIconHeight() : 0);
            return new Dimension(Math.max(h, leadW + trailW + pad), Math.max(h, iconH + 12));
        }
        int padH = ukuranKecil ? 32 : (jenis == Jenis.MENU ? 36 : 44);
        int dpiSafe = 8;
        int h = ukuranKecil ? 32 : (jenis == Jenis.MENU ? 42 : 40);
        return new Dimension(teksW + leadW + trailW + padH + dpiSafe, Math.max(h, fm.getHeight() + 14));
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension nat = hitungUkuranAlami();
        if (isPreferredSizeSet()) {
            Dimension set = super.getPreferredSize();
            return new Dimension(Math.max(nat.width, set.width), Math.max(nat.height, set.height));
        }
        return nat;
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    public Dimension getMaximumSize() {
        Dimension pref = getPreferredSize();
        if (jenis == Jenis.MENU || lebarPenuh) {
            return new Dimension(Integer.MAX_VALUE, pref.height);
        }
        if (isMaximumSizeSet()) {
            Dimension set = super.getMaximumSize();
            return new Dimension(Math.max(pref.width, set.width), Math.max(pref.height, set.height));
        }
        return pref;
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        try {
            Tema.enableAA(g);

        ButtonModel m = getModel();
        boolean nyala = isEnabled();
        boolean press = m.isPressed() && nyala;
        float hov = nyala ? hoverAlpha : 0f;
        int w = getWidth();
        int h = getHeight();
        int arc = 10;

        Color teks = nyala ? Tema.TEKS : Tema.TEKS_GUGUR;

        switch (jenis) {
            case PRIMARY -> {
                if (!nyala) {
                    g.setColor(Tema.PADAM);
                    g.fillRoundRect(0, 0, w, h, arc, arc);
                    g.setColor(Tema.BORDER_GUGUR);
                    g.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
                } else {
                    if (hov > 0.05f) {
                        g.setColor(Tema.alpha(Tema.MERAH, 0.14f * hov));
                        g.fillRoundRect(0, 0, w, h, arc + 2, arc + 2);
                    }
                    Color start = press ? Tema.MARUN : Tema.CRIMSON;
                    Color end = press ? Tema.CRIMSON : Tema.lerp(Tema.CRIMSON, Tema.MERAH, 0.45f + 0.45f * hov);
                    g.setPaint(new GradientPaint(0, 0, start, w, h, end));
                    g.fillRoundRect(1, 1, w - 2, h - 2, arc, arc);
                    g.setColor(Tema.lerp(Tema.alpha(Tema.MERAH, 0.50f), Tema.MERAH, hov));
                    g.setStroke(new BasicStroke(1.1f));
                    g.drawRoundRect(1, 1, w - 3, h - 3, arc, arc);
                }
            }
            case SECONDARY -> {
                Color baseFill = aktif ? Tema.CRIMSON : Tema.alpha(Tema.MARUN, 0.22f);
                Color hoverFill = aktif ? Tema.lerp(Tema.CRIMSON, Tema.MERAH, 0.25f) : Tema.alpha(Tema.MARUN, 0.36f);
                Color fill = !nyala ? Tema.KARTU_GUGUR : press ? Tema.alpha(Tema.MARUN, 0.55f) : Tema.lerp(baseFill, hoverFill, hov);
                g.setColor(fill);
                g.fillRoundRect(1, 1, w - 2, h - 2, arc, arc);

                Color border = !nyala ? Tema.BORDER_GUGUR
                        : (aktif ? Tema.MERAH : Tema.lerp(Tema.BORDER_HALUS, Tema.CRIMSON, hov));
                g.setColor(border);
                g.setStroke(new BasicStroke(1.1f));
                g.drawRoundRect(1, 1, w - 3, h - 3, arc, arc);
            }
            case GHOST -> {
                if (nyala && (hov > 0.02f || press)) {
                    g.setColor(press ? Tema.alpha(Tema.MARUN, 0.36f) : Tema.alpha(Tema.MARUN, 0.22f * hov));
                    g.fillRoundRect(1, 1, w - 2, h - 2, arc, arc);
                }
                teks = !nyala ? Tema.TEKS_GUGUR : Tema.lerp(Tema.TEKS_REDUP, Tema.TEKS, hov);
            }
            case DANGER_OUTLINE -> {
                Color fill = press ? Tema.alpha(Tema.CRIMSON, 0.35f) : Tema.alpha(Tema.CRIMSON, 0.22f * hov);
                if (nyala && (hov > 0.02f || press)) {
                    g.setColor(fill);
                    g.fillRoundRect(1, 1, w - 2, h - 2, arc, arc);
                }
                g.setColor(!nyala ? Tema.BORDER_GUGUR : Tema.lerp(Tema.alpha(Tema.CRIMSON, 0.60f), Tema.MERAH, hov));
                g.setStroke(new BasicStroke(1.1f));
                g.drawRoundRect(1, 1, w - 3, h - 3, arc, arc);
                teks = !nyala ? Tema.TEKS_GUGUR : Tema.lerp(Tema.TEKS_REDUP, Tema.TEKS, hov);
            }
            case MENU -> {
                if (aktif) {
                    g.setColor(Tema.alpha(Tema.MARUN, 0.30f));
                    g.fillRoundRect(0, 1, w, h - 2, arc, arc);
                    g.setColor(Tema.alpha(Tema.CRIMSON, 0.50f));
                    g.drawRoundRect(0, 1, w - 1, h - 3, arc, arc);
                    g.setColor(Tema.MERAH);
                    g.fillRoundRect(0, 8, 3, Math.max(10, h - 16), 3, 3);
                } else if (nyala && hov > 0.02f) {
                    g.setColor(Tema.alpha(Tema.MARUN, 0.18f * hov));
                    g.fillRoundRect(0, 1, w, h - 2, arc, arc);
                }
                teks = !nyala ? Tema.TEKS_GUGUR : (aktif ? Tema.TEKS : Tema.lerp(Tema.TEKS_REDUP, Tema.TEKS, hov));
            }
        }

        if (hasFocus() && nyala && lewatKeyboard) {
            g.setColor(Tema.MERAH);
            g.setStroke(new BasicStroke(1.6f));
            g.drawRoundRect(1, 1, w - 3, h - 3, arc, arc);
        }

        Font f = (jenis == Jenis.MENU && aktif) ? getFont().deriveFont(Font.BOLD) : getFont();
        g.setFont(f);
        FontMetrics fm = g.getFontMetrics();
        String label = getText() == null ? "" : getText();
        int teksW = fm.stringWidth(label);
        int leadW = leadingIcon != null ? leadingIcon.getIconWidth() + (teksW > 0 ? 8 : 0) : 0;
        int trailW = trailingIcon != null ? trailingIcon.getIconWidth() + (teksW > 0 ? 8 : 0) : 0;
        int contentW = leadW + teksW + trailW;

        int drawX = (getHorizontalAlignment() == SwingConstants.LEFT) ? 14 : Math.max(6, (w - contentW) / 2);
        if (leadingIcon != null) {
            Icon paintedLead = adjustIconColor(leadingIcon, teks);
            int iy = (h - paintedLead.getIconHeight()) / 2;
            paintedLead.paintIcon(this, g, drawX, iy);
            drawX += leadW;
        }
        if (teksW > 0) {
            int ty = (h + fm.getAscent() - fm.getDescent()) / 2;
            g.setColor(teks);
            g.drawString(label, drawX, ty);
            drawX += teksW + 8;
        }
        if (trailingIcon != null) {
            Icon paintedTrail = adjustIconColor(trailingIcon, teks);
            int iy = (h - paintedTrail.getIconHeight()) / 2;
            paintedTrail.paintIcon(this, g, drawX, iy);
        }
        } finally {
            g.dispose();
        }
    }

    private static Icon adjustIconColor(Icon ic, Color c) {
        if (ic instanceof VectorIcon vi) {
            return vi.withColor(c);
        }
        return ic;
    }
}

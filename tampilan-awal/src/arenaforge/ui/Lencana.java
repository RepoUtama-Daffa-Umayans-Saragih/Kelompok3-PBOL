package arenaforge.ui;

import arenaforge.Tema;
import arenaforge.ui.icons.StatusIcons;
import arenaforge.ui.icons.VectorIcon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.Icon;
import javax.swing.JComponent;

/**
 * Pill Badge bernuansa Soft Tinted Modern (arc = height):
 * Latar transparan halus, hairline border, ikon status vektor opsional / titik live berdenyut.
 */
public class Lencana extends JComponent {
    public enum Jenis { AKTIF_UTAMA, LOLOS, GRUP, MENUNGGU, GUGUR }

    private final String teks;
    private final Jenis jenis;
    private final Icon ikon;
    private final boolean pulsed;
    private int lebarSeragam = 0;

    public Lencana(String teks, Jenis jenis) {
        this(teks, jenis, null);
    }

    public Lencana(String teks, Jenis jenis, Icon ikon) {
        this.teks = teks == null ? "" : teks;
        this.jenis = jenis != null ? jenis : Jenis.MENUNGGU;
        this.ikon = ikon;
        this.pulsed = ikon instanceof StatusIcons.LiveDotIcon;
        setFont(Tema.font(Font.BOLD, 11f));
        setOpaque(false);
        if (pulsed) {
            StatusIcons.attachPulse(this);
        }
    }

    public static Lencana dariStatus(String status) {
        if (status == null) {
            return new Lencana("-", Jenis.MENUNGGU);
        }
        String up = status.toUpperCase();
        if (up.contains("JUARA")) {
            return new Lencana(status, Jenis.AKTIF_UTAMA, StatusIcons.crown(12, Tema.MERAH));
        }
        if (up.contains("ELIGIBLE") || up.contains("CHECKMATE") || up.contains("BERSERK") || up.contains("FLAME")) {
            return new Lencana(status, Jenis.AKTIF_UTAMA, StatusIcons.bolt(12, Tema.MERAH));
        }
        if (up.contains("LIVE") || up.contains("SEDANG BERTANDING") || up.contains("BERLANGSUNG") || up.contains("TERHUBUNG")) {
            return new Lencana(status, Jenis.AKTIF_UTAMA, StatusIcons.liveDot(10));
        }
        if (up.contains("TIM ANDA")) {
            return new Lencana(status, Jenis.AKTIF_UTAMA);
        }
        if (up.contains("UPPER")) {
            return new Lencana(status, Jenis.LOLOS, StatusIcons.arrowUp(12, Tema.TEKS));
        }
        if (up.contains("LOWER")) {
            return new Lencana(status, Jenis.MENUNGGU, StatusIcons.arrowDown(12, Tema.MERAH));
        }
        if (up.contains("LOLOS") || up.contains("AKTIF") || up.contains("MENANG") || up.contains("MODE ALTERNATIF")
                || up.contains("SIAP")) {
            return new Lencana(status, Jenis.LOLOS);
        }
        if (up.contains("GUGUR") || up.contains("TERSINGKIR") || up.contains("SELESAI") || up.contains("TERELIMINASI")) {
            return new Lencana(status, Jenis.GUGUR);
        }
        if (up.contains("PENDAFTARAN") || up.contains("MENUNGGU")) {
            return new Lencana(status, Jenis.MENUNGGU, StatusIcons.clock(11, Tema.TEKS_REDUP));
        }
        return new Lencana(status, Jenis.MENUNGGU);
    }

    public Lencana lebarTetap(int lebar) {
        this.lebarSeragam = Math.max(0, lebar);
        revalidate();
        repaint();
        return this;
    }

    @Override
    public void addNotify() {
        super.addNotify();
        if (pulsed) {
            StatusIcons.attachPulse(this);
        }
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int iw = ikon != null ? ikon.getIconWidth() + 6 : 0;
        int naturalW = fm.stringWidth(teks) + iw + 26;
        return new Dimension(Math.max(lebarSeragam, naturalW), 26);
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
        try {
            Tema.enableAA(g);
            Color warnaTeks = Tema.TEKS;
            Color fill;
            Color border;
            int w = getWidth();
            int h = getHeight();
            int arc = h;

            switch (jenis) {
                case AKTIF_UTAMA -> {
                    fill = Tema.alpha(Tema.CRIMSON, 0.18f);
                    border = Tema.alpha(Tema.MERAH, 0.55f);
                    warnaTeks = Tema.TEKS;
                }
                case LOLOS -> {
                    fill = Tema.alpha(Tema.MARUN, 0.28f);
                    border = Tema.alpha(Tema.CRIMSON, 0.65f);
                    warnaTeks = Tema.TEKS;
                }
                case GRUP, MENUNGGU -> {
                    fill = Tema.alpha(Tema.MARUN, 0.14f);
                    border = Tema.alpha(Tema.MARUN, 0.55f);
                    warnaTeks = Tema.TEKS_REDUP;
                }
                case GUGUR -> {
                    fill = Tema.alpha(Tema.MARUN, 0.08f);
                    border = Tema.alpha(Tema.MARUN, 0.30f);
                    warnaTeks = Tema.TEKS_GUGUR;
                }
                default -> {
                    fill = Tema.alpha(Tema.MARUN, 0.14f);
                    border = Tema.alpha(Tema.MARUN, 0.55f);
                }
            }

            g.setColor(fill);
            g.fillRoundRect(0, 0, w, h, arc, arc);
            g.setColor(border);
            g.setStroke(new BasicStroke(1f));
            g.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);

            FontMetrics fm = g.getFontMetrics(getFont());
            int iw = ikon != null ? ikon.getIconWidth() + 6 : 0;
            int contentW = iw + fm.stringWidth(teks);
            int x = Math.max(10, (w - contentW) / 2);
            if (ikon != null) {
                Icon drawIc = ikon;
                if (ikon instanceof VectorIcon vi && !(ikon instanceof StatusIcons.LiveDotIcon) && jenis == Jenis.GUGUR) {
                    drawIc = vi.withColor(Tema.TEKS_GUGUR);
                }
                drawIc.paintIcon(this, g, x, (h - drawIc.getIconHeight()) / 2);
                x += drawIc.getIconWidth() + 6;
            }
            g.setFont(getFont());
            g.setColor(warnaTeks);
            g.drawString(teks, x, (h + fm.getAscent() - fm.getDescent()) / 2);
        } finally {
            g.dispose();
        }
    }
}

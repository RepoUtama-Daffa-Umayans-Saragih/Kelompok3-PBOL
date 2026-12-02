package arenaforge.ui;

import arenaforge.Tema;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

/** Badge status 4-tingkat sesuai palet ArenaForge. */
public class Lencana extends JComponent {
    public enum Jenis { AKTIF_UTAMA, LOLOS, GRUP, MENUNGGU, GUGUR }

    private final String teks;
    private final Jenis jenis;

    public Lencana(String teks, Jenis jenis) {
        this.teks = teks == null ? "" : teks;
        this.jenis = jenis;
        setFont(Tema.font(Font.BOLD, 11f));
        setOpaque(false);
    }

    public static Lencana dariStatus(String status) {
        if (status == null) {
            return new Lencana("-", Jenis.MENUNGGU);
        }
        String up = status.toUpperCase();
        if (up.contains("JUARA") || up.contains("LIVE") || up.contains("SEDANG BERTANDING")
                || up.contains("TIM ANDA") || up.contains("BERLANGSUNG")
                || up.contains("ELIGIBLE") || up.contains("CHECKMATE")
                || up.contains("BERSERK") || up.contains("FLAME")) {
            return new Lencana(status, Jenis.AKTIF_UTAMA);
        }
        if (up.contains("LOLOS") || up.contains("UPPER") || up.contains("AKTIF")
                || up.contains("MENANG") || up.contains("MODE ALTERNATIF")) {
            return new Lencana(status, Jenis.LOLOS);
        }
        if (up.contains("GUGUR") || up.contains("TERSINGKIR") || up.contains("SELESAI")
                || up.contains("TERELIMINASI")) {
            return new Lencana(status, Jenis.GUGUR);
        }
        if (up.contains("MENUNGGU JADWAL")) {
            return new Lencana(status, Jenis.MENUNGGU);
        }
        return new Lencana(status, Jenis.MENUNGGU);
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(fm.stringWidth(teks) + 18, fm.getHeight() + 6);
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.enableAA(g);
        Color warnaTeks = Tema.TEKS;
        int w = getWidth();
        int h = getHeight();
        switch (jenis) {
            case AKTIF_UTAMA -> {
                g.setColor(Tema.CRIMSON);
                g.fillRoundRect(0, 0, w, h, 8, 8);
                g.setColor(Tema.MERAH);
                g.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);
            }
            case LOLOS -> {
                g.setColor(Tema.MARUN);
                g.fillRoundRect(0, 0, w, h, 8, 8);
                g.setColor(Tema.CRIMSON);
                g.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);
            }
            case GRUP, MENUNGGU -> {
                g.setColor(Tema.MARUN);
                g.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);
                warnaTeks = Tema.TEKS_REDUP;
            }
            case GUGUR -> {
                g.setColor(Tema.KARTU_GUGUR);
                g.fillRoundRect(0, 0, w, h, 8, 8);
                g.setColor(Tema.BORDER_GUGUR);
                g.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);
                warnaTeks = Tema.TEKS_GUGUR;
            }
        }
        FontMetrics fm = g.getFontMetrics(getFont());
        g.setFont(getFont());
        g.setColor(warnaTeks);
        g.drawString(teks, 9, (h + fm.getAscent() - fm.getDescent()) / 2);
        g.dispose();
    }
}

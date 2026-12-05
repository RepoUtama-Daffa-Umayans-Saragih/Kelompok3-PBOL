package arenaforge.ui;

import arenaforge.Tema;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.util.Objects;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

/**
 * Label anti-potong 100% Native Swing Graphics2D:
 * - Memungkinkan layout menyusutkannya dengan aman (minimumSize lebar = 0)
 * - Memotong teks panjang dengan elipsis bersih ("...") tepat sebelum meluap, tanpa setengah huruf
 * - Otomatis menyediakan tooltip teks penuh saat terpotong.
 */
public class EllipsisLabel extends JLabel {
    private String fullText = "";
    private String customTooltip;
    private String lastAppliedTip;

    public EllipsisLabel() {
        this("");
    }

    public EllipsisLabel(String text) {
        super();
        setOpaque(false);
        setFont(Tema.font(Font.PLAIN, 13f));
        setForeground(Tema.TEKS);
        setText(text);
    }

    public EllipsisLabel(String text, int style, float size, Color fg) {
        super();
        setOpaque(false);
        setFont(Tema.font(style, size));
        setForeground(fg != null ? fg : Tema.TEKS);
        setText(text);
    }

    public static EllipsisLabel bold(String text, float size) {
        return new EllipsisLabel(text, Font.BOLD, size, Tema.TEKS);
    }

    public static EllipsisLabel plain(String text, float size, Color fg) {
        return new EllipsisLabel(text, Font.PLAIN, size, fg);
    }

    public static EllipsisLabel micro(String text) {
        EllipsisLabel l = new EllipsisLabel(text);
        l.setFont(Tema.fontTracked(Font.BOLD, 11f, 0.08f));
        l.setForeground(Tema.MERAH);
        return l;
    }

    @Override
    public final void setText(String text) {
        this.fullText = text == null ? "" : text;
        super.setText(this.fullText);
        revalidate();
        repaint();
    }

    @Override
    public void setToolTipText(String text) {
        this.customTooltip = text;
        this.lastAppliedTip = text;
        super.setToolTipText(text);
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        Insets ins = getInsets();
        Icon ic = getIcon();
        int teksW = fullText.isEmpty() ? 0 : fm.stringWidth(fullText) + 4;
        int icW = ic != null ? ic.getIconWidth() + (teksW > 0 ? getIconTextGap() : 0) : 0;
        int h = Math.max(fm.getHeight() + 2, ic != null ? ic.getIconHeight() : 0);
        return new Dimension(
                Math.max(1, ins.left + ins.right + icW + teksW),
                Math.max(1, ins.top + ins.bottom + h));
    }

    @Override
    public Dimension getMinimumSize() {
        Dimension pref = getPreferredSize();
        return new Dimension(0, pref.height);
    }

    @Override
    public Dimension getMaximumSize() {
        if (isMaximumSizeSet()) {
            return super.getMaximumSize();
        }
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        try {
            Tema.enableAA(g);
            int w = getWidth();
            int h = getHeight();
            if (isOpaque()) {
                g.setColor(getBackground());
                g.fillRect(0, 0, w, h);
            }

            Insets ins = getInsets();
            int innerW = Math.max(0, w - ins.left - ins.right);
            int innerH = Math.max(0, h - ins.top - ins.bottom);
            if (innerW <= 0 || innerH <= 0) {
                return;
            }

            Icon ic = getIcon();
            int icW = ic != null ? ic.getIconWidth() : 0;
            int gap = (ic != null && !fullText.isEmpty()) ? getIconTextGap() : 0;

            g.setFont(getFont());
            FontMetrics fm = g.getFontMetrics();
            int availTextW = Math.max(0, innerW - icW - gap - 2);
            String drawn = ellipsize(fullText, fm, availTextW);
            boolean clipped = !drawn.equals(fullText);
            String nextTip = clipped ? (customTooltip != null ? customTooltip : fullText) : customTooltip;
            if (!Objects.equals(nextTip, lastAppliedTip)) {
                lastAppliedTip = nextTip;
                super.setToolTipText(nextTip);
            }

            int textW = drawn.isEmpty() ? 0 : fm.stringWidth(drawn);
            int activeGap = (ic != null && textW > 0) ? getIconTextGap() : 0;
            int contentW = icW + activeGap + textW;

            int align = getHorizontalAlignment();
            int startX;
            if (align == SwingConstants.CENTER) {
                startX = ins.left + Math.max(0, (innerW - contentW) / 2);
            } else if (align == SwingConstants.RIGHT || align == SwingConstants.TRAILING) {
                startX = ins.left + Math.max(0, innerW - contentW);
            } else {
                startX = ins.left;
            }

            int textPos = getHorizontalTextPosition();
            boolean textBeforeIcon = textPos == SwingConstants.LEFT || textPos == SwingConstants.LEADING;
            int textY = ins.top + (innerH + fm.getAscent() - fm.getDescent()) / 2;
            g.setColor(isEnabled() ? getForeground() : Tema.TEKS_GUGUR);

            if (textBeforeIcon) {
                if (textW > 0) {
                    g.drawString(drawn, startX, textY);
                }
                if (ic != null) {
                    int ix = startX + textW + activeGap;
                    int iy = ins.top + (innerH - ic.getIconHeight()) / 2;
                    ic.paintIcon(this, g, ix, iy);
                }
            } else {
                int x = startX;
                if (ic != null) {
                    int iy = ins.top + (innerH - ic.getIconHeight()) / 2;
                    ic.paintIcon(this, g, x, iy);
                    x += icW + activeGap;
                }
                if (textW > 0) {
                    g.drawString(drawn, x, textY);
                }
            }
        } finally {
            g.dispose();
        }
    }

    private static String ellipsize(String text, FontMetrics fm, int maxWidth) {
        if (text == null || text.isEmpty() || maxWidth <= 0) {
            return "";
        }
        if (fm.stringWidth(text) <= maxWidth) {
            return text;
        }
        String dots = "...";
        int dotsW = fm.stringWidth(dots);
        if (dotsW > maxWidth) {
            return fm.stringWidth(".") <= maxWidth ? "." : "";
        }
        int lo = 0;
        int hi = text.length();
        while (lo < hi) {
            int mid = (lo + hi + 1) >>> 1;
            if (fm.stringWidth(text.substring(0, mid)) + dotsW <= maxWidth) {
                lo = mid;
            } else {
                hi = mid - 1;
            }
        }
        return text.substring(0, lo).stripTrailing() + dots;
    }
}

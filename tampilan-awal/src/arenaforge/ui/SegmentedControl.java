package arenaforge.ui;

import arenaforge.Tema;
import java.awt.BasicStroke;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.Timer;

/**
 * Pemilih segmen pill modern bergaya web SaaS dengan indikator aktif #C00000 beranimasi 60 FPS.
 */
public class SegmentedControl extends JComponent {
    private record Segment(String label, Icon icon) {
    }

    private final List<Segment> items = new ArrayList<>();
    private final List<Consumer<Integer>> listeners = new ArrayList<>();
    private final boolean[] disabledIndices;
    private int selectedIndex = 0;
    private int hoverIndex = -1;
    private float animatedX = -1f;
    private float animatedW = 0f;
    private Timer animTimer;

    public SegmentedControl(String... labels) {
        if (labels != null) {
            for (String s : labels) {
                items.add(new Segment(s, null));
            }
        }
        this.disabledIndices = new boolean[Math.max(16, items.size() + 8)];
        setOpaque(false);
        setFont(Tema.font(Font.BOLD, 12.5f));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int idx = findIndexAt(e.getX());
                if (idx != hoverIndex) {
                    hoverIndex = idx;
                    boolean valid = idx >= 0 && !isSegmentEnabled(idx);
                    setCursor(Cursor.getPredefinedCursor(valid ? Cursor.DEFAULT_CURSOR : Cursor.HAND_CURSOR));
                    repaint();
                }
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                if (hoverIndex != -1) {
                    hoverIndex = -1;
                    repaint();
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                int idx = findIndexAt(e.getX());
                if (idx >= 0 && idx < items.size() && isSegmentEnabled(idx)) {
                    setSelectedIndex(idx);
                }
            }
        });
    }

    public void setSegmentIcon(int idx, Icon icon) {
        if (idx >= 0 && idx < items.size()) {
            items.set(idx, new Segment(items.get(idx).label(), icon));
            revalidate();
            repaint();
        }
    }

    public void setSegmentEnabled(int idx, boolean enabled) {
        if (idx >= 0 && idx < disabledIndices.length) {
            disabledIndices[idx] = !enabled;
            repaint();
        }
    }

    public boolean isSegmentEnabled(int idx) {
        return idx < 0 || idx >= disabledIndices.length || !disabledIndices[idx];
    }

    public int getSelectedIndex() {
        return selectedIndex;
    }

    public String getSelectedLabel() {
        return selectedIndex >= 0 && selectedIndex < items.size() ? items.get(selectedIndex).label() : "";
    }

    public void setSelectedIndex(int idx) {
        if (idx < 0 || idx >= items.size() || !isSegmentEnabled(idx) || idx == selectedIndex) {
            return;
        }
        this.selectedIndex = idx;
        startAnimation();
        for (Consumer<Integer> l : listeners) {
            l.accept(idx);
        }
    }

    public void addChangeListener(Consumer<Integer> listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    private void startAnimation() {
        Rectangle target = rectForIndex(selectedIndex);
        if (animatedX < 0 || !isShowing()) {
            animatedX = target.x;
            animatedW = target.width;
            repaint();
            return;
        }
        if (animTimer != null && animTimer.isRunning()) {
            animTimer.stop();
        }
        animTimer = new Timer(16, e -> {
            if (!isDisplayable() || !isShowing()) {
                ((Timer) e.getSource()).stop();
                return;
            }
            Rectangle dst = rectForIndex(selectedIndex);
            animatedX += (dst.x - animatedX) * 0.34f;
            animatedW += (dst.width - animatedW) * 0.34f;
            if (Math.abs(dst.x - animatedX) < 0.7f && Math.abs(dst.width - animatedW) < 0.7f) {
                animatedX = dst.x;
                animatedW = dst.width;
                ((Timer) e.getSource()).stop();
            }
            repaint();
        });
        animTimer.start();
    }

    @Override
    public void removeNotify() {
        if (animTimer != null) {
            animTimer.stop();
        }
        super.removeNotify();
    }

    private Dimension hitungUkuranAlami() {
        FontMetrics fm = getFontMetrics(getFont());
        int totalW = 10;
        for (Segment seg : items) {
            int iw = seg.icon() != null ? seg.icon().getIconWidth() + 6 : 0;
            totalW += fm.stringWidth(seg.label()) + iw + 32;
        }
        return new Dimension(Math.max(180, totalW), 38);
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension nat = hitungUkuranAlami();
        if (isPreferredSizeSet()) {
            Dimension set = super.getPreferredSize();
            return new Dimension(Math.max(nat.width, set.width), Math.max(34, Math.max(nat.height, set.height)));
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
        if (isMaximumSizeSet()) {
            Dimension set = super.getMaximumSize();
            return new Dimension(Math.max(pref.width, set.width), Math.max(pref.height, set.height));
        }
        return pref;
    }

    private int[] computeWidths(int totalInnerW) {
        int n = items.size();
        int[] widths = new int[n];
        if (n == 0) {
            return widths;
        }
        FontMetrics fm = getFontMetrics(getFont());
        int[] pref = new int[n];
        int sumPref = 0;
        for (int i = 0; i < n; i++) {
            Segment seg = items.get(i);
            int iw = seg.icon() != null ? seg.icon().getIconWidth() + 6 : 0;
            pref[i] = fm.stringWidth(seg.label()) + iw + 32;
            sumPref += pref[i];
        }
        int used = 0;
        for (int i = 0; i < n; i++) {
            if (i == n - 1) {
                widths[i] = Math.max(24, totalInnerW - used);
            } else {
                widths[i] = Math.max(24, Math.round((float) pref[i] / Math.max(1, sumPref) * totalInnerW));
                used += widths[i];
            }
        }
        return widths;
    }

    private Rectangle rectForIndex(int idx) {
        int pad = 3;
        int innerW = Math.max(40, getWidth() - pad * 2);
        int[] widths = computeWidths(innerW);
        int x = pad;
        for (int i = 0; i < idx && i < widths.length; i++) {
            x += widths[i];
        }
        int w = idx >= 0 && idx < widths.length ? widths[idx] : 40;
        return new Rectangle(x, pad, w, Math.max(10, getHeight() - pad * 2));
    }

    private int findIndexAt(int px) {
        int pad = 3;
        int innerW = Math.max(40, getWidth() - pad * 2);
        int[] widths = computeWidths(innerW);
        int x = pad;
        for (int i = 0; i < widths.length; i++) {
            if (px >= x && px < x + widths[i]) {
                return i;
            }
            x += widths[i];
        }
        return -1;
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        try {
            Tema.enableAA(g);
            int w = getWidth();
            int h = getHeight();
            int arc = h;

            // Track background
            g.setColor(Tema.HITAM);
            g.fillRoundRect(0, 0, w, h, arc, arc);
            g.setColor(Tema.alpha(Tema.MARUN, 0.55f));
            g.setStroke(new BasicStroke(1f));
            g.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);

            if (items.isEmpty()) {
                return;
            }

            Rectangle target = rectForIndex(selectedIndex);
            if (animatedX < 0 || (animTimer == null || !animTimer.isRunning())) {
                animatedX = target.x;
                animatedW = target.width;
            }

            // Hover pill hint
            if (hoverIndex >= 0 && hoverIndex != selectedIndex && isSegmentEnabled(hoverIndex)) {
                Rectangle hr = rectForIndex(hoverIndex);
                g.setColor(Tema.alpha(Tema.MARUN, 0.22f));
                g.fillRoundRect(hr.x, hr.y, hr.width, hr.height, hr.height, hr.height);
            }

            // Sliding active pill (#C00000 gradient sheen)
            int ax = Math.round(animatedX);
            int aw = Math.max(10, Math.round(animatedW));
            int ay = target.y;
            int ah = target.height;
            g.setPaint(new GradientPaint(ax, ay, Tema.CRIMSON, ax + aw, ay + ah, Tema.lerp(Tema.CRIMSON, Tema.MERAH, 0.35f)));
            g.fillRoundRect(ax, ay, aw, ah, ah, ah);
            g.setColor(Tema.alpha(Tema.MERAH, 0.55f));
            g.drawRoundRect(ax, ay, aw - 1, ah - 1, ah, ah);

            // Segment labels
            g.setFont(getFont());
            FontMetrics fm = g.getFontMetrics();
            int innerW = Math.max(40, w - 6);
            int[] widths = computeWidths(innerW);
            int curX = 3;
            for (int i = 0; i < items.size(); i++) {
                Segment seg = items.get(i);
                int sw = widths[i];
                boolean sel = i == selectedIndex;
                boolean en = isSegmentEnabled(i);
                g.setColor(!en ? Tema.TEKS_GUGUR : sel ? Tema.TEKS : (i == hoverIndex ? Tema.TEKS : Tema.TEKS_REDUP));

                int textW = fm.stringWidth(seg.label());
                int iconW = seg.icon() != null ? seg.icon().getIconWidth() + 6 : 0;
                int contentW = textW + iconW;
                int drawX = curX + (sw - contentW) / 2;
                if (seg.icon() != null) {
                    int iy = (h - seg.icon().getIconHeight()) / 2;
                    seg.icon().paintIcon(this, g, drawX, iy);
                    drawX += iconW;
                }
                int ty = (h + fm.getAscent() - fm.getDescent()) / 2;
                g.drawString(seg.label(), drawX, ty);
                curX += sw;
            }
        } finally {
            g.dispose();
        }
    }
}

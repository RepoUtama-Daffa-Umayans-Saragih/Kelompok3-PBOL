package arenaforge.ui;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import javax.swing.JPanel;
import javax.swing.JViewport;

/**
 * Header dua-slot responsif 100% Native Swing:
 * Menaruh leftComp di kiri dan rightComp di kanan pada 1 baris jika ruang cukup,
 * dan otomatis menurunkan rightComp ke baris kedua jika lebar kontainer menyempit
 * sehingga teks kiri dan toolbar kanan MUSTAHIL bertabrakan.
 */
public class ResponsiveHeaderPanel extends JPanel {
    private final Component leftComp;
    private final Component rightComp;
    private final int hgap;
    private final int vgap;
    private final int minLeftWidth;
    private int lastW = -1;

    public ResponsiveHeaderPanel(Component leftComp, Component rightComp, int hgap, int vgap, int minLeftWidth) {
        super(null);
        this.leftComp = leftComp;
        this.rightComp = rightComp;
        this.hgap = Math.max(0, hgap);
        this.vgap = Math.max(0, vgap);
        this.minLeftWidth = Math.max(120, minLeftWidth);
        setOpaque(false);
        if (leftComp != null) {
            add(leftComp);
        }
        if (rightComp != null) {
            add(rightComp);
        }
    }

    private int resolveAvailableWidth() {
        Insets ins = getInsets();
        if (getWidth() > 0) {
            return Math.max(1, getWidth() - ins.left - ins.right);
        }
        Container p = getParent();
        while (p != null) {
            if (p instanceof JViewport vp) {
                int vw = vp.getExtentSize().width > 0 ? vp.getExtentSize().width : vp.getWidth();
                if (vw > 0) {
                    return Math.max(1, vw - ins.left - ins.right);
                }
            } else if (p.getWidth() > 0) {
                Insets pins = p.getInsets();
                return Math.max(1, p.getWidth() - pins.left - pins.right - ins.left - ins.right);
            }
            p = p.getParent();
        }
        return 960;
    }

    private boolean hasVisibleRight() {
        return rightComp != null && rightComp.isVisible();
    }

    private boolean useSingleRow(int availW, Dimension rPref) {
        if (!hasVisibleRight()) {
            return true;
        }
        return availW >= minLeftWidth + rPref.width + hgap;
    }

    @Override
    public void setBounds(int x, int y, int w, int h) {
        super.setBounds(x, y, w, h);
        if (w > 0 && Math.abs(w - lastW) > 1) {
            lastW = w;
            WrapLayout.invalidateHierarchy(this);
        }
    }

    @Override
    public void doLayout() {
        Insets ins = getInsets();
        int availW = Math.max(1, getWidth() - ins.left - ins.right);
        boolean rightVis = hasVisibleRight();
        Dimension lPref = leftComp != null ? leftComp.getPreferredSize() : new Dimension(0, 0);
        Dimension rPref = rightVis ? rightComp.getPreferredSize() : new Dimension(0, 0);

        if (useSingleRow(availW, rPref)) {
            int rw = rightVis ? Math.min(availW, rPref.width) : 0;
            int lw = Math.max(0, availW - (rightVis ? rw + hgap : 0));
            if (leftComp != null && leftComp.isVisible()) {
                int lh = leftComp.getPreferredSize().height;
                int rowH = Math.max(lh, rightVis ? rPref.height : 0);
                leftComp.setBounds(ins.left, ins.top, lw, Math.max(rowH, lh));
                if (rightVis) {
                    int ry = ins.top + Math.max(0, (Math.max(rowH, lh) - rPref.height) / 2);
                    rightComp.setBounds(ins.left + availW - rw, ry, rw, rPref.height);
                }
            } else if (rightVis) {
                rightComp.setBounds(ins.left + availW - rw, ins.top, rw, rPref.height);
            }
        } else {
            int y = ins.top;
            if (leftComp != null && leftComp.isVisible()) {
                leftComp.setSize(availW, Math.max(1, lPref.height));
                int lh = leftComp.getPreferredSize().height;
                leftComp.setBounds(ins.left, y, availW, lh);
                y += lh + vgap;
            }
            if (rightVis) {
                int rw = rightComp instanceof JPanel ? availW : Math.min(availW, rPref.width);
                int rx = (rightComp instanceof JPanel) ? ins.left : ins.left + Math.max(0, availW - rw);
                rightComp.setSize(rw, Math.max(1, rPref.height));
                int rh = rightComp.getPreferredSize().height;
                rightComp.setBounds(rx, y, rw, rh);
            }
        }
    }

    @Override
    public Dimension getPreferredSize() {
        Insets ins = getInsets();
        int availW = resolveAvailableWidth();
        boolean rightVis = hasVisibleRight();
        Dimension lPref = (leftComp != null && leftComp.isVisible()) ? leftComp.getPreferredSize() : new Dimension(0, 0);
        Dimension rPref = rightVis ? rightComp.getPreferredSize() : new Dimension(0, 0);

        if (useSingleRow(availW, rPref)) {
            int w = ins.left + ins.right + lPref.width + (rightVis ? hgap + rPref.width : 0);
            int h = ins.top + ins.bottom + Math.max(lPref.height, rPref.height);
            return new Dimension(Math.max(minLeftWidth, w), Math.max(1, h));
        } else {
            int h = ins.top + ins.bottom + lPref.height + (lPref.height > 0 && rightVis ? vgap : 0) + rPref.height;
            int w = ins.left + ins.right + Math.max(minLeftWidth, Math.max(lPref.width, rPref.width));
            return new Dimension(w, Math.max(1, h));
        }
    }

    @Override
    public Dimension getMinimumSize() {
        Insets ins = getInsets();
        Dimension pref = getPreferredSize();
        return new Dimension(Math.min(minLeftWidth + ins.left + ins.right, pref.width), pref.height);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }
}

package arenaforge.ui;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.JPanel;
import javax.swing.JViewport;

/**
 * GridLayout responsif 100% Native Java Swing:
 * Menurunkan jumlah kolom secara sinkron sesuai lebar aktual agar kartu tidak tergencet
 * maupun meluap keluar batas kanan saat jendela berada di resolusi 1024px–1440px.
 */
public class ResponsiveGridPanel extends JPanel {
    private final int minColWidth;
    private final int maxCols;
    private final int hgap;
    private int lastW = -1;
    private int lastCols = -1;

    public ResponsiveGridPanel(int minColWidth, int maxCols) {
        this(minColWidth, maxCols, 16, 16);
    }

    public ResponsiveGridPanel(int minColWidth, int maxCols, int hgap, int vgap) {
        super(new GridLayout(0, Math.max(1, maxCols), hgap, vgap));
        this.minColWidth = Math.max(120, minColWidth);
        this.maxCols = Math.max(1, maxCols);
        this.hgap = Math.max(0, hgap);
        setOpaque(false);
    }

    private int computeCols(int width) {
        Insets ins = getInsets();
        int inner = width - ins.left - ins.right;
        if (inner <= 0) {
            return maxCols;
        }
        return Math.max(1, Math.min(maxCols, (inner + hgap) / Math.max(1, minColWidth + hgap)));
    }

    private int resolveAvailableWidth() {
        if (getWidth() > 0) {
            return getWidth();
        }
        Container p = getParent();
        while (p != null) {
            if (p instanceof JViewport vp) {
                int vw = vp.getExtentSize().width > 0 ? vp.getExtentSize().width : vp.getWidth();
                if (vw > 0) {
                    return vw;
                }
            } else if (p.getWidth() > 0) {
                Insets ins = p.getInsets();
                return Math.max(1, p.getWidth() - ins.left - ins.right);
            }
            p = p.getParent();
        }
        return 0;
    }

    private boolean syncColumns(int width) {
        if (getLayout() instanceof GridLayout gl) {
            int targetCols = computeCols(width);
            if (gl.getColumns() != targetCols) {
                gl.setColumns(targetCols);
                lastCols = targetCols;
                return true;
            }
        }
        return false;
    }

    @Override
    public void setBounds(int x, int y, int w, int h) {
        boolean colsChanged = syncColumns(w);
        super.setBounds(x, y, w, h);
        if (w > 0 && (colsChanged || Math.abs(w - lastW) > 1)) {
            lastW = w;
            WrapLayout.invalidateHierarchy(this);
        }
    }

    @Override
    public void doLayout() {
        int aw = resolveAvailableWidth();
        if (syncColumns(aw)) {
            WrapLayout.invalidateHierarchy(this);
        }
        super.doLayout();
    }

    @Override
    public Dimension getPreferredSize() {
        syncColumns(resolveAvailableWidth());
        return super.getPreferredSize();
    }

    @Override
    public Dimension getMinimumSize() {
        Dimension pref = getPreferredSize();
        return new Dimension(Math.min(minColWidth, pref.width), pref.height);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }
}

package arenaforge.ui;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Insets;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.SwingUtilities;

/**
 * FlowLayout responsif 100% Native Java Swing yang menghitung ulang tinggi multi-baris
 * sesuai lebar kontainer aktual, sehingga grup tombol dan chip otomatis turun baris
 * tanpa pernah menabrak atau terpotong saat jendela menyempit.
 */
public class WrapLayout extends FlowLayout {

    public WrapLayout() {
        super(LEFT, 8, 6);
    }

    public WrapLayout(int align) {
        super(align, 8, 6);
    }

    public WrapLayout(int align, int hgap, int vgap) {
        super(align, hgap, vgap);
    }

    /** Membuat JPanel transparan ber-WrapLayout yang sinkron dengan BoxLayout & resize. */
    public static JPanel panel(int align, int hgap, int vgap) {
        JPanel p = new JPanel(new WrapLayout(align, hgap, vgap)) {
            private int lastW = -1;

            @Override
            public void setBounds(int x, int y, int w, int h) {
                super.setBounds(x, y, w, h);
                if (w > 0 && Math.abs(w - lastW) > 1) {
                    lastW = w;
                    invalidateHierarchy(this);
                }
            }

            @Override
            public Dimension getMinimumSize() {
                Dimension pref = getPreferredSize();
                return new Dimension(Math.min(40, pref.width), pref.height);
            }

            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        p.setOpaque(false);
        return p;
    }

    /** Membersihkan cache layout manager (BoxLayout/BorderLayout) secara sinkron ke atas dan menjadwalkan revalidate. */
    public static void invalidateHierarchy(Component comp) {
        for (Component c = comp; c != null; c = c.getParent()) {
            c.invalidate();
            if (c instanceof JScrollPane) {
                break;
            }
        }
        if (comp instanceof javax.swing.JComponent jc) {
            jc.revalidate();
        }
    }

    @Override
    public Dimension preferredLayoutSize(Container target) {
        return layoutSize(target, true);
    }

    @Override
    public Dimension minimumLayoutSize(Container target) {
        Dimension minimum = layoutSize(target, false);
        minimum.width -= (getHgap() + 1);
        return new Dimension(Math.max(0, minimum.width), minimum.height);
    }

    private Dimension layoutSize(Container target, boolean preferred) {
        synchronized (target.getTreeLock()) {
            int targetWidth = resolveTargetWidth(target);
            if (targetWidth <= 0) {
                targetWidth = Integer.MAX_VALUE;
            }

            int hgap = getHgap();
            int vgap = getVgap();
            Insets insets = target.getInsets();
            int horizontalInsetsAndGap = insets.left + insets.right + (hgap * 2);
            int maxWidth = targetWidth == Integer.MAX_VALUE ? Integer.MAX_VALUE : Math.max(1, targetWidth - horizontalInsetsAndGap);

            Dimension dim = new Dimension(0, 0);
            int rowWidth = 0;
            int rowHeight = 0;
            int nmembers = target.getComponentCount();

            for (int i = 0; i < nmembers; i++) {
                Component m = target.getComponent(i);
                if (!m.isVisible()) {
                    continue;
                }
                Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();
                if (rowWidth > 0 && rowWidth + hgap + d.width > maxWidth) {
                    addRow(dim, rowWidth, rowHeight);
                    rowWidth = 0;
                    rowHeight = 0;
                }
                if (rowWidth > 0) {
                    rowWidth += hgap;
                }
                rowWidth += d.width;
                rowHeight = Math.max(rowHeight, d.height);
            }
            addRow(dim, rowWidth, rowHeight);

            dim.width += horizontalInsetsAndGap;
            dim.height += insets.top + insets.bottom + vgap * 2;

            Container scrollPane = SwingUtilities.getAncestorOfClass(JScrollPane.class, target);
            if (scrollPane != null && target.isValid()) {
                dim.width = Math.max(0, dim.width - (hgap + 1));
            }
            return dim;
        }
    }

    private static int resolveTargetWidth(Container target) {
        int w = target.getWidth();
        if (w > 0) {
            return w;
        }
        Container p = target.getParent();
        while (p != null) {
            if (p instanceof JViewport vp) {
                int vw = vp.getExtentSize().width;
                if (vw > 0) {
                    return vw;
                }
                if (vp.getWidth() > 0) {
                    return vp.getWidth();
                }
            } else if (p.getWidth() > 0) {
                Insets ins = p.getInsets();
                return Math.max(1, p.getWidth() - ins.left - ins.right);
            }
            p = p.getParent();
        }
        return 0;
    }

    private void addRow(Dimension dim, int rowWidth, int rowHeight) {
        dim.width = Math.max(dim.width, rowWidth);
        if (rowHeight == 0) {
            return;
        }
        if (dim.height > 0) {
            dim.height += getVgap();
        }
        dim.height += rowHeight;
    }
}

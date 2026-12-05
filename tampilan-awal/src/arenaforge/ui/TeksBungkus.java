package arenaforge.ui;

import arenaforge.Tema;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.JTextArea;
import javax.swing.text.View;

/**
 * Teks yang otomatis turun baris, dipakai sebagai pengganti JLabel berformat HTML.
 * Lebarnya mengikuti induk tetapi tidak melebihi lebarMaks, dan tinggi diukur akurat melalui RootView.
 */
public class TeksBungkus extends JTextArea {
    private final int lebarMaks;
    private int lastMeasuredWidth = -1;
    private final ComponentAdapter pengamat = new ComponentAdapter() {
        @Override
        public void componentResized(ComponentEvent e) {
            int w = getWidth() > 20 ? Math.min(lebarMaks, getWidth()) : -1;
            if (w > 20 && Math.abs(w - lastMeasuredWidth) > 2) {
                revalidate();
            }
        }
    };

    public TeksBungkus(String teks, float ukuran, Color warna, int lebarMaks) {
        super(teks);
        this.lebarMaks = Math.max(40, lebarMaks);
        setEditable(false);
        setFocusable(false);
        setOpaque(false);
        setLineWrap(true);
        setWrapStyleWord(true);
        setBorder(null);
        setFont(Tema.font(Font.PLAIN, ukuran));
        setForeground(warna);
        addComponentListener(pengamat);
    }

    public TeksBungkus(String teks, float ukuran, Color warna) {
        this(teks, ukuran, warna, 640);
    }

    @Override
    public void addNotify() {
        super.addNotify();
        if (getParent() != null) {
            getParent().addComponentListener(pengamat);
        }
    }

    @Override
    public void removeNotify() {
        if (getParent() != null) {
            getParent().removeComponentListener(pengamat);
        }
        super.removeNotify();
    }

    @Override
    public void setBounds(int x, int y, int w, int h) {
        super.setBounds(x, y, w, h);
        int bounded = w > 20 ? Math.min(lebarMaks, w) : -1;
        if (bounded > 20 && Math.abs(bounded - lastMeasuredWidth) > 1) {
            lastMeasuredWidth = bounded;
            WrapLayout.invalidateHierarchy(this);
        }
    }

    @Override
    public Dimension getPreferredSize() {
        int available = lebarMaks;
        if (getWidth() > 20) {
            available = Math.min(lebarMaks, getWidth());
        } else if (getParent() != null && getParent().getWidth() > 0) {
            Insets pIns = getParent().getInsets();
            int parentInner = getParent().getWidth() - pIns.left - pIns.right;
            if (parentInner > 20) {
                available = Math.min(lebarMaks, parentInner);
            }
        }
        lastMeasuredWidth = available;
        Insets ownIns = getInsets();
        int textW = Math.max(20, available - ownIns.left - ownIns.right);
        View root = getUI().getRootView(this);
        root.setSize(textW, Float.MAX_VALUE);
        int textH = Math.max(getFontMetrics(getFont()).getHeight(),
                (int) Math.ceil(root.getPreferredSpan(View.Y_AXIS)));
        return new Dimension(available, textH + ownIns.top + ownIns.bottom + 4);
    }

    @Override
    public Dimension getMinimumSize() {
        Dimension pref = getPreferredSize();
        return new Dimension(Math.min(40, pref.width), pref.height);
    }

    @Override
    public Dimension getMaximumSize() {
        Dimension pref = getPreferredSize();
        return new Dimension(Math.max(lebarMaks, pref.width), pref.height);
    }
}
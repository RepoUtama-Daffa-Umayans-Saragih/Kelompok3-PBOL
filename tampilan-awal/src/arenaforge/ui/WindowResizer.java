package arenaforge.ui;

import java.awt.AWTEvent;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.AWTEventListener;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.SwingUtilities;

/**
 * Penanganan resize mulus untuk jendela JFrame undecorated dari semua 8 tepi & sudut.
 */
public final class WindowResizer {
    private static final int HIT = 6;

    private WindowResizer() {
    }

    public static void install(Window win, CustomTitleBar titleBar) {
        if (win == null) {
            return;
        }
        ResizerListener listener = new ResizerListener(win, titleBar);
        Toolkit.getDefaultToolkit().addAWTEventListener(
                listener, AWTEvent.MOUSE_EVENT_MASK | AWTEvent.MOUSE_MOTION_EVENT_MASK);
        win.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                Toolkit.getDefaultToolkit().removeAWTEventListener(listener);
            }
        });
    }

    private static final class ResizerListener implements AWTEventListener {
        private final Window win;
        private final CustomTitleBar titleBar;
        private int edgeMask = 0;
        private Point startScreen;
        private Rectangle startBounds;

        ResizerListener(Window win, CustomTitleBar titleBar) {
            this.win = win;
            this.titleBar = titleBar;
        }

        @Override
        public void eventDispatched(AWTEvent event) {
            if (!(event instanceof MouseEvent me) || !win.isVisible()) {
                return;
            }
            if (titleBar != null && titleBar.isWindowMaximized()) {
                return;
            }
            Object src = me.getSource();
            if (!(src instanceof Component comp)) {
                return;
            }
            Window ancestor = comp instanceof Window w ? w : SwingUtilities.getWindowAncestor(comp);
            if (ancestor != win) {
                return;
            }

            Point winPt = SwingUtilities.convertPoint(comp, me.getPoint(), win);
            int id = me.getID();

            if (id == MouseEvent.MOUSE_MOVED) {
                int mask = detectEdge(winPt);
                if (mask != 0) {
                    win.setCursor(cursorForMask(mask));
                } else if (win.getCursor().getType() != Cursor.DEFAULT_CURSOR) {
                    win.setCursor(Cursor.getDefaultCursor());
                }
            } else if (id == MouseEvent.MOUSE_PRESSED && SwingUtilities.isLeftMouseButton(me)) {
                int mask = detectEdge(winPt);
                if (mask != 0) {
                    edgeMask = mask;
                    startScreen = me.getLocationOnScreen();
                    startBounds = win.getBounds();
                    me.consume();
                }
            } else if (id == MouseEvent.MOUSE_DRAGGED && edgeMask != 0 && startScreen != null && startBounds != null) {
                Point now = me.getLocationOnScreen();
                int dx = now.x - startScreen.x;
                int dy = now.y - startScreen.y;
                Dimension min = win.getMinimumSize();
                int minW = Math.max(320, min != null ? min.width : 320);
                int minH = Math.max(240, min != null ? min.height : 240);

                int x = startBounds.x;
                int y = startBounds.y;
                int w = startBounds.width;
                int h = startBounds.height;

                if ((edgeMask & 1) != 0) { // left
                    int nw = Math.max(minW, w - dx);
                    x += (w - nw);
                    w = nw;
                }
                if ((edgeMask & 2) != 0) { // right
                    w = Math.max(minW, w + dx);
                }
                if ((edgeMask & 4) != 0) { // top
                    int nh = Math.max(minH, h - dy);
                    y += (h - nh);
                    h = nh;
                }
                if ((edgeMask & 8) != 0) { // bottom
                    h = Math.max(minH, h + dy);
                }
                win.setBounds(x, y, w, h);
                me.consume();
            } else if (id == MouseEvent.MOUSE_RELEASED && edgeMask != 0) {
                edgeMask = 0;
                startScreen = null;
                startBounds = null;
                win.setCursor(Cursor.getDefaultCursor());
                me.consume();
            }
        }

        private int detectEdge(Point p) {
            int w = win.getWidth();
            int h = win.getHeight();
            int mask = 0;
            if (p.x >= 0 && p.x <= HIT) mask |= 1;
            else if (p.x >= w - HIT && p.x <= w) mask |= 2;
            if (p.y >= 0 && p.y <= HIT) mask |= 4;
            else if (p.y >= h - HIT && p.y <= h) mask |= 8;
            return mask;
        }

        private static Cursor cursorForMask(int mask) {
            return switch (mask) {
                case 1 -> Cursor.getPredefinedCursor(Cursor.W_RESIZE_CURSOR);
                case 2 -> Cursor.getPredefinedCursor(Cursor.E_RESIZE_CURSOR);
                case 4 -> Cursor.getPredefinedCursor(Cursor.N_RESIZE_CURSOR);
                case 8 -> Cursor.getPredefinedCursor(Cursor.S_RESIZE_CURSOR);
                case 5 -> Cursor.getPredefinedCursor(Cursor.NW_RESIZE_CURSOR);
                case 6 -> Cursor.getPredefinedCursor(Cursor.NE_RESIZE_CURSOR);
                case 9 -> Cursor.getPredefinedCursor(Cursor.SW_RESIZE_CURSOR);
                case 10 -> Cursor.getPredefinedCursor(Cursor.SE_RESIZE_CURSOR);
                default -> Cursor.getDefaultCursor();
            };
        }
    }
}

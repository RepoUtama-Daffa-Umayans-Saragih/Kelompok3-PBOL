package arenaforge.ui;

import arenaforge.Tema;
import arenaforge.ui.icons.ArenaForgeBrand;
import arenaforge.ui.icons.NavIcons;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowEvent;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Title Bar gelap kustom bergaya aplikasi desktop-web modern (tinggi 40px):
 * menampilkan logo ArenaForgeBrand + judul di kiri, tombol Minimize/Maximize/Close di kanan,
 * drag-to-move, serta double-click maximize yang menghormati batas taskbar Windows.
 */
public class CustomTitleBar extends JPanel {
    private final Window owner;
    private final boolean allowMaximize;
    private final JLabel lblTitle;
    private ChromeButton btnMaxRestore;

    private boolean maximized;
    private Rectangle restoreBounds;
    private Point dragOffset;

    public CustomTitleBar(Window owner, String title, boolean allowMaximize) {
        super(new BorderLayout());
        this.owner = owner;
        this.allowMaximize = allowMaximize && (owner instanceof JFrame);
        setBackground(Tema.HITAM);
        setPreferredSize(new Dimension(100, 40));

        JPanel left = new JPanel(new BorderLayout(10, 0));
        left.setOpaque(false);
        left.setBorder(Tema.padding(9, 14, 9, 8));
        JLabel lblLogo = new JLabel(ArenaForgeBrand.emblem(20));
        lblTitle = new EllipsisLabel(title == null ? "ArenaForge" : title, Font.BOLD, 12.5f, Tema.TEKS_REDUP);
        left.add(lblLogo, BorderLayout.WEST);
        left.add(lblTitle, BorderLayout.CENTER);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        controls.setOpaque(false);
        if (owner instanceof JFrame frame) {
            ChromeButton btnMin = new ChromeButton(NavIcons.minimize(14), false);
            btnMin.setToolTipText("Perkecil");
            btnMin.addActionListener(e -> frame.setState(Frame.ICONIFIED));
            controls.add(btnMin);

            if (this.allowMaximize) {
                btnMaxRestore = new ChromeButton(NavIcons.maximize(13), false);
                btnMaxRestore.setToolTipText("Perbesar / Kembalikan");
                btnMaxRestore.addActionListener(e -> toggleMaximize());
                controls.add(btnMaxRestore);
            }
        }

        ChromeButton btnClose = new ChromeButton(NavIcons.close(14), true);
        btnClose.setToolTipText("Tutup");
        btnClose.addActionListener(e -> owner.dispatchEvent(new WindowEvent(owner, WindowEvent.WINDOW_CLOSING)));
        controls.add(btnClose);

        add(left, BorderLayout.CENTER);
        add(controls, BorderLayout.EAST);

        MouseAdapter drag = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (e.getButton() != MouseEvent.BUTTON1) {
                    return;
                }
                if (e.getClickCount() == 2 && CustomTitleBar.this.allowMaximize) {
                    toggleMaximize();
                    dragOffset = null;
                    return;
                }
                dragOffset = e.getPoint();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (dragOffset == null) {
                    return;
                }
                Point screen = e.getLocationOnScreen();
                if (maximized && restoreBounds != null) {
                    float ratioX = Math.max(0.1f, Math.min(0.9f, (float) dragOffset.x / Math.max(1, getWidth())));
                    maximized = false;
                    updateMaxIcon();
                    owner.setSize(restoreBounds.width, restoreBounds.height);
                    dragOffset = new Point(Math.round(restoreBounds.width * ratioX), dragOffset.y);
                }
                owner.setLocation(screen.x - dragOffset.x, screen.y - dragOffset.y);
            }
        };
        addMouseListener(drag);
        addMouseMotionListener(drag);
        left.addMouseListener(drag);
        left.addMouseMotionListener(drag);
    }

    public void setTitleText(String title) {
        lblTitle.setText(title == null ? "" : title);
    }

    public boolean isWindowMaximized() {
        return maximized;
    }

    public void toggleMaximize() {
        if (!allowMaximize || !(owner instanceof JFrame frame)) {
            return;
        }
        if (!maximized) {
            restoreBounds = frame.getBounds();
            Rectangle maxBounds = computeUsableScreenBounds(frame);
            frame.setBounds(maxBounds);
            maximized = true;
        } else {
            if (restoreBounds != null) {
                frame.setBounds(restoreBounds);
            }
            maximized = false;
        }
        updateMaxIcon();
        frame.revalidate();
        frame.repaint();
    }

    private void updateMaxIcon() {
        if (btnMaxRestore != null) {
            btnMaxRestore.setChromeIcon(maximized ? NavIcons.restore(13) : NavIcons.maximize(13));
        }
    }

    private static Rectangle computeUsableScreenBounds(JFrame frame) {
        GraphicsConfiguration gc = frame.getGraphicsConfiguration();
        if (gc != null) {
            Rectangle b = gc.getBounds();
            Insets ins = Toolkit.getDefaultToolkit().getScreenInsets(gc);
            return new Rectangle(
                    b.x + ins.left,
                    b.y + ins.top,
                    Math.max(400, b.width - ins.left - ins.right),
                    Math.max(300, b.height - ins.top - ins.bottom));
        }
        return java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        try {
            Tema.enableAA(g);
            g.setColor(Tema.HITAM);
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(Tema.alpha(Tema.MARUN, 0.45f));
            g.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
        } finally {
            g.dispose();
        }
    }

    private static final class ChromeButton extends JButton {
        private final boolean closeRole;
        private Icon icon;

        ChromeButton(Icon icon, boolean closeRole) {
            this.icon = icon;
            this.closeRole = closeRole;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setPreferredSize(new Dimension(44, 39));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        void setChromeIcon(Icon icon) {
            this.icon = icon;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            try {
                Tema.enableAA(g);
                boolean hover = getModel().isRollover();
                boolean press = getModel().isPressed();
                int w = getWidth();
                int h = getHeight();
                if (press) {
                    g.setColor(closeRole ? Tema.MARUN : Tema.alpha(Tema.MARUN, 0.50f));
                    g.fillRect(0, 0, w, h);
                } else if (hover) {
                    g.setColor(closeRole ? Tema.CRIMSON : Tema.alpha(Tema.MARUN, 0.30f));
                    g.fillRect(0, 0, w, h);
                }
                if (icon != null) {
                    int ix = (w - icon.getIconWidth()) / 2;
                    int iy = (h - icon.getIconHeight()) / 2;
                    icon.paintIcon(this, g, ix, iy);
                }
            } finally {
                g.dispose();
            }
        }
    }
}

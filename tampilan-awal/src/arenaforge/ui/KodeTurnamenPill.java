package arenaforge.ui;

import arenaforge.Tema;
import arenaforge.ui.icons.NavIcons;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.HeadlessException;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Komponen Pill Kode Turnamen 100% Native Swing + Graphics2D dengan fitur salin 1-klik:
 * - Variant header: pill #000000 berborder #C00000 + ikon kunci + label KODE + kode tebal + tombol "Salin".
 * - Variant kompak: chip ramping untuk kartu Turnamen dengan tombol salin mini anti-propagasik klik kartu.
 * - Variant besar: kotak kode menonjol untuk panel onboarding PENDAFTARAN.
 */
public class KodeTurnamenPill extends JPanel {
    public enum Varian {
        HEADER,
        KOMPAK,
        BESAR
    }

    private final Varian varian;
    private String kode;
    private int lebarSeragam;
    private boolean hovered;
    private boolean copied;
    private Timer resetTimer;

    private final JLabel lblKeyIcon = new JLabel();
    private final JLabel lblPrefix = Tema.labelMicro("KODE");
    private final JLabel lblKode = new JLabel();
    private final CopyButton btnCopy;

    private KodeTurnamenPill(String kode, Varian varian) {
        super(new BorderLayout(0, 0));
        this.varian = varian;
        this.btnCopy = new CopyButton(varian != Varian.KOMPAK, varian == Varian.BESAR);
        setOpaque(false);

        int padV = varian == Varian.BESAR ? 9 : varian == Varian.HEADER ? 4 : 3;
        int padL = varian == Varian.BESAR ? 16 : varian == Varian.HEADER ? 10 : 8;
        int padR = varian == Varian.BESAR ? 10 : varian == Varian.HEADER ? 6 : 4;
        setBorder(Tema.padding(padV, padL, padV, padR));

        int iconSize = varian == Varian.BESAR ? 18 : varian == Varian.HEADER ? 14 : 12;
        lblKeyIcon.setIcon(NavIcons.key(iconSize, Tema.MERAH));

        float kodeFontSize = varian == Varian.BESAR ? 20f : varian == Varian.HEADER ? 13.5f : 11f;
        lblKode.setFont(Tema.fontKode(kodeFontSize));
        lblKode.setForeground(Tema.TEKS);

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, varian == Varian.KOMPAK ? 4 : 6, 0));
        kiri.setOpaque(false);
        kiri.add(lblKeyIcon);
        if (varian != Varian.KOMPAK) {
            lblPrefix.setForeground(Tema.TEKS_REDUP);
            kiri.add(lblPrefix);
        }
        kiri.add(lblKode);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, varian == Varian.BESAR ? 8 : 4, 0));
        kanan.setOpaque(false);
        kanan.add(Box.createHorizontalStrut(varian == Varian.BESAR ? 10 : 6));
        kanan.add(btnCopy);

        add(kiri, BorderLayout.CENTER);
        add(kanan, BorderLayout.EAST);

        btnCopy.addActionListener(e -> salinDanFeedback());

        // Konsumsi event mouse di dalam pill agar klik tombol Salin di dalam kartu Turnamen tidak membuka ruang secara tidak sengaja
        MouseAdapter tracker = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (getMousePosition(true) == null) {
                    hovered = false;
                    repaint();
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                e.consume();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                e.consume();
                if (!SwingUtilities.isDescendingFrom(e.getComponent(), btnCopy)) {
                    salinDanFeedback();
                }
            }
        };
        addMouseListener(tracker);
        kiri.addMouseListener(tracker);
        btnCopy.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (getMousePosition(true) == null) {
                    hovered = false;
                    repaint();
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                e.consume();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                e.consume();
            }
        });

        setKode(kode);
    }

    public static KodeTurnamenPill header(String kode) {
        return new KodeTurnamenPill(kode, Varian.HEADER);
    }

    public static KodeTurnamenPill kompak(String kode) {
        return new KodeTurnamenPill(kode, Varian.KOMPAK);
    }

    public static KodeTurnamenPill kompakSeragam(String kode, int lebar) {
        return new KodeTurnamenPill(kode, Varian.KOMPAK).lebarTetap(lebar);
    }

    public static KodeTurnamenPill besar(String kode) {
        return new KodeTurnamenPill(kode, Varian.BESAR);
    }

    public KodeTurnamenPill lebarTetap(int lebar) {
        this.lebarSeragam = Math.max(0, lebar);
        revalidate();
        repaint();
        return this;
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension nat = super.getPreferredSize();
        int minH = varian == Varian.BESAR ? 46 : varian == Varian.HEADER ? 34 : 28;
        return new Dimension(Math.max(lebarSeragam, nat.width + 6), Math.max(minH, nat.height));
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    public String getKode() {
        return kode;
    }

    public final void setKode(String kode) {
        this.kode = kode == null || kode.isBlank() ? "-" : kode.trim().toUpperCase();
        lblKode.setText(this.kode);
        String tip = "Klik untuk menyalin kode turnamen " + this.kode;
        setToolTipText(tip);
        btnCopy.setToolTipText("Salin kode " + this.kode);
        revalidate();
        repaint();
    }

    private void salinDanFeedback() {
        if (kode == null || kode.isBlank() || "-".equals(kode)) {
            return;
        }
        salinKeClipboard(this, kode);
        copied = true;
        btnCopy.setCopied(true);
        repaint();
        if (resetTimer != null) {
            resetTimer.stop();
        }
        resetTimer = new Timer(1800, e -> {
            copied = false;
            btnCopy.setCopied(false);
            repaint();
        });
        resetTimer.setRepeats(false);
        resetTimer.start();
    }

    public static void salinKeClipboard(Component anchor, String kode) {
        if (kode == null || kode.isBlank()) {
            return;
        }
        String bersih = kode.trim().toUpperCase();
        try {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(bersih), null);
        } catch (HeadlessException | IllegalStateException ignored) {
            // Mode headless atau clipboard sibuk: tetap tampilkan toast konfirmasi di aplikasi
        }
        if (anchor != null) {
            ToastNotification.tampil(anchor, "Kode turnamen " + bersih + " berhasil disalin");
        }
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        try {
            Tema.enableAA(g);
            int w = getWidth();
            int h = getHeight();
            int arc = varian == Varian.KOMPAK ? 8 : 10;

            g.setColor(Tema.HITAM);
            g.fillRoundRect(0, 0, w, h, arc, arc);

            // Garis pembatas vertikal halus antara kode dan tombol Salin
            int btnW = btnCopy.getWidth();
            if (btnW > 0) {
                int divX = Math.max(24, w - btnW - (varian == Varian.BESAR ? 18 : varian == Varian.HEADER ? 10 : 6));
                g.setColor(Tema.BORDER_HALUS);
                g.drawLine(divX, 5, divX, Math.max(6, h - 6));
            }

            Color border = copied || hovered ? Tema.MERAH : Tema.CRIMSON;
            g.setColor(border);
            g.setStroke(new BasicStroke(copied || hovered ? 1.4f : 1.1f));
            g.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
        } finally {
            g.dispose();
        }
    }

    private static final class CopyButton extends JButton {
        private final boolean showText;
        private final boolean large;
        private boolean copiedState;

        CopyButton(boolean showText, boolean large) {
            this.showText = showText;
            this.large = large;
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFont(Tema.font(Font.BOLD, large ? 12.5f : 11.5f));
            setForeground(Tema.TEKS);
            setIconTextGap(5);
            updateVisual();
        }

        void setCopied(boolean copied) {
            this.copiedState = copied;
            updateVisual();
        }

        private void updateVisual() {
            int sz = large ? 15 : showText ? 13 : 12;
            Color iconColor = copiedState ? Tema.MERAH : (showText ? Tema.TEKS : Tema.TEKS_REDUP);
            setIcon(copiedState ? NavIcons.check(sz, iconColor) : NavIcons.copy(sz, iconColor));
            if (showText) {
                if (copiedState) {
                    setText("Tersalin!");
                } else {
                    setText(large ? "Salin Kode Turnamen" : "Salin");
                }
            } else {
                setText("");
            }
            setForeground(copiedState ? Tema.MERAH : Tema.TEKS);
            setBorder(showText ? Tema.padding(large ? 6 : 3, large ? 12 : 8, large ? 6 : 3, large ? 12 : 8)
                    : Tema.padding(2, 4, 2, 4));
            revalidate();
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            if (!showText) {
                return new Dimension(Math.max(22, d.width + 4), Math.max(20, d.height));
            }
            FontMetrics fm = getFontMetrics(getFont());
            String baseText = large ? "Salin Kode Turnamen" : "Salin";
            int maxTextW = Math.max(fm.stringWidth(baseText), fm.stringWidth("Tersalin!"));
            int iconW = getIcon() != null ? getIcon().getIconWidth() + getIconTextGap() : 0;
            java.awt.Insets ins = getInsets();
            int safeW = maxTextW + iconW + ins.left + ins.right + 8;
            return new Dimension(Math.max(d.width + 4, safeW), Math.max(large ? 32 : 24, d.height));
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
                int w = getWidth();
                int h = getHeight();
                if (getModel().isPressed() || getModel().isRollover() || copiedState) {
                    g.setColor(copiedState ? Tema.alpha(Tema.MARUN, 0.55f)
                            : getModel().isPressed() ? Tema.CRIMSON : Tema.SURFACE_2);
                    g.fillRoundRect(0, 0, w, h, 7, 7);
                }
            } finally {
                g.dispose();
            }
            super.paintComponent(g0);
        }
    }
}

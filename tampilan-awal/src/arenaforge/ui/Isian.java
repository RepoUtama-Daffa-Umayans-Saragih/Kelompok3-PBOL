package arenaforge.ui;

import arenaforge.Tema;
import arenaforge.ui.icons.NavIcons;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.Path2D;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.plaf.basic.BasicSpinnerUI;
import javax.swing.text.JTextComponent;

/**
 * Pabrik input teks, password, dan spinner modern bergaya web ArenaForge:
 * - Kotak recessed #000000 dengan radius 10px, tinggi 40px
 * - Placeholder lembut (#FFFFFF alpha 35%), leading icon opsional
 * - Transisi border animasi 60 FPS (#700000 alpha 65% -> #FF0000 + outer ring glow)
 * - PasswordInput lengkap dengan tombol toggle mata (eye / eyeOff) terintegrasi.
 */
public final class Isian {
    private Isian() {
    }

    public static JTextField teks(int kolom) {
        return teks(kolom, null);
    }

    public static JTextField teks(int kolom, String placeholder) {
        return teksDenganIkon(kolom, placeholder, null);
    }

    public static JTextField teksDenganIkon(int kolom, String placeholder, Icon leadingIcon) {
        return new ModernTextField(kolom, placeholder, leadingIcon);
    }

    public static JPasswordField sandi(int kolom) {
        return gayai(new JPasswordField(kolom));
    }

    public static PasswordInput sandiModern(int kolom, String placeholder, Icon leadingIcon) {
        return new PasswordInput(kolom, placeholder, leadingIcon);
    }

    public static <T extends JTextComponent> T gayai(T isian) {
        isian.setBackground(Tema.HITAM);
        isian.setForeground(Tema.TEKS);
        isian.setCaretColor(Tema.TEKS);
        isian.setSelectionColor(Tema.CRIMSON);
        isian.setSelectedTextColor(Tema.TEKS);
        isian.setFont(Tema.font(Font.PLAIN, 13.5f));
        isian.setDisabledTextColor(Tema.TEKS_GUGUR);
        isian.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.alpha(Tema.MARUN, 0.65f)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        isian.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                isian.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Tema.MERAH),
                        BorderFactory.createEmptyBorder(8, 12, 8, 12)));
            }

            @Override
            public void focusLost(FocusEvent e) {
                isian.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Tema.alpha(Tema.MARUN, 0.65f)),
                        BorderFactory.createEmptyBorder(8, 12, 8, 12)));
            }
        });
        return isian;
    }

    public static JSpinner gayaiSpinner(JSpinner sp) {
        if (sp == null) {
            return null;
        }
        sp.setUI(new DarkSpinnerUI());
        sp.setBorder(BorderFactory.createLineBorder(Tema.BORDER_HALUS));
        sp.setBackground(Tema.HITAM);
        sp.setPreferredSize(new Dimension(Math.max(88, sp.getPreferredSize().width), 36));
        JComponent ed = sp.getEditor();
        if (ed instanceof JSpinner.DefaultEditor de) {
            JTextField tf = de.getTextField();
            tf.setBackground(Tema.HITAM);
            tf.setForeground(Tema.TEKS);
            tf.setCaretColor(Tema.TEKS);
            tf.setSelectionColor(Tema.CRIMSON);
            tf.setSelectedTextColor(Tema.TEKS);
            tf.setFont(Tema.font(Font.BOLD, 13f));
            tf.setBorder(Tema.padding(4, 8, 4, 8));
        }
        return sp;
    }

    private static final class DarkSpinnerUI extends BasicSpinnerUI {
        @Override
        protected java.awt.Component createNextButton() {
            JButton b = buatTombolPanah(true);
            installNextButtonListeners(b);
            return b;
        }

        @Override
        protected java.awt.Component createPreviousButton() {
            JButton b = buatTombolPanah(false);
            installPreviousButtonListeners(b);
            return b;
        }

        private static JButton buatTombolPanah(boolean atas) {
            JButton btn = new JButton() {
                @Override
                protected void paintComponent(Graphics g0) {
                    Graphics2D g = (Graphics2D) g0.create();
                    try {
                        Tema.enableAA(g);
                        int w = getWidth();
                        int h = getHeight();
                        g.setColor(getModel().isPressed() ? Tema.CRIMSON
                                : getModel().isRollover() ? Tema.SURFACE_2 : Tema.SURFACE_1);
                        g.fillRect(0, 0, w, h);
                        g.setColor(Tema.BORDER_HALUS);
                        g.drawLine(0, 0, 0, h - 1);
                        if (!atas) {
                            g.drawLine(0, 0, w - 1, 0);
                        }
                        g.setColor(isEnabled() ? (getModel().isRollover() ? Tema.MERAH : Tema.TEKS_REDUP) : Tema.TEKS_GUGUR);
                        g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        double cx = w / 2.0;
                        double cy = h / 2.0 + (atas ? 1.0 : -1.0);
                        Path2D.Double chev = new Path2D.Double();
                        if (atas) {
                            chev.moveTo(cx - 3.5, cy + 2.0);
                            chev.lineTo(cx, cy - 2.0);
                            chev.lineTo(cx + 3.5, cy + 2.0);
                        } else {
                            chev.moveTo(cx - 3.5, cy - 2.0);
                            chev.lineTo(cx, cy + 2.0);
                            chev.lineTo(cx + 3.5, cy - 2.0);
                        }
                        g.draw(chev);
                    } finally {
                        g.dispose();
                    }
                }
            };
            btn.setName(atas ? "Spinner.nextButton" : "Spinner.previousButton");
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setContentAreaFilled(false);
            btn.setOpaque(false);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.setPreferredSize(new Dimension(24, 18));
            btn.setVerticalAlignment(SwingConstants.CENTER);
            return btn;
        }
    }

    public static final class ModernTextField extends JTextField {
        private final String placeholder;
        private final Icon leadingIcon;
        private float focusAlpha = 0f;
        private Timer focusTimer;

        ModernTextField(int kolom, String placeholder, Icon leadingIcon) {
            super(kolom);
            this.placeholder = placeholder;
            this.leadingIcon = leadingIcon;
            setOpaque(false);
            setForeground(Tema.TEKS);
            setCaretColor(Tema.TEKS);
            setSelectionColor(Tema.CRIMSON);
            setSelectedTextColor(Tema.TEKS);
            setDisabledTextColor(Tema.TEKS_GUGUR);
            setFont(Tema.font(Font.PLAIN, 13.5f));
            int leftPad = leadingIcon != null ? leadingIcon.getIconWidth() + 20 : 14;
            setBorder(Tema.padding(9, leftPad, 9, 14));

            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    animateFocus(true);
                }

                @Override
                public void focusLost(FocusEvent e) {
                    animateFocus(false);
                }
            });
        }

        private void animateFocus(boolean in) {
            float target = in ? 1f : 0f;
            if (!isShowing()) {
                focusAlpha = target;
                repaint();
                return;
            }
            if (focusTimer != null && focusTimer.isRunning()) {
                focusTimer.stop();
            }
            focusTimer = new Timer(16, e -> {
                if (!isDisplayable() || !isShowing()) {
                    focusAlpha = target;
                    ((Timer) e.getSource()).stop();
                    return;
                }
                focusAlpha += (target - focusAlpha) * 0.30f;
                if (Math.abs(target - focusAlpha) < 0.03f) {
                    focusAlpha = target;
                    ((Timer) e.getSource()).stop();
                }
                repaint();
            });
            focusTimer.start();
        }

        @Override
        public void removeNotify() {
            if (focusTimer != null) {
                focusTimer.stop();
            }
            super.removeNotify();
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width, Math.max(40, d.height));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            int w = getWidth();
            int h = getHeight();
            int arc = 10;

            Graphics2D g = (Graphics2D) g0.create();
            try {
                Tema.enableAA(g);
                if (focusAlpha > 0.04f && isEnabled()) {
                    g.setColor(Tema.alpha(Tema.MERAH, 0.16f * focusAlpha));
                    g.fillRoundRect(0, 0, w, h, arc + 2, arc + 2);
                }
                g.setColor(isEnabled() ? Tema.HITAM : Tema.blend(Tema.MARUN, 0.10f));
                g.fillRoundRect(2, 2, w - 4, h - 4, arc, arc);

                if (leadingIcon != null) {
                    int iy = (h - leadingIcon.getIconHeight()) / 2;
                    leadingIcon.paintIcon(this, g, 12, iy);
                }
            } finally {
                g.dispose();
            }

            super.paintComponent(g0);

            if (placeholder != null && !placeholder.isEmpty() && (getText() == null || getText().isEmpty())) {
                Graphics2D gp = (Graphics2D) g0.create();
                try {
                    Tema.enableAA(gp);
                    gp.setFont(getFont());
                    gp.setColor(Tema.PLACEHOLDER);
                    FontMetrics fm = gp.getFontMetrics();
                    int px = getInsets().left;
                    int py = (h + fm.getAscent() - fm.getDescent()) / 2;
                    gp.drawString(placeholder, px, py);
                } finally {
                    gp.dispose();
                }
            }

            Graphics2D gb = (Graphics2D) g0.create();
            try {
                Tema.enableAA(gb);
                Color border = !isEnabled()
                        ? Tema.BORDER_GUGUR
                        : Tema.lerp(Tema.BORDER_HALUS, Tema.MERAH, focusAlpha);
                gb.setColor(border);
                gb.setStroke(new BasicStroke(focusAlpha > 0.4f ? 1.4f : 1f));
                gb.drawRoundRect(2, 2, w - 5, h - 5, arc, arc);
            } finally {
                gb.dispose();
            }
        }
    }

    /** Input Password modern dengan ikon kunci kiri + toggle mata vektor terintegrasi di kanan. */
    public static final class PasswordInput extends JPanel {
        private final JPasswordField field;
        private final JButton btnToggle = new JButton();
        private final char echoChar;
        private final String placeholder;
        private final Icon leadingIcon;
        private boolean shown = false;
        private float focusAlpha = 0f;
        private Timer focusTimer;

        PasswordInput(int kolom, String placeholder, Icon leadingIcon) {
            super(new BorderLayout());
            this.placeholder = placeholder;
            this.leadingIcon = leadingIcon;
            setOpaque(false);

            this.field = new JPasswordField(kolom) {
                @Override
                protected void paintComponent(Graphics g0) {
                    super.paintComponent(g0);
                    if (PasswordInput.this.placeholder != null && !PasswordInput.this.placeholder.isEmpty()
                            && getPassword().length == 0) {
                        Graphics2D g = (Graphics2D) g0.create();
                        Tema.enableAA(g);
                        g.setFont(getFont());
                        g.setColor(Tema.PLACEHOLDER);
                        FontMetrics fm = g.getFontMetrics();
                        g.drawString(PasswordInput.this.placeholder, getInsets().left,
                                (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                        g.dispose();
                    }
                }
            };
            this.echoChar = field.getEchoChar();
            field.setOpaque(false);
            field.setForeground(Tema.TEKS);
            field.setCaretColor(Tema.TEKS);
            field.setSelectionColor(Tema.CRIMSON);
            field.setSelectedTextColor(Tema.TEKS);
            field.setDisabledTextColor(Tema.TEKS_GUGUR);
            field.setFont(Tema.font(Font.PLAIN, 13.5f));
            int leftPad = leadingIcon != null ? leadingIcon.getIconWidth() + 20 : 14;
            field.setBorder(Tema.padding(9, leftPad, 9, 6));

            field.addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    animateFocus(true);
                }

                @Override
                public void focusLost(FocusEvent e) {
                    animateFocus(false);
                }
            });

            btnToggle.setContentAreaFilled(false);
            btnToggle.setBorderPainted(false);
            btnToggle.setFocusPainted(false);
            btnToggle.setOpaque(false);
            btnToggle.setPreferredSize(new Dimension(38, 36));
            btnToggle.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btnToggle.setIcon(NavIcons.eye(16, Tema.TEKS_REDUP));
            btnToggle.setToolTipText("Tampilkan / Sembunyikan Password");
            btnToggle.addActionListener(e -> {
                shown = !shown;
                field.setEchoChar(shown ? (char) 0 : echoChar);
                btnToggle.setIcon(shown ? NavIcons.eyeOff(16, Tema.MERAH) : NavIcons.eye(16, Tema.TEKS_REDUP));
            });

            add(field, BorderLayout.CENTER);
            add(btnToggle, BorderLayout.EAST);
        }

        public char[] getPassword() {
            return field.getPassword();
        }

        public void setText(String s) {
            field.setText(s);
        }

        public void addActionListener(ActionListener l) {
            field.addActionListener(l);
        }

        @Override
        public void setEnabled(boolean enabled) {
            super.setEnabled(enabled);
            field.setEnabled(enabled);
            btnToggle.setEnabled(enabled);
            repaint();
        }

        @Override
        public boolean requestFocusInWindow() {
            return field.requestFocusInWindow();
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width, Math.max(40, d.height));
        }

        private void animateFocus(boolean in) {
            float target = in ? 1f : 0f;
            if (!isShowing()) {
                focusAlpha = target;
                repaint();
                return;
            }
            if (focusTimer != null && focusTimer.isRunning()) {
                focusTimer.stop();
            }
            focusTimer = new Timer(16, e -> {
                if (!isDisplayable() || !isShowing()) {
                    focusAlpha = target;
                    ((Timer) e.getSource()).stop();
                    return;
                }
                focusAlpha += (target - focusAlpha) * 0.30f;
                if (Math.abs(target - focusAlpha) < 0.03f) {
                    focusAlpha = target;
                    ((Timer) e.getSource()).stop();
                }
                repaint();
            });
            focusTimer.start();
        }

        @Override
        public void removeNotify() {
            if (focusTimer != null) {
                focusTimer.stop();
            }
            super.removeNotify();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            try {
                Tema.enableAA(g);
                int w = getWidth();
                int h = getHeight();
                int arc = 10;

                if (focusAlpha > 0.04f && isEnabled()) {
                    g.setColor(Tema.alpha(Tema.MERAH, 0.16f * focusAlpha));
                    g.fillRoundRect(0, 0, w, h, arc + 2, arc + 2);
                }
                g.setColor(isEnabled() ? Tema.HITAM : Tema.blend(Tema.MARUN, 0.10f));
                g.fillRoundRect(2, 2, w - 4, h - 4, arc, arc);

                if (leadingIcon != null) {
                    int iy = (h - leadingIcon.getIconHeight()) / 2;
                    leadingIcon.paintIcon(this, g, 12, iy);
                }

                Color border = !isEnabled()
                        ? Tema.BORDER_GUGUR
                        : Tema.lerp(Tema.BORDER_HALUS, Tema.MERAH, focusAlpha);
                g.setColor(border);
                g.setStroke(new BasicStroke(focusAlpha > 0.4f ? 1.4f : 1f));
                g.drawRoundRect(2, 2, w - 5, h - 5, arc, arc);
            } finally {
                g.dispose();
            }
        }
    }
}

package arenaforge.ui;

import arenaforge.Tema;
import arenaforge.model.Pertandingan;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Kontrol stepper angka 100% native Swing + Graphics2D bergaya gelap ArenaForge:
 * Menggantikan JSpinner bawaan OS (zero white native arrows), mendukung ketik langsung maupun tombol +/- kelipatan 1 atau 0.5.
 */
public class StepperAngka extends JPanel {
    private final double min;
    private final double max;
    private final double step;
    private final boolean modeDesimal;
    private double nilai;
    private boolean hovered;
    private boolean focused;

    private final StepButton btnKurang = new StepButton(false);
    private final StepButton btnTambah = new StepButton(true);
    private final JTextField tfNilai = new JTextField();
    private final List<Runnable> listeners = new ArrayList<>();

    private StepperAngka(double awal, double min, double max, double step, boolean modeDesimal) {
        super(new BorderLayout(0, 0));
        this.min = Math.min(min, max);
        this.max = Math.max(min, max);
        this.step = step > 0 ? step : 1.0;
        this.modeDesimal = modeDesimal;
        setOpaque(false);
        setPreferredSize(new Dimension(132, 36));
        setMinimumSize(new Dimension(118, 34));
        setMaximumSize(new Dimension(180, 38));

        tfNilai.setFont(Tema.fontKode(14f));
        tfNilai.setForeground(Tema.TEKS);
        tfNilai.setDisabledTextColor(Tema.TEKS_GUGUR);
        tfNilai.setCaretColor(Tema.MERAH);
        tfNilai.setSelectionColor(Tema.CRIMSON);
        tfNilai.setSelectedTextColor(Tema.TEKS);
        tfNilai.setHorizontalAlignment(SwingConstants.CENTER);
        tfNilai.setOpaque(false);
        tfNilai.setBorder(null);

        btnKurang.addActionListener(e -> ubah(-this.step));
        btnTambah.addActionListener(e -> ubah(this.step));

        tfNilai.addActionListener(e -> commitTextInput());
        tfNilai.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                focused = true;
                tfNilai.selectAll();
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                focused = false;
                commitTextInput();
                repaint();
            }
        });
        tfNilai.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_UP) {
                    e.consume();
                    ubah(StepperAngka.this.step);
                } else if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                    e.consume();
                    ubah(-StepperAngka.this.step);
                }
            }
        });

        MouseAdapter hoverWatch = new MouseAdapter() {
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
        };
        addMouseListener(hoverWatch);
        tfNilai.addMouseListener(hoverWatch);
        btnKurang.addMouseListener(hoverWatch);
        btnTambah.addMouseListener(hoverWatch);

        add(btnKurang, BorderLayout.WEST);
        add(tfNilai, BorderLayout.CENTER);
        add(btnTambah, BorderLayout.EAST);

        setValue(awal);
    }

    public static StepperAngka bilanganBulat(int awal, int min, int max) {
        return new StepperAngka(awal, min, max, 1.0, false);
    }

    public static StepperAngka desimal(double awal, double min, double max, double step) {
        return new StepperAngka(awal, min, max, step, true);
    }

    public double getDoubleValue() {
        commitTextSilently();
        return nilai;
    }

    public int getIntValue() {
        commitTextSilently();
        return (int) Math.round(nilai);
    }

    private void commitTextInput() {
        commitTextSilently();
    }

    private void commitTextSilently() {
        if (!tfNilai.isEnabled()) {
            return;
        }
        String raw = tfNilai.getText();
        if (raw == null || raw.isBlank()) {
            tfNilai.setText(formatNilai(nilai));
            return;
        }
        try {
            double parsed = Double.parseDouble(raw.trim().replace(',', '.'));
            if (modeDesimal && Math.abs(step - 0.5) < 1e-6) {
                parsed = Math.round(parsed * 2.0) / 2.0;
            }
            setValue(parsed);
        } catch (NumberFormatException ex) {
            tfNilai.setText(formatNilai(nilai));
        }
    }

    private String formatNilai(double v) {
        return modeDesimal ? Pertandingan.formatAngka(v) : String.valueOf((int) Math.round(v));
    }

    public void setValue(double baru) {
        double clamped = Math.max(min, Math.min(max, baru));
        if (modeDesimal) {
            clamped = Math.round(clamped * 100.0) / 100.0;
        } else {
            clamped = Math.round(clamped);
        }
        boolean berubah = Math.abs(this.nilai - clamped) > 1e-6;
        this.nilai = clamped;
        String teks = formatNilai(clamped);
        if (!teks.equals(tfNilai.getText())) {
            tfNilai.setText(teks);
        }
        segarkanStatusTombol();
        repaint();
        if (berubah) {
            for (Runnable r : listeners) {
                r.run();
            }
        }
    }

    public void addChangeListener(Runnable listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        tfNilai.setEnabled(enabled);
        tfNilai.setEditable(enabled);
        tfNilai.setForeground(enabled ? Tema.TEKS : Tema.TEKS_GUGUR);
        segarkanStatusTombol();
        repaint();
    }

    private void ubah(double delta) {
        if (!isEnabled()) {
            return;
        }
        commitTextSilently();
        setValue(nilai + delta);
    }

    private void segarkanStatusTombol() {
        boolean on = isEnabled();
        btnKurang.setEnabled(on && nilai > min + 1e-6);
        btnTambah.setEnabled(on && nilai < max - 1e-6);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        try {
            Tema.enableAA(g);
            int w = getWidth();
            int h = getHeight();
            g.setColor(isEnabled() ? Tema.HITAM : Tema.KARTU_GUGUR);
            g.fillRoundRect(0, 0, w, h, 8, 8);

            // Hairline vertical dividers memisahkan tombol - | nilai | +
            g.setColor(Tema.BORDER_HALUS);
            g.drawLine(34, 4, 34, h - 5);
            g.drawLine(w - 35, 4, w - 35, h - 5);

            Color border = !isEnabled() ? Tema.BORDER_GUGUR : (hovered || focused) ? Tema.MERAH : Tema.BORDER_AKTIF;
            g.setStroke(new BasicStroke((hovered || focused) && isEnabled() ? 1.4f : 1f));
            g.setColor(border);
            g.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);
        } finally {
            g.dispose();
        }
    }

    private static final class StepButton extends JButton {
        private final boolean plus;

        StepButton(boolean plus) {
            this.plus = plus;
            setPreferredSize(new Dimension(34, 34));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            try {
                Tema.enableAA(g);
                int w = getWidth();
                int h = getHeight();
                boolean on = isEnabled();
                if (on && (getModel().isPressed() || getModel().isRollover())) {
                    g.setColor(getModel().isPressed() ? Tema.CRIMSON : Tema.SURFACE_2);
                    if (plus) {
                        g.fillRoundRect(0, 1, w - 1, h - 2, 7, 7);
                        g.fillRect(0, 1, 7, h - 2);
                    } else {
                        g.fillRoundRect(1, 1, w - 1, h - 2, 7, 7);
                        g.fillRect(w - 7, 1, 7, h - 2);
                    }
                }
                g.setColor(on ? (getModel().isRollover() ? Tema.TEKS : Tema.TEKS_REDUP) : Tema.TEKS_GUGUR);
                g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cx = w / 2;
                int cy = h / 2;
                int arm = 4;
                g.drawLine(cx - arm, cy, cx + arm, cy);
                if (plus) {
                    g.drawLine(cx, cy - arm, cx, cy + arm);
                }
            } finally {
                g.dispose();
            }
        }
    }
}

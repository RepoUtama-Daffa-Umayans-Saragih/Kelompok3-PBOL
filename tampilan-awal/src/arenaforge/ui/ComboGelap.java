package arenaforge.ui;

import arenaforge.Tema;
import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import javax.swing.BorderFactory;
import javax.swing.ComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;

/** ComboBox gelap modern (tinggi 40px, ikon chevron vektor murni Graphics2D). */
public class ComboGelap<E> extends JComboBox<E> {

    public ComboGelap(E[] isi) {
        super(isi);
        mulai();
    }

    public ComboGelap(ComboBoxModel<E> model) {
        super(model);
        mulai();
    }

    public ComboGelap() {
        super();
        mulai();
    }

    private void mulai() {
        setUI(new UiCombo());
        setBackground(Tema.HITAM);
        setForeground(Tema.TEKS);
        setFont(Tema.font(Font.PLAIN, 13.5f));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.alpha(Tema.MARUN, 0.65f)),
                BorderFactory.createEmptyBorder(4, 10, 4, 4)));
        setOpaque(true);
        setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object nilai, int indeks,
                                                          boolean dipilih, boolean fokus) {
                super.getListCellRendererComponent(list, nilai, indeks, dipilih, false);
                setBackground(dipilih ? Tema.blend(Tema.MARUN, 0.45f) : Tema.PERMUKAAN);
                setForeground(dipilih ? Tema.TEKS : Tema.TEKS_REDUP);
                setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));
                return this;
            }
        });
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width, Math.max(40, d.height));
    }

    @Override
    public void updateUI() {
        // Pertahankan UiCombo kustom saat tema diperbarui
    }

    private static final class UiCombo extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton btn = new JButton() {
                @Override
                protected void paintComponent(Graphics g0) {
                    Graphics2D g = (Graphics2D) g0.create();
                    try {
                        Tema.enableAA(g);
                        int w = getWidth();
                        int h = getHeight();
                        g.setColor(getModel().isRollover() ? Tema.MERAH : Tema.TEKS_REDUP);
                        g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        Path2D.Double chev = new Path2D.Double();
                        chev.moveTo(w / 2.0 - 4.5, h / 2.0 - 2.0);
                        chev.lineTo(w / 2.0, h / 2.0 + 2.5);
                        chev.lineTo(w / 2.0 + 4.5, h / 2.0 - 2.0);
                        g.draw(chev);
                    } finally {
                        g.dispose();
                    }
                }
            };
            btn.setContentAreaFilled(false);
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);
            btn.setOpaque(false);
            btn.setPreferredSize(new Dimension(28, 32));
            return btn;
        }

        @Override
        protected ComboPopup createPopup() {
            BasicComboPopup popup = new BasicComboPopup(comboBox) {
                @Override
                protected JScrollPane createScroller() {
                    return GulirGelap.bungkus(list);
                }
            };
            popup.setBorder(BorderFactory.createLineBorder(Tema.CRIMSON));
            return popup;
        }
    }
}

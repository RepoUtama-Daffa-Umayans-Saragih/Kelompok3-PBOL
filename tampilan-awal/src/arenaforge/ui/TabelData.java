package arenaforge.ui;

import arenaforge.Tema;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashSet;
import java.util.Set;
import java.util.function.IntPredicate;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/**
 * Tabel modern bertema gelap ala SaaS:
 * header uppercase tracked, baris lega (44px), pemisah hairline #700000 alpha 25%,
 * efek hover baris halus, penanda user (#FF0000 3px), serta garis putus batas lolos.
 */
public class TabelData extends JTable {
    private final DefaultTableModel model;
    private final Set<Integer> kolomTengah = new HashSet<>();
    private IntPredicate sorot = baris -> false;
    private IntPredicate barisUser = baris -> false;
    private int batasLolos = -1;
    private int hoveredRow = -1;

    public TabelData(String... kolom) {
        super(new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int baris, int kolom) {
                return false;
            }
        });
        this.model = (DefaultTableModel) getModel();
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setRowHeight(44);
        setShowGrid(false);
        setShowVerticalLines(false);
        setShowHorizontalLines(false);
        setIntercellSpacing(new Dimension(0, 0));
        setFillsViewportHeight(true);
        setBackground(Tema.HITAM);
        setForeground(Tema.TEKS);
        setSelectionBackground(Tema.blend(Tema.MARUN, 0.36f));
        setSelectionForeground(Tema.TEKS);
        setFont(Tema.font(Font.PLAIN, 13f));
        setFocusable(true);

        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int r = rowAtPoint(e.getPoint());
                if (r != hoveredRow) {
                    hoveredRow = r;
                    repaint();
                }
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                if (hoveredRow != -1) {
                    hoveredRow = -1;
                    repaint();
                }
            }
        });

        DefaultTableCellRenderer sel = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object nilai, boolean dipilih, boolean fokus, int baris, int kolom) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, nilai, dipilih, false, baris, kolom);
                boolean disorot = sorot.test(baris);
                boolean isUser = barisUser.test(baris);
                boolean isHover = baris == hoveredRow;

                l.setHorizontalAlignment(kolomTengah.contains(kolom) ? SwingConstants.CENTER : SwingConstants.LEFT);
                l.setFont(Tema.font(disorot || isUser ? Font.BOLD : Font.PLAIN, 13f));

                Color latar = Tema.HITAM;
                if (isUser) {
                    latar = Tema.blend(Tema.MARUN, 0.32f);
                } else if (dipilih) {
                    latar = Tema.blend(Tema.MARUN, 0.40f);
                } else if (isHover) {
                    latar = Tema.blend(Tema.MARUN, 0.22f);
                } else if (disorot) {
                    latar = Tema.blend(Tema.MARUN, 0.14f);
                }
                l.setBackground(latar);
                l.setForeground(isUser || dipilih || disorot ? Tema.TEKS : Tema.TEKS_REDUP);

                javax.swing.border.Border bottomLine = BorderFactory.createMatteBorder(
                        0, 0, 1, 0, Tema.alpha(Tema.MARUN, 0.25f));
                if (isUser && kolom == 0) {
                    l.setBorder(BorderFactory.createCompoundBorder(
                            bottomLine,
                            BorderFactory.createCompoundBorder(
                                    BorderFactory.createMatteBorder(0, 3, 0, 0, Tema.MERAH),
                                    BorderFactory.createEmptyBorder(0, 11, 0, 14))));
                } else {
                    l.setBorder(BorderFactory.createCompoundBorder(
                            bottomLine, BorderFactory.createEmptyBorder(0, 14, 0, 14)));
                }
                return l;
            }
        };
        setDefaultRenderer(Object.class, sel);
        setDefaultRenderer(String.class, sel);
        setDefaultRenderer(Integer.class, sel);

        JTableHeader kepala = getTableHeader();
        kepala.setReorderingAllowed(false);
        kepala.setPreferredSize(new Dimension(0, 40));
        kepala.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object nilai, boolean dipilih, boolean fokus, int baris, int kolom) {
                String txt = nilai == null ? "" : nilai.toString().toUpperCase();
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, txt, false, false, baris, kolom);
                l.setBackground(Tema.blend(Tema.MARUN, 0.26f));
                l.setForeground(Tema.TEKS_REDUP);
                l.setFont(Tema.fontTracked(Font.BOLD, 11f, 0.08f));
                l.setHorizontalAlignment(kolomTengah.contains(kolom) ? SwingConstants.CENTER : SwingConstants.LEFT);
                l.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.alpha(Tema.CRIMSON, 0.60f)),
                        BorderFactory.createEmptyBorder(0, 14, 0, 14)));
                l.setOpaque(true);
                return l;
            }
        });
    }

    public TabelData ratakanTengah(int... kolom) {
        for (int k : kolom) {
            kolomTengah.add(k);
        }
        return this;
    }

    public TabelData lebarKolom(int kolom, int lebar) {
        getColumnModel().getColumn(kolom).setPreferredWidth(lebar);
        return this;
    }

    public void setSorot(IntPredicate sorot) {
        this.sorot = sorot != null ? sorot : b -> false;
        repaint();
    }

    public void setBarisUser(IntPredicate barisUser) {
        this.barisUser = barisUser != null ? barisUser : b -> false;
        repaint();
    }

    public void setBatasLolos(int batasLolos) {
        this.batasLolos = batasLolos;
        repaint();
    }

    public void kosongkan() {
        model.setRowCount(0);
    }

    public void tambah(Object... baris) {
        model.addRow(baris);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (batasLolos > 0 && batasLolos < getRowCount()) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                Tema.enableAA(g2);
                int y = batasLolos * getRowHeight();
                g2.setColor(Tema.MERAH);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                        10f, new float[] {6f, 4f}, 0f));
                g2.drawLine(0, y, getWidth(), y);
            } finally {
                g2.dispose();
            }
        }
    }
}

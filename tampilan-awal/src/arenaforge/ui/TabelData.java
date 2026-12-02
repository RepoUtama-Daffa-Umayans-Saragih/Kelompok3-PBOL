package arenaforge.ui;

import arenaforge.Tema;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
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
 * JTable read-only bertema gelap dengan highlight zona lolos, penanda baris user (#FF0000),
 * serta garis cutoff batas klasemen.
 */
public class TabelData extends JTable {
    private final DefaultTableModel model;
    private final Set<Integer> kolomTengah = new HashSet<>();
    private IntPredicate sorot = baris -> false;
    private IntPredicate barisUser = baris -> false;
    private int batasLolos = -1;

    public TabelData(String... kolom) {
        super(new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int baris, int kolom) {
                return false;
            }
        });
        this.model = (DefaultTableModel) getModel();
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setRowHeight(34);
        setShowGrid(false);
        setIntercellSpacing(new Dimension(0, 0));
        setFillsViewportHeight(true);
        setBackground(Tema.PERMUKAAN);
        setForeground(Tema.TEKS);
        setSelectionBackground(Tema.MARUN);
        setSelectionForeground(Tema.TEKS);
        setFont(Tema.font(Font.PLAIN, 13f));
        setFocusable(true);

        DefaultTableCellRenderer sel = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object nilai, boolean dipilih, boolean fokus,
                                                           int baris, int kolom) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, nilai, dipilih, false, baris, kolom);
                boolean disorot = sorot.test(baris);
                boolean isUser = barisUser.test(baris);
                l.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                l.setHorizontalAlignment(kolomTengah.contains(kolom) ? SwingConstants.CENTER : SwingConstants.LEFT);
                l.setFont(Tema.font(disorot || isUser ? Font.BOLD : Font.PLAIN, 13f));

                Color latar = baris % 2 == 0 ? Tema.PERMUKAAN : Tema.HITAM;
                if (isUser) {
                    latar = Tema.PERMUKAAN_TERANG;
                } else if (disorot) {
                    latar = new Color(0x200000);
                }
                l.setBackground(dipilih ? Tema.MARUN : latar);
                l.setForeground(isUser ? Tema.TEKS : (dipilih || disorot ? Tema.TEKS : Tema.TEKS_REDUP));
                if (isUser && kolom == 0) {
                    l.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 3, 0, 0, Tema.MERAH),
                            BorderFactory.createEmptyBorder(0, 9, 0, 12)));
                }
                return l;
            }
        };
        setDefaultRenderer(Object.class, sel);
        setDefaultRenderer(String.class, sel);
        setDefaultRenderer(Integer.class, sel);

        JTableHeader kepala = getTableHeader();
        kepala.setReorderingAllowed(false);
        kepala.setPreferredSize(new Dimension(0, 36));
        kepala.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object nilai, boolean dipilih, boolean fokus,
                                                           int baris, int kolom) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, nilai, false, false, baris, kolom);
                l.setBackground(Tema.MARUN);
                l.setForeground(Tema.TEKS);
                l.setFont(Tema.font(Font.BOLD, 12f));
                l.setHorizontalAlignment(kolomTengah.contains(kolom) ? SwingConstants.CENTER : SwingConstants.LEFT);
                l.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 0, Tema.CRIMSON),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)));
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
            Tema.enableAA(g2);
            int y = batasLolos * getRowHeight();
            g2.setColor(Tema.MERAH);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[] {6f, 4f}, 0f));
            g2.drawLine(0, y, getWidth(), y);
            g2.dispose();
        }
    }
}

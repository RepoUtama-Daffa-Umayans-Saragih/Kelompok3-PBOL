package arenaforge.ui;

import arenaforge.Tema;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.function.Function;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;
import javax.swing.ListModel;
import javax.swing.ListSelectionModel;

/** JList gelap modern dengan strip indikator #FF0000 3px di kiri untuk item terpilih. */
public class DaftarGelap<E> extends JList<E> {

    public DaftarGelap(ListModel<E> model, Function<E, String> judul, Function<E, String> keterangan) {
        super(model);
        mulai(judul, keterangan);
    }

    public DaftarGelap(Function<E, String> judul, Function<E, String> keterangan) {
        super(new DefaultListModel<>());
        mulai(judul, keterangan);
    }

    @SuppressWarnings("unchecked")
    public DefaultListModel<E> modelIsi() {
        return (DefaultListModel<E>) getModel();
    }

    private void mulai(Function<E, String> judul, Function<E, String> keterangan) {
        setBackground(Tema.PERMUKAAN);
        setForeground(Tema.TEKS);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setFixedCellHeight(-1);
        setCellRenderer(new ListCellRenderer<E>() {
            private final ItemPanel sel = new ItemPanel();
            private final EllipsisLabel lblJudul = EllipsisLabel.bold("", 13.5f);
            private final EllipsisLabel lblKet = EllipsisLabel.plain("", 12f, Tema.TEKS_REDUP);

            {
                sel.setLayout(new BorderLayout(0, 2));
                sel.setBorder(Tema.padding(10, 14, 10, 12));
                sel.add(lblJudul, BorderLayout.NORTH);
                sel.add(lblKet, BorderLayout.SOUTH);
            }

            @Override
            public Component getListCellRendererComponent(JList<? extends E> list, E nilai, int indeks,
                                                          boolean dipilih, boolean fokus) {
                lblJudul.setText(judul.apply(nilai));
                String ket = keterangan == null ? "" : keterangan.apply(nilai);
                lblKet.setText(ket);
                lblKet.setVisible(!ket.isEmpty());
                sel.selected = dipilih;
                sel.setBackground(dipilih ? Tema.PERMUKAAN_TERANG : Tema.PERMUKAAN);
                lblJudul.setForeground(dipilih ? Tema.TEKS : Tema.TEKS_REDUP);
                lblKet.setForeground(dipilih ? Tema.TEKS_REDUP : Tema.TEKS_GUGUR);
                return sel;
            }
        });
    }

    private static final class ItemPanel extends JPanel {
        boolean selected;

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            if (selected) {
                Graphics2D g = (Graphics2D) g0.create();
                try {
                    Tema.enableAA(g);
                    g.setColor(Tema.MERAH);
                    g.fillRoundRect(0, 6, 3, Math.max(10, getHeight() - 12), 2, 2);
                } finally {
                    g.dispose();
                }
            }
        }
    }
}

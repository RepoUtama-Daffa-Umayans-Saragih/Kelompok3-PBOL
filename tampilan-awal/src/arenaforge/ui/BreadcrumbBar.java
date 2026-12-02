package arenaforge.ui;

import arenaforge.Tema;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Breadcrumb navigasi atas yang bisa diklik untuk melompat kembali ke level sebelumnya. */
public class BreadcrumbBar extends JPanel {

    public record Crumb(String label, Runnable onClick) {
    }

    public BreadcrumbBar() {
        super(new FlowLayout(FlowLayout.LEFT, 6, 6));
        setBackground(Tema.HITAM);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.GARIS),
                Tema.padding(2, 22, 2, 22)));
    }

    public void setPath(List<Crumb> crumbs) {
        removeAll();
        if (crumbs == null || crumbs.isEmpty()) {
            revalidate();
            repaint();
            return;
        }
        for (int i = 0; i < crumbs.size(); i++) {
            Crumb c = crumbs.get(i);
            boolean last = (i == crumbs.size() - 1);
            if (i > 0) {
                JLabel sep = Tema.label("›", Font.BOLD, 14f);
                sep.setForeground(Tema.MARUN);
                add(sep);
            }
            JLabel lbl = Tema.label(c.label(), last ? Font.BOLD : Font.PLAIN, 13f);
            if (last) {
                lbl.setForeground(Tema.TEKS);
            } else {
                lbl.setForeground(Tema.TEKS_REDUP);
                if (c.onClick() != null) {
                    lbl.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    lbl.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseEntered(MouseEvent e) {
                            lbl.setForeground(Tema.MERAH);
                        }

                        @Override
                        public void mouseExited(MouseEvent e) {
                            lbl.setForeground(Tema.TEKS_REDUP);
                        }

                        @Override
                        public void mouseClicked(MouseEvent e) {
                            c.onClick().run();
                        }
                    });
                }
            }
            add(lbl);
        }
        revalidate();
        repaint();
    }
}

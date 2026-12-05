package arenaforge.ui;

import arenaforge.Tema;
import arenaforge.ui.icons.NavIcons;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.Box;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Breadcrumb navigasi atas dengan pemisah ikon vektor chevronRight & elipsis aman untuk Top Bar 56px. */
public class BreadcrumbBar extends JPanel {

    public record Crumb(String label, Runnable onClick) {
    }

    public BreadcrumbBar() {
        super(new GridBagLayout());
        setOpaque(false);
    }

    @Override
    public Dimension getMinimumSize() {
        return new Dimension(0, super.getMinimumSize().height);
    }

    public void setPath(List<Crumb> crumbs) {
        removeAll();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;

        if (crumbs == null || crumbs.isEmpty()) {
            gbc.gridx = 0;
            gbc.weightx = 1.0;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            add(Box.createHorizontalGlue(), gbc);
            revalidate();
            repaint();
            return;
        }
        int col = 0;
        for (int i = 0; i < crumbs.size(); i++) {
            Crumb c = crumbs.get(i);
            boolean last = (i == crumbs.size() - 1);
            if (i > 0) {
                gbc.gridx = col++;
                gbc.weightx = 0.0;
                gbc.fill = GridBagConstraints.NONE;
                gbc.insets = new Insets(0, 0, 0, 8);
                add(new JLabel(NavIcons.chevronRight(14, Tema.alpha(Tema.MARUN, 0.90f))), gbc);
            }
            JLabel lbl;
            if (last) {
                lbl = new EllipsisLabel(c.label(), Font.BOLD, 13f, Tema.TEKS);
                gbc.weightx = 1.0;
                gbc.fill = GridBagConstraints.HORIZONTAL;
                gbc.insets = new Insets(0, 0, 0, 0);
            } else {
                lbl = Tema.label(c.label(), Font.PLAIN, 13f);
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
                gbc.weightx = 0.0;
                gbc.fill = GridBagConstraints.NONE;
                gbc.insets = new Insets(0, 0, 0, 8);
            }
            gbc.gridx = col++;
            add(lbl, gbc);
        }
        revalidate();
        repaint();
    }
}

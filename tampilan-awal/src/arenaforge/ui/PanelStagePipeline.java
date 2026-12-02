package arenaforge.ui;

import arenaforge.Tema;
import arenaforge.model.FaseTurnamen;
import java.awt.BasicStroke;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JComponent;

/**
 * Diagram horizontal interaktif alur fase (Stage Pipeline) dengan panah penghubung dan kartu fase clickable.
 */
public class PanelStagePipeline extends JComponent {
    private static final int BOX_W = 218;
    private static final int BOX_H = 66;
    private static final int ARROW_W = 54;
    private static final int PAD_X = 8;
    private static final int PAD_Y = 8;

    private List<FaseTurnamen> stages = List.of();
    private int selectedIndex = 0;
    private int hoverIndex = -1;
    private final List<Rectangle> hitboxes = new ArrayList<>();
    private Consumer<FaseTurnamen> onSelect;

    public PanelStagePipeline() {
        setOpaque(false);
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int found = -1;
                for (int i = 0; i < hitboxes.size(); i++) {
                    if (hitboxes.get(i).contains(e.getPoint())) {
                        found = i;
                        break;
                    }
                }
                if (found != hoverIndex) {
                    hoverIndex = found;
                    setCursor(Cursor.getPredefinedCursor(found >= 0 ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                    repaint();
                }
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                hoverIndex = -1;
                setCursor(Cursor.getDefaultCursor());
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                for (int i = 0; i < hitboxes.size(); i++) {
                    if (hitboxes.get(i).contains(e.getPoint())) {
                        selectedIndex = i;
                        repaint();
                        if (onSelect != null && i < stages.size()) {
                            onSelect.accept(stages.get(i));
                        }
                        break;
                    }
                }
            }
        });
    }

    public void setStages(List<FaseTurnamen> stages, int selectedIdx, Consumer<FaseTurnamen> onSelect) {
        this.stages = stages == null ? List.of() : List.copyOf(stages);
        this.selectedIndex = Math.max(0, Math.min(this.stages.size() - 1, selectedIdx));
        this.onSelect = onSelect;
        revalidate();
        repaint();
    }

    public void setSelectedStageId(int faseId) {
        for (int i = 0; i < stages.size(); i++) {
            if (stages.get(i).getId() == faseId) {
                selectedIndex = i;
                repaint();
                return;
            }
        }
    }

    @Override
    public Dimension getPreferredSize() {
        int n = Math.max(1, stages.size());
        return new Dimension(PAD_X * 2 + n * BOX_W + Math.max(0, n - 1) * ARROW_W, PAD_Y * 2 + BOX_H);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.enableAA(g);
        hitboxes.clear();

        for (int i = 0; i < stages.size(); i++) {
            FaseTurnamen f = stages.get(i);
            int x = PAD_X + i * (BOX_W + ARROW_W);
            int y = PAD_Y;
            Rectangle rect = new Rectangle(x, y, BOX_W, BOX_H);
            hitboxes.add(rect);

            boolean active = (i == selectedIndex);
            boolean hovered = (i == hoverIndex);

            g.setColor(active ? Tema.CRIMSON : hovered ? Tema.KARTU_HOVER : Tema.KARTU_NORMAL);
            g.fillRoundRect(x, y, BOX_W, BOX_H, 12, 12);
            g.setColor(active || hovered ? Tema.MERAH : Tema.BORDER_NORMAL);
            g.setStroke(new BasicStroke(active ? 2f : 1f));
            g.drawRoundRect(x, y, BOX_W, BOX_H, 12, 12);

            g.setFont(Tema.font(Font.BOLD, 11f));
            g.setColor(active ? Tema.TEKS : Tema.MERAH);
            g.drawString("FASE " + (i + 1) + " • " + f.getTipeFase().name(), x + 12, y + 20);

            g.setFont(Tema.font(Font.BOLD, 13f));
            g.setColor(Tema.TEKS);
            String title = potong(f.getNamaFase(), g.getFontMetrics(), BOX_W - 24);
            g.drawString(title, x + 12, y + 39);

            g.setFont(Tema.font(Font.PLAIN, 11f));
            g.setColor(active ? Tema.TEKS : Tema.TEKS_REDUP);
            String sub = f.getKapasitasFase() + " Peserta • " + f.getFormatBoAtauRonde();
            g.drawString(potong(sub, g.getFontMetrics(), BOX_W - 24), x + 12, y + 56);

            // Panah ke fase berikutnya dengan badge cutoff
            if (i + 1 < stages.size()) {
                int ax1 = x + BOX_W + 4;
                int ax2 = x + BOX_W + ARROW_W - 6;
                int ay = y + BOX_H / 2;
                g.setColor(Tema.MERAH);
                g.setStroke(new BasicStroke(2f));
                g.drawLine(ax1, ay, ax2, ay);
                g.fillPolygon(new int[] {ax2 - 6, ax2, ax2 - 6}, new int[] {ay - 4, ay, ay + 4}, 3);

                String cutoff = "Top " + f.getBatasLolos();
                g.setFont(Tema.font(Font.BOLD, 10f));
                FontMetrics fm = g.getFontMetrics();
                int cw = fm.stringWidth(cutoff);
                g.setColor(Tema.TEKS_REDUP);
                g.drawString(cutoff, ax1 + (ARROW_W - 10 - cw) / 2, ay - 7);
            }
        }
        g.dispose();
    }

    private String potong(String text, FontMetrics fm, int maxW) {
        String s = text == null ? "" : text;
        while (fm.stringWidth(s) > maxW && s.length() > 4) {
            s = s.substring(0, s.length() - 2) + "…";
        }
        return s;
    }
}

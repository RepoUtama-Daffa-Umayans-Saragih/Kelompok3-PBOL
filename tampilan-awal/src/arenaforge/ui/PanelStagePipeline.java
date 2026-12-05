package arenaforge.ui;

import arenaforge.Tema;
import arenaforge.model.FaseTurnamen;
import java.awt.BasicStroke;
import java.awt.Color;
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
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.JComponent;

/**
 * Diagram horizontal interaktif alur fase (Stage Pipeline) bergaya SaaS modern:
 * node kartu melengkung 14px dengan top sheen, indikator fase aktif crimson/merah, serta konektor panah + pill cutoff.
 */
public class PanelStagePipeline extends JComponent {
    private static final int BOX_W = 236;
    private static final int BOX_H = 70;
    private static final int ARROW_W = 60;
    private static final int PAD_X = 8;
    private static final int PAD_Y = 8;

    private List<FaseTurnamen> stages = List.of();
    private Map<Integer, String> labelPesertaPerFase = Map.of();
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
        setStages(stages, selectedIdx, Map.of(), onSelect);
    }

    public void setStages(
            List<FaseTurnamen> stages,
            int selectedIdx,
            Map<Integer, String> labelPesertaPerFase,
            Consumer<FaseTurnamen> onSelect) {
        this.stages = stages == null ? List.of() : List.copyOf(stages);
        this.labelPesertaPerFase = labelPesertaPerFase == null ? Map.of() : Map.copyOf(labelPesertaPerFase);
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
        try {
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

            if (active || hovered) {
                g.setColor(Tema.alpha(Tema.MERAH, active ? 0.12f : 0.07f));
                g.fillRoundRect(x - 2, y - 2, BOX_W + 4, BOX_H + 4, 16, 16);
            }

            Color fill = active ? Tema.alpha(Tema.CRIMSON, 0.28f)
                    : hovered ? Tema.SURFACE_2 : Tema.SURFACE_1;
            g.setColor(fill);
            g.fillRoundRect(x, y, BOX_W, BOX_H, 14, 14);
            g.setColor(Tema.TOP_SHEEN);
            g.drawLine(x + 10, y + 1, x + BOX_W - 10, y + 1);

            g.setColor(active ? Tema.MERAH : hovered ? Tema.CRIMSON : Tema.BORDER_HALUS);
            g.setStroke(new BasicStroke(active ? 1.6f : 1f));
            g.drawRoundRect(x, y, BOX_W - 1, BOX_H - 1, 14, 14);

            g.setFont(Tema.fontTracked(Font.BOLD, 10f, 0.08f));
            g.setColor(active ? Tema.MERAH : Tema.TEKS_REDUP);
            g.drawString("FASE " + (i + 1) + " • " + f.getTipeFase().name(), x + 14, y + 20);

            g.setFont(Tema.font(Font.BOLD, 13.5f));
            g.setColor(Tema.TEKS);
            String title = potong(f.getNamaFase(), g.getFontMetrics(), BOX_W - 28);
            g.drawString(title, x + 14, y + 40);

            g.setFont(Tema.font(Font.PLAIN, 11.5f));
            g.setColor(active ? Tema.TEKS_REDUP : Tema.TEKS_GUGUR);
            String jmlTxt = labelPesertaPerFase.getOrDefault(f.getId(), f.getKapasitasFase() + " Peserta");
            String sub = jmlTxt + " • " + f.getFormatBoAtauRonde();
            g.drawString(potong(sub, g.getFontMetrics(), BOX_W - 28), x + 14, y + 58);

            // Konektor vektor ke fase berikutnya + pill cutoff
            if (i + 1 < stages.size()) {
                int ax1 = x + BOX_W + 6;
                int ax2 = x + BOX_W + ARROW_W - 8;
                int ay = y + BOX_H / 2;
                g.setColor(Tema.alpha(Tema.CRIMSON, 0.85f));
                g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawLine(ax1, ay, ax2, ay);
                g.drawLine(ax2 - 5, ay - 4, ax2, ay);
                g.drawLine(ax2 - 5, ay + 4, ax2, ay);

                String cutoff = "Top " + f.getBatasLolos();
                g.setFont(Tema.font(Font.BOLD, 10f));
                FontMetrics fm = g.getFontMetrics();
                int cw = fm.stringWidth(cutoff) + 12;
                int px = ax1 + (ax2 - ax1 - cw) / 2;
                int py = ay - 20;
                g.setColor(Tema.alpha(Tema.MARUN, 0.35f));
                g.fillRoundRect(px, py, cw, 16, 16, 16);
                g.setColor(Tema.alpha(Tema.CRIMSON, 0.55f));
                g.setStroke(new BasicStroke(1f));
                g.drawRoundRect(px, py, cw - 1, 15, 16, 16);
                g.setColor(Tema.TEKS_REDUP);
                g.drawString(cutoff, px + 6, py + 11);
            }
        }
        } finally {
            g.dispose();
        }
    }

    private String potong(String text, FontMetrics fm, int maxW) {
        String s = text == null ? "" : text;
        while (fm.stringWidth(s) > maxW && s.length() > 4) {
            s = s.substring(0, s.length() - 2) + "…";
        }
        return s;
    }
}

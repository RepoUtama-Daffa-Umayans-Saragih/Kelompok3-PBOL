package arenaforge.ui;

import arenaforge.Tema;
import arenaforge.model.FaseTurnamen;
import arenaforge.model.Hasil;
import arenaforge.model.HasilPesertaMatch;
import arenaforge.model.Pertandingan;
import arenaforge.model.PesertaTurnamen;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Renderer fase GSL_GROUP (ESL Snapdragon / M-Series / MSC 4-Team Double-Elimination Group).
 * Menampilkan tepat 5 match per grup (M1, M2, WIN, ELIM, DEC) lengkap dengan garis alur lolos & eliminasi.
 */
public class PanelGslGroup extends JPanel {

    public PanelGslGroup(
            FaseTurnamen fase,
            List<PesertaTurnamen> peserta,
            List<Pertandingan> matches,
            boolean editable,
            Integer highlightPesertaId,
            Consumer<Pertandingan> onMatchClick) {
        super(new BorderLayout());
        setOpaque(false);

        if (matches == null || matches.isEmpty()) {
            add(new EmptyStatePanel(
                    "Bracket GSL Belum Tersedia",
                    "Pastikan kuota grup (minimal 4 peserta per grup) telah terpenuhi untuk menghasilkan mini-bracket GSL.",
                    null, null), BorderLayout.CENTER);
            return;
        }

        PanelGulir container = new PanelGulir(null);
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setOpaque(false);
        container.setBorder(Tema.padding(4, 4, 28, 4));

        // Info rule GSL
        Kartu info = new Kartu(new BorderLayout(0, 4));
        info.warna(Tema.KARTU_NORMAL, Tema.BORDER_NORMAL);
        info.setBorder(Tema.padding(10, 14, 10, 14));
        info.setAlignmentX(0f);
        info.add(EllipsisLabel.bold("Format GSL Group Stage (" + fase.getFormatBoAtauRonde() + ")", 13f), BorderLayout.NORTH);
        info.add(new TeksBungkus(
                "Pemenang WIN = Seed #1 Lolos  |  Pemenang DEC = Seed #2 Lolos  |  Kalah ELIM & DEC = Gugur",
                12f, Tema.TEKS_REDUP, 860), BorderLayout.SOUTH);
        info.setMaximumSize(new Dimension(Integer.MAX_VALUE, Math.max(46, info.getPreferredSize().height)));
        container.add(info);
        container.add(Box.createVerticalStrut(12));

        Map<String, List<Pertandingan>> perGrup = new LinkedHashMap<>();
        for (Pertandingan m : matches) {
            String grp = (m.getKodeGrupAtauLobby() == null || m.getKodeGrupAtauLobby().isBlank())
                    ? "Grup A" : m.getKodeGrupAtauLobby();
            perGrup.computeIfAbsent(grp, k -> new ArrayList<>()).add(m);
        }

        for (Map.Entry<String, List<Pertandingan>> entry : perGrup.entrySet()) {
            Kartu grupCard = buatKartuGrup(entry.getKey(), entry.getValue(), editable, highlightPesertaId, onMatchClick);
            grupCard.setAlignmentX(0f);
            container.add(grupCard);
            container.add(Box.createVerticalStrut(14));
        }

        add(Tema.gulir(container), BorderLayout.CENTER);
    }

    private Kartu buatKartuGrup(
            String namaGrup,
            List<Pertandingan> matches,
            boolean editable,
            Integer highlightPesertaId,
            Consumer<Pertandingan> onMatchClick) {
        Kartu card = new Kartu(new BorderLayout(0, 10));
        card.warna(Tema.PERMUKAAN, Tema.MARUN);
        card.setBorder(Tema.padding(14, 16, 14, 16));

        Pertandingan m1 = cariBySuffix(matches, "-M1");
        Pertandingan m2 = cariBySuffix(matches, "-M2");
        Pertandingan win = cariBySuffix(matches, "-WIN");
        Pertandingan elim = cariBySuffix(matches, "-ELIM");
        Pertandingan dec = cariBySuffix(matches, "-DEC");

        // Header grup
        EllipsisLabel lblGrupTitle = EllipsisLabel.bold(namaGrup + " — GSL Mini-Bracket (5 Match)", 15f);
        JPanel badges = WrapLayout.panel(FlowLayout.RIGHT, 8, 4);
        String seed1 = win != null && win.isSelesai() && win.getPemenang() != null
                ? win.getPemenang().getNamaTampilan() : "TBD";
        String seed2 = dec != null && dec.isSelesai() && dec.getPemenang() != null
                ? dec.getPemenang().getNamaTampilan() : "TBD";
        badges.add(Lencana.dariStatus("Seed #1 LOLOS: " + seed1));
        badges.add(Lencana.dariStatus("Seed #2 LOLOS: " + seed2));
        ResponsiveHeaderPanel top = new ResponsiveHeaderPanel(lblGrupTitle, badges, 8, 6, 220);
        card.add(top, BorderLayout.NORTH);

        GslCanvas canvas = new GslCanvas(m1, m2, win, elim, dec, editable, highlightPesertaId, onMatchClick);
        javax.swing.JScrollPane canvasScroll = Tema.gulir(canvas);
        canvasScroll.getViewport().setBackground(Tema.PERMUKAAN);
        canvasScroll.setVerticalScrollBarPolicy(javax.swing.JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        canvasScroll.setPreferredSize(new Dimension(400, canvas.getPreferredSize().height + 14));
        card.add(canvasScroll, BorderLayout.CENTER);

        // Ringkasan gugur di bawah
        List<String> gugur = new ArrayList<>();
        if (elim != null && elim.isSelesai() && elim.getKalah() != null) {
            gugur.add(elim.getKalah().getNamaTampilan() + " (Peringkat 4)");
        }
        if (dec != null && dec.isSelesai() && dec.getKalah() != null) {
            gugur.add(dec.getKalah().getNamaTampilan() + " (Peringkat 3)");
        }
        if (!gugur.isEmpty()) {
            JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            footer.setOpaque(false);
            footer.add(Lencana.dariStatus("GUGUR"));
            JLabel lbl = Tema.label(String.join("  •  ", gugur), Font.PLAIN, 12f);
            lbl.setForeground(Tema.TEKS_GUGUR);
            footer.add(lbl);
            card.add(footer, BorderLayout.SOUTH);
        }

        return card;
    }

    private Pertandingan cariBySuffix(List<Pertandingan> matches, String suffix) {
        String up = suffix.toUpperCase(Locale.ROOT);
        for (Pertandingan m : matches) {
            String kode = m.getKodeMatch() == null ? "" : m.getKodeMatch().toUpperCase(Locale.ROOT);
            if (kode.endsWith(up)) {
                return m;
            }
        }
        return null;
    }

    private static final class GslCanvas extends JPanel {
        private static final int BOX_W = 240;
        private static final int BOX_H = 74;
        private static final int COL_GAP = 54;
        private static final int ROW_GAP = 22;
        private static final int PAD_X = 12;
        private static final int PAD_Y = 24;

        private final Map<Pertandingan, Rectangle> boundsMap = new LinkedHashMap<>();
        private final Pertandingan m1, m2, win, elim, dec;
        private final boolean editable;
        private final Integer highlightPesertaId;
        private Pertandingan hovered;

        private GslCanvas(
                Pertandingan m1, Pertandingan m2, Pertandingan win, Pertandingan elim, Pertandingan dec,
                boolean editable, Integer highlightPesertaId, Consumer<Pertandingan> onMatchClick) {
            this.m1 = m1;
            this.m2 = m2;
            this.win = win;
            this.elim = elim;
            this.dec = dec;
            this.editable = editable;
            this.highlightPesertaId = highlightPesertaId;
            setOpaque(false);

            int col1 = PAD_X;
            int col2 = PAD_X + BOX_W + COL_GAP;
            int col3 = PAD_X + 2 * (BOX_W + COL_GAP);
            int row1 = PAD_Y;
            int row2 = PAD_Y + BOX_H + ROW_GAP;
            int rowMid = PAD_Y + (BOX_H + ROW_GAP) / 2;

            if (m1 != null) boundsMap.put(m1, new Rectangle(col1, row1, BOX_W, BOX_H));
            if (m2 != null) boundsMap.put(m2, new Rectangle(col1, row2, BOX_W, BOX_H));
            if (win != null) boundsMap.put(win, new Rectangle(col2, row1, BOX_W, BOX_H));
            if (elim != null) boundsMap.put(elim, new Rectangle(col2, row2, BOX_W, BOX_H));
            if (dec != null) boundsMap.put(dec, new Rectangle(col3, rowMid, BOX_W, BOX_H));

            setPreferredSize(new Dimension(col3 + BOX_W + PAD_X, row2 + BOX_H + 14));

            MouseAdapter mouse = new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    Pertandingan prev = hovered;
                    hovered = null;
                    for (Map.Entry<Pertandingan, Rectangle> en : boundsMap.entrySet()) {
                        if (en.getValue().contains(e.getPoint())) {
                            hovered = en.getKey();
                            break;
                        }
                    }
                    if (hovered != prev) {
                        boolean clickable = hovered != null && editable && hovered.isSiapDimainkan();
                        setCursor(Cursor.getPredefinedCursor(clickable ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                        repaint();
                    }
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    if (hovered != null && editable && onMatchClick != null) {
                        onMatchClick.accept(hovered);
                    }
                }
            };
            addMouseMotionListener(mouse);
            addMouseListener(mouse);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0.create();
            try {
                Tema.enableAA(g);

                // Header kolom ronde
                g.setFont(Tema.font(Font.BOLD, 11f));
                g.setColor(Tema.TEKS_REDUP);
                g.drawString("OPENING MATCHES", PAD_X, 14);
                g.drawString("WINNERS & ELIMINATION", PAD_X + BOX_W + COL_GAP, 14);
                g.drawString("DECIDER (SEED #2)", PAD_X + 2 * (BOX_W + COL_GAP), 14);

                // Garis penghubung solid (Menang) & dashed (Kalah)
                connect(g, m1, win, false);
                connect(g, m2, win, false);
                connect(g, m1, elim, true);
                connect(g, m2, elim, true);
                connect(g, win, dec, true);
                connect(g, elim, dec, false);

                for (Map.Entry<Pertandingan, Rectangle> en : boundsMap.entrySet()) {
                    drawMatchBox(g, en.getKey(), en.getValue());
                }
            } finally {
                g.dispose();
            }
        }

        private void connect(Graphics2D g, Pertandingan from, Pertandingan to, boolean isLoserPath) {
            Rectangle r1 = boundsMap.get(from);
            Rectangle r2 = boundsMap.get(to);
            if (r1 == null || r2 == null) {
                return;
            }
            int x1 = r1.x + r1.width;
            int y1 = r1.y + r1.height / 2 + (isLoserPath ? 10 : -10);
            int x2 = r2.x;
            int y2 = r2.y + r2.height / 2;
            int midX = (x1 + x2) / 2;

            boolean userPath = highlightPesertaId != null
                    && from.melibatkanPeserta(highlightPesertaId)
                    && to.melibatkanPeserta(highlightPesertaId);

            if (isLoserPath) {
                g.setColor(userPath ? Tema.CRIMSON : Tema.BORDER_GUGUR);
                g.setStroke(new BasicStroke(userPath ? 1.8f : 1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                        10f, new float[] {5f, 4f}, 0f));
            } else {
                g.setColor(userPath ? Tema.MERAH : (from.isSelesai() ? Tema.CRIMSON : Tema.MARUN));
                g.setStroke(new BasicStroke(userPath ? 2.2f : 1.5f));
            }
            g.drawLine(x1, y1, midX, y1);
            g.drawLine(midX, y1, midX, y2);
            g.drawLine(midX, y2, x2, y2);
        }

        private void drawMatchBox(Graphics2D g, Pertandingan m, Rectangle r) {
            boolean isHover = m == hovered;
            boolean hasUser = highlightPesertaId != null && m.melibatkanPeserta(highlightPesertaId);

            g.setColor(hasUser ? Tema.alpha(Tema.CRIMSON, 0.20f)
                    : isHover ? Tema.KARTU_HOVER : Tema.HITAM);
            g.fillRoundRect(r.x, r.y, r.width, r.height, 10, 10);

            g.setColor(hasUser || isHover ? Tema.MERAH : (m.isSelesai() ? Tema.CRIMSON : Tema.MARUN));
            g.setStroke(new BasicStroke(hasUser || isHover ? 1.8f : 1f));
            g.drawRoundRect(r.x, r.y, r.width, r.height, 10, 10);

            // Header bar mini
            g.setColor(Tema.alpha(Tema.MARUN, 0.38f));
            g.fillRoundRect(r.x + 1, r.y + 1, r.width - 2, 20, 8, 8);
            g.fillRect(r.x + 1, r.y + 11, r.width - 2, 10);

            g.setFont(Tema.fontKode(10f));
            g.setColor(Tema.TEKS);
            String kodeUp = m.getKodeMatch() == null ? "" : m.getKodeMatch().toUpperCase(Locale.ROOT);
            String roleHint = kodeUp.endsWith("-WIN") ? " • Winners"
                    : kodeUp.endsWith("-ELIM") ? " • Elimination"
                    : kodeUp.endsWith("-DEC") ? " • Decider" : "";
            g.drawString(m.getKodeMatch() + roleHint, r.x + 8, r.y + 14);

            String status = m.isSelesai() ? "SELESAI" : (m.isSiapDimainkan() ? "SIAP" : "MENUNGGU");
            g.setFont(Tema.font(Font.BOLD, 10f));
            FontMetrics fm = g.getFontMetrics();
            g.setColor(m.isSelesai() ? Tema.MERAH : Tema.TEKS_REDUP);
            g.drawString(status, r.x + r.width - 8 - fm.stringWidth(status), r.y + 14);

            drawSlot(g, m.getSlot(1), m.isSelesai(), r.x + 8, r.y + 23, r.width - 16, 22);
            g.setColor(Tema.GARIS);
            g.drawLine(r.x + 6, r.y + 47, r.x + r.width - 6, r.y + 47);
            drawSlot(g, m.getSlot(2), m.isSelesai(), r.x + 8, r.y + 49, r.width - 16, 22);
        }

        private void drawSlot(Graphics2D g, HasilPesertaMatch slot, boolean matchDone, int x, int y, int w, int h) {
            if (slot == null) {
                return;
            }
            boolean isWinner = matchDone && slot.getStatusHasil() == Hasil.MENANG;
            boolean isUser = highlightPesertaId != null && highlightPesertaId.equals(slot.getPesertaId());
            boolean isTbd = slot.getPesertaId() == null;

            g.setFont(Tema.font(isWinner || isUser ? Font.BOLD : Font.PLAIN, 12f));
            Color fg = isUser ? Tema.MERAH
                    : isTbd ? Tema.TEKS_GUGUR
                    : (matchDone && !isWinner) ? Tema.TEKS_GUGUR : Tema.TEKS;
            g.setColor(fg);

            String nama = slot.getNamaTampilan();
            FontMetrics fm = g.getFontMetrics();
            int maxW = w - 34;
            while (nama.length() > 4 && fm.stringWidth(nama) > maxW) {
                nama = nama.substring(0, nama.length() - 4) + "...";
            }
            g.drawString(nama, x + 2, y + 15);

            String skor = matchDone ? Pertandingan.formatAngka(slot.getSkorUtama()) : "-";
            g.setFont(Tema.fontKode(12f));
            FontMetrics fmS = g.getFontMetrics();
            g.setColor(isWinner ? Tema.TEKS : Tema.TEKS_REDUP);
            g.drawString(skor, x + w - fmS.stringWidth(skor) - 2, y + 15);
        }
    }
}

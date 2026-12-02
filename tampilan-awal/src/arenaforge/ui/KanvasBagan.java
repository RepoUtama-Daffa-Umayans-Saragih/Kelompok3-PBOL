package arenaforge.ui;

import arenaforge.Tema;
import arenaforge.model.Hasil;
import arenaforge.model.HasilPesertaMatch;
import arenaforge.model.Pertandingan;
import arenaforge.model.StatusMatch;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;
import javax.swing.JComponent;
import javax.swing.JViewport;
import javax.swing.SwingUtilities;

/**
 * Kanvas Bagan Pohon Interaktif (100% Graphics2D):
 * - Mendukung Single Elimination dan Double Elimination (Upper, Lower, Grand Final)
 * - Garis siku penghubung (elbow lines) + jalur pemenang/tim user #FF0000
 * - Drag-to-pan saat ditarik di dalam JViewport
 * - Hitbox klik & hover per kotak pertandingan untuk input skor langsung
 */
public class KanvasBagan extends JComponent {
    private static final int BOX_W = 228;
    private static final int HEADER_H = 20;
    private static final int ROW_H = 26;
    private static final int BOX_H = HEADER_H + ROW_H * 2;
    private static final int COL_GAP = 64;
    private static final int ROW_GAP = 22;
    private static final int PAD = 24;
    private static final DateTimeFormatter FMT_JAM = DateTimeFormatter.ofPattern("d MMM HH:mm", Locale.forLanguageTag("id-ID"));

    private final List<Pertandingan> matches;
    private final boolean editable;
    private final Integer highlightPesertaId;
    private final Consumer<Pertandingan> onMatchClick;

    private final Map<Integer, Rectangle> layoutBoxes = new LinkedHashMap<>();
    private final Map<Rectangle, Pertandingan> hitboxes = new LinkedHashMap<>();
    private final Map<Integer, Pertandingan> byId = new HashMap<>();

    private Pertandingan hoveredMatch;
    private Point pressPoint;
    private Point viewOrigin;
    private boolean dragging;
    private Dimension cachedSize = new Dimension(680, 360);

    public KanvasBagan(
            List<Pertandingan> matches,
            boolean editable,
            Integer highlightPesertaId,
            Consumer<Pertandingan> onMatchClick) {
        this.matches = matches == null ? List.of() : new ArrayList<>(matches);
        this.editable = editable;
        this.highlightPesertaId = highlightPesertaId;
        this.onMatchClick = onMatchClick;
        setOpaque(true);
        setBackground(Tema.HITAM);

        for (Pertandingan m : this.matches) {
            byId.put(m.getId(), m);
        }
        hitungLayout();
        pasangInteraksi();
    }

    private void pasangInteraksi() {
        MouseAdapter ma = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                Pertandingan found = cariHit(e.getPoint());
                if (found != hoveredMatch) {
                    hoveredMatch = found;
                    boolean clickable = found != null && (editable || onMatchClick != null);
                    setCursor(Cursor.getPredefinedCursor(clickable ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                    setToolTipText(found != null ? found.getKodeMatch() + ": " + found.ringkasanJudul()
                            + (editable ? " (Klik untuk input skor)" : "") : "Seret kanvas untuk menggeser bagan");
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (hoveredMatch != null) {
                    hoveredMatch = null;
                    repaint();
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                pressPoint = e.getPoint();
                dragging = false;
                if (getParent() instanceof JViewport vp) {
                    viewOrigin = vp.getViewPosition();
                } else {
                    viewOrigin = null;
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (pressPoint == null || viewOrigin == null || !(getParent() instanceof JViewport vp)) {
                    return;
                }
                int dx = e.getX() - pressPoint.x;
                int dy = e.getY() - pressPoint.y;
                if (Math.hypot(dx, dy) >= 5) {
                    dragging = true;
                    setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
                    Point p = vp.getViewPosition();
                    int maxX = Math.max(0, getWidth() - vp.getWidth());
                    int maxY = Math.max(0, getHeight() - vp.getHeight());
                    int nx = Math.max(0, Math.min(maxX, p.x - dx));
                    int ny = Math.max(0, Math.min(maxY, p.y - dy));
                    vp.setViewPosition(new Point(nx, ny));
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                setCursor(Cursor.getDefaultCursor());
                if (!dragging && SwingUtilities.isLeftMouseButton(e)) {
                    Pertandingan clicked = cariHit(e.getPoint());
                    if (clicked != null && onMatchClick != null) {
                        onMatchClick.accept(clicked);
                    }
                }
                dragging = false;
                pressPoint = null;
            }
        };
        addMouseListener(ma);
        addMouseMotionListener(ma);
    }

    private Pertandingan cariHit(Point p) {
        for (Map.Entry<Rectangle, Pertandingan> entry : hitboxes.entrySet()) {
            if (entry.getKey().contains(p)) {
                return entry.getValue();
            }
        }
        return null;
    }

    private void hitungLayout() {
        layoutBoxes.clear();
        hitboxes.clear();
        if (matches.isEmpty()) {
            cachedSize = new Dimension(600, 260);
            return;
        }

        List<Pertandingan> upper = new ArrayList<>();
        List<Pertandingan> lower = new ArrayList<>();
        List<Pertandingan> grandFinal = new ArrayList<>();

        for (Pertandingan m : matches) {
            String grp = m.getKodeGrupAtauLobby() == null ? "" : m.getKodeGrupAtauLobby().toUpperCase(Locale.ROOT);
            if ("LOWER".equals(grp)) {
                lower.add(m);
            } else if ("GRAND_FINAL".equals(grp)) {
                grandFinal.add(m);
            } else {
                upper.add(m);
            }
        }

        int maxX = PAD + 300;
        int maxY = PAD + 220;

        // 1. Layout Upper Bracket
        Map<Integer, List<Pertandingan>> upperByRound = groupByRound(upper);
        int upperBottomY = PAD + 36;
        List<Integer> upperRounds = new ArrayList<>(upperByRound.keySet());
        for (int col = 0; col < upperRounds.size(); col++) {
            int roundNum = upperRounds.get(col);
            List<Pertandingan> list = upperByRound.get(roundNum);
            int x = PAD + col * (BOX_W + COL_GAP);
            for (int row = 0; row < list.size(); row++) {
                Pertandingan m = list.get(row);
                int y;
                if (col == 0) {
                    y = PAD + 34 + row * (BOX_H + ROW_GAP);
                } else {
                    // Pusatkan terhadap feeder dari kolom sebelumnya jika ada
                    List<Integer> parentYs = new ArrayList<>();
                    for (Pertandingan prev : upper) {
                        if (prev.getNextWinMatchId() != null && prev.getNextWinMatchId() == m.getId()
                                && layoutBoxes.containsKey(prev.getId())) {
                            Rectangle r = layoutBoxes.get(prev.getId());
                            parentYs.add(r.y + r.height / 2);
                        }
                    }
                    if (!parentYs.isEmpty()) {
                        int avg = (int) parentYs.stream().mapToInt(Integer::intValue).average().orElse(PAD + 34);
                        y = avg - BOX_H / 2;
                    } else {
                        y = PAD + 34 + row * (BOX_H + ROW_GAP);
                    }
                }
                Rectangle rect = new Rectangle(x, y, BOX_W, BOX_H);
                layoutBoxes.put(m.getId(), rect);
                hitboxes.put(rect, m);
                upperBottomY = Math.max(upperBottomY, y + BOX_H);
                maxX = Math.max(maxX, x + BOX_W + PAD);
                maxY = Math.max(maxY, y + BOX_H + PAD);
            }
        }

        // 2. Layout Lower Bracket (jika Double Elimination)
        Map<Integer, List<Pertandingan>> lowerByRound = groupByRound(lower);
        int lowerTop = upperBottomY + 64;
        List<Integer> lowerRounds = new ArrayList<>(lowerByRound.keySet());
        for (int col = 0; col < lowerRounds.size(); col++) {
            int roundNum = lowerRounds.get(col);
            List<Pertandingan> list = lowerByRound.get(roundNum);
            int x = PAD + col * (BOX_W + COL_GAP);
            for (int row = 0; row < list.size(); row++) {
                Pertandingan m = list.get(row);
                int y = lowerTop + row * (BOX_H + ROW_GAP);
                if (col > 0) {
                    List<Integer> parentYs = new ArrayList<>();
                    for (Pertandingan prev : lower) {
                        if (prev.getNextWinMatchId() != null && prev.getNextWinMatchId() == m.getId()
                                && layoutBoxes.containsKey(prev.getId())) {
                            Rectangle r = layoutBoxes.get(prev.getId());
                            parentYs.add(r.y + r.height / 2);
                        }
                    }
                    if (!parentYs.isEmpty()) {
                        int avg = (int) parentYs.stream().mapToInt(Integer::intValue).average().orElse(y);
                        y = Math.max(lowerTop, avg - BOX_H / 2);
                    }
                }
                Rectangle rect = new Rectangle(x, y, BOX_W, BOX_H);
                layoutBoxes.put(m.getId(), rect);
                hitboxes.put(rect, m);
                maxX = Math.max(maxX, x + BOX_W + PAD);
                maxY = Math.max(maxY, y + BOX_H + PAD);
            }
        }

        // 3. Layout Grand Final & GF-RESET (berjajar ke kanan bila ada GF-RESET)
        if (!grandFinal.isEmpty()) {
            int gfCol = Math.max(upperRounds.size(), lowerRounds.size());
            int centerY = (PAD + 34 + upperBottomY + lowerTop) / 2;
            int stackY = Math.max(PAD + 40, centerY - BOX_H / 2);
            int extraCol = 0;
            for (int i = 0; i < grandFinal.size(); i++) {
                Pertandingan m = grandFinal.get(i);
                boolean isReset = m.getKodeMatch() != null && m.getKodeMatch().toUpperCase(Locale.ROOT).contains("RESET");
                int col = isReset ? gfCol + (++extraCol) : gfCol;
                int x = PAD + col * (BOX_W + COL_GAP);
                int y = isReset ? Math.max(PAD + 40, centerY - BOX_H / 2) : stackY;
                if (!isReset) {
                    stackY += BOX_H + ROW_GAP;
                }
                Rectangle rect = new Rectangle(x, y, BOX_W, BOX_H);
                layoutBoxes.put(m.getId(), rect);
                hitboxes.put(rect, m);
                maxX = Math.max(maxX, x + BOX_W + PAD + 40);
                maxY = Math.max(maxY, y + BOX_H + PAD + 40);
            }
        }
        cachedSize = new Dimension(maxX + 20, maxY + 30);
    }

    private Map<Integer, List<Pertandingan>> groupByRound(List<Pertandingan> src) {
        Map<Integer, List<Pertandingan>> map = new TreeMap<>();
        for (Pertandingan m : src) {
            map.computeIfAbsent(m.getRondeKe(), k -> new ArrayList<>()).add(m);
        }
        for (List<Pertandingan> l : map.values()) {
            l.sort(Comparator.comparingInt(Pertandingan::getSlotUrutan).thenComparingInt(Pertandingan::getId));
        }
        return map;
    }

    @Override
    public Dimension getPreferredSize() {
        return cachedSize;
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.enableAA(g);
        g.setColor(getBackground());
        g.fillRect(0, 0, getWidth(), getHeight());

        if (matches.isEmpty()) {
            g.setFont(Tema.font(Font.BOLD, 14f));
            g.setColor(Tema.TEKS_REDUP);
            g.drawString("Belum ada pertandingan pada fase bracket ini.", 24, 48);
            g.dispose();
            return;
        }

        // Label bagian Upper / Lower jika ada Double Elim
        boolean adaLower = matches.stream().anyMatch(m -> "LOWER".equalsIgnoreCase(m.getKodeGrupAtauLobby()));
        if (adaLower) {
            g.setFont(Tema.font(Font.BOLD, 12f));
            g.setColor(Tema.MERAH);
            g.drawString("UPPER BRACKET", PAD, 24);
            int minLowerY = Integer.MAX_VALUE;
            for (Pertandingan m : matches) {
                if ("LOWER".equalsIgnoreCase(m.getKodeGrupAtauLobby()) && layoutBoxes.containsKey(m.getId())) {
                    minLowerY = Math.min(minLowerY, layoutBoxes.get(m.getId()).y);
                }
            }
            if (minLowerY < Integer.MAX_VALUE) {
                g.setColor(Tema.CRIMSON);
                g.drawString("LOWER BRACKET", PAD, minLowerY - 14);
            }
        }

        // Garis putus-putus untuk jalur turun kalah (Upper -> Lower / GF -> GF-RESET)
        for (Pertandingan m : matches) {
            if (m.getNextLoseMatchId() == null) {
                continue;
            }
            Rectangle rFrom = layoutBoxes.get(m.getId());
            Rectangle rTo = layoutBoxes.get(m.getNextLoseMatchId());
            if (rFrom == null || rTo == null) {
                continue;
            }
            boolean isGfResetDrop = "GF".equalsIgnoreCase(m.getKodeMatch());
            boolean resetAktif = isGfResetDrop && m.isSelesai() && m.getKalah() != null;
            int x1 = isGfResetDrop ? rFrom.x + rFrom.width : rFrom.x + rFrom.width / 2;
            int y1 = isGfResetDrop ? rFrom.y + rFrom.height / 2 + 12 : rFrom.y + rFrom.height;
            int x2 = rTo.x;
            int y2 = rTo.y + (m.getNextLoseSlot() == 1 ? HEADER_H + ROW_H / 2 : HEADER_H + ROW_H + ROW_H / 2);

            g.setColor(resetAktif ? Tema.MERAH : (isGfResetDrop ? Tema.MARUN : new Color(112, 0, 0, 85)));
            g.setStroke(new BasicStroke(resetAktif ? 2.0f : 1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                    10f, new float[] {5f, 5f}, 0f));
            if (isGfResetDrop) {
                int midX = (x1 + x2) / 2;
                g.drawLine(x1, y1, midX, y1);
                g.drawLine(midX, y1, midX, y2);
                g.drawLine(midX, y2, x2, y2);
            } else {
                int elbowX = Math.max(rFrom.x, x2 - 14);
                g.drawLine(x1, y1, x1, y2);
                g.drawLine(x1, y2, elbowX, y2);
                g.drawLine(elbowX, y2, x2, y2);
            }
        }

        // Gambar garis siku penghubung ke nextWinMatchId
        for (Pertandingan m : matches) {
            if (m.getNextWinMatchId() == null) {
                continue;
            }
            Rectangle rFrom = layoutBoxes.get(m.getId());
            Rectangle rTo = layoutBoxes.get(m.getNextWinMatchId());
            if (rFrom == null || rTo == null) {
                continue;
            }
            HasilPesertaMatch winner = m.getPemenang();
            boolean userPath = highlightPesertaId != null && winner != null
                    && highlightPesertaId.equals(winner.getPesertaId());
            boolean solved = winner != null;

            int x1 = rFrom.x + rFrom.width;
            int y1 = rFrom.y + rFrom.height / 2;
            int x2 = rTo.x;
            int y2 = rTo.y + (m.getNextWinSlot() == 1 ? HEADER_H + ROW_H / 2 : HEADER_H + ROW_H + ROW_H / 2);
            int midX = x1 + (x2 - x1) / 2;

            g.setColor(userPath ? Tema.MERAH : solved ? Tema.CRIMSON : Tema.MARUN);
            g.setStroke(new BasicStroke(userPath ? 2.6f : 1.8f));
            g.drawLine(x1, y1, midX, y1);
            g.drawLine(midX, y1, midX, y2);
            g.drawLine(midX, y2, x2, y2);
        }

        // Gambar kotak match
        for (Pertandingan m : matches) {
            Rectangle rect = layoutBoxes.get(m.getId());
            if (rect != null) {
                gambarKotakMatch(g, m, rect);
            }
        }

        // Banner Juara jika final sudah selesai (memperhitungkan GF vs GF-RESET)
        for (Pertandingan m : matches) {
            boolean abaikanKarenaReset = "GF".equalsIgnoreCase(m.getKodeMatch())
                    && m.getNextLoseMatchId() != null
                    && m.isSelesai()
                    && m.getPemenang() != null
                    && m.getPemenang().getSlotKe() == 2;
            boolean resetTidakDipakai = m.getCatatanHasil() != null
                    && m.getCatatanHasil().toLowerCase(Locale.ROOT).contains("reset tidak diperlukan");
            if (m.getNextWinMatchId() == null && m.isSelesai() && m.getPemenang() != null
                    && !abaikanKarenaReset && !resetTidakDipakai) {
                Rectangle r = layoutBoxes.get(m.getId());
                if (r != null) {
                    int bx = r.x;
                    int by = r.y + r.height + 16;
                    g.setColor(Tema.CRIMSON);
                    g.fillRoundRect(bx, by, BOX_W, 34, 10, 10);
                    g.setColor(Tema.MERAH);
                    g.drawRoundRect(bx, by, BOX_W - 1, 33, 10, 10);
                    g.setFont(Tema.font(Font.BOLD, 13f));
                    g.setColor(Tema.TEKS);
                    g.drawString("JUARA: " + m.getPemenang().getNamaTampilan(), bx + 12, by + 22);
                }
            }
        }
        g.dispose();
    }

    private void gambarKotakMatch(Graphics2D g, Pertandingan m, Rectangle r) {
        boolean isUserMatch = highlightPesertaId != null && m.melibatkanPeserta(highlightPesertaId);
        boolean isHover = m == hoveredMatch;
        boolean isGF = "GRAND_FINAL".equalsIgnoreCase(m.getKodeGrupAtauLobby()) || m.getNextWinMatchId() == null;

        Color bg = isHover ? Tema.PERMUKAAN_TERANG : Tema.PERMUKAAN;
        g.setColor(bg);
        g.fillRoundRect(r.x, r.y, r.width, r.height, 10, 10);

        Color border = isUserMatch || isHover ? Tema.MERAH : isGF ? Tema.CRIMSON : Tema.MARUN;
        float stroke = isUserMatch || isHover ? 2f : 1.2f;
        g.setColor(border);
        g.setStroke(new BasicStroke(stroke));
        g.drawRoundRect(r.x, r.y, r.width, r.height, 10, 10);

        // Header bar kecil (Kode Match + Jadwal + Badge LIVE/TIM ANDA)
        g.setColor(new Color(112, 0, 0, 95));
        g.fillRoundRect(r.x + 1, r.y + 1, r.width - 2, HEADER_H + 4, 9, 9);
        g.fillRect(r.x + 1, r.y + HEADER_H - 4, r.width - 2, 6);

        g.setFont(Tema.fontKode(10f));
        g.setColor(Tema.TEKS_REDUP);
        String waktuStr = m.getJadwalWaktu() != null ? " • " + FMT_JAM.format(m.getJadwalWaktu()) : "";
        g.drawString(m.getKodeMatch() + waktuStr, r.x + 8, r.y + 14);

        if (isUserMatch) {
            g.setColor(Tema.MERAH);
            g.fillRoundRect(r.x + r.width - 68, r.y + 3, 62, 14, 6, 6);
            g.setFont(Tema.font(Font.BOLD, 9f));
            g.setColor(Tema.TEKS);
            g.drawString("TIM ANDA", r.x + r.width - 61, r.y + 13);
        } else if (m.getStatusMatch() == StatusMatch.SIAP) {
            g.setColor(Tema.CRIMSON);
            g.fillRoundRect(r.x + r.width - 42, r.y + 3, 36, 14, 6, 6);
            g.setFont(Tema.font(Font.BOLD, 9f));
            g.setColor(Tema.TEKS);
            g.drawString("SIAP", r.x + r.width - 35, r.y + 13);
        }

        // Baris 1 & 2
        HasilPesertaMatch s1 = m.getSlot(1);
        HasilPesertaMatch s2 = m.getSlot(2);
        gambarSlot(g, m, s1, r.x, r.y + HEADER_H, r.width);
        gambarSlot(g, m, s2, r.x, r.y + HEADER_H + ROW_H, r.width);

        // Pemisah tengah
        g.setColor(Tema.GARIS);
        g.setStroke(new BasicStroke(1f));
        g.drawLine(r.x + 1, r.y + HEADER_H + ROW_H, r.x + r.width - 1, r.y + HEADER_H + ROW_H);
    }

    private void gambarSlot(Graphics2D g, Pertandingan m, HasilPesertaMatch slot, int x, int y, int w) {
        if (slot == null) {
            return;
        }
        boolean menang = slot.getStatusHasil() == Hasil.MENANG;
        boolean kalah = slot.getStatusHasil() == Hasil.KALAH;
        boolean pasti = slot.getPesertaId() != null;
        boolean isUser = highlightPesertaId != null && highlightPesertaId.equals(slot.getPesertaId());

        if (menang) {
            g.setColor(new Color(112, 0, 0, 145));
            g.fillRect(x + 2, y + 1, w - 4, ROW_H - 2);
        }
        if (isUser) {
            g.setColor(Tema.MERAH);
            g.fillRect(x + 2, y + 3, 3, ROW_H - 6);
        }

        int style = menang || isUser ? Font.BOLD : pasti ? Font.PLAIN : Font.ITALIC;
        g.setFont(Tema.font(style, 12.5f));
        g.setColor(isUser ? Tema.TEKS : kalah ? Tema.TEKS_GUGUR : pasti ? Tema.TEKS : Tema.TEKS_GUGUR);
        FontMetrics fm = g.getFontMetrics();
        int textY = y + (ROW_H + fm.getAscent() - fm.getDescent()) / 2;

        String nama = slot.getNamaTampilan();
        int maxW = w - 58;
        while (fm.stringWidth(nama) > maxW && nama.length() > 3) {
            nama = nama.substring(0, nama.length() - 2) + "…";
        }
        g.drawString(nama, x + 10, textY);

        if (m.isSelesai()) {
            String skor = Pertandingan.formatAngka(slot.getSkorUtama());
            if (slot.getSkorPenalti() != null) {
                skor += "(" + slot.getSkorPenalti() + ")";
            }
            g.setFont(Tema.font(Font.BOLD, 13f));
            g.setColor(menang ? Tema.TEKS : Tema.TEKS_REDUP);
            FontMetrics fmS = g.getFontMetrics();
            g.drawString(skor, x + w - 12 - fmS.stringWidth(skor), textY);
        }
    }
}

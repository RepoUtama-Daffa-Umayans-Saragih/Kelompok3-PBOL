package arenaforge.ui;

import arenaforge.Tema;
import arenaforge.model.Hasil;
import arenaforge.model.HasilPesertaMatch;
import arenaforge.model.Pertandingan;
import arenaforge.model.StatusMatch;
import arenaforge.ui.icons.StatusIcons;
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
import java.awt.Shape;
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
 * - Broadcast card modern + pill skor kanan + zoom control + jalur #FF0000
 * - Drag-to-pan saat ditarik di dalam JViewport
 */
public class KanvasBagan extends JComponent {
    private static final int BOX_W = 242;
    private static final int HEADER_H = 22;
    private static final int ROW_H = 28;
    private static final int BOX_H = HEADER_H + ROW_H * 2;
    private static final int COL_GAP = 68;
    private static final int ROW_GAP = 24;
    private static final int PAD = 28;
    private static final DateTimeFormatter FMT_JAM = DateTimeFormatter.ofPattern("d MMM HH:mm", Locale.forLanguageTag("id-ID"));

    private final List<Pertandingan> matches;
    private final boolean editable;
    private final Integer highlightPesertaId;
    private final boolean modeCatur;
    private final Consumer<Pertandingan> onMatchClick;

    private final Map<Integer, Rectangle> layoutBoxes = new LinkedHashMap<>();
    private final Map<Rectangle, Pertandingan> hitboxes = new LinkedHashMap<>();
    private final Map<Integer, Pertandingan> byId = new HashMap<>();

    private Pertandingan hoveredMatch;
    private Point pressPoint;
    private Point viewOrigin;
    private boolean dragging;
    private double zoomFactor = 1.0;
    private Dimension cachedSize = new Dimension(680, 360);

    public KanvasBagan(
            List<Pertandingan> matches,
            boolean editable,
            Integer highlightPesertaId,
            Consumer<Pertandingan> onMatchClick) {
        this(matches, editable, highlightPesertaId, false, onMatchClick);
    }

    public KanvasBagan(
            List<Pertandingan> matches,
            boolean editable,
            Integer highlightPesertaId,
            boolean modeCatur,
            Consumer<Pertandingan> onMatchClick) {
        this.matches = matches == null ? List.of() : new ArrayList<>(matches);
        this.editable = editable;
        this.highlightPesertaId = highlightPesertaId;
        this.modeCatur = modeCatur;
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
                    if (found != null) {
                        String catatan = found.getCatatanHasil() != null && !found.getCatatanHasil().isBlank()
                                ? " • " + found.getCatatanHasil() : "";
                        setToolTipText(found.getKodeMatch() + ": " + found.ringkasanJudul() + catatan
                                + (editable ? " (Klik untuk input skor)" : ""));
                    } else {
                        setToolTipText("Seret kanvas untuk menggeser bagan");
                    }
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

    public double getZoomFactor() {
        return zoomFactor;
    }

    public void zoomIn() {
        setZoomFactor(zoomFactor + 0.15);
    }

    public void zoomOut() {
        setZoomFactor(zoomFactor - 0.15);
    }

    public void resetZoom() {
        setZoomFactor(1.0);
    }

    public void setZoomFactor(double factor) {
        double clamped = Math.max(0.70, Math.min(1.45, Math.round(factor * 100.0) / 100.0));
        if (Math.abs(clamped - zoomFactor) > 0.001) {
            zoomFactor = clamped;
            revalidate();
            repaint();
        }
    }

    private Pertandingan cariHit(Point p) {
        Point logical = zoomFactor == 1.0 ? p
                : new Point((int) Math.round(p.x / zoomFactor), (int) Math.round(p.y / zoomFactor));
        for (Map.Entry<Rectangle, Pertandingan> entry : hitboxes.entrySet()) {
            if (entry.getKey().contains(logical)) {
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
        return new Dimension(
                (int) Math.ceil(cachedSize.width * zoomFactor),
                (int) Math.ceil(cachedSize.height * zoomFactor));
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        try {
            Tema.enableAA(g);
            g.setColor(getBackground());
            g.fillRect(0, 0, getWidth(), getHeight());

            // Subtle engineering dot grid background
            g.setColor(Tema.alpha(Tema.MARUN, 0.14f));
            for (int gx = 16; gx < getWidth(); gx += 28) {
                for (int gy = 16; gy < getHeight(); gy += 28) {
                    g.fillRect(gx, gy, 2, 2);
                }
            }

            if (matches.isEmpty()) {
                g.setFont(Tema.font(Font.BOLD, 14f));
                g.setColor(Tema.TEKS_REDUP);
                g.drawString("Belum ada pertandingan pada fase bracket ini.", 24, 48);
                return;
            }

            g.scale(zoomFactor, zoomFactor);

            // Label bagian Upper / Lower jika ada Double Elim
            boolean adaLower = matches.stream().anyMatch(m -> "LOWER".equalsIgnoreCase(m.getKodeGrupAtauLobby()));
            if (adaLower) {
                g.setFont(Tema.fontTracked(Font.BOLD, 11.5f, 0.08f));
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

                g.setColor(resetAktif ? Tema.MERAH : (isGfResetDrop ? Tema.MARUN : Tema.alpha(Tema.MARUN, 0.36f)));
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
                g.setStroke(new BasicStroke(userPath ? 2.6f : 1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawLine(x1, y1, midX, y1);
                g.drawLine(midX, y1, midX, y2);
                g.drawLine(midX, y2, x2, y2);
            }

            // Gambar kotak match + catatan khusus (Armageddon / Penalti / Agregat / Auto-BYE / Reset)
            for (Pertandingan m : matches) {
                Rectangle rect = layoutBoxes.get(m.getId());
                if (rect != null) {
                    gambarKotakMatch(g, m, rect);
                    if (perluCatatanBadge(m)) {
                        gambarCatatanPill(g, m.getCatatanHasil().trim(), rect);
                    }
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
                        int by = r.y + r.height + (perluCatatanBadge(m) ? 24 : 16);
                        g.setColor(Tema.alpha(Tema.MERAH, 0.20f));
                        g.fillRoundRect(bx - 2, by - 2, BOX_W + 4, 40, 12, 12);
                        g.setColor(Tema.CRIMSON);
                        g.fillRoundRect(bx, by, BOX_W, 36, 10, 10);
                        g.setColor(Tema.MERAH);
                        g.setStroke(new BasicStroke(1.2f));
                        g.drawRoundRect(bx, by, BOX_W - 1, 35, 10, 10);
                        StatusIcons.crown(15, Tema.TEKS).paintIcon(this, g, bx + 11, by + 10);
                        g.setFont(Tema.font(Font.BOLD, 12.5f));
                        g.setColor(Tema.TEKS);
                        String juaraTxt = "JUARA: " + m.getPemenang().getNamaTampilan();
                        FontMetrics fmJ = g.getFontMetrics();
                        int maxJuaraW = BOX_W - 42;
                        while (fmJ.stringWidth(juaraTxt) > maxJuaraW && juaraTxt.length() > 8) {
                            juaraTxt = juaraTxt.substring(0, juaraTxt.length() - 2) + "...";
                        }
                        g.drawString(juaraTxt, bx + 32, by + 23);
                    }
                }
            }
        } finally {
            g.dispose();
        }
    }

    private void gambarKotakMatch(Graphics2D g, Pertandingan m, Rectangle r) {
        boolean isUserMatch = highlightPesertaId != null && m.melibatkanPeserta(highlightPesertaId);
        boolean isHover = m == hoveredMatch;
        boolean isGF = "GRAND_FINAL".equalsIgnoreCase(m.getKodeGrupAtauLobby()) || m.getNextWinMatchId() == null;

        if (isHover || isUserMatch) {
            g.setColor(Tema.alpha(Tema.MERAH, 0.16f));
            g.setStroke(new BasicStroke(4f));
            g.drawRoundRect(r.x - 1, r.y - 1, r.width + 2, r.height + 2, 12, 12);
        }

        Color bg = isHover ? Tema.SURFACE_2 : Tema.SURFACE_1;
        g.setColor(bg);
        g.fillRoundRect(r.x, r.y, r.width, r.height, 10, 10);

        // Header bar kecil (Kode Match + Jadwal + Badge LIVE/TIM ANDA)
        Shape oldClip = g.getClip();
        g.clipRect(r.x + 1, r.y + 1, r.width - 2, HEADER_H);
        g.setColor(Tema.alpha(Tema.MARUN, 0.42f));
        g.fillRoundRect(r.x + 1, r.y + 1, r.width - 2, HEADER_H + 8, 9, 9);
        g.setClip(oldClip);

        g.setFont(Tema.fontKode(10f));
        g.setColor(Tema.TEKS_REDUP);
        String waktuStr = m.getJadwalWaktu() != null ? " • " + FMT_JAM.format(m.getJadwalWaktu()) : "";
        int rightReserve = isUserMatch ? 74 : (m.getStatusMatch() == StatusMatch.SIAP ? 50 : 12);
        String headTxt = m.getKodeMatch() + waktuStr;
        FontMetrics fmH = g.getFontMetrics();
        int maxHeadW = Math.max(30, r.width - rightReserve - 10);
        while (fmH.stringWidth(headTxt) > maxHeadW && headTxt.length() > 4) {
            headTxt = headTxt.substring(0, headTxt.length() - 2) + "...";
        }
        g.drawString(headTxt, r.x + 8, r.y + 15);

        if (isUserMatch) {
            g.setColor(Tema.MERAH);
            g.fillRoundRect(r.x + r.width - 68, r.y + 4, 62, 14, 6, 6);
            g.setFont(Tema.font(Font.BOLD, 9f));
            g.setColor(Tema.TEKS);
            g.drawString("TIM ANDA", r.x + r.width - 61, r.y + 14);
        } else if (m.getStatusMatch() == StatusMatch.SIAP) {
            g.setColor(Tema.CRIMSON);
            g.fillRoundRect(r.x + r.width - 44, r.y + 4, 38, 14, 6, 6);
            g.setFont(Tema.font(Font.BOLD, 9f));
            g.setColor(Tema.TEKS);
            g.drawString("SIAP", r.x + r.width - 36, r.y + 14);
        }

        // Baris 1 & 2
        HasilPesertaMatch s1 = m.getSlot(1);
        HasilPesertaMatch s2 = m.getSlot(2);
        gambarSlot(g, m, s1, r.x, r.y + HEADER_H, r.width);
        gambarSlot(g, m, s2, r.x, r.y + HEADER_H + ROW_H, r.width);

        // Pemisah tengah & border luar tajam
        g.setColor(Tema.BORDER_HALUS);
        g.setStroke(new BasicStroke(1f));
        g.drawLine(r.x + 1, r.y + HEADER_H + ROW_H, r.x + r.width - 1, r.y + HEADER_H + ROW_H);

        Color border = isUserMatch || isHover ? Tema.MERAH : isGF ? Tema.CRIMSON : Tema.BORDER_AKTIF;
        float stroke = isUserMatch || isHover ? 1.8f : 1.1f;
        g.setColor(border);
        g.setStroke(new BasicStroke(stroke));
        g.drawRoundRect(r.x, r.y, r.width, r.height, 10, 10);
    }

    private static boolean perluCatatanBadge(Pertandingan m) {
        if (m == null || !m.isSelesai() || m.getCatatanHasil() == null || m.getCatatanHasil().isBlank()) {
            return false;
        }
        String low = m.getCatatanHasil().toLowerCase(Locale.ROOT);
        return low.contains("armageddon") || low.contains("penalti") || low.contains("agregat")
                || low.contains("bye") || low.contains("reset");
    }

    private void gambarCatatanPill(Graphics2D g, String catatan, Rectangle r) {
        g.setFont(Tema.fontKode(9.5f));
        FontMetrics fm = g.getFontMetrics();
        String teks = catatan;
        int maxW = r.width - 14;
        while (fm.stringWidth(teks) > maxW && teks.length() > 6) {
            teks = teks.substring(0, teks.length() - 2) + "…";
        }
        int pw = Math.min(r.width, fm.stringWidth(teks) + 14);
        int px = r.x + (r.width - pw) / 2;
        int py = r.y + r.height + 3;
        int ph = 16;
        g.setColor(Tema.SURFACE_2);
        g.fillRoundRect(px, py, pw, ph, 6, 6);
        g.setColor(Tema.BORDER_AKTIF);
        g.setStroke(new BasicStroke(0.9f));
        g.drawRoundRect(px, py, pw - 1, ph - 1, 6, 6);
        g.setColor(Tema.TEKS);
        g.drawString(teks, px + 7, py + 11);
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
            g.setColor(Tema.alpha(Tema.MARUN, 0.56f));
            g.fillRect(x + 2, y + 1, w - 4, ROW_H - 2);
        }
        if (isUser) {
            g.setColor(Tema.MERAH);
            g.fillRect(x + 2, y + 4, 3, ROW_H - 8);
        }

        int style = menang || isUser ? Font.BOLD : pasti ? Font.PLAIN : Font.ITALIC;
        g.setFont(Tema.font(style, 12.5f));
        g.setColor(isUser ? Tema.TEKS : kalah ? Tema.TEKS_GUGUR : pasti ? Tema.TEKS : Tema.TEKS_GUGUR);
        FontMetrics fm = g.getFontMetrics();
        int textY = y + (ROW_H + fm.getAscent() - fm.getDescent()) / 2;

        String nama = slot.getNamaTampilan();
        if (modeCatur && pasti && !"TBD".equalsIgnoreCase(nama) && !nama.startsWith("[")) {
            nama = (slot.getSlotKe() == 1 ? "[P] " : "[H] ") + nama;
        }
        int maxW = w - 64;
        while (fm.stringWidth(nama) > maxW && nama.length() > 3) {
            nama = nama.substring(0, nama.length() - 2) + "…";
        }
        g.drawString(nama, x + 10, textY);

        int pillW = 36;
        int pillH = ROW_H - 8;
        int pillX = x + w - pillW - 6;
        int pillY = y + 4;
        if (m.isSelesai()) {
            double nilaiSkor = slot.getSkorLeg2() != null
                    ? (slot.getSkorUtama() + slot.getSkorLeg2())
                    : slot.getSkorUtama();
            String skor = Pertandingan.formatAngka(nilaiSkor);
            if (slot.getSkorPenalti() != null) {
                skor += "(" + slot.getSkorPenalti() + ")";
                pillW = Math.max(pillW, 50);
                pillX = x + w - pillW - 6;
            } else if (slot.getSkorLeg2() != null && skor.length() >= 2) {
                pillW = Math.max(pillW, 40);
                pillX = x + w - pillW - 6;
            }
            g.setColor(menang ? Tema.CRIMSON : Tema.SURFACE_2);
            g.fillRoundRect(pillX, pillY, pillW, pillH, 6, 6);
            g.setFont(Tema.fontKode(12f));
            g.setColor(menang ? Tema.TEKS : Tema.TEKS_REDUP);
            FontMetrics fmS = g.getFontMetrics();
            int sy = pillY + (pillH + fmS.getAscent() - fmS.getDescent()) / 2;
            g.drawString(skor, pillX + (pillW - fmS.stringWidth(skor)) / 2, sy);
        }
    }
}

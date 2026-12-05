package arenaforge;

import arenaforge.ui.EllipsisLabel;
import arenaforge.ui.GulirGelap;
import arenaforge.ui.TeksBungkus;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.font.TextAttribute;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.metal.MetalLookAndFeel;

/**
 * Desain Sistem & Palet Resmi ArenaForge (100% Native Java Swing + Graphics2D).
 * TERKUNCI pada 4 warna utama (#000000, #700000, #C00000, #FF0000) beserta netral putih.
 * Seluruh elevasi tonal (surface, sheen, glow, hairline border) diturunkan secara programatik.
 */
public final class Tema {
    // 4 Warna Utama Terkunci + Netral Putih
    public static final Color HITAM = new Color(0x000000);
    public static final Color MARUN = new Color(0x700000);
    public static final Color CRIMSON = new Color(0xC00000);
    public static final Color MERAH_TUA = CRIMSON;
    public static final Color MERAH = new Color(0xFF0000);

    public static final Color TEKS = new Color(0xFFFFFF);
    public static final Color TEKS_REDUP = new Color(0xB8B8B8);
    public static final Color TEKS_GUGUR = new Color(0x7A7A7A);
    public static final Color TEKS_TBD = TEKS_GUGUR;

    // Elevasi Tonal Web Modern (solid RGB dibaurkan di atas #000000 -> bebas glitch backbuffer Swing)
    public static final Color SURFACE_1 = blendDiAtasHitam(MARUN, 41);
    public static final Color SURFACE_2 = blendDiAtasHitam(MARUN, 71);
    public static final Color TOP_SHEEN = alpha(TEKS, 0.04f);
    public static final Color GLOW_MERAH = alpha(MERAH, 0.12f);
    public static final Color BORDER_HALUS = blendDiAtasHitam(MARUN, 128);
    public static final Color BORDER_AKTIF = blendDiAtasHitam(CRIMSON, 204);
    public static final Color BORDER_FOKUS = MERAH;
    public static final Color PLACEHOLDER = alpha(TEKS, 0.35f);

    // Alias kompatibilitas komponen eksisting
    public static final Color KARTU_NORMAL = SURFACE_1;
    public static final Color KARTU_HOVER = SURFACE_2;
    public static final Color KARTU_GUGUR = blendDiAtasHitam(MARUN, 23);
    public static final Color BORDER_NORMAL = BORDER_HALUS;
    public static final Color BORDER_GUGUR = blendDiAtasHitam(MARUN, 77);

    // Permukaan opaque (blend marun di atas #000000 untuk JScrollPane viewport, input, tabel)
    public static final Color PERMUKAAN = blend(MARUN, 0.18f);
    public static final Color PERMUKAAN_TERANG = blend(MARUN, 0.32f);
    public static final Color GARIS = blend(MARUN, 0.45f);
    public static final Color PADAM = blend(MARUN, 0.22f);

    private static final String KELUARGA = pilihKeluarga();

    private Tema() {
    }

    /** Menghasilkan warna c dengan alpha [0..1]. */
    public static Color alpha(Color c, float a) {
        int ia = Math.max(0, Math.min(255, Math.round(a * 255f)));
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), ia);
    }

    /** Membaurkan warna fg dengan alpha [0..1] di atas #000000 menjadi warna solid. */
    public static Color blend(Color fg, float a) {
        float clamped = Math.max(0f, Math.min(1f, a));
        int r = Math.round(fg.getRed() * clamped);
        int g = Math.round(fg.getGreen() * clamped);
        int b = Math.round(fg.getBlue() * clamped);
        return new Color(r, g, b);
    }

    /** Membaurkan warna dengan alpha [0..255] di atas #000000 menjadi Color solid (alpha = 255). */
    public static Color blendDiAtasHitam(Color warna, int alpha) {
        return blendDiAtas(warna, HITAM, Math.max(0, Math.min(255, alpha)) / 255f);
    }

    /** Membaurkan foreground di atas background solid tertentu dengan faktor a [0..1]. */
    public static Color blendDiAtas(Color fg, Color bg, float a) {
        float u = Math.max(0f, Math.min(1f, a));
        int r = Math.round(bg.getRed() + (fg.getRed() - bg.getRed()) * u);
        int g = Math.round(bg.getGreen() + (fg.getGreen() - bg.getGreen()) * u);
        int b = Math.round(bg.getBlue() + (fg.getBlue() - bg.getBlue()) * u);
        return new Color(r, g, b);
    }

    /** Interpolasi linear mulus antara warna a dan b pada faktor t [0..1]. */
    public static Color lerp(Color a, Color b, float t) {
        float u = Math.max(0f, Math.min(1f, t));
        int r = Math.round(a.getRed() + (b.getRed() - a.getRed()) * u);
        int g = Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * u);
        int bl = Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * u);
        int al = Math.round(a.getAlpha() + (b.getAlpha() - a.getAlpha()) * u);
        return new Color(r, g, bl, al);
    }

    private static String pilihKeluarga() {
        Set<String> ada = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String nama : new String[] {"Segoe UI", "Helvetica Neue", "Noto Sans", "DejaVu Sans"}) {
            if (ada.contains(nama)) {
                return nama;
            }
        }
        return Font.SANS_SERIF;
    }

    public static void enableAA(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }

    public static GradientPaint gradienKartu(int w, int h) {
        return new GradientPaint(0, 0, blend(MARUN, 0.22f), Math.max(1, w), Math.max(1, h), HITAM);
    }

    public static GradientPaint gradienBanner(int w, int h) {
        return new GradientPaint(0, 0, alpha(MARUN, 0.45f), Math.max(1, w), Math.max(1, h), HITAM);
    }

    public static Font font(int gaya, float ukuran) {
        return new Font(KELUARGA, gaya, 1).deriveFont(gaya, ukuran);
    }

    public static Font fontTracked(int gaya, float ukuran, float tracking) {
        Map<TextAttribute, Object> attrs = new HashMap<>();
        attrs.put(TextAttribute.TRACKING, tracking);
        return font(gaya, ukuran).deriveFont(attrs);
    }

    public static Font fontKode(float ukuran) {
        return new Font(Font.MONOSPACED, Font.BOLD, 1).deriveFont(Font.BOLD, ukuran);
    }

    public static void terapkan() {
        try {
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception ignored) {
        }
        UIManager.put("Panel.background", HITAM);
        UIManager.put("Label.foreground", TEKS);
        UIManager.put("Label.font", font(Font.PLAIN, 13f));
        UIManager.put("Viewport.background", HITAM);
        UIManager.put("ScrollPane.background", HITAM);
        UIManager.put("List.background", PERMUKAAN);
        UIManager.put("List.foreground", TEKS);
        UIManager.put("List.selectionBackground", blend(MARUN, 0.45f));
        UIManager.put("List.selectionForeground", TEKS);
        UIManager.put("List.font", font(Font.PLAIN, 13f));
        UIManager.put("TextField.background", HITAM);
        UIManager.put("TextField.foreground", TEKS);
        UIManager.put("TextField.caretForeground", TEKS);
        UIManager.put("TextField.selectionBackground", CRIMSON);
        UIManager.put("TextField.selectionForeground", TEKS);
        UIManager.put("TextField.font", font(Font.PLAIN, 13.5f));
        UIManager.put("PasswordField.background", HITAM);
        UIManager.put("PasswordField.foreground", TEKS);
        UIManager.put("PasswordField.caretForeground", TEKS);
        UIManager.put("PasswordField.font", font(Font.PLAIN, 13.5f));
        UIManager.put("TextArea.background", PERMUKAAN);
        UIManager.put("TextArea.foreground", TEKS);
        UIManager.put("TextArea.caretForeground", TEKS);
        UIManager.put("TextArea.font", font(Font.PLAIN, 13f));
        UIManager.put("ComboBox.background", HITAM);
        UIManager.put("ComboBox.foreground", TEKS);
        UIManager.put("ComboBox.disabledBackground", HITAM);
        UIManager.put("ComboBox.disabledForeground", TEKS_GUGUR);
        UIManager.put("ComboBox.selectionBackground", blend(MARUN, 0.45f));
        UIManager.put("ComboBox.selectionForeground", TEKS);
        UIManager.put("Spinner.background", HITAM);
        UIManager.put("Spinner.foreground", TEKS);
        UIManager.put("ToolTip.background", PERMUKAAN_TERANG);
        UIManager.put("ToolTip.foreground", TEKS);
        UIManager.put("ToolTip.border", BorderFactory.createLineBorder(BORDER_HALUS));
        UIManager.put("TitledBorder.titleColor", TEKS_REDUP);
    }

    public static JLabel label(String teks, int gaya, float ukuran) {
        JLabel label = new JLabel(teks);
        label.setFont(font(gaya, ukuran));
        label.setForeground(TEKS);
        return label;
    }

    public static JLabel labelMicro(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(fontTracked(Font.BOLD, 11f, 0.08f));
        l.setForeground(MERAH);
        return l;
    }

    public static JLabel labelJudulHalaman(String teks) {
        return label(teks, Font.BOLD, 26f);
    }

    public static JLabel labelKpi(String teks) {
        return label(teks, Font.BOLD, 34f);
    }

    public static JLabel labelSeksi(String teks) {
        return label(teks, Font.BOLD, 16f);
    }

    public static JLabel labelKartu(String teks) {
        return label(teks, Font.BOLD, 14f);
    }

    public static JLabel redup(String teks) {
        JLabel label = label(teks, Font.PLAIN, 13f);
        label.setForeground(TEKS_REDUP);
        return label;
    }

    public static JLabel redup(String teks, int gaya, float ukuran) {
        JLabel label = label(teks, gaya, ukuran);
        label.setForeground(TEKS_REDUP);
        return label;
    }

    public static Border padding(int atas, int kiri, int bawah, int kanan) {
        return BorderFactory.createEmptyBorder(atas, kiri, bawah, kanan);
    }

    public static JPanel kepalaHalaman(String judul, String penjelasan) {
        JPanel kepala = new JPanel();
        kepala.setLayout(new BoxLayout(kepala, BoxLayout.Y_AXIS));
        kepala.setOpaque(false);
        EllipsisLabel lblJudul = EllipsisLabel.bold(judul, 24f);
        lblJudul.setAlignmentX(0f);
        kepala.add(lblJudul);
        if (penjelasan != null && !penjelasan.isEmpty()) {
            TeksBungkus teks = new TeksBungkus(penjelasan, 13f, TEKS_REDUP, 820);
            teks.setAlignmentX(0f);
            teks.setBorder(padding(6, 0, 0, 0));
            kepala.add(teks);
        }
        return kepala;
    }

    public static JPanel header(String judul, String subjudul) {
        JPanel teks = new JPanel();
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        teks.setOpaque(false);
        EllipsisLabel j = EllipsisLabel.bold(judul, 18f);
        j.setAlignmentX(0f);
        teks.add(j);
        if (subjudul != null && !subjudul.isBlank()) {
            EllipsisLabel sub = EllipsisLabel.plain(subjudul, 12.5f, TEKS_REDUP);
            sub.setAlignmentX(0f);
            sub.setBorder(padding(2, 0, 0, 0));
            teks.add(sub);
        }

        JPanel header = new JPanel(new java.awt.BorderLayout());
        header.setBackground(HITAM);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_HALUS), padding(14, 24, 14, 24)));
        header.add(teks, java.awt.BorderLayout.CENTER);
        return header;
    }

    public static JScrollPane gulir(java.awt.Component isi) {
        return GulirGelap.bungkus(isi);
    }
}

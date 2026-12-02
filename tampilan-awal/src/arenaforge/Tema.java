package arenaforge;

import arenaforge.ui.GulirGelap;
import arenaforge.ui.TeksBungkus;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.util.Arrays;
import java.util.HashSet;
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
 * TERKUNCI pada 4 warna utama: #000000, #700000, #C00000, #FF0000 beserta teks netral.
 */
public final class Tema {
    // 4 Warna Terkunci
    public static final Color HITAM = new Color(0x000000);
    public static final Color MARUN = new Color(0x700000);
    public static final Color CRIMSON = new Color(0xC00000);
    public static final Color MERAH_TUA = CRIMSON;
    public static final Color MERAH = new Color(0xFF0000);

    // Teks
    public static final Color TEKS = new Color(0xFFFFFF);
    public static final Color TEKS_REDUP = new Color(0xB8B8B8);
    public static final Color TEKS_GUGUR = new Color(0x7A7A7A);
    public static final Color TEKS_TBD = TEKS_GUGUR;

    // Layering alpha & permukaan turunan hitam-marun
    public static final Color KARTU_NORMAL = new Color(112, 0, 0, 42);
    public static final Color KARTU_HOVER = new Color(192, 0, 0, 55);
    public static final Color KARTU_GUGUR = new Color(112, 0, 0, 22);
    public static final Color BORDER_NORMAL = MARUN;
    public static final Color BORDER_GUGUR = new Color(112, 0, 0, 90);

    // Permukaan opaque untuk JScrollPane viewport, input teks, tabel
    public static final Color PERMUKAAN = new Color(0x160000);
    public static final Color PERMUKAAN_TERANG = new Color(0x2B0000);
    public static final Color GARIS = new Color(0x450000);
    public static final Color PADAM = new Color(0x220000);

    private static final String KELUARGA = pilihKeluarga();

    private Tema() {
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
    }

    public static GradientPaint gradienKartu(int w, int h) {
        return new GradientPaint(0, 0, HITAM, Math.max(1, w), Math.max(1, h), new Color(112, 0, 0, 140));
    }

    public static GradientPaint gradienBanner(int w, int h) {
        return new GradientPaint(0, 0, new Color(112, 0, 0, 180), Math.max(1, w), Math.max(1, h), HITAM);
    }

    public static Font font(int gaya, float ukuran) {
        return new Font(KELUARGA, gaya, 1).deriveFont(gaya, ukuran);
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
        UIManager.put("List.selectionBackground", MARUN);
        UIManager.put("List.selectionForeground", TEKS);
        UIManager.put("List.font", font(Font.PLAIN, 13f));
        UIManager.put("TextField.background", PERMUKAAN);
        UIManager.put("TextField.foreground", TEKS);
        UIManager.put("TextField.caretForeground", TEKS);
        UIManager.put("TextField.selectionBackground", CRIMSON);
        UIManager.put("TextField.selectionForeground", TEKS);
        UIManager.put("TextField.font", font(Font.PLAIN, 14f));
        UIManager.put("PasswordField.background", PERMUKAAN);
        UIManager.put("PasswordField.foreground", TEKS);
        UIManager.put("PasswordField.caretForeground", TEKS);
        UIManager.put("PasswordField.font", font(Font.PLAIN, 14f));
        UIManager.put("TextArea.background", PERMUKAAN);
        UIManager.put("TextArea.foreground", TEKS);
        UIManager.put("TextArea.caretForeground", TEKS);
        UIManager.put("TextArea.font", font(Font.PLAIN, 13f));
        UIManager.put("ComboBox.background", PERMUKAAN);
        UIManager.put("ComboBox.foreground", TEKS);
        UIManager.put("ComboBox.disabledBackground", PERMUKAAN);
        UIManager.put("ComboBox.disabledForeground", TEKS_GUGUR);
        UIManager.put("ComboBox.selectionBackground", MARUN);
        UIManager.put("ComboBox.selectionForeground", TEKS);
        UIManager.put("Spinner.background", PERMUKAAN);
        UIManager.put("Spinner.foreground", TEKS);
        UIManager.put("ToolTip.background", PERMUKAAN_TERANG);
        UIManager.put("ToolTip.foreground", TEKS);
        UIManager.put("ToolTip.border", BorderFactory.createLineBorder(MARUN));
        UIManager.put("TitledBorder.titleColor", TEKS_REDUP);
    }

    public static JLabel label(String teks, int gaya, float ukuran) {
        JLabel label = new JLabel(teks);
        label.setFont(font(gaya, ukuran));
        label.setForeground(TEKS);
        return label;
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
        JLabel lblJudul = label(judul, Font.BOLD, 24f);
        lblJudul.setAlignmentX(0f);
        kepala.add(lblJudul);
        if (penjelasan != null && !penjelasan.isEmpty()) {
            TeksBungkus teks = new TeksBungkus(penjelasan, 13f, TEKS_REDUP, 700);
            teks.setAlignmentX(0f);
            teks.setBorder(padding(4, 0, 0, 0));
            kepala.add(teks);
        }
        return kepala;
    }

    public static JPanel header(String judul, String subjudul) {
        JPanel teks = new JPanel(new java.awt.GridLayout(2, 1));
        teks.setOpaque(false);
        teks.add(label(judul, Font.BOLD, 21f));
        JLabel sub = label(subjudul, Font.PLAIN, 12f);
        sub.setForeground(MERAH);
        teks.add(sub);

        JPanel header = new JPanel(new java.awt.BorderLayout());
        header.setBackground(HITAM);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, MARUN), padding(10, 18, 10, 18)));
        header.add(teks, java.awt.BorderLayout.WEST);
        return header;
    }

    public static JScrollPane gulir(java.awt.Component isi) {
        return GulirGelap.bungkus(isi);
    }
}

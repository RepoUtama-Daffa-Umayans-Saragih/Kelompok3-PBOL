package arenaforge.user;

import arenaforge.Tema;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import javax.swing.JComponent;

/**
 * Bagan knockout untuk Portal Player, digambar sendiri dengan gaya yang sama seperti BaganGugur milik panitia.
 * Satu kolom per fase; pemenang laga ke-i bertemu di laga ke-(i/2) fase berikutnya.
 * Laga timmu diberi bingkai merah, jalur kemenangan timmu digambar dengan garis merah tebal.
 */
class BaganPortal extends JComponent {
    private static final int LEBAR_KOTAK = 210;
    private static final int TINGGI_WAKTU = 20;
    private static final int TINGGI_BARIS = 26;
    private static final int TINGGI_KOTAK = TINGGI_WAKTU + TINGGI_BARIS * 2;
    private static final int JARAK_KOLOM = 56;
    private static final int JARAK_LAGA = 22;
    private static final int ATAS = 30;
    private static final int PINGGIR = 8;

    private final Turnamen turnamen;
    private final List<String> fase;

    BaganPortal(Turnamen turnamen) {
        this.turnamen = turnamen;
        this.fase = turnamen.faseKnockout();
        setOpaque(true);
        setBackground(Tema.HITAM);
        // Isi bagan juga tertulis sebagai teks di daftar jadwal di atasnya, jadi pembaca layar tetap mendapat infonya
        setToolTipText("Bracket " + turnamen.getNama());
    }

    private int pusatY(int kolom, int indeks) {
        if (kolom == 0) {
            return ATAS + TINGGI_KOTAK / 2 + indeks * (TINGGI_KOTAK + JARAK_LAGA);
        }
        return (pusatY(kolom - 1, 2 * indeks) + pusatY(kolom - 1, 2 * indeks + 1)) / 2;
    }

    @Override
    public Dimension getPreferredSize() {
        if (fase.isEmpty()) {
            return new Dimension(200, 60);
        }
        int kolom = fase.size();
        int baris = turnamen.lagaFase(fase.get(0)).size();
        int lebar = PINGGIR * 2 + kolom * LEBAR_KOTAK + (kolom - 1) * JARAK_KOLOM;
        int tinggi = ATAS + baris * TINGGI_KOTAK + (baris - 1) * JARAK_LAGA + 12;
        return new Dimension(lebar, tinggi);
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(getBackground());
        g.fillRect(0, 0, getWidth(), getHeight());

        String timSaya = turnamen.getTimSaya();
        for (int k = 0; k < fase.size(); k++) {
            List<Laga> laga = turnamen.lagaFase(fase.get(k));
            int x = PINGGIR + k * (LEBAR_KOTAK + JARAK_KOLOM);
            g.setFont(Tema.font(Font.BOLD, 12f));
            g.setColor(Tema.TEKS_REDUP);
            g.drawString(fase.get(k), x, 18);

            for (int i = 0; i < laga.size(); i++) {
                Laga l = laga.get(i);
                if (k + 1 < fase.size()) {
                    boolean jalurSaya = timSaya.equals(l.pemenang());
                    int yTujuan = pusatY(k + 1, i / 2);
                    int xAkhir = x + LEBAR_KOTAK;
                    int xTengah = xAkhir + JARAK_KOLOM / 2;
                    g.setColor(jalurSaya ? Tema.MERAH : Tema.MARUN);
                    g.setStroke(new BasicStroke(jalurSaya ? 3f : 2f));
                    g.drawLine(xAkhir, pusatY(k, i), xTengah, pusatY(k, i));
                    g.drawLine(xTengah, pusatY(k, i), xTengah, yTujuan);
                    g.drawLine(xTengah, yTujuan, xAkhir + JARAK_KOLOM, yTujuan);
                }
                gambarKotak(g, l, x, pusatY(k, i) - TINGGI_KOTAK / 2, l.melibatkan(timSaya));
            }
        }
        g.dispose();
    }

    private void gambarKotak(Graphics2D g, Laga laga, int x, int y, boolean lagaSaya) {
        g.setColor(Tema.PERMUKAAN);
        g.fillRoundRect(x, y, LEBAR_KOTAK, TINGGI_KOTAK, 10, 10);
        g.setColor(lagaSaya ? Tema.MERAH : Tema.MARUN);
        g.setStroke(new BasicStroke(lagaSaya ? 2f : 1f));
        g.drawRoundRect(x, y, LEBAR_KOTAK, TINGGI_KOTAK, 10, 10);

        g.setFont(Tema.font(Font.PLAIN, 11f));
        g.setColor(Tema.TEKS_REDUP);
        g.drawString(PortalPlayer.WAKTU_PENDEK.format(laga.waktu()), x + 12, y + 15);

        gambarBaris(g, laga, laga.timA(), laga.skorA(), x, y + TINGGI_WAKTU);
        gambarBaris(g, laga, laga.timB(), laga.skorB(), x, y + TINGGI_WAKTU + TINGGI_BARIS);
        g.setColor(Tema.GARIS);
        g.setStroke(new BasicStroke(1f));
        g.drawLine(x + 1, y + TINGGI_WAKTU + TINGGI_BARIS, x + LEBAR_KOTAK - 1, y + TINGGI_WAKTU + TINGGI_BARIS);
    }

    private void gambarBaris(Graphics2D g, Laga laga, String tim, Integer skor, int x, int y) {
        boolean pasti = turnamen.isTimTerdaftar(tim);
        String pemenang = laga.pemenang();
        boolean menang = tim.equals(pemenang);
        boolean kalah = pemenang != null && !menang;

        g.setFont(Tema.font(menang ? Font.BOLD : pasti ? Font.PLAIN : Font.ITALIC, 13f));
        FontMetrics fm = g.getFontMetrics();
        Color warna = menang ? Tema.TEKS : kalah || !pasti ? Tema.TEKS_TBD : Tema.TEKS;
        g.setColor(warna);
        int yTeks = y + (TINGGI_BARIS + fm.getAscent() - fm.getDescent()) / 2;
        String teks = tim;
        while (fm.stringWidth(teks) > LEBAR_KOTAK - 48 && teks.length() > 3) {
            teks = teks.substring(0, teks.length() - 2) + "…";
        }
        g.drawString(teks, x + 12, yTeks);

        String s = skor == null ? "-" : String.valueOf(skor);
        g.setFont(Tema.font(Font.BOLD, 14f));
        g.setColor(menang ? Tema.TEKS : Tema.TEKS_REDUP);
        g.drawString(s, x + LEBAR_KOTAK - 16 - g.getFontMetrics().stringWidth(s) / 2, yTeks);
    }
}

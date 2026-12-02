package arenaforge.ui;

import arenaforge.Tema;
import arenaforge.model.GameProfile;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Kartu Game interaktif untuk Game Hub Grid 3x2: GradientPaint miring, vektor ikon game,
 * badge mode, ringkasan roster/role, jumlah sistem & turnamen aktif, dan efek hover #FF0000.
 */
public class KartuGame extends JPanel {
    private final GameProfile game;
    private boolean hovered;

    public KartuGame(GameProfile game, int jumlahTurnamenAktif, Consumer<GameProfile> onClick) {
        super(new BorderLayout(0, 10));
        this.game = game;
        setOpaque(false);
        setBorder(Tema.padding(18, 20, 18, 20));
        setPreferredSize(new Dimension(300, 196));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel atas = new JPanel(new BorderLayout(10, 0));
        atas.setOpaque(false);
        atas.add(new BadgeKodeGame(game.getKodeGame()), BorderLayout.WEST);

        JPanel badgeKanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        badgeKanan.setOpaque(false);
        badgeKanan.add(new Lencana(game.getBadgeMode(), Lencana.Jenis.LOLOS));
        atas.add(badgeKanan, BorderLayout.EAST);

        JPanel tengah = new JPanel();
        tengah.setLayout(new BoxLayout(tengah, BoxLayout.Y_AXIS));
        tengah.setOpaque(false);
        JLabel lblNama = Tema.label(game.getNamaGame(), Font.BOLD, 19f);
        lblNama.setAlignmentX(LEFT_ALIGNMENT);
        JLabel lblRoster = Tema.redup("Roster: " + game.deskripsiRoster(), Font.PLAIN, 12f);
        lblRoster.setAlignmentX(LEFT_ALIGNMENT);
        TeksBungkus lblDesc = new TeksBungkus(game.getDeskripsi(), 12f, Tema.TEKS_GUGUR, 320);
        lblDesc.setAlignmentX(LEFT_ALIGNMENT);
        tengah.add(lblNama);
        tengah.add(Box.createVerticalStrut(4));
        tengah.add(lblRoster);
        tengah.add(Box.createVerticalStrut(6));
        tengah.add(lblDesc);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);
        JLabel lblStat = Tema.label(
                game.getDaftarSistem().size() + " Sistem  •  " + jumlahTurnamenAktif + " Turnamen Aktif",
                Font.BOLD, 12f);
        lblStat.setForeground(Tema.TEKS_REDUP);
        JLabel lblMasuk = Tema.label("Jelajahi →", Font.BOLD, 12f);
        lblMasuk.setForeground(Tema.MERAH);
        bawah.add(lblStat, BorderLayout.WEST);
        bawah.add(lblMasuk, BorderLayout.EAST);

        add(atas, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (onClick != null) {
                    onClick.accept(game);
                }
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.enableAA(g);
        int w = getWidth();
        int h = getHeight();
        g.setPaint(Tema.gradienKartu(w, h));
        g.fillRoundRect(0, 0, w, h, 14, 14);
        if (hovered) {
            g.setColor(Tema.KARTU_HOVER);
            g.fillRoundRect(0, 0, w, h, 14, 14);
        }
        g.setColor(hovered ? Tema.MERAH : Tema.BORDER_NORMAL);
        g.setStroke(new BasicStroke(hovered ? 1.8f : 1f));
        g.drawRoundRect(1, 1, w - 3, h - 3, 14, 14);
        g.dispose();
        super.paintComponent(g0);
    }

    private static final class BadgeKodeGame extends JComponent {
        private final String kode;

        BadgeKodeGame(String kode) {
            this.kode = kode == null ? "GAME" : kode;
            setOpaque(false);
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(72, 30);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.enableAA(g);
            int w = getWidth();
            int h = getHeight();
            g.setColor(Tema.CRIMSON);
            g.fillRoundRect(0, 0, w, h, 8, 8);
            g.setColor(Tema.MERAH);
            g.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);
            g.setFont(Tema.fontKode(12f));
            FontMetrics fm = g.getFontMetrics();
            g.setColor(Tema.TEKS);
            g.drawString(kode, (w - fm.stringWidth(kode)) / 2, (h + fm.getAscent() - fm.getDescent()) / 2);
            g.dispose();
        }
    }
}

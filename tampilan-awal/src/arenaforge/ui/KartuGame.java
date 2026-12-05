package arenaforge.ui;

import arenaforge.Tema;
import arenaforge.model.GameProfile;
import arenaforge.model.GameRole;
import arenaforge.ui.icons.GameIcons;
import arenaforge.ui.icons.NavIcons;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Kartu Game premium untuk Game Hub Grid 3x2:
 * Emblem vektor besar GameIcons + radial glow sudut, daftar role chip tipis,
 * jumlah sistem & turnamen aktif dalam pill mini, serta elevasi hover 60 FPS.
 */
public class KartuGame extends JPanel {
    private final GameProfile game;
    private float hoverAlpha = 0f;
    private Timer hoverTimer;

    public KartuGame(GameProfile game, int jumlahTurnamenAktif, Consumer<GameProfile> onClick) {
        super(new BorderLayout(0, 12));
        this.game = game;
        setOpaque(false);
        setBorder(Tema.padding(18, 20, 16, 20));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel atas = new JPanel(new BorderLayout(10, 0));
        atas.setOpaque(false);

        JPanel identLeft = new JPanel(new BorderLayout(10, 0));
        identLeft.setOpaque(false);
        identLeft.add(GameIcons.badge(game.getKodeGame(), 44), BorderLayout.WEST);

        JPanel titleStack = new JPanel();
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
        titleStack.setOpaque(false);
        EllipsisLabel lblKode = EllipsisLabel.micro(game.getKodeGame());
        lblKode.setAlignmentX(LEFT_ALIGNMENT);
        EllipsisLabel lblNama = EllipsisLabel.bold(game.getNamaGame(), 16.5f);
        lblNama.setAlignmentX(LEFT_ALIGNMENT);
        titleStack.add(lblKode);
        titleStack.add(Box.createVerticalStrut(2));
        titleStack.add(lblNama);
        identLeft.add(titleStack, BorderLayout.CENTER);

        JPanel badgeKanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 2));
        badgeKanan.setOpaque(false);
        badgeKanan.add(new Lencana(game.getBadgeMode(), Lencana.Jenis.LOLOS));
        atas.add(identLeft, BorderLayout.CENTER);
        atas.add(badgeKanan, BorderLayout.EAST);

        JPanel tengah = new JPanel();
        tengah.setLayout(new BoxLayout(tengah, BoxLayout.Y_AXIS));
        tengah.setOpaque(false);

        EllipsisLabel lblRoster = EllipsisLabel.plain("Roster Default: " + game.deskripsiRoster(), 12f, Tema.TEKS_REDUP);
        lblRoster.setAlignmentX(LEFT_ALIGNMENT);
        TeksBungkus lblDesc = new TeksBungkus(game.getDeskripsi(), 12f, Tema.TEKS_GUGUR, 360);
        lblDesc.setAlignmentX(LEFT_ALIGNMENT);

        JPanel rolesRow = WrapLayout.panel(FlowLayout.LEFT, 5, 4);
        rolesRow.setAlignmentX(LEFT_ALIGNMENT);
        int shown = 0;
        for (GameRole r : game.getDaftarRole()) {
            if (shown >= 3) {
                int sisa = game.getDaftarRole().size() - 3;
                rolesRow.add(new Lencana("+" + sisa + " Role", Lencana.Jenis.MENUNGGU));
                break;
            }
            rolesRow.add(new Lencana(r.getNamaRole(), Lencana.Jenis.GRUP));
            shown++;
        }

        tengah.add(lblRoster);
        tengah.add(Box.createVerticalStrut(5));
        tengah.add(lblDesc);
        tengah.add(Box.createVerticalStrut(6));
        tengah.add(rolesRow);

        JPanel statPills = WrapLayout.panel(FlowLayout.LEFT, 6, 4);
        statPills.add(new Lencana(game.getDaftarSistem().size() + " Sistem", Lencana.Jenis.MENUNGGU,
                NavIcons.sliders(11, Tema.TEKS_REDUP)));
        statPills.add(new Lencana(jumlahTurnamenAktif + " Aktif",
                jumlahTurnamenAktif > 0 ? Lencana.Jenis.AKTIF_UTAMA : Lencana.Jenis.GUGUR));

        JLabel lblMasuk = Tema.label("Jelajahi", Font.BOLD, 12.5f);
        lblMasuk.setForeground(Tema.MERAH);
        lblMasuk.setIcon(NavIcons.arrowRight(14, Tema.MERAH));
        lblMasuk.setHorizontalTextPosition(javax.swing.SwingConstants.LEFT);
        lblMasuk.setIconTextGap(6);

        ResponsiveHeaderPanel bawah = new ResponsiveHeaderPanel(statPills, lblMasuk, 8, 4, 150);

        add(atas, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                animateHover(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                animateHover(false);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (onClick != null) {
                    onClick.accept(game);
                }
            }
        });
    }

    private void animateHover(boolean enter) {
        float target = enter ? 1f : 0f;
        if (!isShowing()) {
            hoverAlpha = target;
            repaint();
            return;
        }
        if (hoverTimer != null && hoverTimer.isRunning()) {
            hoverTimer.stop();
        }
        hoverTimer = new Timer(16, e -> {
            if (!isDisplayable() || !isShowing()) {
                hoverAlpha = target;
                ((Timer) e.getSource()).stop();
                return;
            }
            hoverAlpha += (target - hoverAlpha) * 0.25f;
            if (Math.abs(target - hoverAlpha) < 0.03f) {
                hoverAlpha = target;
                ((Timer) e.getSource()).stop();
            }
            repaint();
        });
        hoverTimer.start();
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(Math.max(280, d.width), Math.max(220, d.height));
    }

    @Override
    public void removeNotify() {
        if (hoverTimer != null) {
            hoverTimer.stop();
        }
        super.removeNotify();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        try {
            Tema.enableAA(g);
            int w = getWidth();
            int h = getHeight();
            int arc = 14;

            if (hoverAlpha > 0.04f) {
                g.setColor(Tema.alpha(Tema.MERAH, 0.10f * hoverAlpha));
                g.fillRoundRect(0, 0, w, h, arc + 2, arc + 2);
            }

            Color cardFill = Tema.lerp(Tema.SURFACE_1, Tema.SURFACE_2, hoverAlpha);
            g.setColor(cardFill);
            g.fillRoundRect(1, 1, w - 2, h - 2, arc, arc);

            // Ambient radial glow lembut di sudut kiri atas
            if (w > 20 && h > 20) {
                RadialGradientPaint glow = new RadialGradientPaint(
                        new Point2D.Float(36f, 36f),
                        Math.max(80f, w * 0.45f),
                        new float[] {0f, 1f},
                        new Color[] {Tema.alpha(Tema.CRIMSON, 0.14f + 0.10f * hoverAlpha), Tema.alpha(Tema.HITAM, 0f)});
                g.setPaint(glow);
                g.fillRoundRect(1, 1, w - 2, h - 2, arc, arc);
            }

            g.setColor(Tema.TOP_SHEEN);
            g.drawLine(12, 2, Math.max(12, w - 13), 2);

            g.setColor(Tema.lerp(Tema.BORDER_HALUS, Tema.MERAH, hoverAlpha * 0.85f));
            g.setStroke(new BasicStroke(hoverAlpha > 0.35f ? 1.4f : 1f));
            g.drawRoundRect(1, 1, w - 3, h - 3, arc, arc);
        } finally {
            g.dispose();
        }
    }
}

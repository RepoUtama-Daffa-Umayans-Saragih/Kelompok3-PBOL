package arenaforge.user;

import arenaforge.Tema;
import arenaforge.service.TournamentService.UserBannerInfo;
import arenaforge.ui.EllipsisLabel;
import arenaforge.ui.Lencana;
import arenaforge.ui.ResponsiveHeaderPanel;
import arenaforge.ui.TeksBungkus;
import arenaforge.ui.WrapLayout;
import arenaforge.ui.icons.NavIcons;
import arenaforge.ui.icons.StatusIcons;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Banner Status Tim User di bagian atas Ruang Turnamen:
 * Gradien miring #700000 -> SURFACE_1, strip aksen #FF0000 4px di kiri, live badge, dan jadwal laga berikutnya.
 */
public class BannerStatusTim extends JPanel {

    public BannerStatusTim(UserBannerInfo info) {
        super(new BorderLayout());
        setOpaque(false);
        setBorder(Tema.padding(14, 20, 14, 20));

        JPanel kiri = new JPanel();
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        kiri.setOpaque(false);

        JPanel barisAtas = WrapLayout.panel(FlowLayout.LEFT, 8, 4);
        barisAtas.setAlignmentX(LEFT_ALIGNMENT);
        JLabel dot = new JLabel(StatusIcons.liveDot(9));
        StatusIcons.attachPulse(dot);
        barisAtas.add(dot);
        barisAtas.add(new Lencana("TIM ANDA", Lencana.Jenis.AKTIF_UTAMA));
        barisAtas.add(Lencana.dariStatus(info.statusLabel()));

        EllipsisLabel lblNama = EllipsisLabel.bold(info.namaPeserta(), 18f);
        lblNama.setAlignmentX(LEFT_ALIGNMENT);
        TeksBungkus lblDetail = new TeksBungkus(info.detailPosisi(), 12.5f, Tema.TEKS_REDUP, 480);
        lblDetail.setAlignmentX(LEFT_ALIGNMENT);

        kiri.add(barisAtas);
        kiri.add(Box.createVerticalStrut(6));
        kiri.add(lblNama);
        kiri.add(Box.createVerticalStrut(2));
        kiri.add(lblDetail);

        JPanel kanan = new JPanel();
        kanan.setLayout(new BoxLayout(kanan, BoxLayout.Y_AXIS));
        kanan.setOpaque(false);
        EllipsisLabel lblJudulNext = EllipsisLabel.micro("LAGA BERIKUTNYA");
        lblJudulNext.setAlignmentX(LEFT_ALIGNMENT);
        EllipsisLabel lblLaga = EllipsisLabel.bold(info.lagaBerikutnya(), 14f);
        lblLaga.setAlignmentX(LEFT_ALIGNMENT);
        EllipsisLabel lblJadwal = EllipsisLabel.plain("Jadwal: " + info.jadwalBerikutnya(), 12f, Tema.TEKS_REDUP);
        lblJadwal.setIcon(NavIcons.calendar(12, Tema.TEKS_REDUP));
        lblJadwal.setIconTextGap(6);
        lblJadwal.setAlignmentX(LEFT_ALIGNMENT);

        kanan.add(lblJudulNext);
        kanan.add(Box.createVerticalStrut(4));
        kanan.add(lblLaga);
        kanan.add(Box.createVerticalStrut(3));
        kanan.add(lblJadwal);

        add(new ResponsiveHeaderPanel(kiri, kanan, 16, 8, 280), BorderLayout.CENTER);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        try {
            Tema.enableAA(g);
            int w = getWidth();
            int h = getHeight();
            g.setPaint(new GradientPaint(0, 0, Tema.alpha(Tema.MARUN, 0.72f), w, h, Tema.SURFACE_1));
            g.fillRoundRect(0, 0, w, h, 12, 12);
            g.setColor(Tema.MERAH);
            g.setStroke(new BasicStroke(1.4f));
            g.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);
            g.fillRoundRect(0, 6, 4, Math.max(10, h - 12), 2, 2);
        } finally {
            g.dispose();
        }
    }
}
package arenaforge.user;

import arenaforge.Tema;
import arenaforge.service.TournamentService.UserBannerInfo;
import arenaforge.ui.Lencana;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Banner Status Tim User di bagian atas Ruang Turnamen:
 * Gradien miring #700000 -> #000000, strip aksen #FF0000 4px di kiri, status badge, dan jadwal laga berikutnya.
 */
public class BannerStatusTim extends JPanel {

    public BannerStatusTim(UserBannerInfo info) {
        super(new BorderLayout(16, 0));
        setOpaque(false);
        setBorder(Tema.padding(14, 20, 14, 20));

        JPanel kiri = new JPanel();
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        kiri.setOpaque(false);

        JPanel barisAtas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barisAtas.setOpaque(false);
        barisAtas.setAlignmentX(LEFT_ALIGNMENT);
        barisAtas.add(new Lencana("TIM ANDA", Lencana.Jenis.AKTIF_UTAMA));
        barisAtas.add(Lencana.dariStatus(info.statusLabel()));

        JLabel lblNama = Tema.label(info.namaPeserta(), Font.BOLD, 18f);
        lblNama.setAlignmentX(LEFT_ALIGNMENT);
        JLabel lblDetail = Tema.redup(info.detailPosisi(), Font.PLAIN, 12.5f);
        lblDetail.setAlignmentX(LEFT_ALIGNMENT);

        kiri.add(barisAtas);
        kiri.add(Box.createVerticalStrut(6));
        kiri.add(lblNama);
        kiri.add(Box.createVerticalStrut(2));
        kiri.add(lblDetail);

        JPanel kanan = new JPanel();
        kanan.setLayout(new BoxLayout(kanan, BoxLayout.Y_AXIS));
        kanan.setOpaque(false);
        JLabel lblJudulNext = Tema.label("LAGA BERIKUTNYA", Font.BOLD, 11f);
        lblJudulNext.setForeground(Tema.MERAH);
        lblJudulNext.setAlignmentX(RIGHT_ALIGNMENT);
        JLabel lblLaga = Tema.label(info.lagaBerikutnya(), Font.BOLD, 14f);
        lblLaga.setAlignmentX(RIGHT_ALIGNMENT);
        JLabel lblJadwal = Tema.redup("Jadwal: " + info.jadwalBerikutnya(), Font.PLAIN, 12f);
        lblJadwal.setAlignmentX(RIGHT_ALIGNMENT);

        kanan.add(lblJudulNext);
        kanan.add(Box.createVerticalStrut(4));
        kanan.add(lblLaga);
        kanan.add(Box.createVerticalStrut(2));
        kanan.add(lblJadwal);

        add(kiri, BorderLayout.CENTER);
        add(kanan, BorderLayout.EAST);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.enableAA(g);
        int w = getWidth();
        int h = getHeight();
        g.setPaint(Tema.gradienBanner(w, h));
        g.fillRoundRect(0, 0, w, h, 12, 12);
        g.setColor(Tema.MERAH);
        g.setStroke(new BasicStroke(1.5f));
        g.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);
        g.fillRoundRect(0, 6, 4, Math.max(10, h - 12), 2, 2);
        g.dispose();
        super.paintComponent(g0);
    }
}

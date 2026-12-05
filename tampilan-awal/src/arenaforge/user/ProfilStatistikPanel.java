package arenaforge.user;

import arenaforge.SessionContext;
import arenaforge.Tema;
import arenaforge.dao.TeamDAO;
import arenaforge.dao.TurnamenDAO;
import arenaforge.dao.UserDAO;
import arenaforge.halaman.Kerangka;
import arenaforge.model.UserAccount;
import arenaforge.ui.DbTask;
import arenaforge.ui.EllipsisLabel;
import arenaforge.ui.Kartu;
import arenaforge.ui.Lencana;
import arenaforge.ui.ProgressBarMerah;
import arenaforge.ui.ResponsiveGridPanel;
import arenaforge.ui.WrapLayout;
import arenaforge.ui.icons.NavIcons;
import arenaforge.ui.icons.StatusIcons;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.util.List;
import java.util.Locale;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Menu 4 Portal User: "Profil & Statistik" dari MariaDB dengan avatar vektor & win-rate progress bar. */
public class ProfilStatistikPanel extends JPanel {
    private final JLabel lblElo = Tema.labelKpi("0");
    private final JLabel lblTurnamen = Tema.labelKpi("0");
    private final JLabel lblTim = Tema.labelKpi("0");
    private final JLabel lblMenang = Tema.labelKpi("0");
    private final EllipsisLabel lblRekor = EllipsisLabel.plain("Memuat rekor pertandingan...", 14f, Tema.TEKS_REDUP);
    private final JLabel lblWinRate = Tema.label("0% Win Rate", Font.BOLD, 12f);
    private final ProgressBarMerah progWinRate = new ProgressBarMerah(0, 100).tinggi(7);
    private final JPanel infoBox = new JPanel();

    private record StatData(int elo, int jmlTurnamen, int jmlTim, int menang, int seri, int kalah) {
    }

    public ProfilStatistikPanel() {
        this(true);
    }

    public ProfilStatistikPanel(boolean autoLoad) {
        super(new BorderLayout(0, 20));
        setBackground(Tema.HITAM);
        setBorder(Tema.padding(20, 22, 18, 22));

        UserAccount u = SessionContext.getCurrentUser();
        add(Kerangka.kepala("Profil & Statistik Player",
                "Ringkasan performa bertanding Anda di seluruh cabang game ArenaForge.", null), BorderLayout.NORTH);

        ResponsiveGridPanel kpi = new ResponsiveGridPanel(170, 4, 14, 14);
        kpi.add(kpiCard("RATING ELO", lblElo, "Peringkat kompetitif", StatusIcons.bolt(16, Tema.MERAH)));
        kpi.add(kpiCard("TURNAMEN DIIKUTI", lblTurnamen, "Total keikutsertaan", NavIcons.trophy(16, Tema.MERAH)));
        kpi.add(kpiCard("TIM TERGABUNG", lblTim, "Sebagai kapten / anggota", NavIcons.users(16, Tema.MERAH)));
        kpi.add(kpiCard("TOTAL MENANG", lblMenang, "Menang / Booyah / #1", StatusIcons.crown(16, Tema.MERAH)));

        infoBox.setLayout(new BorderLayout(20, 0));
        infoBox.setOpaque(false);
        if (u != null) {
            infoBox.add(new AvatarBesar(u.getNamaLengkap(), 64), BorderLayout.WEST);

            JPanel mid = new JPanel();
            mid.setLayout(new BoxLayout(mid, BoxLayout.Y_AXIS));
            mid.setOpaque(false);

            JPanel badges = WrapLayout.panel(FlowLayout.LEFT, 8, 4);
            badges.setAlignmentX(LEFT_ALIGNMENT);
            badges.add(new Lencana("@" + u.getUsername(), Lencana.Jenis.AKTIF_UTAMA));
            badges.add(new Lencana(u.getRoleAkun().name(), Lencana.Jenis.LOLOS));

            EllipsisLabel lblNama = EllipsisLabel.bold(u.getNamaLengkap(), 21f);
            lblNama.setAlignmentX(LEFT_ALIGNMENT);

            lblRekor.setAlignmentX(LEFT_ALIGNMENT);

            JPanel wrRow = new JPanel(new BorderLayout(12, 0));
            wrRow.setOpaque(false);
            wrRow.setAlignmentX(LEFT_ALIGNMENT);
            wrRow.setMaximumSize(new Dimension(420, 22));
            lblWinRate.setForeground(Tema.MERAH);
            progWinRate.setPreferredSize(new Dimension(240, 8));
            wrRow.add(progWinRate, BorderLayout.CENTER);
            wrRow.add(lblWinRate, BorderLayout.EAST);

            mid.add(badges);
            mid.add(Box.createVerticalStrut(10));
            mid.add(lblNama);
            mid.add(Box.createVerticalStrut(6));
            mid.add(lblRekor);
            mid.add(Box.createVerticalStrut(10));
            mid.add(wrRow);

            infoBox.add(mid, BorderLayout.CENTER);
        }

        JPanel tengah = new JPanel(new BorderLayout(0, 18));
        tengah.setOpaque(false);
        tengah.add(kpi, BorderLayout.NORTH);
        JPanel cardWrap = new JPanel(new BorderLayout());
        cardWrap.setOpaque(false);
        cardWrap.add(Kerangka.kartu("Identitas & Rekor Pertandingan", infoBox), BorderLayout.NORTH);
        tengah.add(cardWrap, BorderLayout.CENTER);
        add(tengah, BorderLayout.CENTER);

        if (autoLoad) {
            muatStatistik();
        }
    }

    public final void setStatistikUji(int elo, int jmlTurnamen, int jmlTim, int menang, int seri, int kalah) {
        terapkanStatistik(new StatData(elo, jmlTurnamen, jmlTim, menang, seri, kalah));
    }

    public final void muatStatistik() {
        UserAccount u = SessionContext.getCurrentUser();
        if (u == null) {
            return;
        }
        DbTask.run(this, () -> {
            UserAccount fresh = new UserDAO().findById(u.getId());
            int turnCount = new TurnamenDAO().findByUserId(u.getId()).size();
            int teamCount = new TeamDAO().findByUserId(u.getId()).size();
            List<String> stats = new UserDAO().findUserMatchStats(u.getId());
            int m = 0, s = 0, k = 0;
            for (String item : stats) {
                String[] parts = item.split(":");
                int val = Integer.parseInt(parts[1]);
                switch (parts[0]) {
                    case "MENANG" -> m = val;
                    case "SERI" -> s = val;
                    case "KALAH" -> k = val;
                }
            }
            return new StatData(fresh != null ? fresh.getEloRating() : u.getEloRating(), turnCount, teamCount, m, s, k);
        }, this::terapkanStatistik);
    }

    private void terapkanStatistik(StatData d) {
        lblElo.setText(String.valueOf(d.elo()));
        lblTurnamen.setText(String.valueOf(d.jmlTurnamen()));
        lblTim.setText(String.valueOf(d.jmlTim()));
        lblMenang.setText(String.valueOf(d.menang()));
        lblRekor.setText(
                "Rekor Match Tercatat: " + d.menang() + " Menang  •  " + d.seri() + " Seri  •  " + d.kalah() + " Kalah");
        int total = d.menang() + d.seri() + d.kalah();
        int pct = total > 0 ? Math.round((d.menang() * 100f) / total) : 0;
        progWinRate.setProgress(pct, 100);
        lblWinRate.setText(pct + "% Win Rate (" + total + " match)");
    }

    private Kartu kpiCard(String title, JLabel val, String sub, Icon icon) {
        Kartu k = new Kartu(new BorderLayout(0, 8))
                .warna(Tema.SURFACE_1, Tema.BORDER_HALUS)
                .lengkung(12)
                .interaktif(true);
        k.setBorder(Tema.padding(16, 18, 16, 18));

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        EllipsisLabel t = EllipsisLabel.micro(title);

        Kartu iconBox = new Kartu(new GridBagLayout())
                .warna(Tema.alpha(Tema.MARUN, 0.35f), Tema.BORDER_AKTIF)
                .lengkung(8);
        iconBox.setPreferredSize(new Dimension(32, 32));
        iconBox.add(new JLabel(icon));

        top.add(t, BorderLayout.CENTER);
        top.add(iconBox, BorderLayout.EAST);

        k.add(top, BorderLayout.NORTH);
        k.add(val, BorderLayout.CENTER);
        k.add(EllipsisLabel.plain(sub, 11.5f, Tema.TEKS_REDUP), BorderLayout.SOUTH);
        return k;
    }

    private static final class AvatarBesar extends JComponent {
        private final String inisial;
        private final int size;

        AvatarBesar(String nama, int size) {
            this.size = size;
            String trim = nama == null ? "PL" : nama.trim();
            String[] parts = trim.split("\\s+");
            if (parts.length >= 2) {
                this.inisial = (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase(Locale.ROOT);
            } else {
                this.inisial = trim.substring(0, Math.min(2, trim.length())).toUpperCase(Locale.ROOT);
            }
            setPreferredSize(new Dimension(size, size));
            setMinimumSize(new Dimension(size, size));
            setMaximumSize(new Dimension(size, size));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.enableAA(g);
            g.setColor(Tema.alpha(Tema.MERAH, 0.16f));
            g.fillOval(0, 0, size - 1, size - 1);
            g.setColor(Tema.MARUN);
            g.fillOval(4, 4, size - 9, size - 9);
            g.setColor(Tema.MERAH);
            g.drawOval(4, 4, size - 9, size - 9);
            g.setFont(Tema.font(Font.BOLD, size * 0.34f));
            g.setColor(Tema.TEKS);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(inisial, (size - fm.stringWidth(inisial)) / 2,
                    (size + fm.getAscent() - fm.getDescent()) / 2);
            g.dispose();
        }
    }
}
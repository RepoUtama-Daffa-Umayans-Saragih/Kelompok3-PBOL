package arenaforge.user;

import arenaforge.SessionContext;
import arenaforge.Tema;
import arenaforge.dao.TeamDAO;
import arenaforge.dao.TurnamenDAO;
import arenaforge.dao.UserDAO;
import arenaforge.halaman.Kerangka;
import arenaforge.model.UserAccount;
import arenaforge.ui.DbTask;
import arenaforge.ui.Kartu;
import arenaforge.ui.Lencana;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Menu 4 Portal User: "Profil & Statistik" dari MariaDB. */
public class ProfilStatistikPanel extends JPanel {
    private final JLabel lblElo = Tema.label("0", Font.BOLD, 28f);
    private final JLabel lblTurnamen = Tema.label("0", Font.BOLD, 28f);
    private final JLabel lblTim = Tema.label("0", Font.BOLD, 28f);
    private final JLabel lblMenang = Tema.label("0", Font.BOLD, 28f);
    private final JLabel lblRekor = Tema.redup("Memuat rekor pertandingan...", Font.PLAIN, 14f);
    private final JPanel infoBox = new JPanel();

    private record StatData(int elo, int jmlTurnamen, int jmlTim, int menang, int seri, int kalah) {
    }

    public ProfilStatistikPanel() {
        super(new BorderLayout(0, 18));
        setBackground(Tema.HITAM);
        setBorder(Tema.padding(22, 26, 22, 26));

        UserAccount u = SessionContext.getCurrentUser();
        add(Kerangka.kepala("Profil & Statistik Player",
                "Ringkasan performa bertanding Anda di seluruh cabang game ArenaForge.", null), BorderLayout.NORTH);

        JPanel kpi = new JPanel(new GridLayout(1, 4, 14, 0));
        kpi.setOpaque(false);
        kpi.add(kpiCard("RATING ELO", lblElo, "Peringkat kompetitif"));
        kpi.add(kpiCard("TURNAMEN DIIKUTI", lblTurnamen, "Total keikutsertaan"));
        kpi.add(kpiCard("TIM TERGABUNG", lblTim, "Sebagai kapten / anggota"));
        kpi.add(kpiCard("TOTAL MENANG", lblMenang, "Menang / Booyah / #1"));

        infoBox.setLayout(new BoxLayout(infoBox, BoxLayout.Y_AXIS));
        infoBox.setOpaque(false);
        if (u != null) {
            JPanel badges = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            badges.setOpaque(false);
            badges.setAlignmentX(LEFT_ALIGNMENT);
            badges.add(new Lencana("@" + u.getUsername(), Lencana.Jenis.AKTIF_UTAMA));
            badges.add(new Lencana(u.getRoleAkun().name(), Lencana.Jenis.LOLOS));
            infoBox.add(badges);
            infoBox.add(Box.createVerticalStrut(10));
            JLabel lblNama = Tema.label(u.getNamaLengkap(), Font.BOLD, 20f);
            lblNama.setAlignmentX(LEFT_ALIGNMENT);
            infoBox.add(lblNama);
        }
        lblRekor.setAlignmentX(LEFT_ALIGNMENT);
        infoBox.add(Box.createVerticalStrut(6));
        infoBox.add(lblRekor);

        JPanel tengah = new JPanel(new BorderLayout(0, 18));
        tengah.setOpaque(false);
        tengah.add(kpi, BorderLayout.NORTH);
        tengah.add(Kerangka.kartu("Identitas & Rekor Pertandingan", infoBox), BorderLayout.CENTER);
        add(tengah, BorderLayout.CENTER);

        muatStatistik();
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
        }, d -> {
            lblElo.setText(String.valueOf(d.elo()));
            lblTurnamen.setText(String.valueOf(d.jmlTurnamen()));
            lblTim.setText(String.valueOf(d.jmlTim()));
            lblMenang.setText(String.valueOf(d.menang()));
            lblRekor.setText(
                    "Rekor Match Tercatat: " + d.menang() + " Menang  •  " + d.seri() + " Seri  •  " + d.kalah() + " Kalah");
        });
    }

    private Kartu kpiCard(String title, JLabel val, String sub) {
        Kartu k = new Kartu(new BorderLayout(0, 4));
        k.setBorder(Tema.padding(14, 16, 14, 16));
        JLabel t = Tema.label(title, Font.BOLD, 11f);
        t.setForeground(Tema.MERAH);
        k.add(t, BorderLayout.NORTH);
        k.add(val, BorderLayout.CENTER);
        k.add(Tema.redup(sub, Font.PLAIN, 11.5f), BorderLayout.SOUTH);
        return k;
    }
}

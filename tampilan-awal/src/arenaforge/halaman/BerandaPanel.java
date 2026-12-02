package arenaforge.halaman;

import arenaforge.SessionContext;
import arenaforge.Tema;
import arenaforge.dao.GameDAO;
import arenaforge.dao.TeamDAO;
import arenaforge.dao.TurnamenDAO;
import arenaforge.model.GameProfile;
import arenaforge.model.StatusTurnamen;
import arenaforge.model.Turnamen;
import arenaforge.ui.DbTask;
import arenaforge.ui.Kartu;
import arenaforge.ui.Lencana;
import arenaforge.ui.Tombol;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/**
 * Halaman Beranda Panitia/Penonton: 4 kartu KPI MariaDB & pintasan cepat menuju Game Hub / Turnamen Aktif.
 */
public class BerandaPanel extends JPanel {
    private final JLabel lblGame = Tema.label("0", Font.BOLD, 28f);
    private final JLabel lblSistem = Tema.label("0", Font.BOLD, 28f);
    private final JLabel lblTurnamen = Tema.label("0", Font.BOLD, 28f);
    private final JLabel lblTim = Tema.label("0", Font.BOLD, 28f);
    private final JPanel listTurnamenBox = new JPanel();
    private final Consumer<Turnamen> onOpenTurnamen;
    private final Runnable onGoGameHub;

    private record SummaryData(int jmlGame, int jmlSistem, int jmlTurnamenAktif, int jmlTim, List<Turnamen> turnamenList) {
    }

    public BerandaPanel(Runnable onGoGameHub, Consumer<Turnamen> onOpenTurnamen) {
        super(new BorderLayout(0, 18));
        this.onGoGameHub = onGoGameHub;
        this.onOpenTurnamen = onOpenTurnamen;
        setBackground(Tema.HITAM);
        setBorder(Tema.padding(22, 26, 22, 26));

        Tombol btnMulai = new Tombol("Jelajahi Game & Sistem →", Tombol.Jenis.UTAMA);
        btnMulai.addActionListener(e -> {
            if (this.onGoGameHub != null) {
                this.onGoGameHub.run();
            }
        });
        String role = SessionContext.isPanitia() ? "Panitia" : "Penonton";
        add(Kerangka.kepala("Beranda ArenaForge (" + role + ")",
                "Single Source of Truth terhubung ke MariaDB. Semua perubahan langsung sinkron ke Portal User.",
                btnMulai), BorderLayout.NORTH);

        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.add(kpiCard("CABANG GAME", lblGame, "Game aktif dengan role resmi"));
        kpiGrid.add(kpiCard("SISTEM TURNAMEN", lblSistem, "Blueprint bawaan & buatan admin"));
        kpiGrid.add(kpiCard("TURNAMEN AKTIF", lblTurnamen, "Pendaftaran & sedang berlangsung"));
        kpiGrid.add(kpiCard("TIM TERDAFTAR", lblTim, "Tim dengan roster terstruktur"));

        listTurnamenBox.setLayout(new BoxLayout(listTurnamenBox, BoxLayout.Y_AXIS));
        listTurnamenBox.setOpaque(false);
        JScrollPane gulir = Tema.gulir(listTurnamenBox);

        JPanel tengah = new JPanel(new BorderLayout(0, 18));
        tengah.setOpaque(false);
        tengah.add(kpiGrid, BorderLayout.NORTH);
        tengah.add(Kerangka.kartu("Turnamen Terbaru di MariaDB", gulir), BorderLayout.CENTER);
        add(tengah, BorderLayout.CENTER);

        muatRingkasan();
    }

    public final void muatRingkasan() {
        DbTask.run(this, () -> {
            List<GameProfile> games = new GameDAO().findAllLengkap();
            int totalSis = games.stream().mapToInt(g -> g.getDaftarSistem().size()).sum();
            List<Turnamen> turns = new TurnamenDAO().findAll();
            int aktif = (int) turns.stream().filter(t -> t.getStatus() != StatusTurnamen.SELESAI).count();
            int jmlTim = new TeamDAO().findAll().size();
            return new SummaryData(games.size(), totalSis, aktif, jmlTim, turns);
        }, data -> {
            lblGame.setText(String.valueOf(data.jmlGame()));
            lblSistem.setText(String.valueOf(data.jmlSistem()));
            lblTurnamen.setText(String.valueOf(data.jmlTurnamenAktif()));
            lblTim.setText(String.valueOf(data.jmlTim()));

            listTurnamenBox.removeAll();
            for (Turnamen t : data.turnamenList()) {
                Kartu row = new Kartu(new BorderLayout(12, 0)).lengkung(10);
                row.setBorder(Tema.padding(12, 16, 12, 16));
                JPanel kiri = new JPanel(new BorderLayout(0, 3));
                kiri.setOpaque(false);
                kiri.add(Tema.label(t.getNamaTurnamen(), Font.BOLD, 14f), BorderLayout.NORTH);
                String gNama = t.getGameProfile() != null ? t.getGameProfile().getNamaGame() : "-";
                String sNama = t.getSistemTurnamen() != null ? t.getSistemTurnamen().getNamaSistem() : "-";
                kiri.add(Tema.redup(gNama + " • " + sNama + " • " + t.getDaftarPeserta().size() + "/" + t.getKuotaPeserta(),
                        Font.PLAIN, 12f), BorderLayout.SOUTH);

                JPanel kanan = new JPanel(new BorderLayout(10, 0));
                kanan.setOpaque(false);
                kanan.add(Lencana.dariStatus(t.getStatus().name()), BorderLayout.WEST);
                Tombol btnBuka = new Tombol("Buka Ruang →", Tombol.Jenis.KEDUA);
                btnBuka.addActionListener(e -> {
                    if (onOpenTurnamen != null) {
                        onOpenTurnamen.accept(t);
                    }
                });
                kanan.add(btnBuka, BorderLayout.EAST);

                row.add(kiri, BorderLayout.CENTER);
                row.add(kanan, BorderLayout.EAST);
                row.setAlignmentX(LEFT_ALIGNMENT);
                listTurnamenBox.add(row);
                listTurnamenBox.add(Box.createVerticalStrut(10));
            }
            listTurnamenBox.revalidate();
            listTurnamenBox.repaint();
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

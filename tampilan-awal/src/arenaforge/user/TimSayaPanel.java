package arenaforge.user;

import arenaforge.SessionContext;
import arenaforge.Tema;
import arenaforge.dao.GameDAO;
import arenaforge.dao.TeamDAO;
import arenaforge.dao.UserDAO;
import arenaforge.halaman.Kerangka;
import arenaforge.halaman.TimDanPlayerPanel;
import arenaforge.model.GameProfile;
import arenaforge.model.Team;
import arenaforge.model.TeamMember;
import arenaforge.model.UserAccount;
import arenaforge.ui.DaftarGelap;
import arenaforge.ui.DbTask;
import arenaforge.ui.Lencana;
import arenaforge.ui.Pesan;
import arenaforge.ui.TabelData;
import arenaforge.ui.ToastNotification;
import arenaforge.ui.Tombol;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

/** Menu 3 Portal User: "Tim & Roster Saya" — mengelola tim dan roster milik pemain di MariaDB. */
public class TimSayaPanel extends JPanel {
    private final DaftarGelap<Team> daftarTeam = new DaftarGelap<>(Team::getNamaTim,
            t -> t.getNamaGame() + " • " + t.getRoster().size() + " pemain");
    private final TabelData tabelRoster = new TabelData("Nickname", "Role", "Posisi")
            .lebarKolom(0, 200).lebarKolom(1, 160).lebarKolom(2, 120);
    private final JLabel lblNama = Tema.label("Pilih Tim Saya", Font.BOLD, 19f);
    private final JLabel lblInfo = Tema.redup("", Font.PLAIN, 12.5f);
    private final JPanel badges = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));

    private List<GameProfile> games = List.of();
    private List<UserAccount> players = List.of();

    private record Bundle(List<Team> myTeams, List<GameProfile> games, List<UserAccount> players) {
    }

    public TimSayaPanel() {
        super(new BorderLayout(0, 16));
        setBackground(Tema.HITAM);
        setBorder(Tema.padding(22, 26, 22, 26));

        Tombol btnBuat = new Tombol("+ Buat Tim Baru", Tombol.Jenis.UTAMA);
        btnBuat.addActionListener(e -> buatTim());
        add(Kerangka.kepala("Tim & Roster Saya",
                "Lengkapi pemain inti sesuai role resmi game sebelum mendaftar ke turnamen tim.",
                btnBuat), BorderLayout.NORTH);

        daftarTeam.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                tampilkanDetail(daftarTeam.getSelectedValue());
            }
        });
        JScrollPane gulirList = Tema.gulir(daftarTeam);
        gulirList.getViewport().setBackground(Tema.PERMUKAAN);
        gulirList.setPreferredSize(new Dimension(270, 0));

        badges.setOpaque(false);
        JPanel headDetail = new JPanel(new BorderLayout(0, 4));
        headDetail.setOpaque(false);
        headDetail.add(lblNama, BorderLayout.NORTH);
        headDetail.add(lblInfo, BorderLayout.CENTER);
        headDetail.add(badges, BorderLayout.SOUTH);

        JScrollPane gulirRoster = Tema.gulir(tabelRoster);
        gulirRoster.getViewport().setBackground(Tema.PERMUKAAN);

        Tombol btnTambah = new Tombol("+ Tambah Anggota", Tombol.Jenis.UTAMA);
        Tombol btnKeluarkan = new Tombol("Keluarkan", Tombol.Jenis.KEDUA);
        btnTambah.addActionListener(e -> tambahAnggota());
        btnKeluarkan.addActionListener(e -> keluarkanAnggota());

        JPanel kanan = new JPanel(new BorderLayout(0, 12));
        kanan.setOpaque(false);
        kanan.add(headDetail, BorderLayout.NORTH);
        kanan.add(gulirRoster, BorderLayout.CENTER);
        kanan.add(Kerangka.barisTombol(btnKeluarkan, btnTambah), BorderLayout.SOUTH);

        JPanel split = new JPanel(new BorderLayout(16, 0));
        split.setOpaque(false);
        split.add(Kerangka.kartu("Tim Saya", gulirList), BorderLayout.WEST);
        split.add(Kerangka.kartu("Roster Tim", kanan), BorderLayout.CENTER);
        add(split, BorderLayout.CENTER);

        muatData(0);
    }

    public final void muatData(int selectId) {
        UserAccount me = SessionContext.getCurrentUser();
        if (me == null) {
            return;
        }
        DbTask.run(this, () -> {
            List<Team> myTeams = new TeamDAO().findByUserId(me.getId());
            List<GameProfile> gm = new GameDAO().findAllLengkap();
            List<UserAccount> pl = new UserDAO().findAllPlayers();
            return new Bundle(myTeams, gm, pl);
        }, bundle -> {
            this.games = bundle.games();
            this.players = bundle.players();
            daftarTeam.modelIsi().clear();
            int sel = 0;
            for (int i = 0; i < bundle.myTeams().size(); i++) {
                Team t = bundle.myTeams().get(i);
                daftarTeam.modelIsi().addElement(t);
                if (t.getId() == selectId) {
                    sel = i;
                }
            }
            if (!bundle.myTeams().isEmpty()) {
                daftarTeam.setSelectedIndex(sel);
            } else {
                tampilkanDetail(null);
            }
        });
    }

    private void tampilkanDetail(Team t) {
        tabelRoster.kosongkan();
        badges.removeAll();
        if (t == null) {
            lblNama.setText("Belum Ada Tim");
            lblInfo.setText("Klik '+ Buat Tim Baru' untuk membentuk tim e-sports Anda.");
        } else {
            GameProfile gp = games.stream().filter(g -> g.getId() == t.getGameId()).findFirst().orElse(null);
            lblNama.setText(t.getNamaTim() + (t.getTagTim().isBlank() ? "" : " [" + t.getTagTim() + "]"));
            lblInfo.setText(t.getNamaGame() + " • Syarat: " + (gp != null ? gp.deskripsiRoster() : "-"));
            for (TeamMember m : t.getRoster()) {
                tabelRoster.tambah(m.getNicknameIngame(), m.getNamaRole(), m.isCadangan() ? "Cadangan" : "Inti");
            }
            boolean lengkap = t.isRosterLengkap(gp);
            badges.add(new Lencana(lengkap ? "ROSTER SIAP TURNAMEN" : "ROSTER BELUM LENGKAP",
                    lengkap ? Lencana.Jenis.LOLOS : Lencana.Jenis.MENUNGGU));
        }
        badges.revalidate();
        badges.repaint();
    }

    private void buatTim() {
        List<GameProfile> timGames = games.stream().filter(TimDanPlayerPanel::mendukungTim).toList();
        UserAccount me = SessionContext.getCurrentUser();
        List<UserAccount> kapList = me != null ? List.of(me) : players;
        new TimDanPlayerPanel.DialogBuatTim(SwingUtilities.getWindowAncestor(this), timGames, kapList, saved -> {
            ToastNotification.tampil(this, "Tim \"" + saved.getNamaTim() + "\" berhasil dibuat!");
            muatData(saved.getId());
        }).setVisible(true);
    }

    private void tambahAnggota() {
        Team t = daftarTeam.getSelectedValue();
        if (t == null) {
            return;
        }
        GameProfile gp = games.stream().filter(g -> g.getId() == t.getGameId()).findFirst().orElse(null);
        if (gp == null) {
            return;
        }
        int maks = TimDanPlayerPanel.kapasitasMaksimalTim(gp);
        if (t.getRoster().size() >= maks) {
            Pesan.peringatan(this, "Roster Penuh", "Kapasitas maksimal " + gp.getNamaGame() + " adalah " + maks + ".");
            return;
        }
        new TimDanPlayerPanel.DialogTambahAnggota(SwingUtilities.getWindowAncestor(this), t, gp, players,
                () -> muatData(t.getId())).setVisible(true);
    }

    private void keluarkanAnggota() {
        Team t = daftarTeam.getSelectedValue();
        int row = tabelRoster.getSelectedRow();
        if (t == null || row < 0 || row >= t.getRoster().size()) {
            return;
        }
        TeamMember m = t.getRoster().get(row);
        if (!Pesan.konfirmasi(this, "Keluarkan", "Keluarkan " + m.getNicknameIngame() + " dari tim?")) {
            return;
        }
        DbTask.run(this, () -> {
            new TeamDAO().removeMember(m.getId());
            return Boolean.TRUE;
        }, ok -> {
            ToastNotification.tampil(this, "Anggota dikeluarkan.");
            muatData(t.getId());
        });
    }
}

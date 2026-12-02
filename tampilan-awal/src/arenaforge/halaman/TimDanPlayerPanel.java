package arenaforge.halaman;

import arenaforge.SessionContext;
import arenaforge.Tema;
import arenaforge.dao.GameDAO;
import arenaforge.dao.TeamDAO;
import arenaforge.dao.UserDAO;
import arenaforge.model.GameProfile;
import arenaforge.model.GameRole;
import arenaforge.model.SistemTurnamen;
import arenaforge.model.Team;
import arenaforge.model.TeamMember;
import arenaforge.model.TipePeserta;
import arenaforge.model.UserAccount;
import arenaforge.ui.ComboGelap;
import arenaforge.ui.DaftarGelap;
import arenaforge.ui.DbTask;
import arenaforge.ui.FormDialog;
import arenaforge.ui.Formulir;
import arenaforge.ui.IkonPilihan;
import arenaforge.ui.Isian;
import arenaforge.ui.Lencana;
import arenaforge.ui.Pesan;
import arenaforge.ui.TabelData;
import arenaforge.ui.ToastNotification;
import arenaforge.ui.Tombol;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.util.List;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Halaman Data Tim & Player (Menu ke-4 Panitia):
 * Kelola tim, anggota roster + role resmi game, dan akun player yang tersimpan di MariaDB.
 */
public class TimDanPlayerPanel extends JPanel {
    private final DaftarGelap<Team> daftarTeam = new DaftarGelap<>(Team::getNamaTim,
            t -> t.getNamaGame() + " • " + t.getRoster().size() + " pemain");
    private final TabelData tabelRoster = new TabelData("Nickname", "Role", "Status", "User ID")
            .lebarKolom(0, 180).lebarKolom(1, 140).lebarKolom(2, 110);
    private final JLabel lblNama = Tema.label("Pilih Tim", Font.BOLD, 19f);
    private final JLabel lblInfo = Tema.redup("", Font.PLAIN, 12.5f);
    private final JPanel badgePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));

    private List<GameProfile> games = List.of();
    private List<UserAccount> players = List.of();

    private record TeamBundle(List<Team> teams, List<GameProfile> games, List<UserAccount> players) {
    }

    public TimDanPlayerPanel() {
        super(new BorderLayout(0, 16));
        setBackground(Tema.HITAM);
        setBorder(Tema.padding(22, 26, 22, 26));

        Tombol btnBuatTim = new Tombol("+ Buat Tim", Tombol.Jenis.UTAMA);
        btnBuatTim.addActionListener(e -> buatTim());
        Tombol btnHapusTim = new Tombol("Hapus Tim", Tombol.Jenis.KEDUA);
        btnHapusTim.addActionListener(e -> hapusTim());

        boolean panitia = SessionContext.isPanitia();
        btnBuatTim.setEnabled(panitia);
        btnHapusTim.setEnabled(panitia);

        add(Kerangka.kepala("Data Tim & Roster",
                "Kelola tim e-sports dan validasi kapasitas pemain inti/cadangan sesuai profil game.",
                Kerangka.barisTombol(btnHapusTim, btnBuatTim)), BorderLayout.NORTH);

        daftarTeam.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                tampilkanDetail(daftarTeam.getSelectedValue());
            }
        });
        JScrollPane gulirList = Tema.gulir(daftarTeam);
        gulirList.getViewport().setBackground(Tema.PERMUKAAN);
        gulirList.setPreferredSize(new Dimension(280, 0));

        badgePanel.setOpaque(false);
        JPanel headDetail = new JPanel(new BorderLayout(0, 4));
        headDetail.setOpaque(false);
        headDetail.add(lblNama, BorderLayout.NORTH);
        headDetail.add(lblInfo, BorderLayout.CENTER);
        headDetail.add(badgePanel, BorderLayout.SOUTH);

        JScrollPane gulirRoster = Tema.gulir(tabelRoster);
        gulirRoster.getViewport().setBackground(Tema.PERMUKAAN);

        Tombol btnTambahAnggota = new Tombol("+ Tambah Anggota", Tombol.Jenis.UTAMA);
        Tombol btnHapusAnggota = new Tombol("Keluarkan Anggota", Tombol.Jenis.KEDUA);
        btnTambahAnggota.setEnabled(panitia);
        btnHapusAnggota.setEnabled(panitia);
        btnTambahAnggota.addActionListener(e -> tambahAnggota());
        btnHapusAnggota.addActionListener(e -> keluarkanAnggota());

        JPanel kanan = new JPanel(new BorderLayout(0, 12));
        kanan.setOpaque(false);
        kanan.add(headDetail, BorderLayout.NORTH);
        kanan.add(gulirRoster, BorderLayout.CENTER);
        kanan.add(Kerangka.barisTombol(btnHapusAnggota, btnTambahAnggota), BorderLayout.SOUTH);

        JPanel split = new JPanel(new BorderLayout(16, 0));
        split.setOpaque(false);
        split.add(Kerangka.kartu("Daftar Tim", gulirList), BorderLayout.WEST);
        split.add(Kerangka.kartu("Detail Roster Tim", kanan), BorderLayout.CENTER);
        add(split, BorderLayout.CENTER);

        muatData(0);
    }

    private void muatData(int selectTeamId) {
        DbTask.run(this, () -> {
            List<Team> teams = new TeamDAO().findAll();
            List<GameProfile> gm = new GameDAO().findAllLengkap();
            List<UserAccount> pl = new UserDAO().findAllPlayers();
            return new TeamBundle(teams, gm, pl);
        }, bundle -> {
            this.games = bundle.games();
            this.players = bundle.players();
            daftarTeam.modelIsi().clear();
            int targetIdx = 0;
            for (int i = 0; i < bundle.teams().size(); i++) {
                Team t = bundle.teams().get(i);
                daftarTeam.modelIsi().addElement(t);
                if (t.getId() == selectTeamId) {
                    targetIdx = i;
                }
            }
            if (!bundle.teams().isEmpty()) {
                daftarTeam.setSelectedIndex(targetIdx);
            } else {
                tampilkanDetail(null);
            }
        });
    }

    private void tampilkanDetail(Team t) {
        tabelRoster.kosongkan();
        badgePanel.removeAll();
        if (t == null) {
            lblNama.setText("Belum Ada Tim Dipilih");
            lblInfo.setText("Pilih tim di daftar sebelah kiri atau buat tim baru.");
        } else {
            GameProfile gp = cariGame(t.getGameId());
            lblNama.setText(t.getNamaTim() + (t.getTagTim().isBlank() ? "" : " [" + t.getTagTim() + "]"));
            lblInfo.setText(t.getNamaGame() + "  •  Syarat: " + (gp != null ? gp.deskripsiRoster() : "-"));
            for (TeamMember m : t.getRoster()) {
                tabelRoster.tambah(
                        m.getNicknameIngame(),
                        m.getNamaRole(),
                        m.isCadangan() ? "Cadangan" : "Inti",
                        m.getUserId() != null ? "User #" + m.getUserId() : "Eksternal");
            }
            boolean lengkap = t.isRosterLengkap(gp);
            badgePanel.add(new Lencana(lengkap ? "ROSTER LENGKAP" : "BELUM LENGKAP",
                    lengkap ? Lencana.Jenis.LOLOS : Lencana.Jenis.MENUNGGU));
        }
        badgePanel.revalidate();
        badgePanel.repaint();
    }

    private GameProfile cariGame(int gameId) {
        for (GameProfile g : games) {
            if (g.getId() == gameId) {
                return g;
            }
        }
        return null;
    }

    public static boolean mendukungTim(GameProfile g) {
        if (g == null) {
            return false;
        }
        if (!g.isSolo()) {
            return true;
        }
        for (SistemTurnamen s : g.getDaftarSistem()) {
            if (s.getModePesertaOverride() == TipePeserta.TIM) {
                return true;
            }
        }
        return false;
    }

    public static int kapasitasMaksimalTim(GameProfile g) {
        if (g == null) {
            return 1;
        }
        int max = g.kapasitas();
        for (SistemTurnamen s : g.getDaftarSistem()) {
            if (s.getModePesertaOverride() == TipePeserta.TIM) {
                int cap = s.getJumlahIntiEfektif(g) + s.getMaksCadanganEfektif(g);
                if (cap > max) {
                    max = cap;
                }
            }
        }
        return max;
    }

    private void buatTim() {
        List<GameProfile> timGames = games.stream().filter(TimDanPlayerPanel::mendukungTim).toList();
        if (timGames.isEmpty()) {
            Pesan.info(this, "Info", "Tidak ada game bertipe Tim.");
            return;
        }
        new DialogBuatTim(SwingUtilities.getWindowAncestor(this), timGames, players, saved -> {
            ToastNotification.tampil(this, "Tim \"" + saved.getNamaTim() + "\" tersimpan!");
            muatData(saved.getId());
        }).setVisible(true);
    }

    private void hapusTim() {
        Team t = daftarTeam.getSelectedValue();
        if (t == null || !Pesan.konfirmasi(this, "Hapus Tim", "Hapus tim \"" + t.getNamaTim() + "\"?")) {
            return;
        }
        DbTask.run(this, () -> {
            new TeamDAO().deleteTeam(t.getId());
            return Boolean.TRUE;
        }, ok -> {
            ToastNotification.tampil(this, "Tim dihapus.");
            muatData(0);
        });
    }

    private void tambahAnggota() {
        Team t = daftarTeam.getSelectedValue();
        if (t == null) {
            return;
        }
        GameProfile gp = cariGame(t.getGameId());
        if (gp == null) {
            return;
        }
        int maks = kapasitasMaksimalTim(gp);
        if (t.getRoster().size() >= maks) {
            Pesan.peringatan(this, "Roster Penuh", "Kapasitas maksimal " + gp.getNamaGame() + " adalah " + maks + " pemain.");
            return;
        }
        new DialogTambahAnggota(SwingUtilities.getWindowAncestor(this), t, gp, players, () -> muatData(t.getId()))
                .setVisible(true);
    }

    private void keluarkanAnggota() {
        Team t = daftarTeam.getSelectedValue();
        int row = tabelRoster.getSelectedRow();
        if (t == null || row < 0 || row >= t.getRoster().size()) {
            return;
        }
        TeamMember m = t.getRoster().get(row);
        if (!Pesan.konfirmasi(this, "Keluarkan Anggota", "Keluarkan " + m.getNicknameIngame() + " dari " + t.getNamaTim() + "?")) {
            return;
        }
        DbTask.run(this, () -> {
            new TeamDAO().removeMember(m.getId());
            return Boolean.TRUE;
        }, ok -> {
            ToastNotification.tampil(this, m.getNicknameIngame() + " dikeluarkan.");
            muatData(t.getId());
        });
    }

    public static final class DialogBuatTim extends FormDialog {
        public DialogBuatTim(Window owner, List<GameProfile> timGames, List<UserAccount> players,
                             java.util.function.Consumer<Team> onCreated) {
            super(owner, "Buat Tim Baru");
            ComboGelap<GameProfile> cbGame = new ComboGelap<>(timGames.toArray(GameProfile[]::new));
            JTextField tfNama = Isian.teks(20);
            JTextField tfTag = Isian.teks(8);
            ComboGelap<UserAccount> cbKapten = new ComboGelap<>();
            for (UserAccount u : players) {
                cbKapten.addItem(u);
            }

            Formulir form = new Formulir()
                    .tambah("Game", cbGame)
                    .tambah("Nama Tim", tfNama)
                    .tambah("Tag Tim (3-5 huruf)", tfTag)
                    .tambah("Kapten (Akun User)", cbKapten);
            JPanel isi = new JPanel(new BorderLayout());
            isi.setOpaque(false);
            isi.setBorder(Tema.padding(16, 22, 8, 22));
            isi.add(form, BorderLayout.CENTER);

            Tombol btnSimpan = new Tombol("Simpan Tim", Tombol.Jenis.UTAMA);
            Tombol btnBatal = new Tombol("Batal", Tombol.Jenis.KEDUA);
            btnBatal.addActionListener(e -> dispose());
            btnSimpan.addActionListener(e -> {
                if (tfNama.getText().isBlank() || tfTag.getText().isBlank()) {
                    Pesan.peringatan(this, "Validasi", "Nama Tim dan Tag Tim wajib diisi.");
                    return;
                }
                GameProfile g = (GameProfile) cbGame.getSelectedItem();
                UserAccount kap = (UserAccount) cbKapten.getSelectedItem();
                Team t = new Team();
                t.setGameId(g.getId());
                t.setNamaGame(g.getNamaGame());
                t.setNamaTim(tfNama.getText().trim());
                t.setTagTim(tfTag.getText().trim());
                t.setKaptenUserId(kap != null ? kap.getId() : null);

                DbTask.run(this, () -> new TeamDAO().insertTeamWithMembers(t), saved -> {
                    dispose();
                    if (onCreated != null) {
                        onCreated.accept(saved);
                    }
                });
            });

            add(Tema.header("Tim Baru", "Buat entitas tim untuk turnamen"), BorderLayout.NORTH);
            add(isi, BorderLayout.CENTER);
            add(barisTombol(btnBatal, btnSimpan), BorderLayout.SOUTH);
            selesaiDisusun();
        }
    }

    public static final class DialogTambahAnggota extends FormDialog {
        public DialogTambahAnggota(Window owner, Team team, GameProfile gp, List<UserAccount> players, Runnable onAdded) {
            super(owner, "Tambah Anggota — " + team.getNamaTim());
            JTextField tfNick = Isian.teks(18);
            ComboGelap<GameRole> cbRole = new ComboGelap<>(gp.getDaftarRole().toArray(GameRole[]::new));
            ComboGelap<UserAccount> cbUser = new ComboGelap<>();
            cbUser.addItem(new UserAccount(0, "-", "(Tanpa Akun Terhubung)", arenaforge.model.RoleAkun.USER, 1200));
            for (UserAccount u : players) {
                cbUser.addItem(u);
            }
            JCheckBox cbCadangan = IkonPilihan.gayai(new JCheckBox("Pemain Cadangan"), false);

            Formulir form = new Formulir()
                    .tambah("Nickname In-Game", tfNick)
                    .tambah("Role Resmi (" + gp.getNamaGame() + ")", cbRole)
                    .tambah("Tautkan Akun User", cbUser)
                    .tambah("", cbCadangan);
            JPanel isi = new JPanel(new BorderLayout());
            isi.setOpaque(false);
            isi.setBorder(Tema.padding(16, 22, 8, 22));
            isi.add(form, BorderLayout.CENTER);

            Tombol btnSimpan = new Tombol("Tambahkan", Tombol.Jenis.UTAMA);
            Tombol btnBatal = new Tombol("Batal", Tombol.Jenis.KEDUA);
            btnBatal.addActionListener(e -> dispose());
            btnSimpan.addActionListener(e -> {
                if (tfNick.getText().isBlank()) {
                    Pesan.peringatan(this, "Validasi", "Nickname in-game wajib diisi.");
                    return;
                }
                GameRole role = (GameRole) cbRole.getSelectedItem();
                UserAccount user = (UserAccount) cbUser.getSelectedItem();
                TeamMember mem = new TeamMember();
                mem.setNicknameIngame(tfNick.getText().trim());
                mem.setGameRoleId(role != null ? role.getId() : null);
                mem.setNamaRole(role != null ? role.getNamaRole() : "-");
                mem.setUserId(user != null && user.getId() > 0 ? user.getId() : null);
                mem.setCadangan(cbCadangan.isSelected());

                DbTask.run(this, () -> new TeamDAO().addMember(team.getId(), mem), saved -> {
                    dispose();
                    if (onAdded != null) {
                        onAdded.run();
                    }
                });
            });

            add(Tema.header("Tambah Roster", gp.getNamaGame() + " • " + gp.deskripsiRoster()), BorderLayout.NORTH);
            add(isi, BorderLayout.CENTER);
            add(barisTombol(btnBatal, btnSimpan), BorderLayout.SOUTH);
            selesaiDisusun();
        }
    }
}

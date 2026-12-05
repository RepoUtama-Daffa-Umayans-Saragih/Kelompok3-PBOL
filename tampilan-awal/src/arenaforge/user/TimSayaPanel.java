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
import arenaforge.ui.EllipsisLabel;
import arenaforge.ui.Isian;
import arenaforge.ui.Lencana;
import arenaforge.ui.Pesan;
import arenaforge.ui.TabelData;
import arenaforge.ui.ToastNotification;
import arenaforge.ui.Tombol;
import arenaforge.ui.WrapLayout;
import arenaforge.ui.icons.GameIcons;
import arenaforge.ui.icons.NavIcons;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import java.util.Locale;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** Menu 3 Portal User: "Tim & Roster Saya" — mengelola tim dan roster milik pemain di MariaDB. */
public class TimSayaPanel extends JPanel {
    private final JTextField tfCariTim = Isian.teksDenganIkon(14, "Cari tim saya...", NavIcons.search(14, Tema.TEKS_REDUP));
    private final DaftarGelap<Team> daftarTeam = new DaftarGelap<>(Team::getNamaTim,
            t -> t.getNamaGame() + " • " + t.getRoster().size() + " pemain");
    private final TabelData tabelRoster = new TabelData("Nickname", "Role", "Posisi")
            .lebarKolom(0, 200).lebarKolom(1, 160).lebarKolom(2, 120);
    private final JLabel lblGameBadge = new JLabel();
    private final EllipsisLabel lblNama = EllipsisLabel.bold("Pilih Tim Saya", 19f);
    private final EllipsisLabel lblInfo = EllipsisLabel.plain("", 12.5f, Tema.TEKS_REDUP);
    private final JPanel badges = WrapLayout.panel(FlowLayout.LEFT, 6, 4);

    private List<Team> cachedMyTeams = List.of();
    private List<GameProfile> games = List.of();
    private List<UserAccount> players = List.of();

    private record Bundle(List<Team> myTeams, List<GameProfile> games, List<UserAccount> players) {
    }

    public TimSayaPanel() {
        this(true);
    }

    public TimSayaPanel(boolean autoLoad) {
        super(new BorderLayout(0, 18));
        setBackground(Tema.HITAM);
        setBorder(Tema.padding(20, 22, 18, 22));

        Tombol btnBuat = new Tombol("Buat Tim Baru", Tombol.Jenis.PRIMARY, NavIcons.plus(14, Tema.TEKS));
        btnBuat.addActionListener(e -> buatTim());
        add(Kerangka.kepala("Tim & Roster Saya",
                "Lengkapi pemain inti sesuai role resmi game sebelum mendaftar ke turnamen tim.",
                btnBuat), BorderLayout.NORTH);

        daftarTeam.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                tampilkanDetail(daftarTeam.getSelectedValue());
            }
        });
        tfCariTim.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { terapkanFilter(0); }
            @Override public void removeUpdate(DocumentEvent e) { terapkanFilter(0); }
            @Override public void changedUpdate(DocumentEvent e) { terapkanFilter(0); }
        });

        JScrollPane gulirList = Tema.gulir(daftarTeam);
        gulirList.getViewport().setBackground(Tema.SURFACE_1);

        JPanel kiriBox = new JPanel(new BorderLayout(0, 10));
        kiriBox.setOpaque(false);
        kiriBox.setPreferredSize(new Dimension(260, 0));
        kiriBox.add(tfCariTim, BorderLayout.NORTH);
        kiriBox.add(gulirList, BorderLayout.CENTER);

        JPanel titleCol = new JPanel(new BorderLayout(0, 4));
        titleCol.setOpaque(false);
        titleCol.add(lblNama, BorderLayout.NORTH);
        titleCol.add(lblInfo, BorderLayout.CENTER);
        titleCol.add(badges, BorderLayout.SOUTH);

        JPanel headDetail = new JPanel(new BorderLayout(12, 0));
        headDetail.setOpaque(false);
        headDetail.add(lblGameBadge, BorderLayout.WEST);
        headDetail.add(titleCol, BorderLayout.CENTER);

        JScrollPane gulirRoster = Tema.gulir(tabelRoster);
        gulirRoster.getViewport().setBackground(Tema.SURFACE_1);

        Tombol btnTambah = new Tombol("Tambah Anggota", Tombol.Jenis.PRIMARY, NavIcons.plus(14, Tema.TEKS));
        Tombol btnKeluarkan = new Tombol("Keluarkan", Tombol.Jenis.DANGER_OUTLINE, NavIcons.trash(14, Tema.MERAH));
        btnTambah.addActionListener(e -> tambahAnggota());
        btnKeluarkan.addActionListener(e -> keluarkanAnggota());

        JPanel kanan = new JPanel(new BorderLayout(0, 12));
        kanan.setOpaque(false);
        kanan.add(headDetail, BorderLayout.NORTH);
        kanan.add(gulirRoster, BorderLayout.CENTER);
        kanan.add(Kerangka.barisTombol(btnKeluarkan, btnTambah), BorderLayout.SOUTH);

        JPanel split = new JPanel(new BorderLayout(16, 0));
        split.setOpaque(false);
        split.add(Kerangka.kartu("Tim Saya", kiriBox), BorderLayout.WEST);
        split.add(Kerangka.kartu("Roster Tim", kanan), BorderLayout.CENTER);
        add(split, BorderLayout.CENTER);

        if (autoLoad) {
            muatData(0);
        }
    }

    public final void setDataUji(List<Team> myTeams, List<GameProfile> games, List<UserAccount> players) {
        this.games = games == null ? List.of() : games;
        this.players = players == null ? List.of() : players;
        this.cachedMyTeams = myTeams == null ? List.of() : myTeams;
        terapkanFilter(0);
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
            this.cachedMyTeams = bundle.myTeams();
            terapkanFilter(selectId);
        });
    }

    private void terapkanFilter(int selectId) {
        String kw = tfCariTim.getText() == null ? "" : tfCariTim.getText().trim().toLowerCase(Locale.ROOT);
        daftarTeam.modelIsi().clear();
        int sel = 0;
        int idx = 0;
        for (Team t : cachedMyTeams) {
            String gab = (t.getNamaTim() + " " + t.getTagTim() + " " + t.getNamaGame()).toLowerCase(Locale.ROOT);
            if (!kw.isEmpty() && !gab.contains(kw)) {
                continue;
            }
            daftarTeam.modelIsi().addElement(t);
            if (t.getId() == selectId) {
                sel = idx;
            }
            idx++;
        }
        if (daftarTeam.modelIsi().size() > 0) {
            daftarTeam.setSelectedIndex(sel);
        } else {
            tampilkanDetail(null);
        }
    }

    private void tampilkanDetail(Team t) {
        tabelRoster.kosongkan();
        badges.removeAll();
        if (t == null) {
            lblGameBadge.setIcon(null);
            lblNama.setText("Belum Ada Tim");
            lblInfo.setText("Klik 'Buat Tim Baru' untuk membentuk tim e-sports Anda.");
        } else {
            GameProfile gp = games.stream().filter(g -> g.getId() == t.getGameId()).findFirst().orElse(null);
            lblGameBadge.setIcon(GameIcons.badgeIcon(gp != null ? gp.getKodeGame() : "", 44));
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
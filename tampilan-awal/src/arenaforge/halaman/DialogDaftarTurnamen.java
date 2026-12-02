package arenaforge.halaman;

import arenaforge.SessionContext;
import arenaforge.Tema;
import arenaforge.dao.TeamDAO;
import arenaforge.dao.UserDAO;
import arenaforge.model.GameProfile;
import arenaforge.model.PesertaTurnamen;
import arenaforge.model.Team;
import arenaforge.model.Turnamen;
import arenaforge.model.UserAccount;
import arenaforge.service.TournamentService;
import arenaforge.ui.ComboGelap;
import arenaforge.ui.DbTask;
import arenaforge.ui.FormDialog;
import arenaforge.ui.Formulir;
import arenaforge.ui.Isian;
import arenaforge.ui.Pesan;
import arenaforge.ui.TeksBungkus;
import arenaforge.ui.Tombol;
import java.awt.BorderLayout;
import java.awt.Window;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Dialog pendaftaran adaptif:
 * - Game TIM (MLBB, FF, PUBG): memilih Tim yang roster intinya valid sesuai GameProfile.
 * - Game SOLO (MCGG, Catur, eFootball): User 1-klik daftar dirinya sendiri; Panitia dapat memilih User.
 */
public class DialogDaftarTurnamen extends FormDialog {
    private final Turnamen turnamen;
    private final ComboGelap<Team> cbTeam = new ComboGelap<>();
    private final ComboGelap<UserAccount> cbUser = new ComboGelap<>();
    private final JTextField tfUid = Isian.teks(18);
    private final JTextField tfServerId = Isian.teks(10);
    private PesertaTurnamen hasil;

    public DialogDaftarTurnamen(Window owner, Turnamen turnamen) {
        super(owner, "Daftarkan Peserta — " + turnamen.getNamaTurnamen());
        this.turnamen = turnamen;
        GameProfile game = turnamen.getGameProfile();
        boolean soloEfektif = turnamen.isSoloEfektif();
        String labelMode = turnamen.getLabelModeEfektif();
        String rosterEfektif = turnamen.deskripsiRosterEfektif();

        JPanel isi = new JPanel(new BorderLayout(0, 12));
        isi.setOpaque(false);
        isi.setBorder(Tema.padding(16, 22, 8, 22));

        Formulir form = new Formulir();
        if (soloEfektif) {
            if (SessionContext.isPlayer()) {
                UserAccount me = SessionContext.getCurrentUser();
                cbUser.addItem(me);
                cbUser.setEnabled(false);
                form.tambah("Pemain Solo", cbUser);
                form.tambahLebar(new TeksBungkus(game.getNamaGame() + " (" + labelMode + ") menggunakan format Solo. "
                        + "Klik Daftar Sekarang untuk langsung bergabung.", 12f, Tema.TEKS_REDUP, 360));
            } else {
                form.tambah("Pilih Pemain", cbUser);
                DbTask.run(this, () -> new UserDAO().findAllPlayers(), users -> {
                    for (UserAccount u : users) {
                        cbUser.addItem(u);
                    }
                });
            }
        } else {
            form.tambah("Pilih Tim (" + game.getNamaGame() + ")", cbTeam);
            form.tambahLebar(new TeksBungkus("Syarat roster sistem ini (" + labelMode + "): " + rosterEfektif
                    + ". Tim dengan roster belum memenuhi syarat akan ditolak otomatis.", 12f, Tema.TEKS_REDUP, 360));
        }
        form.tambah("In-Game UID (opsional)", tfUid);
        form.tambah("Server / Zone ID (opsional)", tfServerId);

        Tombol btnDaftar = new Tombol("Daftar Sekarang", Tombol.Jenis.UTAMA);
        Tombol btnBatal = new Tombol("Batal", Tombol.Jenis.KEDUA);
        btnDaftar.addActionListener(e -> prosesDaftar());
        btnBatal.addActionListener(e -> dispose());

        if (!soloEfektif) {
            TeksBungkus infoKosong = new TeksBungkus(
                    "Memuat daftar tim...", 12f, Tema.TEKS_REDUP, 360);
            form.tambahLebar(infoKosong);
            btnDaftar.setEnabled(false);
            DbTask.run(this, () -> {
                List<Team> list = SessionContext.isPlayer()
                        ? new TeamDAO().findByUserId(SessionContext.getCurrentUser().getId())
                        : new TeamDAO().findByGameId(game.getId());
                return list.stream().filter(t -> t.getGameId() == game.getId()).toList();
            }, teams -> {
                for (Team t : teams) {
                    cbTeam.addItem(t);
                }
                if (teams.isEmpty()) {
                    infoKosong.setText(SessionContext.isPlayer()
                            ? "Anda belum memiliki tim untuk " + game.getNamaGame() + ". Buat tim dulu di menu Tim & Roster Saya."
                            : "Belum ada tim terdaftar untuk " + game.getNamaGame() + ".");
                    infoKosong.setForeground(Tema.MERAH);
                } else {
                    infoKosong.setText(teams.size() + " tim siap dipilih.");
                    btnDaftar.setEnabled(true);
                }
            });
        }
        isi.add(form, BorderLayout.CENTER);

        add(Tema.header("Pendaftaran Turnamen", game.getNamaGame() + " • " + labelMode), BorderLayout.NORTH);
        add(isi, BorderLayout.CENTER);
        add(barisTombol(btnBatal, btnDaftar), BorderLayout.SOUTH);
        setSize(490, 410);
        setLocationRelativeTo(owner);
    }

    public PesertaTurnamen tampilkan() {
        setVisible(true);
        return hasil;
    }

    private void prosesDaftar() {
        String uid = tfUid.getText() == null || tfUid.getText().isBlank() ? null : tfUid.getText().trim();
        String serverId = tfServerId.getText() == null || tfServerId.getText().isBlank() ? null : tfServerId.getText().trim();
        TournamentService svc = new TournamentService();
        if (turnamen.isSoloEfektif()) {
            UserAccount u = (UserAccount) cbUser.getSelectedItem();
            DbTask.run(this, () -> svc.daftarSoloKeTurnamen(turnamen, u, uid, serverId), p -> {
                this.hasil = p;
                dispose();
            }, err -> Pesan.peringatan(this, "Pendaftaran Ditolak", err.getMessage()));
        } else {
            Team t = (Team) cbTeam.getSelectedItem();
            DbTask.run(this, () -> svc.daftarTimKeTurnamen(turnamen, t, uid, serverId), p -> {
                this.hasil = p;
                dispose();
            }, err -> Pesan.peringatan(this, "Validasi Roster", err.getMessage()));
        }
    }
}

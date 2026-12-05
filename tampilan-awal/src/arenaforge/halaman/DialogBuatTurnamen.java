package arenaforge.halaman;

import arenaforge.SessionContext;
import arenaforge.Tema;
import arenaforge.model.GameProfile;
import arenaforge.model.SistemTurnamen;
import arenaforge.model.Turnamen;
import arenaforge.service.TournamentService;
import arenaforge.ui.ComboGelap;
import arenaforge.ui.DbTask;
import arenaforge.ui.FormDialog;
import arenaforge.ui.Formulir;
import arenaforge.ui.Isian;
import arenaforge.ui.Pesan;
import arenaforge.ui.StepperAngka;
import arenaforge.ui.Tombol;
import arenaforge.ui.icons.NavIcons;
import java.awt.BorderLayout;
import java.awt.Window;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Dialog Panitia untuk membuat Turnamen baru dari GameProfile + SistemTurnamen terpilih. */
public class DialogBuatTurnamen extends FormDialog {
    private final ComboGelap<GameProfile> cbGame;
    private final ComboGelap<SistemTurnamen> cbSistem = new ComboGelap<>();
    private final JTextField tfNama = Isian.teks(22);
    private final StepperAngka stKuota = StepperAngka.bilanganBulat(8, 2, 64);
    private final JTextField tfTanggal = Isian.teks(14);
    private Turnamen hasil;

    public DialogBuatTurnamen(Window owner, List<GameProfile> games, GameProfile preselectGame, SistemTurnamen preselectSistem) {
        super(owner, "Buat Turnamen Baru");
        cbGame = new ComboGelap<>(games.toArray(GameProfile[]::new));
        tfTanggal.setText(LocalDate.now().plusDays(1).toString());

        cbGame.addActionListener(e -> perbaruiSistem((GameProfile) cbGame.getSelectedItem(), null));
        cbSistem.addActionListener(e -> {
            SistemTurnamen s = (SistemTurnamen) cbSistem.getSelectedItem();
            if (s != null) {
                stKuota.setValue(s.getKuotaAwal());
            }
        });

        if (preselectGame != null) {
            cbGame.setSelectedItem(preselectGame);
            perbaruiSistem(preselectGame, preselectSistem);
        } else if (!games.isEmpty()) {
            perbaruiSistem(games.get(0), null);
        }

        Formulir form = new Formulir()
                .tambah("Game", cbGame)
                .tambah("Sistem Turnamen", cbSistem)
                .tambah("Nama Turnamen", tfNama)
                .tambah("Kuota Peserta", stKuota)
                .tambah("Tanggal Mulai (YYYY-MM-DD)", tfTanggal);

        JPanel isi = new JPanel(new BorderLayout());
        isi.setOpaque(false);
        isi.setBorder(Tema.padding(16, 22, 8, 22));
        isi.add(form, BorderLayout.CENTER);

        Tombol btnBuat = new Tombol("Buat Turnamen", Tombol.Jenis.PRIMARY, NavIcons.check(14, Tema.TEKS));
        Tombol btnBatal = new Tombol("Batal", Tombol.Jenis.GHOST);
        btnBuat.addActionListener(e -> simpan());
        btnBatal.addActionListener(e -> dispose());

        add(Tema.header("Turnamen Baru", "Gunakan sistem pertandingan tanpa mengatur ulang aturan"), BorderLayout.NORTH);
        add(isi, BorderLayout.CENTER);
        add(barisTombol(btnBatal, btnBuat), BorderLayout.SOUTH);
        selesaiDisusun();
    }

    private void perbaruiSistem(GameProfile g, SistemTurnamen target) {
        cbSistem.removeAllItems();
        if (g == null) {
            return;
        }
        for (SistemTurnamen s : g.getDaftarSistem()) {
            cbSistem.addItem(s);
        }
        if (target != null) {
            cbSistem.setSelectedItem(target);
        }
        SistemTurnamen selected = (SistemTurnamen) cbSistem.getSelectedItem();
        if (selected != null) {
            stKuota.setValue(selected.getKuotaAwal());
        }
    }

    public Turnamen tampilkan() {
        setVisible(true);
        return hasil;
    }

    private void simpan() {
        GameProfile g = (GameProfile) cbGame.getSelectedItem();
        SistemTurnamen s = (SistemTurnamen) cbSistem.getSelectedItem();
        String nama = tfNama.getText().trim();
        int kuota = stKuota.getIntValue();
        LocalDate tgl;
        try {
            tgl = LocalDate.parse(tfTanggal.getText().trim());
        } catch (Exception ex) {
            Pesan.peringatan(this, "Tanggal Tidak Valid", "Gunakan format YYYY-MM-DD (mis. 2026-12-01).");
            return;
        }
        Integer userId = SessionContext.getCurrentUser() != null ? SessionContext.getCurrentUser().getId() : null;
        DbTask.run(this,
                () -> new TournamentService().buatTurnamen(g, s, nama, tgl, kuota, userId),
                saved -> {
                    this.hasil = saved;
                    dispose();
                },
                err -> Pesan.peringatan(this, "Buat Turnamen", err.getMessage()));
    }
}

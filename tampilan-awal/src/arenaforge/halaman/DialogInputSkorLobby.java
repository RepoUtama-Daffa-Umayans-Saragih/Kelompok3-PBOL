package arenaforge.halaman;

import arenaforge.Tema;
import arenaforge.model.FaseTurnamen;
import arenaforge.model.HasilPesertaMatch;
import arenaforge.model.Pertandingan;
import arenaforge.model.TipeSkor;
import arenaforge.model.Turnamen;
import arenaforge.model.skor.SkorBattleRoyale;
import arenaforge.model.skor.SkorSoloLobby;
import arenaforge.service.MatchService;
import arenaforge.ui.ComboGelap;
import arenaforge.ui.DbTask;
import arenaforge.ui.FormDialog;
import arenaforge.ui.Pesan;
import arenaforge.ui.Tombol;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

/**
 * Dialog Panitia untuk menginput hasil Lobby 8 / 12 / 16 peserta sekaligus (FF, PUBG Mobile, MCGG),
 * menghitung otomatis Placement Point + Kill Point secara live sebelum disimpan ke MariaDB.
 */
public class DialogInputSkorLobby extends FormDialog {
    private final Turnamen turnamen;
    private final FaseTurnamen fase;
    private final Pertandingan match;
    private final boolean withKills;
    private final List<RowInput> inputs = new ArrayList<>();
    private boolean tersimpan;

    private record RowInput(
            HasilPesertaMatch hasil,
            ComboGelap<Integer> cbRank,
            JSpinner spKill,
            JLabel lblTotal) {
    }

    public DialogInputSkorLobby(Window owner, Turnamen turnamen, FaseTurnamen fase, Pertandingan match) {
        super(owner, "Input Hasil Lobby — " + match.getKodeMatch());
        this.turnamen = turnamen;
        this.fase = fase;
        this.match = match;
        this.withKills = fase.getTipeSkor() == TipeSkor.SKOR_BATTLE_ROYALE;

        int n = match.getDaftarHasil().size();
        Integer[] rankOptions = new Integer[n];
        for (int i = 0; i < n; i++) {
            rankOptions[i] = i + 1;
        }

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setBackground(Tema.PERMUKAAN);
        grid.setBorder(Tema.padding(12, 16, 12, 16));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 8, 4, 8);
        c.gridy = 0;
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0; grid.add(Tema.redup("Peserta", Font.BOLD, 12f), c);
        c.gridx = 1; grid.add(Tema.redup("Peringkat", Font.BOLD, 12f), c);
        if (withKills) {
            c.gridx = 2; grid.add(Tema.redup("Kill", Font.BOLD, 12f), c);
        }
        c.gridx = withKills ? 3 : 2;
        grid.add(Tema.redup("Total Poin (Live)", Font.BOLD, 12f), c);

        for (int i = 0; i < n; i++) {
            HasilPesertaMatch h = match.getDaftarHasil().get(i);
            ComboGelap<Integer> cbRank = new ComboGelap<>(rankOptions);
            cbRank.setSelectedItem(h.getPeringkatLobby() != null ? h.getPeringkatLobby() : (i + 1));
            JSpinner spKill = new JSpinner(new SpinnerNumberModel(Math.max(0, h.getJumlahKill()), 0, 99, 1));
            JLabel lblTotal = Tema.label("0", Font.BOLD, 13f);
            lblTotal.setForeground(Tema.MERAH);

            RowInput ri = new RowInput(h, cbRank, spKill, lblTotal);
            inputs.add(ri);
            Runnable refresh = () -> updatePreview(ri);
            cbRank.addActionListener(e -> refresh.run());
            spKill.addChangeListener(e -> refresh.run());
            refresh.run();

            c.gridy = i + 1;
            c.gridx = 0; grid.add(Tema.label(h.getNamaTampilan(), Font.BOLD, 13f), c);
            c.gridx = 1; grid.add(cbRank, c);
            if (withKills) {
                c.gridx = 2; grid.add(spKill, c);
            }
            c.gridx = withKills ? 3 : 2;
            grid.add(lblTotal, c);
        }

        JScrollPane gulir = Tema.gulir(grid);
        gulir.setPreferredSize(new Dimension(560, Math.min(460, 70 + n * 42)));

        Tombol btnSimpan = new Tombol("Simpan Hasil Lobby", Tombol.Jenis.UTAMA);
        Tombol btnBatal = new Tombol("Batal", Tombol.Jenis.KEDUA);
        btnSimpan.addActionListener(e -> simpan());
        btnBatal.addActionListener(e -> dispose());

        add(Tema.header(match.getKodeMatch() + " • " + match.getKodeGrupAtauLobby(),
                fase.getAturanSkor().getRingkasanAturan(fase)), BorderLayout.NORTH);
        add(gulir, BorderLayout.CENTER);
        add(barisTombol(btnBatal, btnSimpan), BorderLayout.SOUTH);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private void updatePreview(RowInput ri) {
        int rank = (Integer) ri.cbRank().getSelectedItem();
        int kill = withKills ? (Integer) ri.spKill().getValue() : 0;
        double placePts = withKills
                ? SkorBattleRoyale.hitungPlacementDefault(fase, rank)
                : SkorSoloLobby.hitungPoinDefault(fase, rank);
        double total = placePts + kill * fase.getBobotKill();
        ri.lblTotal().setText(Pertandingan.formatAngka(total) + " pts ("
                + Pertandingan.formatAngka(placePts)
                + (withKills ? " + " + kill + "K)" : ")"));
    }

    public boolean tampilkan() {
        setVisible(true);
        return tersimpan;
    }

    private void simpan() {
        for (RowInput ri : inputs) {
            ri.hasil().setPeringkatLobby((Integer) ri.cbRank().getSelectedItem());
            ri.hasil().setJumlahKill(withKills ? (Integer) ri.spKill().getValue() : 0);
        }
        DbTask.run(this, () -> {
            new MatchService().simpanHasil(turnamen, fase, match);
            return Boolean.TRUE;
        }, ok -> {
            this.tersimpan = true;
            dispose();
        }, err -> Pesan.peringatan(this, "Validasi Hasil Lobby", err.getMessage()));
    }
}

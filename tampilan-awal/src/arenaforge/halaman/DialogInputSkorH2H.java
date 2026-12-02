package arenaforge.halaman;

import arenaforge.Tema;
import arenaforge.model.FaseTurnamen;
import arenaforge.model.HasilPesertaMatch;
import arenaforge.model.Pertandingan;
import arenaforge.model.TipeFase;
import arenaforge.model.TipeSkor;
import arenaforge.model.Turnamen;
import arenaforge.model.skor.SkorBO;
import arenaforge.service.MatchService;
import arenaforge.ui.DbTask;
import arenaforge.ui.FormDialog;
import arenaforge.ui.Formulir;
import arenaforge.ui.IkonPilihan;
import arenaforge.ui.Pesan;
import arenaforge.ui.TeksBungkus;
import arenaforge.ui.Tombol;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import javax.swing.ButtonGroup;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

/**
 * Dialog Panitia untuk input skor Head-to-Head langsung dari kanvas Bracket / Grup / Meja Swiss:
 * Adaptif untuk SKOR_BO, SKOR_GOL (Extra Time & Penalti), dan SKOR_SWISS_CATUR (1-0 / 0.5-0.5 / 0-1).
 */
public class DialogInputSkorH2H extends FormDialog {
    private final Turnamen turnamen;
    private final FaseTurnamen fase;
    private final Pertandingan match;
    private final JSpinner spA = new JSpinner(new SpinnerNumberModel(0, 0, 99, 1));
    private final JSpinner spB = new JSpinner(new SpinnerNumberModel(0, 0, 99, 1));
    private final JSpinner spLeg2A = new JSpinner(new SpinnerNumberModel(0, 0, 99, 1));
    private final JSpinner spLeg2B = new JSpinner(new SpinnerNumberModel(0, 0, 99, 1));
    private final JSpinner spPenA = new JSpinner(new SpinnerNumberModel(0, 0, 20, 1));
    private final JSpinner spPenB = new JSpinner(new SpinnerNumberModel(0, 0, 20, 1));
    private final JSpinner spBoardA = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 32.0, 0.5));
    private final JSpinner spBoardB = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 32.0, 0.5));
    private final JCheckBox cbExtraTime;
    private final JCheckBox cbArmageddon = IkonPilihan.gayai(new JCheckBox("Partai Armageddon (0.5-0.5 -> Hitam Menang)"), false);
    private final JCheckBox cbBerserkA = IkonPilihan.gayai(new JCheckBox("Berserk Putih (+1 jika menang)"), false);
    private final JCheckBox cbBerserkB = IkonPilihan.gayai(new JCheckBox("Berserk Hitam (+1 jika menang)"), false);
    private JRadioButton rbPutih;
    private JRadioButton rbRemis;
    private JRadioButton rbHitam;
    private boolean tersimpan;

    public DialogInputSkorH2H(Window owner, Turnamen turnamen, FaseTurnamen fase, Pertandingan match) {
        super(owner, "Input Skor — " + match.getKodeMatch());
        this.turnamen = turnamen;
        this.fase = fase;
        this.match = match;
        this.cbExtraTime = IkonPilihan.gayai(new JCheckBox(
                fase.hasAturanTambahan("GOLDEN_GOAL") ? "Extra Time / Golden Goal" : "Extra Time (ET)"), false);

        HasilPesertaMatch a = match.getSlot(1);
        HasilPesertaMatch b = match.getSlot(2);
        String namaA = a != null ? a.getNamaTampilan() : "Slot 1";
        String namaB = b != null ? b.getNamaTampilan() : "Slot 2";

        JPanel isi = new JPanel(new BorderLayout(0, 12));
        isi.setOpaque(false);
        isi.setBorder(Tema.padding(16, 22, 8, 22));

        Formulir form = new Formulir();
        TipeSkor ts = fase.getTipeSkor();
        boolean isKO = fase.getTipeFase() == TipeFase.KNOCKOUT || fase.getTipeFase() == TipeFase.GAUNTLET;

        if ((ts == TipeSkor.SKOR_SWISS_CATUR && !isKO) || ts == TipeSkor.SKOR_ARENA_STREAK) {
            rbPutih = IkonPilihan.gayai(new JRadioButton("1 - 0  (" + namaA + " Menang)"), true);
            rbRemis = IkonPilihan.gayai(new JRadioButton("0.5 - 0.5  (Remis / Draw)"), true);
            rbHitam = IkonPilihan.gayai(new JRadioButton("0 - 1  (" + namaB + " Menang)"), true);
            ButtonGroup bg = new ButtonGroup();
            bg.add(rbPutih);
            bg.add(rbRemis);
            bg.add(rbHitam);
            if (match.isSelesai() && a != null) {
                if (Math.abs(a.getSkorUtama() - 1.0) < 1e-6) {
                    rbPutih.setSelected(true);
                } else if (Math.abs(a.getSkorUtama() - 0.5) < 1e-6) {
                    rbRemis.setSelected(true);
                } else {
                    rbHitam.setSelected(true);
                }
                cbBerserkA.setSelected(a.isBerserk());
                if (b != null) cbBerserkB.setSelected(b.isBerserk());
            } else {
                rbPutih.setSelected(true);
            }
            form.tambah("Putih", Tema.label(namaA, Font.BOLD, 14f));
            form.tambah("Hitam", Tema.label(namaB, Font.BOLD, 14f));
            form.tambahLebar(rbPutih);
            form.tambahLebar(rbRemis);
            form.tambahLebar(rbHitam);
            if (ts == TipeSkor.SKOR_ARENA_STREAK) {
                form.tambahLebar(cbBerserkA);
                form.tambahLebar(cbBerserkB);
            }
        } else if (ts == TipeSkor.SKOR_TEAM_BOARD) {
            if (match.isSelesai() && a != null && b != null) {
                spBoardA.setValue(a.getSkorUtama());
                spBoardB.setValue(b.getSkorUtama());
            }
            form.tambah("Board Pts — " + namaA, spBoardA);
            form.tambah("Board Pts — " + namaB, spBoardB);
        } else {
            boolean twoLegKO = ts == TipeSkor.SKOR_GOL && isKO && fase.getJumlahLeg() >= 2;
            if (match.isSelesai() && a != null && b != null) {
                spA.setValue((int) Math.round(a.getSkorUtama()));
                spB.setValue((int) Math.round(b.getSkorUtama()));
                if (a.getSkorLeg2() != null && b.getSkorLeg2() != null) {
                    spLeg2A.setValue((int) Math.round(a.getSkorLeg2()));
                    spLeg2B.setValue((int) Math.round(b.getSkorLeg2()));
                }
                if (a.getSkorPenalti() != null && b.getSkorPenalti() != null) {
                    spPenA.setValue(a.getSkorPenalti());
                    spPenB.setValue(b.getSkorPenalti());
                }
                if (match.getCatatanHasil() != null
                        && match.getCatatanHasil().toLowerCase().contains("armageddon")) {
                    cbArmageddon.setSelected(true);
                }
            }
            form.tambah((twoLegKO ? "Leg 1 — " : "") + namaA, spA);
            form.tambah((twoLegKO ? "Leg 1 — " : "") + namaB, spB);

            if (twoLegKO) {
                form.tambah("Leg 2 — " + namaA, spLeg2A);
                form.tambah("Leg 2 — " + namaB, spLeg2B);
            }

            if (ts == TipeSkor.SKOR_GOL && isKO) {
                JPanel penRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
                penRow.setOpaque(false);
                penRow.add(spPenA);
                penRow.add(new JLabel("-"));
                penRow.add(spPenB);
                form.tambah("Mode Tambahan", cbExtraTime);
                form.tambah("Penalti / Golden Goal", penRow);
            } else if (ts == TipeSkor.SKOR_SWISS_CATUR && isKO && fase.hasAturanTambahan("ARMAGEDDON")) {
                form.tambah("Tie-Breaker KO", cbArmageddon);
            }
        }

        String infoRule = ts == TipeSkor.SKOR_BO
                ? "Format Match: " + SkorBO.resolusiFormatMatch(match, fase) + "  |  " + fase.getAturanSkor().getRingkasanAturan(fase)
                : fase.getAturanSkor().getRingkasanAturan(fase);
        form.tambahLebar(new TeksBungkus(infoRule, 12f, Tema.TEKS_REDUP, 380));
        isi.add(form, BorderLayout.CENTER);

        Tombol btnSimpan = new Tombol("Simpan Skor", Tombol.Jenis.UTAMA);
        Tombol btnBatal = new Tombol("Batal", Tombol.Jenis.KEDUA);
        btnSimpan.addActionListener(e -> simpan());
        btnBatal.addActionListener(e -> dispose());

        String subHeader = ts == TipeSkor.SKOR_BO
                ? namaA + " vs " + namaB + " (" + SkorBO.resolusiFormatMatch(match, fase) + ")"
                : namaA + " vs " + namaB;
        add(Tema.header(match.getKodeMatch() + " • " + fase.getNamaFase(), subHeader), BorderLayout.NORTH);
        add(isi, BorderLayout.CENTER);
        add(barisTombol(btnBatal, btnSimpan), BorderLayout.SOUTH);
        selesaiDisusun();
    }

    public boolean tampilkan() {
        setVisible(true);
        return tersimpan;
    }

    private void simpan() {
        HasilPesertaMatch a = match.getSlot(1);
        HasilPesertaMatch b = match.getSlot(2);
        if (a == null || b == null) {
            return;
        }
        TipeSkor ts = fase.getTipeSkor();
        boolean isKO = fase.getTipeFase() == TipeFase.KNOCKOUT || fase.getTipeFase() == TipeFase.GAUNTLET;

        if ((ts == TipeSkor.SKOR_SWISS_CATUR && !isKO) || ts == TipeSkor.SKOR_ARENA_STREAK) {
            if (rbPutih.isSelected()) {
                a.setSkorUtama(1.0); b.setSkorUtama(0.0);
            } else if (rbRemis.isSelected()) {
                a.setSkorUtama(0.5); b.setSkorUtama(0.5);
            } else {
                a.setSkorUtama(0.0); b.setSkorUtama(1.0);
            }
            if (ts == TipeSkor.SKOR_ARENA_STREAK) {
                a.setBerserk(cbBerserkA.isSelected());
                b.setBerserk(cbBerserkB.isSelected());
            }
        } else if (ts == TipeSkor.SKOR_TEAM_BOARD) {
            a.setSkorUtama(((Number) spBoardA.getValue()).doubleValue());
            b.setSkorUtama(((Number) spBoardB.getValue()).doubleValue());
        } else {
            int sa = (Integer) spA.getValue();
            int sb = (Integer) spB.getValue();
            if (ts == TipeSkor.SKOR_SWISS_CATUR && isKO && cbArmageddon.isSelected()) {
                match.setCatatanHasil("Armageddon");
                if (sa == sb) {
                    a.setSkorUtama(0.5);
                    b.setSkorUtama(0.5);
                } else {
                    a.setSkorUtama(sa);
                    b.setSkorUtama(sb);
                }
            } else {
                a.setSkorUtama(sa);
                b.setSkorUtama(sb);
            }

            if (ts == TipeSkor.SKOR_GOL && isKO) {
                int totalA = sa;
                int totalB = sb;
                if (fase.getJumlahLeg() >= 2) {
                    int l2A = (Integer) spLeg2A.getValue();
                    int l2B = (Integer) spLeg2B.getValue();
                    a.setSkorLeg2((double) l2A);
                    b.setSkorLeg2((double) l2B);
                    totalA += l2A;
                    totalB += l2B;
                } else {
                    a.setSkorLeg2(null);
                    b.setSkorLeg2(null);
                }
                if (totalA == totalB) {
                    a.setSkorPenalti((Integer) spPenA.getValue());
                    b.setSkorPenalti((Integer) spPenB.getValue());
                } else {
                    a.setSkorPenalti(null);
                    b.setSkorPenalti(null);
                    match.setCatatanHasil(cbExtraTime.isSelected()
                            ? (fase.hasAturanTambahan("GOLDEN_GOAL") ? "Golden Goal" : "Extra Time")
                            : "Full Time");
                }
            }
        }

        DbTask.run(this, () -> {
            new MatchService().simpanHasil(turnamen, fase, match);
            return Boolean.TRUE;
        }, ok -> {
            this.tersimpan = true;
            dispose();
        }, err -> Pesan.peringatan(this, "Aturan Skor", err.getMessage()));
    }
}

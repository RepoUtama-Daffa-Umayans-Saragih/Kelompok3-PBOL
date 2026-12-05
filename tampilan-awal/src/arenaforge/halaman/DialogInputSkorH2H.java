package arenaforge.halaman;

import arenaforge.Tema;
import arenaforge.model.FaseTurnamen;
import arenaforge.model.HasilPesertaMatch;
import arenaforge.model.Pertandingan;
import arenaforge.model.TipeFase;
import arenaforge.model.TipeSkor;
import arenaforge.model.Turnamen;
import arenaforge.model.skor.SkorBO;
import arenaforge.model.skor.SkorSwissCatur;
import arenaforge.model.skor.SkorTeamBoard;
import arenaforge.service.MatchService;
import arenaforge.ui.DbTask;
import arenaforge.ui.EllipsisLabel;
import arenaforge.ui.FormDialog;
import arenaforge.ui.Formulir;
import arenaforge.ui.IkonPilihan;
import arenaforge.ui.Kartu;
import arenaforge.ui.Pesan;
import arenaforge.ui.SegmentedControl;
import arenaforge.ui.StepperAngka;
import arenaforge.ui.TeksBungkus;
import arenaforge.ui.Tombol;
import arenaforge.ui.icons.NavIcons;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Window;
import java.util.Locale;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Dialog Panitia untuk input skor Head-to-Head langsung dari kanvas Bracket / Grup / Meja Swiss:
 * - Catur 1 Partai (Swiss/Robin/BO1/Arena): pilihan cepat Putih Menang 1-0 | Remis 0.5-0.5 | Hitam Menang 0-1 + badge PUTIH/HITAM
 * - Catur Knockout Seri (BO3/dll.): StepperAngka kelipatan 0.5 + panel Tie-Breaker Armageddon kontekstual
 * - MLBB / Best-Of: StepperAngka bilangan bulat dibatasi target menang seri (1/2/3/4)
 * - eFootball Gol: StepperAngka bilangan bulat (0..30), mendukung 2-Leg Agregat & Adu Penalti kontekstual
 * - Team Chess Olympiad / Series: StepperAngka kelipatan 0.5 (0..32)
 */
public class DialogInputSkorH2H extends FormDialog {
    private enum ModeInput {
        CATUR_SATU_PARTAI,
        CATUR_KO_SERI,
        BEST_OF,
        GOL,
        TEAM_BOARD
    }

    private final Turnamen turnamen;
    private final FaseTurnamen fase;
    private final Pertandingan match;
    private final ModeInput mode;
    private final boolean wajibPemenang;
    private final boolean twoLegKO;
    private final boolean armageddonTersedia;
    private final int maxPartaiCatur;

    private StepperAngka stA;
    private StepperAngka stB;
    private StepperAngka stLeg2A;
    private StepperAngka stLeg2B;
    private StepperAngka stPenA;
    private StepperAngka stPenB;

    private SegmentedControl seg1Partai;
    private SegmentedControl segArmageddon;
    private final JCheckBox cbExtraTime;
    private final JCheckBox cbArmageddon = IkonPilihan.gayai(
            new JCheckBox("Putuskan lewat Partai Armageddon (Putih 5m vs Hitam 4m)"), false);
    private final JCheckBox cbBerserkA = IkonPilihan.gayai(new JCheckBox("Berserk Putih (+1 jika menang)"), false);
    private final JCheckBox cbBerserkB = IkonPilihan.gayai(new JCheckBox("Berserk Hitam (+1 jika menang)"), false);

    private BadgePihakCatur badgePutih;
    private BadgePihakCatur badgeHitam;
    private Kartu panelArmageddon;
    private TeksBungkus lblArmageddonHint;
    private Kartu panelPenalti;
    private TeksBungkus lblPenaltiHint;
    private boolean tersimpan;

    public DialogInputSkorH2H(Window owner, Turnamen turnamen, FaseTurnamen fase, Pertandingan match) {
        super(owner, "Input Skor — " + match.getKodeMatch());
        this.turnamen = turnamen;
        this.fase = fase;
        this.match = match;

        TipeSkor ts = fase.getTipeSkor();
        this.wajibPemenang = fase.getTipeFase() == TipeFase.KNOCKOUT
                || fase.getTipeFase() == TipeFase.GAUNTLET
                || fase.getTipeFase() == TipeFase.GSL_GROUP;
        this.twoLegKO = ts == TipeSkor.SKOR_GOL
                && (fase.getTipeFase() == TipeFase.KNOCKOUT || fase.getTipeFase() == TipeFase.GAUNTLET)
                && fase.getJumlahLeg() >= 2;
        this.armageddonTersedia = ts == TipeSkor.SKOR_SWISS_CATUR && wajibPemenang
                && fase.hasAturanTambahan("ARMAGEDDON");
        String fmtAktif = SkorBO.resolusiFormatMatch(match, fase);
        this.maxPartaiCatur = SkorSwissCatur.parseJumlahPartaiCatur(fmtAktif);

        if ((ts == TipeSkor.SKOR_SWISS_CATUR && (!wajibPemenang || maxPartaiCatur <= 1))
                || ts == TipeSkor.SKOR_ARENA_STREAK) {
            this.mode = ModeInput.CATUR_SATU_PARTAI;
        } else if (ts == TipeSkor.SKOR_SWISS_CATUR) {
            this.mode = ModeInput.CATUR_KO_SERI;
        } else if (ts == TipeSkor.SKOR_GOL) {
            this.mode = ModeInput.GOL;
        } else if (ts == TipeSkor.SKOR_TEAM_BOARD) {
            this.mode = ModeInput.TEAM_BOARD;
        } else {
            this.mode = ModeInput.BEST_OF;
        }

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
        String subRuleText;

        switch (mode) {
            case CATUR_SATU_PARTAI -> {
                boolean arena = ts == TipeSkor.SKOR_ARENA_STREAK;
                boolean bo1Armageddon = !arena && wajibPemenang && armageddonTersedia;
                badgePutih = new BadgePihakCatur(true, bo1Armageddon);
                badgeHitam = new BadgePihakCatur(false, bo1Armageddon);

                form.tambah(buatBarisPemainCatur(badgePutih, namaA), Tema.redup("Slot 1 (Putih)", Font.PLAIN, 12f));
                form.tambah(buatBarisPemainCatur(badgeHitam, namaB), Tema.redup("Slot 2 (Hitam)", Font.PLAIN, 12f));

                if (wajibPemenang && !armageddonTersedia) {
                    seg1Partai = new SegmentedControl("Putih Menang (1 - 0)", "Hitam Menang (0 - 1)");
                } else if (bo1Armageddon) {
                    seg1Partai = new SegmentedControl(
                            "Putih Menang (1 - 0)",
                            "Remis 0.5-0.5 (Hitam Menang)",
                            "Hitam Menang (0 - 1)");
                } else {
                    seg1Partai = new SegmentedControl(
                            "Putih Menang (1 - 0)",
                            "Remis (0.5 - 0.5)",
                            "Hitam Menang (0 - 1)");
                }

                if (match.isSelesai() && a != null) {
                    if (Math.abs(a.getSkorUtama() - 1.0) < 1e-6) {
                        seg1Partai.setSelectedIndex(0);
                    } else if (Math.abs(a.getSkorUtama() - 0.5) < 1e-6 && seg1Partai != null && !wajibPemenang) {
                        seg1Partai.setSelectedIndex(1);
                    } else if (Math.abs(a.getSkorUtama() - 0.5) < 1e-6 && bo1Armageddon) {
                        seg1Partai.setSelectedIndex(1);
                    } else {
                        seg1Partai.setSelectedIndex(wajibPemenang && !armageddonTersedia ? 1 : 2);
                    }
                    cbBerserkA.setSelected(a.isBerserk());
                    if (b != null) {
                        cbBerserkB.setSelected(b.isBerserk());
                    }
                }
                form.tambahLebar(seg1Partai);
                if (arena) {
                    JPanel rowBerserk = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
                    rowBerserk.setOpaque(false);
                    rowBerserk.add(cbBerserkA);
                    rowBerserk.add(cbBerserkB);
                    form.tambah("Opsi Berserk", rowBerserk);
                }
                subRuleText = bo1Armageddon
                        ? "Armageddon (5m Putih vs 4m Hitam): skor 0.5 - 0.5 otomatis memenangkan Hitam (" + namaB + ")."
                        : fase.getAturanSkor().getRingkasanAturan(fase);
            }
            case CATUR_KO_SERI -> {
                double minWin = (maxPartaiCatur % 2 == 0)
                        ? (maxPartaiCatur / 2.0 + 0.5)
                        : (maxPartaiCatur / 2.0);
                double initA = match.isSelesai() && a != null ? a.getSkorUtama() : 0.0;
                double initB = match.isSelesai() && b != null ? b.getSkorUtama() : 0.0;
                boolean preArmageddon = armageddonTersedia && match.isSelesai() && match.getCatatanHasil() != null
                        && match.getCatatanHasil().toLowerCase(Locale.ROOT).contains("armageddon");

                stA = StepperAngka.desimal(preArmageddon ? 0.0 : initA, 0.0, maxPartaiCatur, 0.5);
                stB = StepperAngka.desimal(preArmageddon ? 0.0 : initB, 0.0, maxPartaiCatur, 0.5);

                badgePutih = new BadgePihakCatur(true, preArmageddon);
                badgeHitam = new BadgePihakCatur(false, preArmageddon);
                form.tambah(buatBarisPemainCatur(badgePutih, namaA), stA);
                form.tambah(buatBarisPemainCatur(badgeHitam, namaB), stB);

                if (armageddonTersedia) {
                    panelArmageddon = new Kartu(new BorderLayout(0, 8))
                            .warna(Tema.SURFACE_1, Tema.BORDER_HALUS)
                            .lengkung(10);
                    panelArmageddon.setBorder(Tema.padding(10, 12, 10, 12));

                    lblArmageddonHint = new TeksBungkus(
                            "Aktifkan jika seri berlanjut imbang — Putih (5m) vs Hitam (4m), Remis = Hitam Menang.",
                            11.5f, Tema.TEKS_REDUP, 460);
                    segArmageddon = new SegmentedControl(
                            "Putih 1 - 0",
                            "Remis 0.5-0.5 (Hitam)",
                            "Hitam 0 - 1");

                    if (preArmageddon && a != null) {
                        cbArmageddon.setSelected(true);
                        if (Math.abs(a.getSkorUtama() - 1.0) < 1e-6) {
                            segArmageddon.setSelectedIndex(0);
                        } else if (Math.abs(a.getSkorUtama() - 0.5) < 1e-6) {
                            segArmageddon.setSelectedIndex(1);
                        } else {
                            segArmageddon.setSelectedIndex(2);
                        }
                    } else {
                        segArmageddon.setSelectedIndex(1);
                    }

                    JPanel armBody = new JPanel();
                    armBody.setLayout(new BoxLayout(armBody, BoxLayout.Y_AXIS));
                    armBody.setOpaque(false);
                    cbArmageddon.setAlignmentX(LEFT_ALIGNMENT);
                    lblArmageddonHint.setAlignmentX(LEFT_ALIGNMENT);
                    segArmageddon.setAlignmentX(LEFT_ALIGNMENT);
                    armBody.add(cbArmageddon);
                    armBody.add(Box.createVerticalStrut(4));
                    armBody.add(lblArmageddonHint);
                    armBody.add(Box.createVerticalStrut(8));
                    armBody.add(segArmageddon);
                    panelArmageddon.add(armBody, BorderLayout.CENTER);
                    form.tambahLebar(panelArmageddon);

                    cbArmageddon.addActionListener(e -> perbaruiKonteksArmageddon(namaB));
                    stA.addChangeListener(() -> perbaruiKonteksArmageddon(namaB));
                    stB.addChangeListener(() -> perbaruiKonteksArmageddon(namaB));
                    perbaruiKonteksArmageddon(namaB);
                }

                subRuleText = "Format " + fmtAktif + " — Kelipatan 0.5, total maks "
                        + maxPartaiCatur + ", pemenang seri butuh minimal "
                        + Pertandingan.formatAngka(minWin) + " poin (misal 2-0, 2-0.5, 2-1, 1.5-0.5).";
            }
            case TEAM_BOARD -> {
                int papanTetap = SkorTeamBoard.parseJumlahPapan(fase);
                double maxBoard = papanTetap > 0 ? papanTetap : 32.0;
                double defHalf = papanTetap > 0 ? (papanTetap / 2.0) : 0.0;
                double initA = match.isSelesai() && a != null ? a.getSkorUtama() : defHalf;
                double initB = match.isSelesai() && b != null ? b.getSkorUtama() : defHalf;
                stA = StepperAngka.desimal(initA, 0.0, maxBoard, 0.5);
                stB = StepperAngka.desimal(initB, 0.0, maxBoard, 0.5);
                form.tambah("Board Pts — " + namaA, stA);
                form.tambah("Board Pts — " + namaB, stB);

                EllipsisLabel lblMpLive = new EllipsisLabel("", Font.BOLD, 12.5f, Tema.MERAH);
                form.tambah("Match Points (Live)", lblMpLive);

                double winMp = fase.getPoinMenangGrup() > 0 ? fase.getPoinMenangGrup() : 2.0;
                final boolean[] syncing = {false};
                Runnable updateMpPreview = () -> {
                    double ba = stA.getDoubleValue();
                    double bb = stB.getDoubleValue();
                    String mpText;
                    if (Math.abs(ba - bb) < 1e-6) {
                        mpText = "Seri (1.0 - 1.0 MP)";
                    } else if (ba > bb) {
                        mpText = namaA + " Menang (" + Pertandingan.formatAngka(winMp) + " - 0 MP)";
                    } else {
                        mpText = namaB + " Menang (0 - " + Pertandingan.formatAngka(winMp) + " MP)";
                    }
                    lblMpLive.setText(Pertandingan.formatAngka(ba) + " - " + Pertandingan.formatAngka(bb) + "  •  " + mpText);
                };
                stA.addChangeListener(() -> {
                    if (papanTetap > 0 && !syncing[0]) {
                        syncing[0] = true;
                        stB.setValue(papanTetap - stA.getDoubleValue());
                        syncing[0] = false;
                    }
                    updateMpPreview.run();
                });
                stB.addChangeListener(() -> {
                    if (papanTetap > 0 && !syncing[0]) {
                        syncing[0] = true;
                        stA.setValue(papanTetap - stB.getDoubleValue());
                        syncing[0] = false;
                    }
                    updateMpPreview.run();
                });
                updateMpPreview.run();

                subRuleText = papanTetap > 0
                        ? "Sistem " + papanTetap + " Papan: Total papan otomatis tepat " + papanTetap + ".0 (Match Points "
                        + Pertandingan.formatAngka(winMp) + "-1-0)."
                        : fase.getAturanSkor().getRingkasanAturan(fase);
            }
            case GOL -> {
                int initA = match.isSelesai() && a != null ? (int) Math.round(a.getSkorUtama()) : 0;
                int initB = match.isSelesai() && b != null ? (int) Math.round(b.getSkorUtama()) : 0;
                stA = StepperAngka.bilanganBulat(initA, 0, 30);
                stB = StepperAngka.bilanganBulat(initB, 0, 30);
                form.tambah((twoLegKO ? "Leg 1 — " : "") + namaA, stA);
                form.tambah((twoLegKO ? "Leg 1 — " : "") + namaB, stB);

                if (twoLegKO) {
                    int initL2A = match.isSelesai() && a != null && a.getSkorLeg2() != null ? (int) Math.round(a.getSkorLeg2()) : 0;
                    int initL2B = match.isSelesai() && b != null && b.getSkorLeg2() != null ? (int) Math.round(b.getSkorLeg2()) : 0;
                    stLeg2A = StepperAngka.bilanganBulat(initL2A, 0, 30);
                    stLeg2B = StepperAngka.bilanganBulat(initL2B, 0, 30);
                    form.tambah("Leg 2 — " + namaA, stLeg2A);
                    form.tambah("Leg 2 — " + namaB, stLeg2B);
                }

                if (wajibPemenang) {
                    int initPA = match.isSelesai() && a != null && a.getSkorPenalti() != null ? a.getSkorPenalti() : 0;
                    int initPB = match.isSelesai() && b != null && b.getSkorPenalti() != null ? b.getSkorPenalti() : 0;
                    stPenA = StepperAngka.bilanganBulat(initPA, 0, 30);
                    stPenB = StepperAngka.bilanganBulat(initPB, 0, 30);

                    panelPenalti = new Kartu(new BorderLayout(0, 6))
                            .warna(Tema.SURFACE_1, Tema.BORDER_HALUS)
                            .lengkung(10);
                    panelPenalti.setBorder(Tema.padding(10, 12, 10, 12));
                    lblPenaltiHint = new TeksBungkus("Adu Penalti aktif otomatis jika skor gol imbang.",
                            11.5f, Tema.TEKS_REDUP, 460);
                    JPanel penRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
                    penRow.setOpaque(false);
                    penRow.add(stPenA);
                    penRow.add(Tema.label("vs", Font.BOLD, 12f));
                    penRow.add(stPenB);

                    JPanel penBody = new JPanel();
                    penBody.setLayout(new BoxLayout(penBody, BoxLayout.Y_AXIS));
                    penBody.setOpaque(false);
                    cbExtraTime.setAlignmentX(LEFT_ALIGNMENT);
                    lblPenaltiHint.setAlignmentX(LEFT_ALIGNMENT);
                    penRow.setAlignmentX(LEFT_ALIGNMENT);
                    penBody.add(cbExtraTime);
                    penBody.add(Box.createVerticalStrut(4));
                    penBody.add(lblPenaltiHint);
                    penBody.add(Box.createVerticalStrut(6));
                    penBody.add(penRow);
                    panelPenalti.add(penBody, BorderLayout.CENTER);
                    form.tambahLebar(panelPenalti);

                    Runnable syncGol = this::perbaruiKonteksPenaltiGol;
                    stA.addChangeListener(syncGol);
                    stB.addChangeListener(syncGol);
                    if (stLeg2A != null && stLeg2B != null) {
                        stLeg2A.addChangeListener(syncGol);
                        stLeg2B.addChangeListener(syncGol);
                    }
                    perbaruiKonteksPenaltiGol();
                }
                subRuleText = fase.getAturanSkor().getRingkasanAturan(fase);
            }
            default -> {
                // Mode BEST_OF (MLBB, TDM, Clash Squad, FT, BO1/2/3/5/7)
                int maxSkor = SkorBO.parseBatasMaksSkor(match, fase);
                int initA = match.isSelesai() && a != null ? (int) Math.round(a.getSkorUtama()) : 0;
                int initB = match.isSelesai() && b != null ? (int) Math.round(b.getSkorUtama()) : 0;
                stA = StepperAngka.bilanganBulat(Math.min(maxSkor, Math.max(0, initA)), 0, maxSkor);
                stB = StepperAngka.bilanganBulat(Math.min(maxSkor, Math.max(0, initB)), 0, maxSkor);
                form.tambah(namaA, stA);
                form.tambah(namaB, stB);

                int bo = SkorBO.parseJumlahGameBO(fmtAktif);
                if (bo == 2 && fase.getTipeFase() == TipeFase.GROUP_ROBIN) {
                    subRuleText = "Format BO2 Grup — Total harus tepat 2 game (2-0, 1-1, atau 0-2).";
                } else {
                    subRuleText = "Format " + fmtAktif + " — Pemenang butuh tepat " + maxSkor
                            + " kemenangan (lawan 0.." + Math.max(0, maxSkor - 1) + ").";
                }
            }
        }

        form.tambahLebar(new TeksBungkus(subRuleText, 12f, Tema.TEKS_REDUP, 470));
        isi.add(form, BorderLayout.CENTER);

        Tombol btnSimpan = new Tombol("Simpan Skor", Tombol.Jenis.PRIMARY, NavIcons.check(14, Tema.TEKS));
        Tombol btnBatal = new Tombol("Batal", Tombol.Jenis.GHOST);
        btnSimpan.addActionListener(e -> simpan());
        btnBatal.addActionListener(e -> dispose());

        String subHeader = ts == TipeSkor.SKOR_BO || mode == ModeInput.CATUR_KO_SERI
                ? namaA + " vs " + namaB + " (" + fmtAktif + ")"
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

    private JPanel buatBarisPemainCatur(BadgePihakCatur badge, String nama) {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setOpaque(false);
        p.add(badge, BorderLayout.WEST);
        p.add(EllipsisLabel.bold(nama, 13.5f), BorderLayout.CENTER);
        return p;
    }

    private void perbaruiKonteksArmageddon(String namaHitam) {
        if (panelArmageddon == null) {
            return;
        }
        boolean aktifArm = cbArmageddon.isSelected();
        if (stA != null && stB != null) {
            stA.setEnabled(!aktifArm);
            stB.setEnabled(!aktifArm);
        }
        if (badgePutih != null) badgePutih.setArmageddon(aktifArm);
        if (badgeHitam != null) badgeHitam.setArmageddon(aktifArm);
        if (segArmageddon != null) {
            segArmageddon.setEnabled(aktifArm);
            for (int i = 0; i < 3; i++) {
                segArmageddon.setSegmentEnabled(i, aktifArm);
            }
        }
        boolean seriReguler = stA != null && stB != null
                && stA.getDoubleValue() > 0 && Math.abs(stA.getDoubleValue() - stB.getDoubleValue()) < 1e-6;
        if (aktifArm) {
            panelArmageddon.warna(Tema.SURFACE_2, Tema.MERAH);
            lblArmageddonHint.setForeground(Tema.TEKS);
            lblArmageddonHint.setText("Armageddon Aktif — Putih (5m) vs Hitam (4m), Remis = " + namaHitam + " Menang.");
        } else if (seriReguler) {
            panelArmageddon.warna(Tema.SURFACE_2, Tema.MERAH);
            lblArmageddonHint.setForeground(Tema.MERAH);
            lblArmageddonHint.setText("Skor seri! Centang opsi Armageddon di atas untuk menentukan pemenang.");
        } else {
            panelArmageddon.warna(Tema.SURFACE_1, Tema.BORDER_HALUS);
            lblArmageddonHint.setForeground(Tema.TEKS_REDUP);
            lblArmageddonHint.setText("Aktifkan jika seri berlanjut imbang — Putih (5m) vs Hitam (4m), Remis = Hitam Menang.");
        }
    }

    private void perbaruiKonteksPenaltiGol() {
        if (panelPenalti == null || stA == null || stB == null) {
            return;
        }
        int totalA = stA.getIntValue() + (stLeg2A != null ? stLeg2A.getIntValue() : 0);
        int totalB = stB.getIntValue() + (stLeg2B != null ? stLeg2B.getIntValue() : 0);
        boolean imbang = totalA == totalB;
        if (stPenA != null) stPenA.setEnabled(imbang);
        if (stPenB != null) stPenB.setEnabled(imbang);
        if (imbang) {
            panelPenalti.warna(Tema.SURFACE_2, Tema.MERAH);
            lblPenaltiHint.setForeground(Tema.MERAH);
            lblPenaltiHint.setText("Skor gol/agregat imbang (" + totalA + "-" + totalB
                    + ") — wajib isi Adu Penalti / Golden Goal yang berbeda.");
        } else {
            panelPenalti.warna(Tema.SURFACE_1, Tema.BORDER_HALUS);
            lblPenaltiHint.setForeground(Tema.TEKS_REDUP);
            lblPenaltiHint.setText("Adu Penalti tidak diperlukan (unggul " + totalA + "-" + totalB + ").");
        }
    }

    private void simpan() {
        HasilPesertaMatch a = match.getSlot(1);
        HasilPesertaMatch b = match.getSlot(2);
        if (a == null || b == null) {
            return;
        }

        switch (mode) {
            case CATUR_SATU_PARTAI -> {
                boolean arena = fase.getTipeSkor() == TipeSkor.SKOR_ARENA_STREAK;
                boolean bo1Armageddon = !arena && wajibPemenang && armageddonTersedia;
                int sel = seg1Partai.getSelectedIndex();
                if (wajibPemenang && !armageddonTersedia) {
                    // 2 segmen: 0 = Putih (1-0), 1 = Hitam (0-1)
                    a.setSkorUtama(sel == 0 ? 1.0 : 0.0);
                    b.setSkorUtama(sel == 0 ? 0.0 : 1.0);
                    match.setCatatanHasil(null);
                } else {
                    if (sel == 0) {
                        a.setSkorUtama(1.0); b.setSkorUtama(0.0);
                    } else if (sel == 1) {
                        a.setSkorUtama(0.5); b.setSkorUtama(0.5);
                    } else {
                        a.setSkorUtama(0.0); b.setSkorUtama(1.0);
                    }
                    match.setCatatanHasil(bo1Armageddon ? "Armageddon" : null);
                }
                if (arena) {
                    a.setBerserk(cbBerserkA.isSelected());
                    b.setBerserk(cbBerserkB.isSelected());
                }
            }
            case CATUR_KO_SERI -> {
                if (armageddonTersedia && cbArmageddon.isSelected()) {
                    int sel = segArmageddon.getSelectedIndex();
                    if (sel == 0) {
                        a.setSkorUtama(1.0); b.setSkorUtama(0.0);
                    } else if (sel == 1) {
                        a.setSkorUtama(0.5); b.setSkorUtama(0.5);
                    } else {
                        a.setSkorUtama(0.0); b.setSkorUtama(1.0);
                    }
                    match.setCatatanHasil("Armageddon");
                } else {
                    a.setSkorUtama(stA.getDoubleValue());
                    b.setSkorUtama(stB.getDoubleValue());
                    match.setCatatanHasil(null);
                }
            }
            case TEAM_BOARD -> {
                a.setSkorUtama(stA.getDoubleValue());
                b.setSkorUtama(stB.getDoubleValue());
            }
            case GOL -> {
                int g1A = stA.getIntValue();
                int g1B = stB.getIntValue();
                a.setSkorUtama(g1A);
                b.setSkorUtama(g1B);
                if (wajibPemenang) {
                    int totalA = g1A;
                    int totalB = g1B;
                    if (twoLegKO) {
                        int g2A = stLeg2A.getIntValue();
                        int g2B = stLeg2B.getIntValue();
                        a.setSkorLeg2((double) g2A);
                        b.setSkorLeg2((double) g2B);
                        totalA += g2A;
                        totalB += g2B;
                    } else {
                        a.setSkorLeg2(null);
                        b.setSkorLeg2(null);
                    }
                    if (totalA == totalB) {
                        a.setSkorPenalti(stPenA.getIntValue());
                        b.setSkorPenalti(stPenB.getIntValue());
                    } else {
                        a.setSkorPenalti(null);
                        b.setSkorPenalti(null);
                        match.setCatatanHasil(cbExtraTime.isSelected()
                                ? (fase.hasAturanTambahan("GOLDEN_GOAL") ? "Golden Goal" : "Extra Time")
                                : "Full Time");
                    }
                } else {
                    a.setSkorLeg2(null);
                    b.setSkorLeg2(null);
                    a.setSkorPenalti(null);
                    b.setSkorPenalti(null);
                }
            }
            default -> {
                a.setSkorUtama(stA.getIntValue());
                b.setSkorUtama(stB.getIntValue());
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

    /** Pill vektor PUTIH / HITAM bergaya tajam agar warna pion Catur langsung jelas di UI. */
    private static final class BadgePihakCatur extends JComponent {
        private final boolean putih;
        private boolean armageddon;

        BadgePihakCatur(boolean putih, boolean armageddon) {
            this.putih = putih;
            this.armageddon = armageddon;
            setOpaque(false);
            setFont(Tema.fontTracked(Font.BOLD, 10f, 0.06f));
        }

        void setArmageddon(boolean armageddon) {
            if (this.armageddon != armageddon) {
                this.armageddon = armageddon;
                revalidate();
                repaint();
            }
        }

        private String labelTeks() {
            String base = putih ? "PUTIH" : "HITAM";
            return armageddon ? (base + (putih ? " 5m" : " 4m")) : base;
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            return new Dimension(fm.stringWidth(labelTeks()) + 18, 22);
        }

        @Override
        public Dimension getMaximumSize() {
            return getPreferredSize();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            try {
                Tema.enableAA(g);
                int w = getWidth();
                int h = getHeight();
                Color fill = putih ? Tema.TEKS : Tema.HITAM;
                Color text = putih ? Tema.HITAM : Tema.TEKS;
                Color border = putih ? Tema.TEKS : Tema.CRIMSON;

                g.setColor(fill);
                g.fillRoundRect(0, 0, w, h, 8, 8);
                g.setColor(border);
                g.setStroke(new BasicStroke(1.2f));
                g.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);

                g.setFont(getFont());
                g.setColor(text);
                FontMetrics fm = g.getFontMetrics();
                String txt = labelTeks();
                int tx = (w - fm.stringWidth(txt)) / 2;
                int ty = (h + fm.getAscent() - fm.getDescent()) / 2;
                g.drawString(txt, tx, ty);
            } finally {
                g.dispose();
            }
        }
    }
}

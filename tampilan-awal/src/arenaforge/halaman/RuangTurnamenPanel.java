package arenaforge.halaman;

import arenaforge.SessionContext;
import arenaforge.Tema;
import arenaforge.dao.PertandinganDAO;
import arenaforge.dao.PesertaDAO;
import arenaforge.dao.TurnamenDAO;
import arenaforge.model.BarisKlasemen;
import arenaforge.model.FaseTurnamen;
import arenaforge.model.GameProfile;
import arenaforge.model.Pertandingan;
import arenaforge.model.PesertaTurnamen;
import arenaforge.model.StatusTurnamen;
import arenaforge.model.Team;
import arenaforge.model.TeamMember;
import arenaforge.model.TipeFase;
import arenaforge.model.Turnamen;
import arenaforge.model.skor.AturanSkor;
import arenaforge.service.ArenaTimedEngine;
import arenaforge.service.LobbyPointsEngine;
import arenaforge.service.StageTransitionService;
import arenaforge.service.StandingsService;
import arenaforge.service.SwissPairingService;
import arenaforge.service.TournamentService;
import arenaforge.service.TournamentService.UserBannerInfo;
import arenaforge.ui.DbTask;
import arenaforge.ui.EmptyStatePanel;
import arenaforge.ui.Kartu;
import arenaforge.ui.Lencana;
import arenaforge.ui.PanelStagePipeline;
import arenaforge.ui.Pesan;
import arenaforge.ui.RendererFactory;
import arenaforge.ui.TabelData;
import arenaforge.ui.ToastNotification;
import arenaforge.ui.Tombol;
import arenaforge.user.BannerStatusTim;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

/**
 * Ruang Turnamen Terpadu (Dipakai bersama oleh Panitia, User/Player, dan Penonton):
 * - Banner Status Tim (khusus User yang terdaftar)
 * - Stage Switcher (PanelStagePipeline)
 * - 3 Tab Kontekstual: Jadwal & Bracket/Lobby, Klasemen, Peserta & Roster
 * - Panitia: klik kotak match / kartu lobby langsung input skor + tombol Transisi Fase 1-klik.
 */
public class RuangTurnamenPanel extends JPanel {
    private static final String TAB_BRACKET = "BRACKET";
    private static final String TAB_KLASEMEN = "KLASEMEN";
    private static final String TAB_PESERTA = "PESERTA";

    private int turnamenId;
    private Turnamen turnamen;
    private FaseTurnamen faseTerpilih;
    private Integer userPesertaId;

    private final JPanel bannerSlot = new JPanel(new BorderLayout());
    private final JLabel lblJudul = Tema.label("Memuat Turnamen...", Font.BOLD, 22f);
    private final JLabel lblMeta = Tema.redup("", Font.PLAIN, 13f);
    private final JPanel aksiHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
    private final PanelStagePipeline stageSwitcher = new PanelStagePipeline();

    private final Tombol btnTabBracket = new Tombol("Jadwal & Bracket / Lobby", Tombol.Jenis.KEDUA);
    private final Tombol btnTabKlasemen = new Tombol("Klasemen", Tombol.Jenis.KEDUA);
    private final Tombol btnTabPeserta = new Tombol("Peserta & Roster", Tombol.Jenis.KEDUA);

    private final CardLayout tabCard = new CardLayout();
    private final JPanel tabPanel = new JPanel(tabCard);
    private final JPanel isiBracket = new JPanel(new BorderLayout());
    private final JPanel isiKlasemen = new JPanel(new BorderLayout());
    private final JPanel isiPeserta = new JPanel(new BorderLayout());

    private record RoomBundle(Turnamen turnamen, UserBannerInfo banner, List<Team> teams) {
    }

    public RuangTurnamenPanel(int turnamenId) {
        super(new BorderLayout(0, 14));
        this.turnamenId = turnamenId;
        setBackground(Tema.HITAM);
        setBorder(Tema.padding(18, 24, 18, 24));

        bannerSlot.setOpaque(false);
        aksiHeader.setOpaque(false);

        JPanel judulBox = new JPanel(new BorderLayout(0, 4));
        judulBox.setOpaque(false);
        judulBox.add(lblJudul, BorderLayout.NORTH);
        judulBox.add(lblMeta, BorderLayout.SOUTH);

        JPanel headRow = new JPanel(new BorderLayout(16, 0));
        headRow.setOpaque(false);
        headRow.add(judulBox, BorderLayout.CENTER);
        headRow.add(aksiHeader, BorderLayout.EAST);

        JScrollPane pipeScroll = Tema.gulir(stageSwitcher);
        pipeScroll.setPreferredSize(new Dimension(200, 92));
        pipeScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);

        JPanel tabBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tabBar.setOpaque(false);
        btnTabBracket.addActionListener(e -> pilihTab(TAB_BRACKET));
        btnTabKlasemen.addActionListener(e -> pilihTab(TAB_KLASEMEN));
        btnTabPeserta.addActionListener(e -> pilihTab(TAB_PESERTA));
        tabBar.add(btnTabBracket);
        tabBar.add(btnTabKlasemen);
        tabBar.add(btnTabPeserta);

        JPanel northWrap = new JPanel();
        northWrap.setLayout(new BoxLayout(northWrap, BoxLayout.Y_AXIS));
        northWrap.setOpaque(false);
        bannerSlot.setAlignmentX(LEFT_ALIGNMENT);
        headRow.setAlignmentX(LEFT_ALIGNMENT);
        pipeScroll.setAlignmentX(LEFT_ALIGNMENT);
        tabBar.setAlignmentX(LEFT_ALIGNMENT);

        northWrap.add(bannerSlot);
        northWrap.add(headRow);
        northWrap.add(Box.createVerticalStrut(10));
        northWrap.add(pipeScroll);
        northWrap.add(Box.createVerticalStrut(10));
        northWrap.add(tabBar);

        isiBracket.setOpaque(false);
        isiKlasemen.setOpaque(false);
        isiPeserta.setOpaque(false);
        tabPanel.setOpaque(false);
        tabPanel.add(isiBracket, TAB_BRACKET);
        tabPanel.add(isiKlasemen, TAB_KLASEMEN);
        tabPanel.add(isiPeserta, TAB_PESERTA);

        add(northWrap, BorderLayout.NORTH);
        add(tabPanel, BorderLayout.CENTER);

        pilihTab(TAB_BRACKET);
        muatTurnamen(turnamenId);
    }

    public final void muatTurnamen(int id) {
        this.turnamenId = id;
        DbTask.run(this, () -> {
            Turnamen t = new TurnamenDAO().findByIdLengkap(id);
            if (t == null) {
                return null;
            }
            TournamentService svc = new TournamentService();
            UserBannerInfo banner = SessionContext.isPlayer()
                    ? svc.hitungBannerUser(t, SessionContext.getCurrentUser(), Kerangka.WAKTU)
                    : null;
            List<Team> teams = new arenaforge.dao.TeamDAO().findByGameId(t.getGameId());
            return new RoomBundle(t, banner, teams);
        }, bundle -> {
            if (bundle == null || bundle.turnamen() == null) {
                Pesan.peringatan(this, "Turnamen", "Data turnamen tidak ditemukan.");
                return;
            }
            this.turnamen = bundle.turnamen();
            this.userPesertaId = bundle.banner() != null ? bundle.banner().pesertaId() : null;
            renderBundle(bundle);
        });
    }

    private void renderBundle(RoomBundle bundle) {
        bannerSlot.removeAll();
        if (bundle.banner() != null) {
            bannerSlot.add(new BannerStatusTim(bundle.banner()), BorderLayout.CENTER);
            bannerSlot.setBorder(Tema.padding(0, 0, 12, 0));
        } else {
            bannerSlot.setBorder(null);
        }

        GameProfile gp = turnamen.getGameProfile();
        String ringkasKhusus = turnamen.getSistemTurnamen() != null && turnamen.getSistemTurnamen().getAturanKhususRingkas() != null
                ? "  •  " + turnamen.getSistemTurnamen().getAturanKhususRingkas() : "";
        lblJudul.setText(turnamen.getNamaTurnamen());
        lblMeta.setText(turnamen.getKodeTurnamen() + "  •  " + gp.getNamaGame() + " (" + turnamen.getLabelModeEfektif()
                + ")  •  " + turnamen.getSistemTurnamen().getNamaSistem()
                + "  •  Peserta: " + turnamen.getDaftarPeserta().size() + "/" + turnamen.getKuotaPeserta() + ringkasKhusus);

        aksiHeader.removeAll();
        aksiHeader.add(Lencana.dariStatus(turnamen.getStatus().name()));
        if (turnamen.getJuara() != null) {
            aksiHeader.add(new Lencana("JUARA: " + turnamen.getJuara().getNamaTampilan(), Lencana.Jenis.AKTIF_UTAMA));
        }

        boolean isPanitia = SessionContext.isPanitia();
        if (isPanitia) {
            if (turnamen.getStatus() == StatusTurnamen.PENDAFTARAN) {
                Tombol btnReg = new Tombol("+ Daftarkan Peserta", Tombol.Jenis.KEDUA);
                btnReg.addActionListener(e -> bukaDialogDaftar());
                Tombol btnStart = new Tombol("Mulai & Generate Jadwal", Tombol.Jenis.UTAMA);
                btnStart.setEnabled(turnamen.getDaftarPeserta().size() >= 2);
                btnStart.addActionListener(e -> mulaiTurnamen());
                aksiHeader.add(btnReg);
                aksiHeader.add(btnStart);
            } else if (turnamen.getStatus() == StatusTurnamen.BERLANGSUNG) {
                FaseTurnamen aktif = turnamen.getFaseAktif();
                StageTransitionService stSvc = new StageTransitionService();
                if (stSvc.isFaseSiapTransisi(turnamen, aktif)) {
                    boolean adaNext = turnamen.getSistemTurnamen().getFaseBerikutnya(aktif) != null;
                    Tombol btnTrans = new Tombol(
                            adaNext ? "Kunci & Lanjut ke Fase Berikutnya →" : "Selesaikan & Nobatkan Juara",
                            Tombol.Jenis.UTAMA);
                    btnTrans.addActionListener(e -> jalankanTransisiFase(aktif));
                    aksiHeader.add(btnTrans);
                }
            }
        } else if (SessionContext.isPlayer() && turnamen.getStatus() == StatusTurnamen.PENDAFTARAN && userPesertaId == null) {
            Tombol btnJoin = new Tombol("Daftar Turnamen Ini", Tombol.Jenis.UTAMA);
            btnJoin.addActionListener(e -> bukaDialogDaftar());
            aksiHeader.add(btnJoin);
        }

        List<FaseTurnamen> stages = turnamen.getSistemTurnamen().getDaftarFase();
        int idxAktif = 0;
        if (faseTerpilih == null || stages.stream().noneMatch(f -> f.getId() == faseTerpilih.getId())) {
            faseTerpilih = turnamen.getFaseAktif();
        }
        for (int i = 0; i < stages.size(); i++) {
            if (faseTerpilih != null && stages.get(i).getId() == faseTerpilih.getId()) {
                idxAktif = i;
                break;
            }
        }
        stageSwitcher.setStages(stages, idxAktif, fase -> {
            this.faseTerpilih = fase;
            renderKontenFase(bundle.teams());
        });

        renderKontenFase(bundle.teams());
        revalidate();
        repaint();
    }

    private void renderKontenFase(List<Team> teams) {
        FaseTurnamen fase = faseTerpilih;
        if (fase == null) {
            return;
        }
        List<Pertandingan> matches = turnamen.getPertandinganUntukFase(fase.getId());
        boolean editable = SessionContext.isPanitia()
                && turnamen.getStatus() == StatusTurnamen.BERLANGSUNG
                && turnamen.getFaseAktif() != null
                && turnamen.getFaseAktif().getId() == fase.getId();

        // Tab 1: Bracket / Lobby / Swiss / Grup
        isiBracket.removeAll();
        if (turnamen.getStatus() == StatusTurnamen.PENDAFTARAN || matches.isEmpty()) {
            isiBracket.add(new EmptyStatePanel(
                    "Jadwal Fase \"" + fase.getNamaFase() + "\" Belum Dibuat",
                    turnamen.getStatus() == StatusTurnamen.PENDAFTARAN
                            ? "Turnamen masih dalam tahap pendaftaran. Klik 'Mulai & Generate Jadwal' setelah peserta cukup."
                            : "Fase ini akan terbuka otomatis setelah fase sebelumnya dikunci.",
                    null, null), BorderLayout.CENTER);
        } else {
            isiBracket.add(RendererFactory.buatKomponenFase(
                    fase,
                    turnamen.getDaftarPeserta(),
                    matches,
                    editable,
                    userPesertaId,
                    m -> {
                        if (editable) {
                            bukaInputSkor(fase, m);
                        }
                    },
                    () -> generateRondeBerikutnya(fase, matches)), BorderLayout.CENTER);
        }

        // Tab 2: Klasemen
        isiKlasemen.removeAll();
        if (fase.getTipeFase() == TipeFase.KNOCKOUT || fase.getTipeFase() == TipeFase.GAUNTLET) {
            isiKlasemen.add(new EmptyStatePanel(
                    "Fase Gugur Berbasis Bracket",
                    "Fase ini menggunakan bagan eliminasi. Lihat alur kemenangan pada tab Jadwal & Bracket.",
                    null, null), BorderLayout.CENTER);
        } else if (matches.isEmpty()) {
            isiKlasemen.add(new EmptyStatePanel(
                    "Klasemen Belum Tersedia",
                    "Klasemen dihitung otomatis setelah pertandingan dimulai.",
                    null, null), BorderLayout.CENTER);
        } else {
            isiKlasemen.add(buatTabKlasemen(fase, matches), BorderLayout.CENTER);
        }

        // Tab 3: Peserta & Roster
        isiPeserta.removeAll();
        isiPeserta.add(buatTabPeserta(teams), BorderLayout.CENTER);

        revalidate();
        repaint();
    }

    private JScrollPane buatTabKlasemen(FaseTurnamen fase, List<Pertandingan> matches) {
        StandingsService stSvc = new StandingsService();
        Map<String, List<BarisKlasemen>> map = stSvc.hitungKlasemenFase(turnamen, fase, turnamen.getDaftarPeserta(), matches);
        AturanSkor aturan = fase.getAturanSkor();

        JPanel stack = new JPanel();
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.setOpaque(false);
        for (Map.Entry<String, List<BarisKlasemen>> e : map.entrySet()) {
            List<BarisKlasemen> rows = e.getValue();
            String[] cols = aturan.kolomKlasemen();
            TabelData tabel = new TabelData(cols).ratakanTengah(0);
            for (int c = 2; c < cols.length; c++) {
                tabel.ratakanTengah(c);
            }
            tabel.lebarKolom(0, 42).lebarKolom(1, 200);
            int cutoff = 0;
            for (int i = 0; i < rows.size(); i++) {
                BarisKlasemen b = rows.get(i);
                tabel.tambah(aturan.ekstrakBarisTabel(i + 1, b));
                if (b.isLolos()) {
                    cutoff++;
                }
            }
            tabel.setSorot(r -> r >= 0 && r < rows.size() && (rows.get(r).isLolos() || rows.get(r).isEligibleKunciJuara()));
            if (userPesertaId != null) {
                tabel.setBarisUser(r -> r >= 0 && r < rows.size() && rows.get(r).getPeserta().getId() == userPesertaId);
            }
            if (cutoff > 0 && cutoff < rows.size()) {
                tabel.setBatasLolos(cutoff);
            }
            Kartu card = Kerangka.kartu(e.getKey() + " (" + aturan.getRingkasanAturan(fase) + ")", Kerangka.tabelPas(tabel));
            card.setAlignmentX(LEFT_ALIGNMENT);
            stack.add(card);
            stack.add(Box.createVerticalStrut(14));
        }
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(Tema.HITAM);
        wrap.add(stack, BorderLayout.NORTH);
        return Tema.gulir(wrap);
    }

    private JPanel buatTabPeserta(List<Team> teams) {
        TabelData tabel = new TabelData("Seed", "Peserta / Tim", "Grup / Pot", "Status", "Roster / Keterangan")
                .ratakanTengah(0, 3).lebarKolom(0, 60).lebarKolom(1, 200).lebarKolom(2, 120).lebarKolom(3, 120);

        List<PesertaTurnamen> pesertaList = turnamen.getDaftarPeserta();
        for (int i = 0; i < pesertaList.size(); i++) {
            PesertaTurnamen p = pesertaList.get(i);
            String rosterText = turnamen.isSoloEfektif()
                    ? "Solo (" + turnamen.getLabelModeEfektif() + ")" : "-";
            if (p.getTeamId() != null) {
                for (Team t : teams) {
                    if (t.getId() == p.getTeamId()) {
                        List<String> names = new ArrayList<>();
                        for (TeamMember tm : t.getRoster()) {
                            names.add(tm.getNicknameIngame() + " (" + tm.getNamaRole() + ")");
                        }
                        rosterText = String.join(", ", names);
                        break;
                    }
                }
            }
            if (p.getIngameUid() != null && !p.getIngameUid().isBlank()) {
                rosterText += "  [UID: " + p.getIngameUid()
                        + (p.getServerId() != null && !p.getServerId().isBlank() ? " (" + p.getServerId() + ")" : "") + "]";
            }
            if (p.getPoinHeadstart() > 0) {
                rosterText += "  [Headstart +" + Pertandingan.formatAngka(p.getPoinHeadstart()) + "]";
            }
            tabel.tambah(p.getSeedNomor() > 0 ? p.getSeedNomor() : (i + 1),
                    p.getNamaTampilan(),
                    p.getGrupAwal() == null ? "-" : p.getGrupAwal(),
                    p.getStatusPeserta().name(),
                    rosterText);
        }
        if (userPesertaId != null) {
            tabel.setBarisUser(r -> r >= 0 && r < pesertaList.size() && pesertaList.get(r).getId() == userPesertaId);
        }

        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);
        JScrollPane sp = Tema.gulir(tabel);
        sp.getViewport().setBackground(Tema.PERMUKAAN);
        panel.add(Kerangka.kartu("Daftar Peserta Turnamen (" + pesertaList.size() + "/" + turnamen.getKuotaPeserta() + ")", sp),
                BorderLayout.CENTER);

        if (SessionContext.isPanitia() && turnamen.getStatus() == StatusTurnamen.PENDAFTARAN) {
            Tombol btnKeluarkan = new Tombol("Keluarkan Peserta Terpilih", Tombol.Jenis.KEDUA);
            btnKeluarkan.addActionListener(e -> {
                int row = tabel.getSelectedRow();
                if (row < 0 || row >= pesertaList.size()) {
                    return;
                }
                PesertaTurnamen target = pesertaList.get(row);
                if (!Pesan.konfirmasi(this, "Keluarkan Peserta", "Keluarkan " + target.getNamaTampilan() + " dari turnamen?")) {
                    return;
                }
                DbTask.run(this, () -> {
                    new PesertaDAO().deletePeserta(target.getId());
                    return Boolean.TRUE;
                }, ok -> {
                    ToastNotification.tampil(this, target.getNamaTampilan() + " dikeluarkan.");
                    muatTurnamen(turnamenId);
                });
            });
            panel.add(Kerangka.barisTombol(btnKeluarkan), BorderLayout.SOUTH);
        }
        return panel;
    }

    private void pilihTab(String tab) {
        tabCard.show(tabPanel, tab);
        styleTab(btnTabBracket, TAB_BRACKET.equals(tab));
        styleTab(btnTabKlasemen, TAB_KLASEMEN.equals(tab));
        styleTab(btnTabPeserta, TAB_PESERTA.equals(tab));
    }

    private void styleTab(Tombol btn, boolean active) {
        btn.setAktif(active);
        btn.setFont(Tema.font(active ? Font.BOLD : Font.PLAIN, 13f));
    }

    private void bukaDialogDaftar() {
        PesertaTurnamen baru = new DialogDaftarTurnamen(SwingUtilities.getWindowAncestor(this), turnamen).tampilkan();
        if (baru != null) {
            ToastNotification.tampil(this, baru.getNamaTampilan() + " berhasil terdaftar!");
            muatTurnamen(turnamenId);
        }
    }

    private void mulaiTurnamen() {
        if (!Pesan.konfirmasi(this, "Mulai Turnamen",
                "Generate jadwal fase pertama untuk " + turnamen.getDaftarPeserta().size() + " peserta dan mulai turnamen?")) {
            return;
        }
        DbTask.run(this, () -> {
            new TournamentService().mulaiTurnamen(turnamen);
            return Boolean.TRUE;
        }, ok -> {
            ToastNotification.tampil(this, "Jadwal berhasil dibuat! Turnamen resmi BERLANGSUNG.");
            muatTurnamen(turnamenId);
        }, err -> Pesan.peringatan(this, "Mulai Turnamen", err.getMessage()));
    }

    private void bukaInputSkor(FaseTurnamen fase, Pertandingan m) {
        if (!m.isSiapDimainkan()) {
            Pesan.info(this, "Belum Siap", "Slot peserta untuk pertandingan " + m.getKodeMatch() + " belum lengkap.");
            return;
        }
        boolean saved;
        if (fase.getTipeFase() == TipeFase.LOBBY_POINTS || m.getDaftarHasil().size() > 2) {
            saved = new DialogInputSkorLobby(SwingUtilities.getWindowAncestor(this), turnamen, fase, m).tampilkan();
        } else {
            saved = new DialogInputSkorH2H(SwingUtilities.getWindowAncestor(this), turnamen, fase, m).tampilkan();
        }
        if (saved) {
            ToastNotification.tampil(this, "Skor " + m.getKodeMatch() + " tersimpan ke MariaDB!");
            muatTurnamen(turnamenId);
        }
    }

    private void generateRondeBerikutnya(FaseTurnamen fase, List<Pertandingan> matches) {
        DbTask.run(this, () -> {
            List<Pertandingan> next;
            if (fase.getTipeFase() == TipeFase.LOBBY_POINTS) {
                next = new LobbyPointsEngine().generateNextReseedRound(
                        turnamen, fase, turnamen.getDaftarPeserta(), matches);
            } else if (fase.getTipeFase() == TipeFase.ARENA_TIMED) {
                next = new ArenaTimedEngine().generateNextArenaBatch(
                        turnamen, fase, turnamen.getDaftarPeserta(), matches);
            } else {
                next = new SwissPairingService().generateNextRound(
                        turnamen, fase, turnamen.getDaftarPeserta(), matches);
            }
            new PertandinganDAO().insertPertandinganBatch(next);
            return next.size();
        }, count -> {
            ToastNotification.tampil(this, count + " jadwal ronde/sesi berikutnya berhasil dibuat!");
            muatTurnamen(turnamenId);
        }, err -> Pesan.peringatan(this, "Generate Ronde Berikutnya", err.getMessage()));
    }

    private void jalankanTransisiFase(FaseTurnamen aktif) {
        if (!Pesan.konfirmasi(this, "Transisi Fase",
                "Kunci hasil fase \"" + aktif.getNamaFase() + "\" dan lanjutkan peserta lolos?")) {
            return;
        }
        DbTask.run(this, () -> new StageTransitionService().lanjutKeFaseBerikutnya(turnamen, aktif), msg -> {
            ToastNotification.tampil(this, msg);
            faseTerpilih = null;
            muatTurnamen(turnamenId);
        }, err -> Pesan.peringatan(this, "Transisi Fase", err.getMessage()));
    }
}

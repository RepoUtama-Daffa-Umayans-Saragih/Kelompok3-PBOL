package arenaforge.halaman;

import arenaforge.SessionContext;
import arenaforge.Tema;
import arenaforge.dao.TeamDAO;
import arenaforge.dao.UserDAO;
import arenaforge.model.AturanTurnamenException;
import arenaforge.model.GameProfile;
import arenaforge.model.PesertaTurnamen;
import arenaforge.model.Team;
import arenaforge.model.Turnamen;
import arenaforge.model.UserAccount;
import arenaforge.service.TournamentService;
import arenaforge.service.TournamentService.EntriDaftarSolo;
import arenaforge.service.TournamentService.EntriDaftarTim;
import arenaforge.ui.ComboGelap;
import arenaforge.ui.DbTask;
import arenaforge.ui.EllipsisLabel;
import arenaforge.ui.EmptyStatePanel;
import arenaforge.ui.FormDialog;
import arenaforge.ui.Formulir;
import arenaforge.ui.IkonPilihan;
import arenaforge.ui.Isian;
import arenaforge.ui.Kartu;
import arenaforge.ui.KodeTurnamenPill;
import arenaforge.ui.Lencana;
import arenaforge.ui.PanelGulir;
import arenaforge.ui.Pesan;
import arenaforge.ui.ProgressBarMerah;
import arenaforge.ui.ResponsiveHeaderPanel;
import arenaforge.ui.TeksBungkus;
import arenaforge.ui.Tombol;
import arenaforge.ui.WrapLayout;
import arenaforge.ui.icons.NavIcons;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Dialog pendaftaran adaptif:
 * - Mode Panitia: Checklist Multi-Select (dark theme) dengan pencarian instan, kuota real-time, "Pilih Semua (Sesuai Sisa Slot)", dan simpan batch transaksional.
 * - Mode Player: Konfirmasi akun Solo / pilih Tim milik sendiri beserta validasi UID/Server ID.
 */
public class DialogDaftarTurnamen extends FormDialog {
    private final Turnamen turnamen;
    private final boolean soloEfektif;
    private final boolean butuhUidServer;

    // Mode Player (tunggal)
    private final ComboGelap<Team> cbTeam = new ComboGelap<>();
    private final ComboGelap<UserAccount> cbUser = new ComboGelap<>();
    private final JTextField tfUid = Isian.teks(18);
    private final JTextField tfServerId = Isian.teks(10);

    // Mode Panitia (multi-select)
    private final List<KandidatBaris> semuaKandidat = new ArrayList<>();
    private final PanelGulir listWadah = new PanelGulir(null);
    private JTextField tfCariBatch;
    private JTextField tfServerBatch;
    private JLabel lblKuotaStrip;
    private ProgressBarMerah progKuota;
    private Tombol btnDaftarBatch;
    private int sisaSlotMaks;
    private boolean sedangMutasiCheck;

    private PesertaTurnamen hasil;
    private final List<PesertaTurnamen> hasilBanyak = new ArrayList<>();

    private static final class KandidatBaris {
        final UserAccount user;
        final Team team;
        final boolean valid;
        final String searchKey;
        final JCheckBox chk;
        final Kartu rowCard;

        KandidatBaris(UserAccount user, Team team, boolean valid, String searchKey, JCheckBox chk, Kartu rowCard) {
            this.user = user;
            this.team = team;
            this.valid = valid;
            this.searchKey = searchKey.toLowerCase(Locale.ROOT);
            this.chk = chk;
            this.rowCard = rowCard;
        }
    }

    public DialogDaftarTurnamen(Window owner, Turnamen turnamen) {
        this(owner, turnamen, true);
    }

    public DialogDaftarTurnamen(Window owner, Turnamen turnamen, boolean autoLoad) {
        super(owner, "Daftarkan Peserta — " + turnamen.getNamaTurnamen());
        this.turnamen = turnamen;
        this.soloEfektif = turnamen.isSoloEfektif();
        this.butuhUidServer = TournamentService.isUidServerRequired(turnamen);

        if (SessionContext.isPanitia()) {
            bangunUiPanitiaMultiSelect(autoLoad);
        } else {
            bangunUiPlayerTunggal();
        }
    }

    private void bangunUiPanitiaMultiSelect(boolean autoLoad) {
        GameProfile game = turnamen.getGameProfile();
        String labelMode = turnamen.getLabelModeEfektif();
        String namaGame = game != null ? game.getNamaGame() : "-";
        this.sisaSlotMaks = Math.max(0, turnamen.getKuotaPeserta() - turnamen.getDaftarPeserta().size());

        // Custom Header dengan KodeTurnamenPill
        JPanel headerPanel = new JPanel(new BorderLayout(14, 0));
        headerPanel.setBackground(Tema.SURFACE_1);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDER_HALUS),
                Tema.padding(14, 22, 14, 22)));

        JPanel headLeft = new JPanel(new BorderLayout(0, 3));
        headLeft.setOpaque(false);
        headLeft.add(EllipsisLabel.bold("Daftarkan Peserta (Multi-Select)", 17f), BorderLayout.NORTH);
        headLeft.add(EllipsisLabel.plain(turnamen.getNamaTurnamen() + "  •  " + namaGame + " (" + labelMode + ")",
                12f, Tema.TEKS_REDUP), BorderLayout.SOUTH);
        headerPanel.add(headLeft, BorderLayout.CENTER);
        headerPanel.add(KodeTurnamenPill.header(turnamen.getKodeTurnamen()), BorderLayout.EAST);

        // Strip Kuota Real-Time
        lblKuotaStrip = Tema.label("", Font.BOLD, 12.5f);
        progKuota = new ProgressBarMerah(turnamen.getDaftarPeserta().size(), Math.max(1, turnamen.getKuotaPeserta())).tinggi(7);
        Kartu stripKuota = new Kartu(new BorderLayout(12, 6))
                .warna(Tema.SURFACE_2, Tema.BORDER_HALUS)
                .lengkung(10);
        stripKuota.setBorder(Tema.padding(10, 14, 10, 14));
        stripKuota.add(lblKuotaStrip, BorderLayout.NORTH);
        stripKuota.add(progKuota, BorderLayout.SOUTH);

        // Search & Quick Action Bar
        tfCariBatch = Isian.teksDenganIkon(18,
                soloEfektif ? "Cari nama pemain, @username, atau ELO..." : "Cari nama tim atau tag...",
                NavIcons.search(14, Tema.TEKS_REDUP));
        tfCariBatch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { renderDaftarChecklist(); }
            @Override public void removeUpdate(DocumentEvent e) { renderDaftarChecklist(); }
            @Override public void changedUpdate(DocumentEvent e) { renderDaftarChecklist(); }
        });

        Tombol btnPilihSemua = new Tombol("Pilih Semua (Sesuai Sisa Slot)", Tombol.Jenis.SECONDARY,
                NavIcons.check(13, Tema.TEKS)).kecil();
        Tombol btnReset = new Tombol("Reset Pilihan", Tombol.Jenis.GHOST).kecil();
        btnPilihSemua.addActionListener(e -> aksiPilihSemuaSesuaiKuota());
        btnReset.addActionListener(e -> aksiResetPilihan());

        JPanel quickBtns = WrapLayout.panel(FlowLayout.RIGHT, 6, 4);
        quickBtns.add(btnPilihSemua);
        quickBtns.add(btnReset);

        ResponsiveHeaderPanel searchRow = new ResponsiveHeaderPanel(tfCariBatch, quickBtns, 10, 6, 180);

        JPanel topStack = new JPanel();
        topStack.setLayout(new BoxLayout(topStack, BoxLayout.Y_AXIS));
        topStack.setOpaque(false);
        stripKuota.setAlignmentX(LEFT_ALIGNMENT);
        searchRow.setAlignmentX(LEFT_ALIGNMENT);
        topStack.add(stripKuota);
        topStack.add(Box.createVerticalStrut(10));
        topStack.add(searchRow);

        if (butuhUidServer) {
            tfServerBatch = Isian.teks(10, "2026");
            tfServerBatch.setText("2026");
            tfServerBatch.setPreferredSize(new Dimension(110, 34));
            Kartu uidBar = new Kartu(new BorderLayout(10, 4))
                    .warna(Tema.SURFACE_1, Tema.BORDER_AKTIF)
                    .lengkung(8);
            uidBar.setBorder(Tema.padding(8, 12, 8, 12));
            uidBar.add(new TeksBungkus(
                    "Sistem mewajibkan UID/Server ID. Batch otomatis memakai ID/username peserta dengan Server ID:",
                    11.5f, Tema.TEKS_REDUP, 430), BorderLayout.CENTER);
            uidBar.add(tfServerBatch, BorderLayout.EAST);
            uidBar.setAlignmentX(LEFT_ALIGNMENT);
            topStack.add(Box.createVerticalStrut(8));
            topStack.add(uidBar);
        }

        listWadah.setLayout(new BoxLayout(listWadah, BoxLayout.Y_AXIS));
        listWadah.setBackground(Tema.HITAM);
        listWadah.setOpaque(true);
        listWadah.setBorder(Tema.padding(4, 2, 12, 2));
        JScrollPane gulir = Tema.gulir(listWadah);
        gulir.getViewport().setBackground(Tema.HITAM);
        gulir.setPreferredSize(new Dimension(620, 310));

        JPanel isi = new JPanel(new BorderLayout(0, 12));
        isi.setOpaque(false);
        isi.setBorder(Tema.padding(14, 22, 6, 22));
        isi.add(topStack, BorderLayout.NORTH);
        isi.add(gulir, BorderLayout.CENTER);

        btnDaftarBatch = new Tombol("Daftarkan (0 Peserta)", Tombol.Jenis.PRIMARY, NavIcons.userPlus(14, Tema.TEKS));
        btnDaftarBatch.setEnabled(false);
        btnDaftarBatch.addActionListener(e -> prosesDaftarBanyak());
        Tombol btnBatal = new Tombol("Batal", Tombol.Jenis.GHOST);
        btnBatal.addActionListener(e -> dispose());

        add(headerPanel, BorderLayout.NORTH);
        add(isi, BorderLayout.CENTER);
        add(barisTombol(btnBatal, btnDaftarBatch), BorderLayout.SOUTH);

        perbaruiStatusKuota();
        if (autoLoad) {
            muatKandidatBatch();
        }

        setSize(700, 620);
        setResizable(false);
        setLocationRelativeTo(getOwner());
    }

    public void setKandidatSoloUji(List<UserAccount> users) {
        semuaKandidat.clear();
        Set<Integer> sudahAda = new HashSet<>();
        for (PesertaTurnamen p : turnamen.getDaftarPeserta()) {
            if (p.getUserId() != null) {
                sudahAda.add(p.getUserId());
            }
        }
        if (users != null) {
            for (UserAccount u : users) {
                if (!sudahAda.contains(u.getId())) {
                    semuaKandidat.add(buatBarisSolo(u));
                }
            }
        }
        renderDaftarChecklist();
        perbaruiStatusKuota();
    }

    private void muatKandidatBatch() {
        listWadah.removeAll();
        listWadah.add(new EmptyStatePanel("Memuat Kandidat...",
                "Mengambil daftar " + (soloEfektif ? "pemain" : "tim") + " yang belum terdaftar dari MariaDB.", null, null));
        listWadah.revalidate();
        listWadah.repaint();

        GameProfile game = turnamen.getGameProfile();
        if (soloEfektif) {
            Set<Integer> sudahAda = new HashSet<>();
            for (PesertaTurnamen p : turnamen.getDaftarPeserta()) {
                if (p.getUserId() != null) {
                    sudahAda.add(p.getUserId());
                }
            }
            DbTask.run(this, () -> new UserDAO().findAllPlayers(), users -> {
                semuaKandidat.clear();
                for (UserAccount u : users) {
                    if (!sudahAda.contains(u.getId())) {
                        semuaKandidat.add(buatBarisSolo(u));
                    }
                }
                renderDaftarChecklist();
                perbaruiStatusKuota();
            }, err -> Pesan.peringatan(this, "Muat Pemain", err.getMessage()));
        } else {
            Set<Integer> sudahAda = new HashSet<>();
            for (PesertaTurnamen p : turnamen.getDaftarPeserta()) {
                if (p.getTeamId() != null) {
                    sudahAda.add(p.getTeamId());
                }
            }
            int gameId = game != null ? game.getId() : 0;
            DbTask.run(this, () -> new TeamDAO().findByGameId(gameId), teams -> {
                semuaKandidat.clear();
                for (Team t : teams) {
                    if (!sudahAda.contains(t.getId())) {
                        semuaKandidat.add(buatBarisTim(t));
                    }
                }
                renderDaftarChecklist();
                perbaruiStatusKuota();
            }, err -> Pesan.peringatan(this, "Muat Tim", err.getMessage()));
        }
    }

    private KandidatBaris buatBarisSolo(UserAccount u) {
        JCheckBox chk = IkonPilihan.gayai(new JCheckBox(), false);
        chk.addActionListener(e -> {
            if (!sedangMutasiCheck) {
                perbaruiStatusKuota();
            }
        });

        Kartu card = buatShellBaris(chk, true);
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);
        EllipsisLabel lNama = EllipsisLabel.bold(u.getNamaLengkap(), 13.5f);
        lNama.setAlignmentX(LEFT_ALIGNMENT);
        EllipsisLabel lSub = EllipsisLabel.plain("@" + u.getUsername(), 11.5f, Tema.TEKS_REDUP);
        lSub.setAlignmentX(LEFT_ALIGNMENT);
        info.add(lNama);
        info.add(Box.createVerticalStrut(2));
        info.add(lSub);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        kanan.setOpaque(false);
        kanan.add(new Lencana("ELO " + u.getEloRating(), Lencana.Jenis.MENUNGGU));

        card.add(chk, BorderLayout.WEST);
        card.add(info, BorderLayout.CENTER);
        card.add(kanan, BorderLayout.EAST);

        String key = u.getNamaLengkap() + " " + u.getUsername() + " " + u.getEloRating();
        return new KandidatBaris(u, null, true, key, chk, card);
    }

    private KandidatBaris buatBarisTim(Team t) {
        boolean valid = true;
        String errMsg = null;
        try {
            t.validasiRoster(turnamen.getGameProfile(), turnamen.getSistemTurnamen());
        } catch (AturanTurnamenException ex) {
            valid = false;
            errMsg = ex.getMessage();
        }

        JCheckBox chk = IkonPilihan.gayai(new JCheckBox(), false);
        chk.setEnabled(valid);
        chk.addActionListener(e -> {
            if (!sedangMutasiCheck) {
                perbaruiStatusKuota();
            }
        });

        Kartu card = buatShellBaris(chk, valid);
        if (!valid && errMsg != null) {
            card.setToolTipText(errMsg);
            chk.setToolTipText(errMsg);
        }

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);
        String tag = t.getTagTim() != null && !t.getTagTim().isBlank() ? "[" + t.getTagTim() + "] " : "";
        EllipsisLabel lNama = EllipsisLabel.bold(tag + t.getNamaTim(), 13.5f);
        if (!valid) {
            lNama.setForeground(Tema.TEKS_GUGUR);
        }
        lNama.setAlignmentX(LEFT_ALIGNMENT);
        String detailRoster = t.jumlahIntiTerisi() + " Inti • " + t.jumlahCadanganTerisi() + " Cadangan"
                + (errMsg != null ? " — " + errMsg : "");
        EllipsisLabel lSub = EllipsisLabel.plain(detailRoster, 11.5f, Tema.TEKS_REDUP);
        lSub.setAlignmentX(LEFT_ALIGNMENT);
        info.add(lNama);
        info.add(Box.createVerticalStrut(2));
        info.add(lSub);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        kanan.setOpaque(false);
        kanan.add(new Lencana(valid ? "Roster Siap" : "Roster Belum Lengkap",
                valid ? Lencana.Jenis.LOLOS : Lencana.Jenis.GUGUR));

        card.add(chk, BorderLayout.WEST);
        card.add(info, BorderLayout.CENTER);
        card.add(kanan, BorderLayout.EAST);

        String key = t.getNamaTim() + " " + (t.getTagTim() != null ? t.getTagTim() : "") + " " + t.getRoster().size();
        return new KandidatBaris(null, t, valid, key, chk, card);
    }

    private Kartu buatShellBaris(JCheckBox chk, boolean valid) {
        Kartu card = new Kartu(new BorderLayout(12, 0))
                .warna(valid ? Tema.SURFACE_1 : Tema.KARTU_GUGUR, valid ? Tema.BORDER_HALUS : Tema.BORDER_GUGUR)
                .lengkung(10);
        card.setBorder(Tema.padding(10, 14, 10, 14));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        card.setAlignmentX(LEFT_ALIGNMENT);
        if (valid) {
            card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            card.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    card.warna(Tema.SURFACE_2, chk.isSelected() ? Tema.MERAH : Tema.BORDER_AKTIF);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    perbaruiWarnaKartu(card, chk);
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    if (chk.isEnabled()) {
                        chk.setSelected(!chk.isSelected());
                        perbaruiStatusKuota();
                    }
                }
            });
        }
        return card;
    }

    private static void perbaruiWarnaKartu(Kartu card, JCheckBox chk) {
        if (!chk.isEnabled() && !chk.isSelected()) {
            card.warna(Tema.KARTU_GUGUR, Tema.BORDER_GUGUR);
        } else {
            card.warna(chk.isSelected() ? Tema.SURFACE_2 : Tema.SURFACE_1,
                    chk.isSelected() ? Tema.MERAH : Tema.BORDER_HALUS);
        }
    }

    private void renderDaftarChecklist() {
        listWadah.removeAll();
        String kw = tfCariBatch != null && tfCariBatch.getText() != null
                ? tfCariBatch.getText().trim().toLowerCase(Locale.ROOT) : "";

        int count = 0;
        for (KandidatBaris kb : semuaKandidat) {
            if (!kw.isEmpty() && !kb.searchKey.contains(kw)) {
                continue;
            }
            listWadah.add(kb.rowCard);
            listWadah.add(Box.createVerticalStrut(8));
            count++;
        }
        if (count == 0) {
            String msg = semuaKandidat.isEmpty()
                    ? "Seluruh " + (soloEfektif ? "pemain" : "tim untuk game ini") + " sudah terdaftar di turnamen ini."
                    : "Tidak ada kandidat yang cocok dengan kata kunci pencarian.";
            listWadah.add(new EmptyStatePanel("Tidak Ada Kandidat", msg, null, null));
        }
        listWadah.revalidate();
        listWadah.repaint();
    }

    private void aksiPilihSemuaSesuaiKuota() {
        if (sisaSlotMaks <= 0) {
            return;
        }
        String kw = tfCariBatch != null && tfCariBatch.getText() != null
                ? tfCariBatch.getText().trim().toLowerCase(Locale.ROOT) : "";
        int terpilihSaatIni = hitungTerpilih();
        sedangMutasiCheck = true;
        try {
            for (KandidatBaris kb : semuaKandidat) {
                if (terpilihSaatIni >= sisaSlotMaks) {
                    break;
                }
                if (!kw.isEmpty() && !kb.searchKey.contains(kw)) {
                    continue;
                }
                if (kb.valid && !kb.chk.isSelected()) {
                    kb.chk.setSelected(true);
                    terpilihSaatIni++;
                }
            }
        } finally {
            sedangMutasiCheck = false;
        }
        perbaruiStatusKuota();
    }

    private void aksiResetPilihan() {
        sedangMutasiCheck = true;
        try {
            for (KandidatBaris kb : semuaKandidat) {
                kb.chk.setSelected(false);
            }
        } finally {
            sedangMutasiCheck = false;
        }
        perbaruiStatusKuota();
    }

    private int hitungTerpilih() {
        int n = 0;
        for (KandidatBaris kb : semuaKandidat) {
            if (kb.chk.isSelected()) {
                n++;
            }
        }
        return n;
    }

    private void perbaruiStatusKuota() {
        int terdaftar = turnamen.getDaftarPeserta().size();
        int terpilih = hitungTerpilih();
        int sisa = Math.max(0, sisaSlotMaks - terpilih);
        boolean penuhPilihan = terpilih >= sisaSlotMaks;

        sedangMutasiCheck = true;
        try {
            for (KandidatBaris kb : semuaKandidat) {
                if (!kb.valid) {
                    kb.chk.setEnabled(false);
                } else {
                    kb.chk.setEnabled(kb.chk.isSelected() || !penuhPilihan);
                }
                perbaruiWarnaKartu(kb.rowCard, kb.chk);
            }
        } finally {
            sedangMutasiCheck = false;
        }

        lblKuotaStrip.setText("Terdaftar: " + terdaftar + "/" + turnamen.getKuotaPeserta()
                + "  •  Terpilih: " + terpilih + "  •  Sisa Slot: " + sisa);
        lblKuotaStrip.setForeground(sisa == 0 ? Tema.MERAH : Tema.TEKS);
        progKuota.setProgress(terdaftar + terpilih, Math.max(1, turnamen.getKuotaPeserta()));

        btnDaftarBatch.setText("Daftarkan (" + terpilih + " Peserta)");
        btnDaftarBatch.setEnabled(terpilih > 0 && terpilih <= sisaSlotMaks);
    }

    private void prosesDaftarBanyak() {
        if (sisaSlotMaks <= 0) {
            Pesan.peringatan(this, "Kuota Penuh", "Kuota turnamen sudah penuh.");
            return;
        }
        String defaultSrv = tfServerBatch != null && tfServerBatch.getText() != null
                && !tfServerBatch.getText().isBlank() ? tfServerBatch.getText().trim() : "2026";
        TournamentService svc = new TournamentService();
        btnDaftarBatch.setEnabled(false);

        if (soloEfektif) {
            List<EntriDaftarSolo> entries = new ArrayList<>();
            for (KandidatBaris kb : semuaKandidat) {
                if (kb.chk.isSelected() && kb.user != null) {
                    String uid = butuhUidServer ? "MCGG" + kb.user.getId() : null;
                    String srv = butuhUidServer ? defaultSrv : null;
                    entries.add(new EntriDaftarSolo(kb.user, uid, srv));
                }
            }
            DbTask.run(this, () -> svc.daftarkanBanyakSolo(turnamen, entries), saved -> {
                hasilBanyak.clear();
                hasilBanyak.addAll(saved);
                if (!saved.isEmpty()) {
                    this.hasil = saved.get(0);
                }
                dispose();
            }, err -> {
                perbaruiStatusKuota();
                Pesan.peringatan(this, "Pendaftaran Ditolak", err.getMessage());
            });
        } else {
            List<EntriDaftarTim> entries = new ArrayList<>();
            for (KandidatBaris kb : semuaKandidat) {
                if (kb.chk.isSelected() && kb.team != null) {
                    String uid = butuhUidServer ? "TEAM" + kb.team.getId() : null;
                    String srv = butuhUidServer ? defaultSrv : null;
                    entries.add(new EntriDaftarTim(kb.team, uid, srv));
                }
            }
            DbTask.run(this, () -> svc.daftarkanBanyakTim(turnamen, entries), saved -> {
                hasilBanyak.clear();
                hasilBanyak.addAll(saved);
                if (!saved.isEmpty()) {
                    this.hasil = saved.get(0);
                }
                dispose();
            }, err -> {
                perbaruiStatusKuota();
                Pesan.peringatan(this, "Validasi Roster / Kuota", err.getMessage());
            });
        }
    }

    private void bangunUiPlayerTunggal() {
        GameProfile game = turnamen.getGameProfile();
        String labelMode = turnamen.getLabelModeEfektif();
        String rosterEfektif = turnamen.deskripsiRosterEfektif();

        JPanel isi = new JPanel(new BorderLayout(0, 12));
        isi.setOpaque(false);
        isi.setBorder(Tema.padding(16, 22, 8, 22));

        Formulir form = new Formulir();
        if (soloEfektif) {
            UserAccount me = SessionContext.getCurrentUser();
            if (me != null) {
                cbUser.addItem(me);
                cbUser.setEnabled(false);
                form.tambah("Pemain Solo", cbUser);
                form.tambahLebar(new TeksBungkus(game.getNamaGame() + " (" + labelMode + ") menggunakan format Solo. "
                        + "Klik Daftar Sekarang untuk langsung bergabung.", 12f, Tema.TEKS_REDUP, 360));
            }
        } else {
            form.tambah("Pilih Tim (" + game.getNamaGame() + ")", cbTeam);
            form.tambahLebar(new TeksBungkus("Syarat roster sistem ini (" + labelMode + "): " + rosterEfektif
                    + ". Tim dengan roster belum memenuhi syarat akan ditolak otomatis.", 12f, Tema.TEKS_REDUP, 360));
        }
        form.tambah(butuhUidServer ? "In-Game UID (Wajib)" : "In-Game UID (opsional)", tfUid);
        form.tambah(butuhUidServer ? "Server / Zone ID (Wajib)" : "Server / Zone ID (opsional)", tfServerId);

        Tombol btnDaftar = new Tombol("Daftar Sekarang", Tombol.Jenis.PRIMARY, NavIcons.check(14, Tema.TEKS));
        Tombol btnBatal = new Tombol("Batal", Tombol.Jenis.GHOST);
        btnDaftar.addActionListener(e -> prosesDaftarTunggal());
        btnBatal.addActionListener(e -> dispose());

        if (!soloEfektif) {
            TeksBungkus infoKosong = new TeksBungkus("Memuat daftar tim...", 12f, Tema.TEKS_REDUP, 360);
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
                    infoKosong.setText("Anda belum memiliki tim untuk " + game.getNamaGame() + ". Buat tim dulu di menu Tim & Roster Saya.");
                    infoKosong.setForeground(Tema.MERAH);
                } else {
                    infoKosong.setText(teams.size() + " tim siap dipilih.");
                    btnDaftar.setEnabled(true);
                }
            });
        }
        isi.add(form, BorderLayout.CENTER);

        JPanel hdr = new JPanel(new BorderLayout(12, 0));
        hdr.setBackground(Tema.SURFACE_1);
        hdr.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDER_HALUS),
                Tema.padding(14, 22, 14, 22)));
        JPanel hdrLeft = new JPanel(new BorderLayout(0, 2));
        hdrLeft.setOpaque(false);
        hdrLeft.add(EllipsisLabel.bold("Pendaftaran Turnamen", 17f), BorderLayout.NORTH);
        hdrLeft.add(EllipsisLabel.plain(game.getNamaGame() + " • " + labelMode, 12f, Tema.TEKS_REDUP), BorderLayout.SOUTH);
        hdr.add(hdrLeft, BorderLayout.CENTER);
        hdr.add(KodeTurnamenPill.kompak(turnamen.getKodeTurnamen()), BorderLayout.EAST);

        add(hdr, BorderLayout.NORTH);
        add(isi, BorderLayout.CENTER);
        add(barisTombol(btnBatal, btnDaftar), BorderLayout.SOUTH);
        setSize(540, 460);
        setResizable(false);
        setLocationRelativeTo(getOwner());
    }

    public PesertaTurnamen tampilkan() {
        setVisible(true);
        return hasil;
    }

    public List<PesertaTurnamen> tampilkanBanyak() {
        setVisible(true);
        if (!hasilBanyak.isEmpty()) {
            return new ArrayList<>(hasilBanyak);
        }
        return hasil != null ? List.of(hasil) : List.of();
    }

    private void prosesDaftarTunggal() {
        String uid = tfUid.getText() == null || tfUid.getText().isBlank() ? null : tfUid.getText().trim();
        String serverId = tfServerId.getText() == null || tfServerId.getText().isBlank() ? null : tfServerId.getText().trim();
        TournamentService svc = new TournamentService();
        if (soloEfektif) {
            UserAccount u = (UserAccount) cbUser.getSelectedItem();
            DbTask.run(this, () -> svc.daftarSoloKeTurnamen(turnamen, u, uid, serverId), p -> {
                this.hasil = p;
                this.hasilBanyak.clear();
                this.hasilBanyak.add(p);
                dispose();
            }, err -> Pesan.peringatan(this, "Pendaftaran Ditolak", err.getMessage()));
        } else {
            Team t = (Team) cbTeam.getSelectedItem();
            DbTask.run(this, () -> svc.daftarTimKeTurnamen(turnamen, t, uid, serverId), p -> {
                this.hasil = p;
                this.hasilBanyak.clear();
                this.hasilBanyak.add(p);
                dispose();
            }, err -> Pesan.peringatan(this, "Validasi Roster", err.getMessage()));
        }
    }
}

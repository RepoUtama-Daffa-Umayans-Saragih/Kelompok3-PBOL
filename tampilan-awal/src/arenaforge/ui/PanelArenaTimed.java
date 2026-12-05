package arenaforge.ui;

import arenaforge.Tema;
import arenaforge.model.BarisKlasemen;
import arenaforge.model.FaseTurnamen;
import arenaforge.model.HasilPesertaMatch;
import arenaforge.model.Pertandingan;
import arenaforge.model.PesertaTurnamen;
import arenaforge.service.StandingsService;
import arenaforge.ui.icons.NavIcons;
import arenaforge.ui.icons.StatusIcons;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Renderer fase ARENA_TIMED (Lichess / Chess.com Timed Arena Tournament).
 * Menampilkan kontrol durasi, tombol Generate Sesi Pairing berikutnya, klasemen Win-Streak Flame + Berserk,
 * serta daftar pairing per sesi.
 */
public class PanelArenaTimed extends JPanel {

    public PanelArenaTimed(
            FaseTurnamen fase,
            List<PesertaTurnamen> peserta,
            List<Pertandingan> matches,
            boolean editable,
            Integer highlightPesertaId,
            Consumer<Pertandingan> onMatchClick,
            Runnable onGenerateNextBatch) {
        super(new BorderLayout(0, 12));
        setOpaque(false);

        int durasi = fase.getDurasiMenit() > 0 ? fase.getDurasiMenit() : 60;
        int currentSesi = matches == null ? 0 : matches.stream().mapToInt(Pertandingan::getRondeKe).max().orElse(0);
        boolean sesiBerjalanSelesai = currentSesi == 0 || (matches != null && matches.stream()
                .filter(m -> m.getRondeKe() == currentSesi).allMatch(Pertandingan::isSelesai));

        // Top Bar Arena
        Kartu header = new Kartu(new BorderLayout(12, 8));
        header.warna(Tema.PERMUKAAN, Tema.MARUN);
        header.setBorder(Tema.padding(12, 16, 12, 16));

        JPanel kiri = new JPanel();
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        kiri.setOpaque(false);
        JPanel titleRow = WrapLayout.panel(FlowLayout.LEFT, 8, 4);
        EllipsisLabel lblJudulArena = EllipsisLabel.bold(
                "Timed Arena (" + durasi + " Menit) — Sesi #" + Math.max(1, currentSesi), 15f);
        lblJudulArena.setIcon(StatusIcons.bolt(15, Tema.MERAH));
        lblJudulArena.setIconTextGap(8);
        titleRow.add(lblJudulArena);
        titleRow.add(Lencana.dariStatus(sesiBerjalanSelesai ? "SIAP SESI BARU" : "LIVE"));
        titleRow.setAlignmentX(0f);
        kiri.add(titleRow);
        kiri.add(Box.createVerticalStrut(4));
        TeksBungkus sub = new TeksBungkus(
                "Skor: Menang +2 | Remis +1 | Streak >= 2 (Flame): Poin 2x (Menang +4, Remis +2) | Berserk Menang: +1 Ekstra",
                12f, Tema.TEKS_REDUP, 740);
        sub.setAlignmentX(0f);
        kiri.add(sub);

        if (editable && onGenerateNextBatch != null) {
            Tombol btnNext = new Tombol("Generate Sesi Pairing Arena", Tombol.Jenis.UTAMA,
                    NavIcons.plus(14, Tema.TEKS));
            btnNext.setEnabled(sesiBerjalanSelesai);
            btnNext.addActionListener(e -> onGenerateNextBatch.run());
            header.add(new ResponsiveHeaderPanel(kiri, btnNext, 12, 8, 280), BorderLayout.CENTER);
        } else {
            header.add(kiri, BorderLayout.CENTER);
        }
        add(header, BorderLayout.NORTH);

        if (matches == null || matches.isEmpty()) {
            add(new EmptyStatePanel(
                    "Sesi Timed Arena Belum Dibuka",
                    "Buka sesi pairing pertama agar peserta mulai mengumpulkan poin Arena dan Win-Streak.",
                    editable && onGenerateNextBatch != null ? "Buka Sesi #1" : null,
                    onGenerateNextBatch), BorderLayout.CENTER);
            return;
        }

        PanelGulir body = new PanelGulir(null);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);
        body.setBorder(Tema.padding(2, 2, 28, 2));

        // 1. Leaderboard Arena
        List<BarisKlasemen> standings = new StandingsService().hitungKlasemenKeseluruhan(fase, peserta, matches);
        Kartu boardCard = new Kartu(new BorderLayout(0, 8));
        boardCard.warna(Tema.KARTU_NORMAL, Tema.BORDER_NORMAL);
        boardCard.setBorder(Tema.padding(12, 14, 12, 14));
        boardCard.setAlignmentX(0f);
        boardCard.add(Tema.label("Leaderboard Timed Arena (Tie-Breaker: Poin Arena -> Win-Streak Maks -> Jumlah Menang)",
                Font.BOLD, 13f), BorderLayout.NORTH);

        TabelData tabel = new TabelData("#", "Pemain / Peserta", "Main", "M", "R", "K", "Max Streak", "Poin Arena", "Status");
        tabel.ratakanTengah(0, 2, 3, 4, 5, 6, 7, 8)
                .lebarKolom(0, 42)
                .lebarKolom(1, 210)
                .lebarKolom(7, 100)
                .lebarKolom(8, 135);
        int userRow = -1;
        for (int i = 0; i < standings.size(); i++) {
            BarisKlasemen b = standings.get(i);
            String st;
            if (b.getWinStreak() >= 2) {
                st = "FLAME (" + b.getWinStreak() + "W)";
            } else if (b.isLolos()) {
                st = "LOLOS";
            } else {
                st = "AKTIF";
            }
            tabel.tambah(
                    i + 1,
                    b.getPeserta().getNamaTampilan(),
                    b.getMain(),
                    b.getMenang(),
                    b.getSeri(),
                    b.getKalah(),
                    b.getMaxWinStreak(),
                    Pertandingan.formatAngka(b.getTotalPoin()),
                    st
            );
            if (highlightPesertaId != null && highlightPesertaId.equals(b.getPeserta().getId())) {
                userRow = i;
            }
        }
        int finalUserRow = userRow;
        tabel.setBarisUser(r -> r == finalUserRow);
        tabel.setBatasLolos(fase.getBatasLolos());
        tabel.setPreferredScrollableViewportSize(new Dimension(760, Math.min(280, Math.max(130, standings.size() * 34 + 38))));
        boardCard.add(Tema.gulir(tabel), BorderLayout.CENTER);
        body.add(boardCard);
        body.add(Box.createVerticalStrut(14));

        // 2. Daftar Pairing per Sesi (sesi terbaru di atas)
        Map<Integer, List<Pertandingan>> perSesi = new LinkedHashMap<>();
        for (Pertandingan m : matches) {
            perSesi.computeIfAbsent(m.getRondeKe(), k -> new ArrayList<>()).add(m);
        }
        List<Integer> sesiKeys = new ArrayList<>(perSesi.keySet());
        Collections.sort(sesiKeys, Collections.reverseOrder());

        for (Integer s : sesiKeys) {
            List<Pertandingan> list = perSesi.get(s);
            Kartu sesiCard = new Kartu(new BorderLayout(0, 8));
            sesiCard.warna(Tema.PERMUKAAN, Tema.MARUN);
            sesiCard.setBorder(Tema.padding(12, 14, 12, 14));
            sesiCard.setAlignmentX(0f);

            JPanel sesiTop = new JPanel(new BorderLayout(8, 0));
            sesiTop.setOpaque(false);
            sesiTop.add(EllipsisLabel.bold("Pairing Sesi Arena #" + s + " (" + list.size() + " Meja)", 13f), BorderLayout.CENTER);
            boolean done = list.stream().allMatch(Pertandingan::isSelesai);
            sesiTop.add(Lencana.dariStatus(done ? "SELESAI" : "LIVE"), BorderLayout.EAST);
            sesiCard.add(sesiTop, BorderLayout.NORTH);

            ResponsiveGridPanel grid = new ResponsiveGridPanel(310, 2, 10, 10);
            for (Pertandingan m : list) {
                grid.add(buatKartuMeja(m, editable, highlightPesertaId, onMatchClick));
            }
            sesiCard.add(grid, BorderLayout.CENTER);
            body.add(sesiCard);
            body.add(Box.createVerticalStrut(12));
        }

        add(Tema.gulir(body), BorderLayout.CENTER);
    }

    private Kartu buatKartuMeja(
            Pertandingan m,
            boolean editable,
            Integer highlightPesertaId,
            Consumer<Pertandingan> onMatchClick) {
        boolean isUser = highlightPesertaId != null && m.melibatkanPeserta(highlightPesertaId);
        Kartu k = new Kartu(new BorderLayout(8, 6));
        k.warna(isUser ? Tema.alpha(Tema.CRIMSON, 0.20f) : Tema.HITAM, isUser ? Tema.MERAH : Tema.GARIS);
        k.setBorder(Tema.padding(10, 12, 10, 12));

        HasilPesertaMatch s1 = m.getSlot(1);
        HasilPesertaMatch s2 = m.getSlot(2);
        boolean adaBerserk = (s1 != null && s1.isBerserk()) || (s2 != null && s2.isBerserk());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        top.setOpaque(false);
        JLabel lblKode = Tema.label(m.getKodeMatch(), Font.BOLD, 11f);
        lblKode.setForeground(Tema.MERAH);
        top.add(lblKode);
        if (m.isSelesai() && m.getCatatanHasil() != null && !m.getCatatanHasil().isBlank()) {
            top.add(Tema.redup("• " + m.getCatatanHasil(), Font.PLAIN, 10.5f));
        }
        if (adaBerserk) {
            top.add(Lencana.dariStatus("BERSERK (+1)"));
        }
        k.add(top, BorderLayout.NORTH);

        String namaA = s1 != null ? "[Putih] " + s1.getNamaTampilan() + (s1.isBerserk() ? " [B]" : "") : "TBD";
        String namaB = s2 != null ? s2.getNamaTampilan() + (s2.isBerserk() ? " [B]" : "") + " [Hitam]" : "BYE";
        String skor = m.isSelesai() ? m.teksSkorH2H() : "vs";

        JPanel mid = new JPanel(new GridBagLayout());
        mid.setOpaque(false);
        EllipsisLabel lA = EllipsisLabel.bold(namaA, 13f);
        JLabel lSkor = Tema.label(skor, Font.BOLD, 13f);
        lSkor.setForeground(m.isSelesai() ? Tema.MERAH : Tema.TEKS_REDUP);
        EllipsisLabel lB = EllipsisLabel.bold(namaB, 13f);
        lB.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        GridBagConstraints mc = new GridBagConstraints();
        mc.gridy = 0;
        mc.fill = GridBagConstraints.HORIZONTAL;
        mc.gridx = 0; mc.weightx = 1.0; mc.insets = new Insets(0, 0, 0, 8);
        mid.add(lA, mc);
        mc.gridx = 1; mc.weightx = 0.0; mc.fill = GridBagConstraints.NONE; mc.insets = new Insets(0, 0, 0, 8);
        mid.add(lSkor, mc);
        mc.gridx = 2; mc.weightx = 1.0; mc.fill = GridBagConstraints.HORIZONTAL; mc.insets = new Insets(0, 0, 0, 0);
        mid.add(lB, mc);
        k.add(mid, BorderLayout.CENTER);

        if (editable && onMatchClick != null) {
            k.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            k.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    onMatchClick.accept(m);
                }
            });
        }
        return k;
    }
}

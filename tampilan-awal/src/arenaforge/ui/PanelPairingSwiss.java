package arenaforge.ui;

import arenaforge.Tema;
import arenaforge.model.AturanEliminasi;
import arenaforge.model.BarisKlasemen;
import arenaforge.model.FaseTurnamen;
import arenaforge.model.HasilPesertaMatch;
import arenaforge.model.Pertandingan;
import arenaforge.model.PesertaTurnamen;
import arenaforge.model.TipeSkor;
import arenaforge.model.skor.AturanSkor;
import arenaforge.service.StandingsService;
import arenaforge.ui.icons.NavIcons;
import arenaforge.ui.icons.StatusIcons;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Komponen visual untuk Engine SWISS (Catur):
 * Menampilkan daftar meja pairing per ronde (Putih vs Hitam), tombol Generate Ronde Berikutnya untuk Panitia,
 * serta tabel klasemen lengkap dengan skor Buchholz.
 */
public class PanelPairingSwiss extends JPanel {

    public PanelPairingSwiss(
            FaseTurnamen fase,
            List<PesertaTurnamen> peserta,
            List<Pertandingan> matches,
            boolean editable,
            Integer highlightPesertaId,
            Consumer<Pertandingan> onMatchClick,
            Runnable onGenerateNextRound) {
        super(new BorderLayout(0, 16));
        setOpaque(false);

        JPanel stack = new JPanel();
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.setOpaque(false);

        Map<Integer, List<Pertandingan>> perRonde = new TreeMap<>();
        int maxRonde = 0;
        for (Pertandingan m : matches) {
            perRonde.computeIfAbsent(m.getRondeKe(), k -> new ArrayList<>()).add(m);
            maxRonde = Math.max(maxRonde, m.getRondeKe());
        }

        boolean semuaSelesai = !matches.isEmpty() && matches.stream().allMatch(Pertandingan::isSelesai);
        boolean bisaNextRound = editable && onGenerateNextRound != null && semuaSelesai && maxRonde < fase.getJumlahRonde();

        boolean is3w3l = fase.getAturanEliminasi() == AturanEliminasi.SWISS_3W_3L;
        String judulSwiss = is3w3l
                ? "Swiss Stage " + fase.getTargetMenangLolos() + "W Lolos / " + fase.getBatasKalahGugur()
                        + "L Gugur (Ronde " + maxRonde + " / " + fase.getJumlahRonde() + ")"
                : "Pairing Meja Swiss System (Ronde " + maxRonde + " / " + fase.getJumlahRonde() + ")";
        EllipsisLabel lblTopSwiss = EllipsisLabel.bold(judulSwiss, 15f);
        JPanel topBar;
        if (bisaNextRound) {
            Tombol btnNext = new Tombol("Generate Ronde " + (maxRonde + 1), Tombol.Jenis.UTAMA,
                    NavIcons.plus(14, Tema.TEKS));
            btnNext.addActionListener(e -> onGenerateNextRound.run());
            topBar = new ResponsiveHeaderPanel(lblTopSwiss, btnNext, 10, 6, 260);
        } else {
            topBar = new JPanel(new BorderLayout());
            topBar.setOpaque(false);
            topBar.add(lblTopSwiss, BorderLayout.CENTER);
        }
        topBar.setAlignmentX(LEFT_ALIGNMENT);
        stack.add(topBar);
        stack.add(Box.createVerticalStrut(10));

        // Tampilkan dari ronde terbaru ke ronde awal
        List<Integer> rondeKeys = new ArrayList<>(perRonde.keySet());
        for (int idx = rondeKeys.size() - 1; idx >= 0; idx--) {
            int r = rondeKeys.get(idx);
            List<Pertandingan> mejaList = perRonde.get(r);
            ResponsiveGridPanel gridMeja = new ResponsiveGridPanel(310, 2, 12, 10);
            for (Pertandingan m : mejaList) {
                gridMeja.add(buatKartuMeja(fase, m, editable, highlightPesertaId, onMatchClick));
            }
            Kartu cardRonde = new Kartu(new BorderLayout(0, 8));
            cardRonde.add(Tema.label("Ronde " + r, Font.BOLD, 14f), BorderLayout.NORTH);
            cardRonde.add(gridMeja, BorderLayout.CENTER);
            cardRonde.setAlignmentX(LEFT_ALIGNMENT);
            stack.add(cardRonde);
            stack.add(Box.createVerticalStrut(12));
        }

        // Klasemen + Tie-Breaker
        StandingsService standingsService = new StandingsService();
        List<BarisKlasemen> standings = standingsService.hitungKlasemenKeseluruhan(fase, peserta, matches);
        AturanSkor aturan = fase.getAturanSkor();
        String[] cols = aturan.kolomKlasemen();
        TabelData tabel = new TabelData(cols).ratakanTengah(0);
        for (int c = 2; c < cols.length; c++) {
            tabel.ratakanTengah(c);
        }
        tabel.lebarKolom(0, 42).lebarKolom(1, 190);
        for (int i = 0; i < standings.size(); i++) {
            tabel.tambah(aturan.ekstrakBarisTabel(i + 1, standings.get(i)));
        }
        tabel.setSorot(row -> row >= 0 && row < standings.size() && standings.get(row).isLolos());
        if (highlightPesertaId != null) {
            tabel.setBarisUser(row -> row >= 0 && row < standings.size()
                    && standings.get(row).getPeserta().getId() == highlightPesertaId);
        }

        JPanel wrap = new JPanel(new BorderLayout()) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(super.getPreferredSize().width,
                        tabel.getTableHeader().getPreferredSize().height + tabel.getRowCount() * tabel.getRowHeight());
            }
        };
        wrap.setOpaque(false);
        wrap.add(tabel.getTableHeader(), BorderLayout.NORTH);
        wrap.add(tabel, BorderLayout.CENTER);

        Kartu kartuKlasemen = new Kartu(new BorderLayout(0, 8));
        String judulTabel;
        if (fase.getTipeSkor() == TipeSkor.SKOR_SWISS_CATUR) {
            judulTabel = "Klasemen Sementara & Tie-Breaker (Direct -> Buchholz Cut-1 -> Buchholz -> SB)";
        } else if (fase.getAturanEliminasi() == AturanEliminasi.SWISS_3W_3L) {
            judulTabel = "Klasemen Swiss Stage (Target Lolos: " + fase.getTargetMenangLolos()
                    + "W | Gugur: " + fase.getBatasKalahGugur() + "L)";
        } else {
            judulTabel = "Klasemen Swiss Stage (" + fase.getJumlahRonde() + " Ronde — Top "
                    + fase.getBatasLolos() + " Lolos)";
        }
        kartuKlasemen.add(EllipsisLabel.bold(judulTabel, 15f), BorderLayout.NORTH);
        kartuKlasemen.add(wrap, BorderLayout.CENTER);
        kartuKlasemen.setAlignmentX(LEFT_ALIGNMENT);
        stack.add(kartuKlasemen);

        add(stack, BorderLayout.NORTH);
    }

    private Kartu buatKartuMeja(
            FaseTurnamen fase,
            Pertandingan m,
            boolean editable,
            Integer highlightPesertaId,
            Consumer<Pertandingan> onMatchClick) {
        boolean userIn = highlightPesertaId != null && m.melibatkanPeserta(highlightPesertaId);
        Kartu c = new Kartu(new BorderLayout(8, 4))
                .warna(userIn ? Tema.KARTU_HOVER : Tema.KARTU_NORMAL,
                        userIn ? Tema.MERAH : Tema.BORDER_NORMAL)
                .lengkung(10)
                .tebalGaris(userIn ? 1.8f : 1f);
        c.setBorder(Tema.padding(10, 14, 10, 14));

        HasilPesertaMatch s1 = m.getSlot(1);
        HasilPesertaMatch s2 = m.getSlot(2);
        boolean isCatur = fase.getTipeSkor() == TipeSkor.SKOR_SWISS_CATUR;
        String n1 = s1 != null ? (isCatur ? "[Putih] " : "") + s1.getNamaTampilan() : "-";
        String n2 = s2 != null ? s2.getNamaTampilan() + (isCatur ? " [Hitam]" : "") : "BYE";

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        String poolInfo = (m.getKodeGrupAtauLobby() != null && !m.getKodeGrupAtauLobby().isBlank())
                ? " • " + m.getKodeGrupAtauLobby() : "";
        top.add(EllipsisLabel.bold("Meja " + m.getSlotUrutan() + " (" + m.getKodeMatch() + ")" + poolInfo, 11f),
                BorderLayout.CENTER);
        JPanel badges = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        badges.setOpaque(false);
        if (userIn) {
            badges.add(new Lencana("ANDA", Lencana.Jenis.AKTIF_UTAMA));
        }
        badges.add(Lencana.dariStatus(m.isSelesai() ? "SELESAI" : "SIAP"));
        top.add(badges, BorderLayout.EAST);

        String hasilTeks = m.isSelesai()
                ? (isCatur && m.getCatatanHasil() != null ? m.getCatatanHasil() : m.teksSkorH2H())
                : "vs";
        EllipsisLabel lblPair = EllipsisLabel.bold(n1 + "   " + hasilTeks + "   " + n2, 12.5f);
        c.add(top, BorderLayout.NORTH);
        c.add(lblPair, BorderLayout.CENTER);

        if ((editable || onMatchClick != null) && m.getDaftarHasil().size() == 2) {
            c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            c.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    c.warna(Tema.KARTU_HOVER, Tema.MERAH).tebalGaris(1.8f);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    c.warna(userIn ? Tema.KARTU_HOVER : Tema.KARTU_NORMAL,
                            userIn ? Tema.MERAH : Tema.BORDER_NORMAL).tebalGaris(userIn ? 1.8f : 1f);
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    if (onMatchClick != null) {
                        onMatchClick.accept(m);
                    }
                }
            });
        }
        return c;
    }
}

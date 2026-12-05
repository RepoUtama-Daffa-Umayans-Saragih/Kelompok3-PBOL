package arenaforge.ui;

import arenaforge.Tema;
import arenaforge.model.BarisKlasemen;
import arenaforge.model.FaseTurnamen;
import arenaforge.model.HasilPesertaMatch;
import arenaforge.model.ModeKunciJuara;
import arenaforge.model.ModeReseed;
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
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Komponen visual untuk Engine LOBBY_POINTS (Free Fire 12T, PUBG Mobile 16T, MCGG 8P Solo):
 * Grid kartu Pot/Lobby yang bisa diklik langsung oleh Panitia untuk input peringkat & kill,
 * diikuti tabel klasemen akumulasi poin lengkap dengan garis cutoff lolos.
 */
public class PanelLobbyPot extends JPanel {

    public PanelLobbyPot(
            FaseTurnamen fase,
            List<PesertaTurnamen> peserta,
            List<Pertandingan> matches,
            boolean editable,
            Integer highlightPesertaId,
            Consumer<Pertandingan> onMatchClick) {
        this(fase, peserta, matches, editable, highlightPesertaId, onMatchClick, null);
    }

    public PanelLobbyPot(
            FaseTurnamen fase,
            List<PesertaTurnamen> peserta,
            List<Pertandingan> matches,
            boolean editable,
            Integer highlightPesertaId,
            Consumer<Pertandingan> onMatchClick,
            Runnable onGenerateNextReseed) {
        super(new BorderLayout(0, 16));
        setOpaque(false);

        JPanel stack = new JPanel();
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.setOpaque(false);

        // Info aturan khusus Lobby (Champion Rush / Smash Rule / Checkmate / Point Rush / Snake Reseed)
        boolean adaRuleKunci = fase.isMatchPointMode()
                || fase.getModeKunciJuara() == ModeKunciJuara.POINT_RUSH_HEADSTART
                || fase.getModeReseed() != ModeReseed.TETAP;
        if (adaRuleKunci) {
            Kartu ruleBar = new Kartu(new BorderLayout(10, 4));
            ruleBar.warna(Tema.PERMUKAAN, Tema.MARUN);
            ruleBar.setBorder(Tema.padding(10, 14, 10, 14));
            String judulRule = fase.getModeKunciJuara().getLabel()
                    + (fase.getAmbangKunciJuara() > 0 ? " (Ambang: " + Pertandingan.formatAngka(fase.getAmbangKunciJuara()) + " pts)" : "")
                    + (fase.getMaksMatchKunci() > 0 ? " • Cap " + fase.getMaksMatchKunci() + " Match" : "");
            EllipsisLabel lblRule = EllipsisLabel.bold(judulRule, 12.5f);
            lblRule.setIcon(StatusIcons.bolt(15, Tema.MERAH));
            lblRule.setIconTextGap(8);
            ruleBar.add(lblRule, BorderLayout.CENTER);
            ruleBar.add(Lencana.dariStatus(fase.isMatchPointMode() ? "ELIGIBLE RULE AKTIF" : fase.getModeReseed().getLabel()),
                    BorderLayout.EAST);
            ruleBar.setAlignmentX(LEFT_ALIGNMENT);
            ruleBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, Math.max(44, ruleBar.getPreferredSize().height)));
            stack.add(ruleBar);
            stack.add(Box.createVerticalStrut(10));
        }

        int maxRonde = matches.stream().mapToInt(Pertandingan::getRondeKe).max().orElse(0);
        boolean rondeBerjalanSelesai = !matches.isEmpty() && matches.stream()
                .filter(m -> m.getRondeKe() == maxRonde).allMatch(Pertandingan::isSelesai);
        boolean bisaReseed = editable && onGenerateNextReseed != null
                && fase.getModeReseed() == ModeReseed.SNAKE_RESEED
                && rondeBerjalanSelesai && maxRonde < fase.getJumlahRonde();

        EllipsisLabel lblTopLobby = EllipsisLabel.bold("Daftar Room / Match Lobby (" + matches.size() + " Match)"
                + (editable ? (fase.getTipeSkor() == TipeSkor.SKOR_SOLO_LOBBY
                        ? " — Klik kartu match untuk input peringkat"
                        : " — Klik kartu match untuk input peringkat & kill") : ""), 15f);
        JPanel topLobby;
        if (bisaReseed) {
            Tombol btnReseed = new Tombol("Generate Ronde Reseed " + (maxRonde + 1), Tombol.Jenis.UTAMA,
                    NavIcons.plus(14, Tema.TEKS));
            btnReseed.addActionListener(e -> onGenerateNextReseed.run());
            topLobby = new ResponsiveHeaderPanel(lblTopLobby, btnReseed, 10, 6, 260);
        } else {
            topLobby = new JPanel(new BorderLayout());
            topLobby.setOpaque(false);
            topLobby.add(lblTopLobby, BorderLayout.CENTER);
        }
        topLobby.setAlignmentX(LEFT_ALIGNMENT);
        stack.add(topLobby);
        stack.add(Box.createVerticalStrut(10));

        ResponsiveGridPanel gridLobby = new ResponsiveGridPanel(250, 3, 14, 14);
        for (Pertandingan m : matches) {
            gridLobby.add(buatKartuLobby(m, editable, highlightPesertaId, onMatchClick));
        }
        gridLobby.setAlignmentX(LEFT_ALIGNMENT);
        stack.add(gridLobby);
        stack.add(Box.createVerticalStrut(20));

        // Klasemen Akumulasi Poin
        StandingsService standingsService = new StandingsService();
        Map<String, List<BarisKlasemen>> map = standingsService.hitungKlasemenFase(null, fase, peserta, matches);
        AturanSkor aturanSkor = fase.getAturanSkor();

        for (Map.Entry<String, List<BarisKlasemen>> entry : map.entrySet()) {
            stack.add(buatKartuKlasemen(entry.getKey(), entry.getValue(), aturanSkor, highlightPesertaId));
            stack.add(Box.createVerticalStrut(14));
        }
        add(stack, BorderLayout.NORTH);
    }

    private Kartu buatKartuLobby(
            Pertandingan m,
            boolean editable,
            Integer highlightPesertaId,
            Consumer<Pertandingan> onMatchClick) {
        boolean userIn = highlightPesertaId != null && m.melibatkanPeserta(highlightPesertaId);
        Kartu card = new Kartu(new BorderLayout(0, 8))
                .warna(userIn ? Tema.KARTU_HOVER : Tema.KARTU_NORMAL,
                        userIn ? Tema.MERAH : Tema.BORDER_NORMAL)
                .tebalGaris(userIn ? 1.8f : 1f);
        card.setBorder(Tema.padding(14, 16, 14, 16));

        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setOpaque(false);
        header.add(EllipsisLabel.bold(m.getKodeMatch() + " • " + m.getKodeGrupAtauLobby(), 13f), BorderLayout.CENTER);

        JPanel badges = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        badges.setOpaque(false);
        if (userIn) {
            badges.add(new Lencana("TIM ANDA", Lencana.Jenis.AKTIF_UTAMA));
        }
        badges.add(Lencana.dariStatus(m.isSelesai() ? "SELESAI" : "SIAP"));
        header.add(badges, BorderLayout.EAST);

        JPanel isi = new JPanel();
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setOpaque(false);
        isi.add(Tema.redup("Match #" + m.getRondeKe() + " • " + m.getDaftarHasil().size() + " Peserta", Font.PLAIN, 12f));
        isi.add(Box.createVerticalStrut(6));

        if (m.isSelesai()) {
            List<HasilPesertaMatch> sorted = new ArrayList<>(m.getDaftarHasil());
            sorted.sort(Comparator.comparingInt(h -> h.getPeringkatLobby() != null ? h.getPeringkatLobby() : 99));
            for (int i = 0; i < Math.min(3, sorted.size()); i++) {
                HasilPesertaMatch h = sorted.get(i);
                String baris = "#" + h.getPeringkatLobby() + " " + h.getNamaTampilan()
                        + " (" + Pertandingan.formatAngka(h.getPoinDiperoleh()) + " pts"
                        + (h.getJumlahKill() > 0 ? ", " + h.getJumlahKill() + "K" : "") + ")";
                JLabel lbl = Tema.label(baris, i == 0 ? Font.BOLD : Font.PLAIN, 12f);
                if (i == 0) {
                    lbl.setIcon(StatusIcons.crown(13, Tema.MERAH));
                    lbl.setIconTextGap(6);
                }
                if (highlightPesertaId != null && highlightPesertaId.equals(h.getPesertaId())) {
                    lbl.setForeground(Tema.MERAH);
                } else if (i > 0) {
                    lbl.setForeground(Tema.TEKS_REDUP);
                }
                isi.add(lbl);
            }
        } else {
            isi.add(Tema.redup("Menunggu hasil lobby dicatat...", Font.ITALIC, 12f));
        }

        card.add(header, BorderLayout.NORTH);
        card.add(isi, BorderLayout.CENTER);
        if (editable) {
            card.add(Tema.label("Klik untuk input skor lobby →", Font.BOLD, 11f), BorderLayout.SOUTH);
        }

        if (editable || onMatchClick != null) {
            card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            card.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    card.warna(Tema.KARTU_HOVER, Tema.MERAH).tebalGaris(1.8f);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    card.warna(userIn ? Tema.KARTU_HOVER : Tema.KARTU_NORMAL,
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
        return card;
    }

    private Kartu buatKartuKlasemen(
            String judul,
            List<BarisKlasemen> rows,
            AturanSkor aturanSkor,
            Integer highlightPesertaId) {
        String[] cols = aturanSkor.kolomKlasemen();
        TabelData tabel = new TabelData(cols).ratakanTengah(0);
        for (int c = 2; c < cols.length; c++) {
            tabel.ratakanTengah(c);
        }
        tabel.lebarKolom(0, 42).lebarKolom(1, 190);
        int cutoff = 0;
        List<String> eligibleNames = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            BarisKlasemen b = rows.get(i);
            tabel.tambah(aturanSkor.ekstrakBarisTabel(i + 1, b));
            if (b.isLolos()) {
                cutoff++;
            }
            if (b.isEligibleKunciJuara()) {
                eligibleNames.add(b.getPeserta().getNamaTampilan());
            }
        }
        tabel.setSorot(r -> r >= 0 && r < rows.size() && (rows.get(r).isLolos() || rows.get(r).isEligibleKunciJuara()));
        if (highlightPesertaId != null) {
            tabel.setBarisUser(r -> r >= 0 && r < rows.size() && rows.get(r).getPeserta().getId() == highlightPesertaId);
        }
        if (cutoff > 0 && cutoff < rows.size()) {
            tabel.setBatasLolos(cutoff);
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

        Kartu kartu = new Kartu(new BorderLayout(0, 10));
        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        top.add(EllipsisLabel.bold(judul + " — Akumulasi Poin", 15f), BorderLayout.CENTER);
        JPanel badges = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        badges.setOpaque(false);
        if (!eligibleNames.isEmpty()) {
            badges.add(Lencana.dariStatus("ELIGIBLE: " + eligibleNames.size() + " Peserta"));
        }
        if (cutoff > 0 && cutoff < rows.size()) {
            badges.add(new Lencana("Top " + cutoff + " Lolos", Lencana.Jenis.LOLOS));
        }
        top.add(badges, BorderLayout.EAST);
        kartu.add(top, BorderLayout.NORTH);
        kartu.add(wrap, BorderLayout.CENTER);
        kartu.setAlignmentX(LEFT_ALIGNMENT);
        return kartu;
    }
}

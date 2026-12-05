package arenaforge.ui;

import arenaforge.Tema;
import arenaforge.model.BarisKlasemen;
import arenaforge.model.FaseTurnamen;
import arenaforge.model.HasilPesertaMatch;
import arenaforge.model.Pertandingan;
import arenaforge.model.PesertaTurnamen;
import arenaforge.model.TipeSkor;
import arenaforge.model.skor.AturanSkor;
import arenaforge.service.StandingsService;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Komponen visual untuk Fase GROUP_ROBIN (Liga / Group Stage):
 * Menampilkan kartu klasemen per grup (lengkap dengan batas cutoff lolos & highlight user)
 * serta daftar laga yang bisa diklik langsung oleh Panitia untuk input skor.
 */
public class PanelKlasemenGrup extends JPanel {

    public PanelKlasemenGrup(
            FaseTurnamen fase,
            List<PesertaTurnamen> peserta,
            List<Pertandingan> matches,
            boolean editable,
            Integer highlightPesertaId,
            Consumer<Pertandingan> onMatchClick) {
        super(new BorderLayout(0, 16));
        setOpaque(false);

        JPanel stack = new JPanel();
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.setOpaque(false);

        StandingsService standingsService = new StandingsService();
        Map<String, List<BarisKlasemen>> perGrup = standingsService.hitungKlasemenFase(null, fase, peserta, matches);
        AturanSkor aturanSkor = fase.getAturanSkor();

        int cols = perGrup.size() > 1 ? 2 : 1;
        ResponsiveGridPanel gridGrup = new ResponsiveGridPanel(380, cols, 16, 16);

        for (Map.Entry<String, List<BarisKlasemen>> entry : perGrup.entrySet()) {
            gridGrup.add(buatKartuGrup(entry.getKey(), entry.getValue(), aturanSkor, highlightPesertaId));
        }
        gridGrup.setAlignmentX(LEFT_ALIGNMENT);
        stack.add(gridGrup);
        stack.add(Box.createVerticalStrut(18));

        // Daftar Pertandingan Fase Grup
        EllipsisLabel lblJudulMatch = EllipsisLabel.bold("Jadwal & Hasil Pertandingan " + fase.getNamaFase()
                + (editable ? " (Klik pertandingan untuk input/ubah skor)" : ""), 15f);
        lblJudulMatch.setAlignmentX(LEFT_ALIGNMENT);
        stack.add(lblJudulMatch);
        stack.add(Box.createVerticalStrut(10));

        Map<String, List<Pertandingan>> matchByGrup = new LinkedHashMap<>();
        for (Pertandingan m : matches) {
            String g = m.getKodeGrupAtauLobby() == null || m.getKodeGrupAtauLobby().isBlank() ? "Pertandingan" : m.getKodeGrupAtauLobby();
            matchByGrup.computeIfAbsent(g, k -> new ArrayList<>()).add(m);
        }

        boolean catur = fase.getTipeSkor() == TipeSkor.SKOR_SWISS_CATUR;
        for (Map.Entry<String, List<Pertandingan>> entry : matchByGrup.entrySet()) {
            ResponsiveGridPanel gridM = new ResponsiveGridPanel(310, 2, 12, 10);
            for (Pertandingan m : entry.getValue()) {
                gridM.add(buatKartuMatchH2H(m, editable, highlightPesertaId, catur, onMatchClick));
            }
            Kartu cardMatch = new Kartu(new BorderLayout(0, 8));
            cardMatch.add(Tema.label(entry.getKey(), Font.BOLD, 14f), BorderLayout.NORTH);
            cardMatch.add(gridM, BorderLayout.CENTER);
            cardMatch.setAlignmentX(LEFT_ALIGNMENT);
            stack.add(cardMatch);
            stack.add(Box.createVerticalStrut(12));
        }

        add(stack, BorderLayout.NORTH);
    }

    private Kartu buatKartuGrup(
            String namaGrup,
            List<BarisKlasemen> rows,
            AturanSkor aturanSkor,
            Integer highlightPesertaId) {
        String[] cols = aturanSkor.kolomKlasemen();
        TabelData tabel = new TabelData(cols).ratakanTengah(0);
        for (int c = 2; c < cols.length; c++) {
            tabel.ratakanTengah(c);
        }
        tabel.lebarKolom(0, 36).lebarKolom(1, 165);

        int cutoff = 0;
        for (int i = 0; i < rows.size(); i++) {
            BarisKlasemen b = rows.get(i);
            tabel.tambah(aturanSkor.ekstrakBarisTabel(i + 1, b));
            if (b.isLolos()) {
                cutoff++;
            }
        }
        tabel.setSorot(row -> row >= 0 && row < rows.size() && rows.get(row).isLolos());
        if (highlightPesertaId != null) {
            tabel.setBarisUser(row -> row >= 0 && row < rows.size()
                    && rows.get(row).getPeserta().getId() == highlightPesertaId);
        }
        if (cutoff > 0 && cutoff < rows.size()) {
            tabel.setBatasLolos(cutoff);
        }

        JPanel panelTabel = new JPanel(new BorderLayout()) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(super.getPreferredSize().width,
                        tabel.getTableHeader().getPreferredSize().height + tabel.getRowCount() * tabel.getRowHeight());
            }
        };
        panelTabel.setOpaque(false);
        panelTabel.add(tabel.getTableHeader(), BorderLayout.NORTH);
        panelTabel.add(tabel, BorderLayout.CENTER);

        Kartu kartu = new Kartu(new BorderLayout(0, 8));
        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setOpaque(false);
        header.add(EllipsisLabel.bold(namaGrup, 15f), BorderLayout.CENTER);
        if (cutoff > 0 && cutoff < rows.size()) {
            header.add(new Lencana("Top " + cutoff + " Lolos", Lencana.Jenis.LOLOS), BorderLayout.EAST);
        }
        kartu.add(header, BorderLayout.NORTH);
        kartu.add(panelTabel, BorderLayout.CENTER);
        return kartu;
    }

    private Kartu buatKartuMatchH2H(
            Pertandingan m,
            boolean editable,
            Integer highlightPesertaId,
            boolean catur,
            Consumer<Pertandingan> onMatchClick) {
        boolean userMatch = highlightPesertaId != null && m.melibatkanPeserta(highlightPesertaId);
        Kartu c = new Kartu(new BorderLayout(10, 4))
                .warna(userMatch ? Tema.KARTU_HOVER : Tema.KARTU_NORMAL,
                        userMatch ? Tema.MERAH : Tema.BORDER_NORMAL)
                .lengkung(10)
                .tebalGaris(userMatch ? 1.8f : 1f);
        c.setBorder(Tema.padding(10, 14, 10, 14));

        HasilPesertaMatch s1 = m.getSlot(1);
        HasilPesertaMatch s2 = m.getSlot(2);
        String n1 = s1 != null ? s1.getNamaTampilan() : "TBD";
        String n2 = s2 != null ? s2.getNamaTampilan() : "TBD";
        if (catur) {
            if (!"TBD".equalsIgnoreCase(n1) && !"BYE".equalsIgnoreCase(n1)) {
                n1 = "[Putih] " + n1;
            }
            if (!"TBD".equalsIgnoreCase(n2) && !"BYE".equalsIgnoreCase(n2)) {
                n2 = n2 + " [Hitam]";
            }
        }

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        String head = m.getKodeMatch()
                + (m.getCatatanHasil() != null && !m.getCatatanHasil().isBlank() ? " • " + m.getCatatanHasil() : "");
        top.add(EllipsisLabel.plain(head, 11f, Tema.TEKS_REDUP), BorderLayout.CENTER);
        JPanel badges = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        badges.setOpaque(false);
        if (userMatch) {
            badges.add(new Lencana("TIM ANDA", Lencana.Jenis.AKTIF_UTAMA));
        }
        badges.add(Lencana.dariStatus(m.isSelesai() ? "SELESAI" : "SIAP"));
        top.add(badges, BorderLayout.EAST);

        EllipsisLabel lblMatch = EllipsisLabel.bold(n1 + "   " + m.teksSkorH2H() + "   " + n2, 13f);
        c.add(top, BorderLayout.NORTH);
        c.add(lblMatch, BorderLayout.CENTER);

        if (editable || onMatchClick != null) {
            c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            c.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    c.warna(Tema.KARTU_HOVER, Tema.MERAH).tebalGaris(1.8f);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    c.warna(userMatch ? Tema.KARTU_HOVER : Tema.KARTU_NORMAL,
                            userMatch ? Tema.MERAH : Tema.BORDER_NORMAL).tebalGaris(userMatch ? 1.8f : 1f);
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

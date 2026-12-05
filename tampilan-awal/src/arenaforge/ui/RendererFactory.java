package arenaforge.ui;

import arenaforge.Tema;
import arenaforge.model.FaseTurnamen;
import arenaforge.model.Pertandingan;
import arenaforge.model.PesertaTurnamen;
import arenaforge.model.TipeSkor;
import arenaforge.ui.icons.NavIcons;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/**
 * RendererFactory: Memetakan TipeFase secara polimorfik menjadi komponen Swing interaktif
 * (KanvasBagan dengan zoom toolbar, PanelKlasemenGrup, PanelPairingSwiss, PanelLobbyPot,
 * PanelGslGroup, atau PanelArenaTimed).
 */
public final class RendererFactory {
    private RendererFactory() {
    }

    public static JComponent buatKomponenFase(
            FaseTurnamen fase,
            List<PesertaTurnamen> peserta,
            List<Pertandingan> matches,
            boolean editable,
            Integer highlightPesertaId,
            Consumer<Pertandingan> onMatchClick,
            Runnable onGenerateNextSwissRound) {
        if (fase == null) {
            return new EmptyStatePanel("Fase Belum Dipilih", "Pilih salah satu fase pada Stage Pipeline di atas.", null, null);
        }
        return switch (fase.getTipeFase()) {
            case KNOCKOUT, GAUNTLET -> {
                boolean catur = fase.getTipeSkor() == TipeSkor.SKOR_SWISS_CATUR
                        || fase.getTipeSkor() == TipeSkor.SKOR_ARENA_STREAK;
                KanvasBagan kanvas = new KanvasBagan(matches, editable, highlightPesertaId, catur, onMatchClick);
                yield buatBaganDenganZoom(kanvas);
            }
            case GROUP_ROBIN, TEAM_MATCH_SERIES -> {
                JPanel p = new PanelKlasemenGrup(fase, peserta, matches, editable, highlightPesertaId, onMatchClick);
                PanelGulir wrap = new PanelGulir(new BorderLayout());
                wrap.setBackground(Tema.HITAM);
                wrap.setBorder(Tema.padding(4, 4, 28, 8));
                wrap.add(p, BorderLayout.NORTH);
                yield Tema.gulir(wrap);
            }
            case SWISS -> {
                JPanel p = new PanelPairingSwiss(fase, peserta, matches, editable, highlightPesertaId,
                        onMatchClick, onGenerateNextSwissRound);
                PanelGulir wrap = new PanelGulir(new BorderLayout());
                wrap.setBackground(Tema.HITAM);
                wrap.setBorder(Tema.padding(4, 4, 28, 8));
                wrap.add(p, BorderLayout.NORTH);
                yield Tema.gulir(wrap);
            }
            case LOBBY_POINTS -> {
                JPanel p = new PanelLobbyPot(fase, peserta, matches, editable, highlightPesertaId,
                        onMatchClick, onGenerateNextSwissRound);
                PanelGulir wrap = new PanelGulir(new BorderLayout());
                wrap.setBackground(Tema.HITAM);
                wrap.setBorder(Tema.padding(4, 4, 28, 8));
                wrap.add(p, BorderLayout.NORTH);
                yield Tema.gulir(wrap);
            }
            case GSL_GROUP -> new PanelGslGroup(fase, peserta, matches, editable, highlightPesertaId, onMatchClick);
            case ARENA_TIMED -> new PanelArenaTimed(fase, peserta, matches, editable, highlightPesertaId,
                    onMatchClick, onGenerateNextSwissRound);
        };
    }

    private static JComponent buatBaganDenganZoom(KanvasBagan kanvas) {
        JScrollPane gulir = Tema.gulir(kanvas);
        gulir.getViewport().setBackground(Tema.HITAM);

        Kartu zoomBar = new Kartu(new FlowLayout(FlowLayout.CENTER, 4, 4))
                .warna(Tema.SURFACE_2, Tema.BORDER_AKTIF)
                .lengkung(10);
        zoomBar.setBorder(Tema.padding(2, 6, 2, 6));

        JLabel lblZoom = Tema.label("100%", java.awt.Font.BOLD, 11.5f);
        lblZoom.setFont(Tema.fontKode(11.5f));
        lblZoom.setBorder(Tema.padding(0, 6, 0, 6));

        Runnable refreshLabel = () -> lblZoom.setText(Math.round(kanvas.getZoomFactor() * 100) + "%");

        Tombol btnOut = new Tombol("", Tombol.Jenis.GHOST, NavIcons.zoomOut(14, Tema.TEKS)).kecil();
        btnOut.setToolTipText("Perkecil bagan");
        btnOut.setPreferredSize(new Dimension(30, 28));
        btnOut.addActionListener(e -> {
            kanvas.zoomOut();
            refreshLabel.run();
        });

        Tombol btnIn = new Tombol("", Tombol.Jenis.GHOST, NavIcons.zoomIn(14, Tema.TEKS)).kecil();
        btnIn.setToolTipText("Perbesar bagan");
        btnIn.setPreferredSize(new Dimension(30, 28));
        btnIn.addActionListener(e -> {
            kanvas.zoomIn();
            refreshLabel.run();
        });

        Tombol btnReset = new Tombol("", Tombol.Jenis.GHOST, NavIcons.resetView(14, Tema.TEKS_REDUP)).kecil();
        btnReset.setToolTipText("Reset zoom 100%");
        btnReset.setPreferredSize(new Dimension(30, 28));
        btnReset.addActionListener(e -> {
            kanvas.resetZoom();
            refreshLabel.run();
        });

        zoomBar.add(btnOut);
        zoomBar.add(lblZoom);
        zoomBar.add(btnIn);
        zoomBar.add(btnReset);

        JLayeredPane layered = new JLayeredPane() {
            @Override
            public void doLayout() {
                int w = getWidth();
                int h = getHeight();
                gulir.setBounds(0, 0, w, h);
                Dimension zb = zoomBar.getPreferredSize();
                zoomBar.setBounds(Math.max(12, w - zb.width - 18), Math.max(12, h - zb.height - 18), zb.width, zb.height);
            }
        };
        layered.setOpaque(true);
        layered.setBackground(Tema.HITAM);
        layered.add(gulir, JLayeredPane.DEFAULT_LAYER);
        layered.add(zoomBar, JLayeredPane.PALETTE_LAYER);
        return layered;
    }
}
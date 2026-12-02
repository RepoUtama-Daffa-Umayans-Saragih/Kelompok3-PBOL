package arenaforge.ui;

import arenaforge.Tema;
import arenaforge.model.FaseTurnamen;
import arenaforge.model.Pertandingan;
import arenaforge.model.PesertaTurnamen;
import java.awt.BorderLayout;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/**
 * RendererFactory: Memetakan TipeFase secara polimorfik menjadi komponen Swing interaktif
 * (KanvasBagan, PanelKlasemenGrup, PanelPairingSwiss, atau PanelLobbyPot).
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
                KanvasBagan kanvas = new KanvasBagan(matches, editable, highlightPesertaId, onMatchClick);
                JScrollPane gulir = Tema.gulir(kanvas);
                gulir.getViewport().setBackground(Tema.HITAM);
                yield gulir;
            }
            case GROUP_ROBIN, TEAM_MATCH_SERIES -> {
                JPanel p = new PanelKlasemenGrup(fase, peserta, matches, editable, highlightPesertaId, onMatchClick);
                JPanel wrap = new JPanel(new BorderLayout());
                wrap.setBackground(Tema.HITAM);
                wrap.setBorder(Tema.padding(4, 4, 12, 8));
                wrap.add(p, BorderLayout.NORTH);
                yield Tema.gulir(wrap);
            }
            case SWISS -> {
                JPanel p = new PanelPairingSwiss(fase, peserta, matches, editable, highlightPesertaId,
                        onMatchClick, onGenerateNextSwissRound);
                JPanel wrap = new JPanel(new BorderLayout());
                wrap.setBackground(Tema.HITAM);
                wrap.setBorder(Tema.padding(4, 4, 12, 8));
                wrap.add(p, BorderLayout.NORTH);
                yield Tema.gulir(wrap);
            }
            case LOBBY_POINTS -> {
                JPanel p = new PanelLobbyPot(fase, peserta, matches, editable, highlightPesertaId,
                        onMatchClick, onGenerateNextSwissRound);
                JPanel wrap = new JPanel(new BorderLayout());
                wrap.setBackground(Tema.HITAM);
                wrap.setBorder(Tema.padding(4, 4, 12, 8));
                wrap.add(p, BorderLayout.NORTH);
                yield Tema.gulir(wrap);
            }
            case GSL_GROUP -> new PanelGslGroup(fase, peserta, matches, editable, highlightPesertaId, onMatchClick);
            case ARENA_TIMED -> new PanelArenaTimed(fase, peserta, matches, editable, highlightPesertaId,
                    onMatchClick, onGenerateNextSwissRound);
        };
    }
}

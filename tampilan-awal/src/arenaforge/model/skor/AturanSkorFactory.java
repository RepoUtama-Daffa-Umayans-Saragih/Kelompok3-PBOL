package arenaforge.model.skor;

import arenaforge.model.TipeSkor;
import java.util.EnumMap;
import java.util.Map;

/** Factory Pattern untuk memetakan TipeSkor ke implementasi Strategy Pattern AturanSkor. */
public final class AturanSkorFactory {
    private static final Map<TipeSkor, AturanSkor> REGISTRY = new EnumMap<>(TipeSkor.class);

    static {
        REGISTRY.put(TipeSkor.SKOR_BO, new SkorBO());
        REGISTRY.put(TipeSkor.SKOR_GOL, new SkorGol());
        REGISTRY.put(TipeSkor.SKOR_SWISS_CATUR, new SkorSwissCatur());
        REGISTRY.put(TipeSkor.SKOR_BATTLE_ROYALE, new SkorBattleRoyale());
        REGISTRY.put(TipeSkor.SKOR_SOLO_LOBBY, new SkorSoloLobby());
        REGISTRY.put(TipeSkor.SKOR_ARENA_STREAK, new SkorArenaStreak());
        REGISTRY.put(TipeSkor.SKOR_TEAM_BOARD, new SkorTeamBoard());
    }

    private AturanSkorFactory() {
    }

    public static AturanSkor dariTipe(TipeSkor tipe) {
        if (tipe == null) {
            return REGISTRY.get(TipeSkor.SKOR_BO);
        }
        AturanSkor aturan = REGISTRY.get(tipe);
        if (aturan == null) {
            throw new IllegalArgumentException("Strategi skor tidak dikenali: " + tipe);
        }
        return aturan;
    }
}

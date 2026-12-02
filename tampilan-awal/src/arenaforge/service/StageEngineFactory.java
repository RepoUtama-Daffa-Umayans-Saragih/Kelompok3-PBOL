package arenaforge.service;

import arenaforge.model.TipeFase;
import java.util.EnumMap;
import java.util.Map;

/** Factory Pattern untuk memperoleh StageEngine sesuai TipeFase (8 Engine Polimorfik). */
public final class StageEngineFactory {
    private static final Map<TipeFase, StageEngine> REGISTRY = new EnumMap<>(TipeFase.class);

    static {
        REGISTRY.put(TipeFase.KNOCKOUT, new BracketGenerator());
        REGISTRY.put(TipeFase.GROUP_ROBIN, new GroupRobinEngine());
        REGISTRY.put(TipeFase.SWISS, new SwissPairingService());
        REGISTRY.put(TipeFase.LOBBY_POINTS, new LobbyPointsEngine());
        REGISTRY.put(TipeFase.GSL_GROUP, new GslGroupEngine());
        REGISTRY.put(TipeFase.GAUNTLET, new GauntletEngine());
        REGISTRY.put(TipeFase.ARENA_TIMED, new ArenaTimedEngine());
        REGISTRY.put(TipeFase.TEAM_MATCH_SERIES, new TeamSeriesEngine());
    }

    private StageEngineFactory() {
    }

    public static StageEngine dariTipe(TipeFase tipe) {
        if (tipe == null) {
            return REGISTRY.get(TipeFase.KNOCKOUT);
        }
        StageEngine engine = REGISTRY.get(tipe);
        if (engine == null) {
            throw new IllegalArgumentException("Engine fase tidak tersedia untuk: " + tipe);
        }
        return engine;
    }
}

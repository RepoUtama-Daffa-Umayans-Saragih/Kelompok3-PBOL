package arenaforge.model;

public enum TipeFase {
    KNOCKOUT("Knockout (Bagan Gugur)"),
    GROUP_ROBIN("Group Stage / Liga"),
    SWISS("Swiss System (Pairing)"),
    LOBBY_POINTS("Lobby Points (Pot 8/12/16/48/60)"),
    GSL_GROUP("GSL Group (4 Tim Double-Elim)"),
    GAUNTLET("Gauntlet / Stepladder (King of Hill)"),
    ARENA_TIMED("Timed Arena (Durasi & Streak)"),
    TEAM_MATCH_SERIES("Team Match Series (Multi-Papan)");

    private final String label;

    TipeFase(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}

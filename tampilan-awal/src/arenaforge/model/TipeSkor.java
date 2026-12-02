package arenaforge.model;

public enum TipeSkor {
    SKOR_BO("Best-Of / First-To (BO/FT)"),
    SKOR_GOL("Skor Gol (3-1-0 + 2-Leg/ET/Penalti)"),
    SKOR_SWISS_CATUR("Skor Catur (1/0.5/0 + BH Cut-1/SB/Armageddon)"),
    SKOR_BATTLE_ROYALE("Battle Royale (Placement + Kill + FFWS/SUPER)"),
    SKOR_SOLO_LOBBY("Solo/Duo Lobby (Peringkat 1-8 + Checkmate)"),
    SKOR_ARENA_STREAK("Arena Timed (2-1-0 + Flame Streak + Berserk)"),
    SKOR_TEAM_BOARD("Team Board / Series (Match 2-1-0 + Board Pts)");

    private final String label;

    TipeSkor(String label) {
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

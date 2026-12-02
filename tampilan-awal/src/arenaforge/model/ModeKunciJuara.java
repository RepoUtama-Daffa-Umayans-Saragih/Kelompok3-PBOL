package arenaforge.model;

public enum ModeKunciJuara {
    TIDAK_ADA("Akumulasi Poin Standar"),
    CHAMPION_RUSH("Champion Rush (Ambang Poin + Booyah)"),
    SMASH_RULE("Smash Rule (Ambang Poin + WWCD)"),
    CHECKMATE("Checkmate (Ambang Poin + Finis #1)"),
    POINT_RUSH_HEADSTART("Point Rush (Konversi Headstart)");

    private final String label;

    ModeKunciJuara(String label) {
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

package arenaforge.model;

public enum AturanEliminasi {
    GUGUR_1X("Single Elimination (1x Kalah Gugur)"),
    GUGUR_2X("Double Elimination (Upper & Lower)"),
    GUGUR_2X_RESET("Double Elim + Bracket Reset (GF Set 2)"),
    HYBRID_PLAYOFF("Hybrid Playoff (Play-In 1x -> DE)"),
    CUTOFF_KLASEMEN("Cutoff Klasemen (Top X Lolos)"),
    TANPA_GUGUR_SWISS("Swiss Penuh / Arena (Tanpa Gugur)"),
    SWISS_3W_3L("Swiss Ambang (3 Menang / 3 Kalah)");

    private final String label;

    AturanEliminasi(String label) {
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

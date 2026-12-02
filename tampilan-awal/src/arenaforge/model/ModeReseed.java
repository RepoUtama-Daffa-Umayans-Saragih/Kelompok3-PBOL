package arenaforge.model;

public enum ModeReseed {
    TETAP("Pot / Lobby Tetap"),
    SNAKE_RESEED("Snake Reseed per Ronde"),
    ROTASI_GRUP("Rotasi 3 Grup (A+B / B+C / A+C)");

    private final String label;

    ModeReseed(String label) {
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

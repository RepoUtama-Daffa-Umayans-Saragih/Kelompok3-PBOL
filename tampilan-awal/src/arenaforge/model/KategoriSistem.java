package arenaforge.model;

public enum KategoriSistem {
    PRO_RESMI("Pro Resmi"),
    KUALIFIKASI("Kualifikasi"),
    MODE_ALTERNATIF("Mode Alternatif"),
    KOMUNITAS("Komunitas");

    private final String label;

    KategoriSistem(String label) {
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

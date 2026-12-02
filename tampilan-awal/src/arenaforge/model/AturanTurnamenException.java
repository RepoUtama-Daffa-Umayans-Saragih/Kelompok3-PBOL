package arenaforge.model;

/** Dilempar bila suatu operasi melanggar aturan turnamen, roster, atau skor. */
public class AturanTurnamenException extends Exception {
    public AturanTurnamenException(String pesan) {
        super(pesan);
    }

    public AturanTurnamenException(String pesan, Throwable cause) {
        super(pesan, cause);
    }
}

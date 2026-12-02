package arenaforge.ui;

import arenaforge.db.DatabaseConnection;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Window;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

/**
 * Menjalankan operasi database/service di background thread (SwingWorker)
 * agar Event Dispatch Thread (EDT) tetap responsif tanpa freeze.
 */
public final class DbTask {
    private DbTask() {
    }

    public static <T> void run(
            Component anchor,
            Callable<T> backgroundWork,
            Consumer<T> onSuccess) {
        run(anchor, backgroundWork, onSuccess, err -> {
            String msg = DatabaseConnection.pesanErrorRamah(err);
            Pesan.galat(anchor, "Koneksi Database", msg);
        });
    }

    public static <T> void run(
            Component anchor,
            Callable<T> backgroundWork,
            Consumer<T> onSuccess,
            Consumer<Throwable> onError) {
        Window win = anchor instanceof Window w ? w : (anchor == null ? null : SwingUtilities.getWindowAncestor(anchor));
        if (win != null) {
            win.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        }

        new SwingWorker<T, Void>() {
            private Throwable failure;

            @Override
            protected T doInBackground() {
                try {
                    return backgroundWork.call();
                } catch (Throwable t) {
                    this.failure = t;
                    return null;
                }
            }

            @Override
            protected void done() {
                if (win != null) {
                    win.setCursor(Cursor.getDefaultCursor());
                }
                if (failure != null) {
                    if (onError != null) {
                        onError.accept(failure);
                    }
                    return;
                }
                try {
                    T result = get();
                    if (onSuccess != null) {
                        onSuccess.accept(result);
                    }
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    if (onError != null) {
                        onError.accept(cause);
                    }
                }
            }
        }.execute();
    }
}

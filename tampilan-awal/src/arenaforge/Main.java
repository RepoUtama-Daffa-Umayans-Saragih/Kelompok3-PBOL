package arenaforge;

import arenaforge.model.RoleAkun;
import arenaforge.model.UserAccount;
import arenaforge.user.UserFrame;
import javax.swing.SwingUtilities;

/** Titik masuk utama ArenaForge (100% Native Java Swing + MariaDB JDBC). */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Tema.terapkan();
            mulai();
        });
    }

    public static void mulai() {
        UserAccount user = new LoginDialog().tampilkan();
        if (user == null) {
            System.exit(0);
        }
        SessionContext.setCurrentUser(user);
        if (user.getRoleAkun() == RoleAkun.USER) {
            new UserFrame().setVisible(true);
        } else {
            new MainFrame().setVisible(true);
        }
    }
}

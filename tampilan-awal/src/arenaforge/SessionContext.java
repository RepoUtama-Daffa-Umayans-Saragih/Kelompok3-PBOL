package arenaforge;

import arenaforge.model.RoleAkun;
import arenaforge.model.UserAccount;

/** Konteks sesi pengguna yang sedang login (Panitia, User/Player, atau Penonton). */
public final class SessionContext {
    private static UserAccount currentUser;

    private SessionContext() {
    }

    public static void setCurrentUser(UserAccount user) {
        currentUser = user;
    }

    public static UserAccount getCurrentUser() {
        return currentUser;
    }

    public static boolean isPanitia() {
        return currentUser != null && currentUser.getRoleAkun() == RoleAkun.PANITIA;
    }

    public static boolean isPlayer() {
        return currentUser != null && currentUser.getRoleAkun() == RoleAkun.USER;
    }

    public static boolean isPenonton() {
        return currentUser == null || currentUser.getRoleAkun() == RoleAkun.PENONTON;
    }

    public static void clear() {
        currentUser = null;
    }
}

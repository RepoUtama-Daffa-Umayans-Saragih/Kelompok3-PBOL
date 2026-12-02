package arenaforge.service;

import arenaforge.dao.UserDAO;
import arenaforge.db.PasswordUtil;
import arenaforge.model.AturanTurnamenException;
import arenaforge.model.RoleAkun;
import arenaforge.model.UserAccount;
import java.sql.SQLException;

/** Layanan autentikasi dan registrasi pengguna ke MariaDB. */
public class AuthService {
    private final UserDAO userDAO = new UserDAO();

    public UserAccount login(String username, char[] password, RoleAkun targetRole)
            throws AturanTurnamenException, SQLException {
        if (targetRole == RoleAkun.PENONTON) {
            return new UserAccount(0, "penonton", "Penonton Tamu", RoleAkun.PENONTON, 1200);
        }
        if (username == null || username.isBlank() || password == null || password.length == 0) {
            throw new AturanTurnamenException("Username dan password wajib diisi.");
        }
        UserDAO.AuthRecord auth = userDAO.findAuthByUsername(username);
        String plain = new String(password);
        boolean cocok = auth != null && PasswordUtil.verify(plain, auth.passwordHash());
        if (!cocok) {
            throw new AturanTurnamenException("Username atau password salah.");
        }
        UserAccount acc = auth.account();
        if (targetRole == RoleAkun.PANITIA && acc.getRoleAkun() != RoleAkun.PANITIA) {
            throw new AturanTurnamenException("Akun \"" + acc.getUsername() + "\" terdaftar sebagai Player, bukan Panitia.");
        }
        if (targetRole == RoleAkun.USER && acc.getRoleAkun() == RoleAkun.PANITIA) {
            throw new AturanTurnamenException("Akun Panitia tidak dapat masuk lewat mode Player. Pilih mode Panitia.");
        }
        return acc;
    }

    public UserAccount registerPlayer(String username, String password, String namaLengkap)
            throws AturanTurnamenException, SQLException {
        if (username == null || username.trim().length() < 3) {
            throw new AturanTurnamenException("Username minimal 3 karakter.");
        }
        if (password == null || password.length() < 4) {
            throw new AturanTurnamenException("Password minimal 4 karakter.");
        }
        if (namaLengkap == null || namaLengkap.isBlank()) {
            throw new AturanTurnamenException("Nama lengkap wajib diisi.");
        }
        if (userDAO.findAuthByUsername(username) != null) {
            throw new AturanTurnamenException("Username \"" + username.trim() + "\" sudah dipakai.");
        }
        return userDAO.insertUser(username.trim(), password, namaLengkap.trim(), RoleAkun.USER, 1200);
    }
}

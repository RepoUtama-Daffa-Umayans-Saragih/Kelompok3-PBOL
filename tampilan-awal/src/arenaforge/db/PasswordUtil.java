package arenaforge.db;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utilitas hashing kata sandi memakai SHA-256 murni JDK standar.
 */
public final class PasswordUtil {
    private PasswordUtil() {
    }

    public static String sha256(String plain) {
        if (plain == null) {
            return "";
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(plain.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 tidak tersedia di runtime Java.", e);
        }
    }

    public static boolean verify(String plain, String expectedHash) {
        if (plain == null || expectedHash == null) {
            return false;
        }
        return sha256(plain).equalsIgnoreCase(expectedHash.trim());
    }
}

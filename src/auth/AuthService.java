
package auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Staff sign-in service.
 * Checks credentials without account locking or format restrictions.
 */
public class AuthService {

    private static final String USERNAME = "admin123";
    private static final String PASSWORD = "1234";

    public enum Result {
        SUCCESS,
        WRONG_CREDENTIALS
    }

    public static String usernameProblem(String username) {
        if (username == null || username.isBlank()) {
            return "Enter your username.";
        }

        return null;
    }

    public static String passwordProblem(String password) {
        if (password == null || password.isEmpty()) {
            return "Enter your password.";
        }

        return null;
    }

    public Result signIn(String username, char[] password) {

        boolean userOk = constantTimeEquals(USERNAME, username);

        boolean passOk = constantTimeEquals(
                PASSWORD,
                password == null ? "" : new String(password)
        );

        if (userOk && passOk) {
            return Result.SUCCESS;
        }

        return Result.WRONG_CREDENTIALS;
    }

    private static boolean constantTimeEquals(String expected, String actual) {
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                (actual == null ? "" : actual).getBytes(StandardCharsets.UTF_8)
        );
    }
}

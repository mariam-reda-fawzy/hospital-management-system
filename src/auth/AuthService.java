package auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;

/**
 * Staff sign-in: validates the username and password formats and checks them against the
 * single staff account. After {@link #MAX_ATTEMPTS} wrong passwords in a row the account is
 * locked for {@link #LOCK_TIME}.
 */
public class AuthService {

    public static final int MAX_ATTEMPTS = 3;
    public static final Duration LOCK_TIME = Duration.ofSeconds(30);

    public static final int USERNAME_MIN = 3;
    public static final int USERNAME_MAX = 20;
    public static final int PASSWORD_MIN = 4;
    public static final int PASSWORD_MAX = 32;

    private static final String USERNAME = "admin123";
    private static final String PASSWORD = "1234";

    public enum Result { SUCCESS, WRONG_CREDENTIALS, LOCKED }

    private int failedAttempts;
    private Instant lockedUntil = Instant.MIN;

    /** Returns what is wrong with the username, or null if its format is valid. */
    public static String usernameProblem(String username) {
        if (username == null || username.isBlank()) {
            return "Enter your username.";
        }
        if (!username.equals(username.trim()) || username.contains(" ")) {
            return "The username can't contain spaces.";
        }
        if (username.length() < USERNAME_MIN || username.length() > USERNAME_MAX) {
            return "The username must be " + USERNAME_MIN + " to " + USERNAME_MAX + " characters long.";
        }
        if (!Character.isLetter(username.charAt(0))) {
            return "The username must start with a letter.";
        }
        if (!username.matches("[A-Za-z0-9_]+")) {
            return "Use only letters, digits and underscores in the username.";
        }
        return null;
    }

    /** Returns what is wrong with the password, or null if its format is valid. */
    public static String passwordProblem(String password) {
        if (password == null || password.isEmpty()) {
            return "Enter your password.";
        }
        if (password.contains(" ")) {
            return "The password can't contain spaces.";
        }
        if (password.length() < PASSWORD_MIN) {
            return "The password must be at least " + PASSWORD_MIN + " characters long.";
        }
        if (password.length() > PASSWORD_MAX) {
            return "The password can be at most " + PASSWORD_MAX + " characters long.";
        }
        return null;
    }

    /**
     * Checks the credentials. Call only after both formats are valid.
     * Wrong attempts count towards the lock; a success resets the count.
     */
    public Result signIn(String username, char[] password) {
        if (isLocked()) {
            return Result.LOCKED;
        }
        boolean userOk = constantTimeEquals(USERNAME, username);
        boolean passOk = constantTimeEquals(PASSWORD, new String(password));
        if (userOk && passOk) {
            failedAttempts = 0;
            return Result.SUCCESS;
        }
        failedAttempts++;
        if (failedAttempts >= MAX_ATTEMPTS) {
            failedAttempts = 0;
            lockedUntil = Instant.now().plus(LOCK_TIME);
            return Result.LOCKED;
        }
        return Result.WRONG_CREDENTIALS;
    }

    public boolean isLocked() {
        return Instant.now().isBefore(lockedUntil);
    }

    /** Whole seconds until the lock ends (0 when not locked). */
    public long secondsLeft() {
        long ms = Duration.between(Instant.now(), lockedUntil).toMillis();
        return ms <= 0 ? 0 : (ms + 999) / 1000;
    }

    public int attemptsLeft() {
        return MAX_ATTEMPTS - failedAttempts;
    }

    private static boolean constantTimeEquals(String expected, String actual) {
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                (actual == null ? "" : actual).getBytes(StandardCharsets.UTF_8));
    }
}

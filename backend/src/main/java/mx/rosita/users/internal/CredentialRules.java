package mx.rosita.users.internal;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Reglas de nombres y credenciales. Clase pura: se prueba sin Spring.
 * Todas lanzan {@link IllegalArgumentException} con un mensaje que no incluye el valor secreto.
 */
public final class CredentialRules {

    static final int NAME_MAX_LENGTH = 60;
    static final int PASSWORD_MIN_LENGTH = 8;
    /** bcrypt solo usa los primeros 72 bytes. Se mide en bytes UTF-8: una "á" ocupa 2. */
    static final int PASSWORD_MAX_BYTES = 72;

    private static final Pattern USERNAME = Pattern.compile("[a-z0-9._-]{3,30}");
    private static final Pattern PIN = Pattern.compile("\\d{4,6}");

    private CredentialRules() {
    }

    public static String requireName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name is required");
        }
        String trimmed = name.strip();
        if (trimmed.length() > NAME_MAX_LENGTH) {
            throw new IllegalArgumentException("name must be at most %d characters".formatted(NAME_MAX_LENGTH));
        }
        return trimmed;
    }

    /** Se guarda en minúsculas: "Roberto" y "roberto" son el mismo usuario. */
    public static String requireUsername(String username) {
        String normalized = username == null ? "" : username.strip().toLowerCase(Locale.ROOT);
        if (!USERNAME.matcher(normalized).matches()) {
            throw new IllegalArgumentException("username must be 3-30 characters: letters, digits, '.', '_' or '-'");
        }
        return normalized;
    }

    public static String requirePassword(String password) {
        if (password == null || password.length() < PASSWORD_MIN_LENGTH) {
            throw new IllegalArgumentException("password must be at least %d characters".formatted(PASSWORD_MIN_LENGTH));
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > PASSWORD_MAX_BYTES) {
            throw new IllegalArgumentException("password must be at most %d bytes".formatted(PASSWORD_MAX_BYTES));
        }
        return password;
    }

    public static String requirePin(String pin) {
        if (pin == null || !PIN.matcher(pin).matches()) {
            throw new IllegalArgumentException("pin must be 4 to 6 digits");
        }
        return pin;
    }
}

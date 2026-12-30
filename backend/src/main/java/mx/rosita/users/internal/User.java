package mx.rosita.users.internal;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import mx.rosita.users.Role;
import mx.rosita.users.UserAccount;

/**
 * Usuario del sistema. Solo conoce hashes: convertir credenciales en hash es trabajo del servicio,
 * que tiene el {@code PasswordEncoder}.
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    private UUID id;

    private String name;

    @Enumerated(EnumType.STRING)
    private Role role;

    private String username;
    private String passwordHash;
    private String pinHash;
    private boolean active;
    private Instant createdAt;
    private Instant updatedAt;

    protected User() {
        // Para JPA
    }

    /**
     * @param username     ya validado y normalizado; obligatorio para el dueño, null para cajeros
     * @param passwordHash obligatorio para el dueño, null para cajeros
     */
    public static User create(String name, Role role, String username, String passwordHash, String pinHash,
            Instant now) {
        boolean hasLogin = username != null && passwordHash != null;
        if (role == Role.OWNER && !hasLogin) {
            throw new IllegalArgumentException("an owner needs a username and a password");
        }
        if (role == Role.CASHIER && (username != null || passwordHash != null)) {
            throw new IllegalArgumentException("a cashier has no username or password, only a PIN");
        }
        if (pinHash == null) {
            throw new IllegalArgumentException("pin is required");
        }

        var user = new User();
        user.id = UUID.randomUUID();
        user.name = name;
        user.role = role;
        user.username = username;
        user.passwordHash = passwordHash;
        user.pinHash = pinHash;
        user.active = true;
        user.createdAt = now;
        user.updatedAt = now;
        return user;
    }

    public UserAccount toAccount() {
        return new UserAccount(id, name, role, username, active);
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getPinHash() {
        return pinHash;
    }
}

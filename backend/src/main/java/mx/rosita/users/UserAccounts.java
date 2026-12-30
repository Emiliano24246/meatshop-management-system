package mx.rosita.users;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import mx.rosita.users.internal.CredentialRules;
import mx.rosita.users.internal.User;
import mx.rosita.users.internal.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Puerta de entrada al módulo de usuarios. */
@Service
public class UserAccounts {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    UserAccounts(UserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Da de alta un usuario. Valida las credenciales y guarda solo sus hashes.
     *
     * @throws IllegalArgumentException si los datos no son válidos o el usuario ya existe
     */
    @Transactional
    public UserAccount create(NewUser newUser) {
        String name = CredentialRules.requireName(newUser.name());
        String pinHash = passwordEncoder.encode(CredentialRules.requirePin(newUser.pin()));

        String username = null;
        String passwordHash = null;
        if (newUser.role() == Role.OWNER) {
            username = CredentialRules.requireUsername(newUser.username());
            if (users.existsByUsername(username)) {
                throw new IllegalArgumentException("username '%s' already exists".formatted(username));
            }
            passwordHash = passwordEncoder.encode(CredentialRules.requirePassword(newUser.password()));
        } else if (newUser.username() != null || newUser.password() != null) {
            throw new IllegalArgumentException("a cashier has no username or password, only a PIN");
        }

        User user = User.create(name, newUser.role(), username, passwordHash, pinHash, Instant.now());
        return users.save(user).toAccount();
    }

    @Transactional(readOnly = true)
    public Optional<UserAccount> findById(UUID id) {
        return users.findById(id).map(User::toAccount);
    }

    @Transactional(readOnly = true)
    public boolean hasAnyUser() {
        return users.count() > 0;
    }
}

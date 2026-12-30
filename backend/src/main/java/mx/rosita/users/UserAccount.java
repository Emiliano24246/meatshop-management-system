package mx.rosita.users;

import java.util.UUID;

/** Un usuario tal como lo ven los demás módulos. Nunca incluye hashes. */
public record UserAccount(UUID id, String name, Role role, String username, boolean active) {
}

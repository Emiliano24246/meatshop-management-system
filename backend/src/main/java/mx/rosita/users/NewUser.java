package mx.rosita.users;

import java.util.Objects;

/**
 * Datos para dar de alta un usuario. Las credenciales llegan en texto plano
 * y se convierten en hash antes de guardarse; nunca se guardan ni se registran así.
 *
 * @param username solo para el dueño; null para cajeros
 * @param password solo para el dueño; null para cajeros
 * @param pin      4 a 6 dígitos, para elegirse en la tablet
 */
public record NewUser(String name, Role role, String username, String password, String pin) {

    public NewUser {
        Objects.requireNonNull(role, "role is required");
    }

    /** Evita que las credenciales aparezcan en logs si alguien imprime el objeto. */
    @Override
    public String toString() {
        return "NewUser[name=%s, role=%s, username=%s]".formatted(name, role, username);
    }
}

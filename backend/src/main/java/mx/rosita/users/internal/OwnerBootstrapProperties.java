package mx.rosita.users.internal;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Datos del primer dueño, leídos de variables de entorno:
 * {@code ROSITA_BOOTSTRAP_OWNER_NAME}, {@code _USERNAME}, {@code _PASSWORD} y {@code _PIN}.
 * Solo se usan si no existe ningún usuario.
 */
@ConfigurationProperties(prefix = "rosita.bootstrap.owner")
public record OwnerBootstrapProperties(String name, String username, String password, String pin) {

    boolean isComplete() {
        return name != null && username != null && password != null && pin != null;
    }

    @Override
    public String toString() {
        return "OwnerBootstrapProperties[name=%s, username=%s]".formatted(name, username);
    }
}

package mx.rosita.users.internal;

import mx.rosita.users.NewUser;
import mx.rosita.users.Role;
import mx.rosita.users.UserAccounts;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Crea al primer dueño al arrancar, si no hay ningún usuario.
 *
 * <p>Resuelve el "huevo y la gallina": para registrar tablets y usuarios hay que ser dueño,
 * pero alguien tiene que crear al primero. Sus datos vienen de variables de entorno y no del
 * repositorio, para que la contraseña nunca quede en git.
 */
@Component
@EnableConfigurationProperties(OwnerBootstrapProperties.class)
class OwnerBootstrap implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(OwnerBootstrap.class);

    private final UserAccounts accounts;
    private final OwnerBootstrapProperties properties;

    OwnerBootstrap(UserAccounts accounts, OwnerBootstrapProperties properties) {
        this.accounts = accounts;
        this.properties = properties;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (accounts.hasAnyUser()) {
            return;
        }
        if (!properties.isComplete()) {
            log.warn("No users exist yet. Set ROSITA_BOOTSTRAP_OWNER_NAME, ROSITA_BOOTSTRAP_OWNER_USERNAME, "
                    + "ROSITA_BOOTSTRAP_OWNER_PASSWORD and ROSITA_BOOTSTRAP_OWNER_PIN to create the first owner.");
            return;
        }
        var owner = accounts.create(new NewUser(
                properties.name(), Role.OWNER, properties.username(), properties.password(), properties.pin()));
        log.info("Created first owner '{}'", owner.username());
    }
}

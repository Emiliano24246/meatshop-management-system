package mx.rosita.users.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import mx.rosita.TestcontainersConfiguration;
import mx.rosita.users.NewUser;
import mx.rosita.users.Role;
import mx.rosita.users.UserAccounts;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;

/**
 * Módulo de usuarios contra PostgreSQL real. Las propiedades simulan las variables de entorno
 * ROSITA_BOOTSTRAP_OWNER_*, así que al arrancar se crea el primer dueño.
 */
@ApplicationModuleTest
@Import(TestcontainersConfiguration.class)
@TestPropertySource(properties = {
        "rosita.bootstrap.owner.name=Roberto",
        "rosita.bootstrap.owner.username=Roberto",
        "rosita.bootstrap.owner.password=carne-de-res-2026",
        "rosita.bootstrap.owner.pin=482913"
})
class UsersModuleIntegrationTests {

    @Autowired
    UserAccounts accounts;

    @Autowired
    UserRepository users;

    @Autowired
    OwnerBootstrap bootstrap;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Test
    void firstOwnerIsCreatedAtStartupWithHashedCredentials() {
        var owner = users.findByUsername("roberto").orElseThrow();

        assertThat(owner.toAccount().role()).isEqualTo(Role.OWNER);
        assertThat(owner.getPasswordHash()).startsWith("{bcrypt}").doesNotContain("carne-de-res-2026");
        assertThat(passwordEncoder.matches("carne-de-res-2026", owner.getPasswordHash())).isTrue();
        assertThat(passwordEncoder.matches("482913", owner.getPinHash())).isTrue();
    }

    @Test
    void bootstrapDoesNothingOnceUsersExist() {
        long before = users.count();

        bootstrap.run(null);

        assertThat(users.count()).isEqualTo(before);
    }

    @Test
    void cashierIsCreatedWithPinOnly() {
        var cashier = accounts.create(new NewUser("Juan", Role.CASHIER, null, null, "1234"));

        var stored = users.findById(cashier.id()).orElseThrow();
        assertThat(cashier.username()).isNull();
        assertThat(stored.getPasswordHash()).isNull();
        assertThat(passwordEncoder.matches("1234", stored.getPinHash())).isTrue();
    }

    @Test
    void usernameIsUniqueIgnoringCase() {
        var duplicate = new NewUser("Otro Roberto", Role.OWNER, "ROBERTO", "otra-contrasena", "5555");

        assertThatIllegalArgumentException()
                .isThrownBy(() -> accounts.create(duplicate))
                .withMessageContaining("already exists");
    }

    @Test
    void cashierWithPasswordIsRejected() {
        var cashierWithLogin = new NewUser("Juan", Role.CASHIER, "juan", "una-contrasena", "1234");

        assertThatIllegalArgumentException().isThrownBy(() -> accounts.create(cashierWithLogin));
    }
}

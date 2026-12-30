package mx.rosita.users.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.time.Instant;
import mx.rosita.users.Role;
import org.junit.jupiter.api.Test;

class UserTests {

    private static final Instant NOW = Instant.parse("2026-12-29T17:00:00Z");

    @Test
    void ownerNeedsUsernameAndPassword() {
        assertThatIllegalArgumentException().isThrownBy(
                () -> User.create("Roberto", Role.OWNER, null, null, "{bcrypt}pin", NOW));
        assertThatIllegalArgumentException().isThrownBy(
                () -> User.create("Roberto", Role.OWNER, "roberto", null, "{bcrypt}pin", NOW));
    }

    @Test
    void cashierHasNoUsernameOrPassword() {
        assertThatIllegalArgumentException().isThrownBy(
                () -> User.create("Juan", Role.CASHIER, "juan", "{bcrypt}pw", "{bcrypt}pin", NOW));
    }

    @Test
    void newUserIsActive() {
        var account = User.create("Juan", Role.CASHIER, null, null, "{bcrypt}pin", NOW).toAccount();

        assertThat(account.active()).isTrue();
        assertThat(account.role()).isEqualTo(Role.CASHIER);
        assertThat(account.id()).isNotNull();
    }
}

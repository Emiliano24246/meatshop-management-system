package mx.rosita.users.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class CredentialRulesTests {

    @Test
    void nameIsTrimmed() {
        assertThat(CredentialRules.requireName("  Roberto  ")).isEqualTo("Roberto");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void blankNameIsRejected(String name) {
        assertThatIllegalArgumentException().isThrownBy(() -> CredentialRules.requireName(name));
    }

    @Test
    void usernameIsNormalizedToLowercase() {
        assertThat(CredentialRules.requireUsername("  Roberto.Rosita ")).isEqualTo("roberto.rosita");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"ab", "roberto salgado", "ñandú", "this-username-is-way-too-long-for-us"})
    void invalidUsernameIsRejected(String username) {
        assertThatIllegalArgumentException().isThrownBy(() -> CredentialRules.requireUsername(username));
    }

    @Test
    void passwordNeedsAtLeastEightCharacters() {
        assertThatIllegalArgumentException().isThrownBy(() -> CredentialRules.requirePassword("1234567"));
        assertThat(CredentialRules.requirePassword("12345678")).isEqualTo("12345678");
    }

    @Test
    void passwordLimitIsMeasuredInBytesNotCharacters() {
        // 37 caracteres, pero cada "á" ocupa 2 bytes en UTF-8: 74 bytes, más de lo que bcrypt usa
        String accented = "á".repeat(37);
        String ascii = "a".repeat(72);

        assertThatIllegalArgumentException().isThrownBy(() -> CredentialRules.requirePassword(accented));
        assertThat(CredentialRules.requirePassword(ascii)).isEqualTo(ascii);
    }

    @ParameterizedTest
    @ValueSource(strings = {"1234", "12345", "123456"})
    void pinOfFourToSixDigitsIsValid(String pin) {
        assertThat(CredentialRules.requirePin(pin)).isEqualTo(pin);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"123", "1234567", "12a4", " 1234"})
    void invalidPinIsRejected(String pin) {
        assertThatIllegalArgumentException().isThrownBy(() -> CredentialRules.requirePin(pin));
    }

    @Test
    void errorMessagesNeverIncludeTheSecret() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> CredentialRules.requirePin("98x7"))
                .withMessageNotContaining("98x7");
        assertThatIllegalArgumentException()
                .isThrownBy(() -> CredentialRules.requirePassword("secret"))
                .withMessageNotContaining("secret");
    }
}

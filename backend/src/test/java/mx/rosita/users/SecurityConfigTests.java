package mx.rosita.users;

import static org.assertj.core.api.Assertions.assertThat;

import mx.rosita.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/**
 * Prueba de integración: levanta la aplicación completa contra un PostgreSQL real
 * (Testcontainers) y revisa las reglas de acceso.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class SecurityConfigTests {

    @Autowired
    MockMvcTester mvc;

    @Test
    void healthIsPublicAndReportsUp() {
        assertThat(mvc.get().uri("/actuator/health"))
                .hasStatusOk()
                .bodyJson().extractingPath("$.status").isEqualTo("UP");
    }

    @Test
    void apiDocsArePublic() {
        assertThat(mvc.get().uri("/v3/api-docs")).hasStatusOk();
    }

    @Test
    void anyOtherEndpointRequiresAuthentication() {
        assertThat(mvc.get().uri("/api/v1/stock")).hasStatus(HttpStatus.UNAUTHORIZED);
    }
}

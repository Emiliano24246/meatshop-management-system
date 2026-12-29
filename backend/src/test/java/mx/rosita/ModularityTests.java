package mx.rosita;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

/**
 * Verifica los límites del monolito modular (D-08).
 *
 * <p>Cada paquete directo bajo {@code mx.rosita} es un módulo (catalog, inventory, sales…).
 * El test falla si un módulo usa clases internas de otro o si hay dependencias circulares.
 */
class ModularityTests {

    private final ApplicationModules modules = ApplicationModules.of(RositaBackendApplication.class);

    @Test
    void modulesRespectTheirBoundaries() {
        modules.verify();
    }
}

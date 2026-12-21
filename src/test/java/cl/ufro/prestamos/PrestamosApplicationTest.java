package cl.ufro.prestamos;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PrestamosApplicationTest {

    @Test
    @DisplayName("La aplicación arranca desde el método main")
    void arrancaDesdeMain() {
        assertDoesNotThrow(() -> PrestamosApplication.main(new String[] {"--spring.main.web-application-type=none"}));
    }
}
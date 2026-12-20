package cl.ufro.prestamos;

import java.time.Clock;
import java.util.List;
import java.util.Set;

public class PrestamoValidator {

    public PrestamoValidator(Set<String> codigosCatalogo, Clock reloj) {
        // Fase roja: sin implementación
    }

    public List<ErrorCampo> validar(String cadena) {
        throw new UnsupportedOperationException("Validación no implementada");
    }
}

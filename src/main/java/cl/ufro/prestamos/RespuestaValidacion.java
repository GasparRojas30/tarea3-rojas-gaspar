package cl.ufro.prestamos;

import java.time.Instant;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record RespuestaValidacion(boolean valido, String mensaje, List<ErrorCampo> errores, Instant timestamp) {

    static RespuestaValidacion exitosa(Instant timestamp) {
        return new RespuestaValidacion(true, "Préstamo validado correctamente", null, timestamp);
    }

    static RespuestaValidacion fallida(List<ErrorCampo> errores, Instant timestamp) {
        return new RespuestaValidacion(false, null, errores, timestamp);
    }
}

package cl.ufro.prestamos;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {

    private final PrestamoValidator validator;
    private final Clock reloj;

    public PrestamoController(PrestamoValidator validator, Clock reloj) {
        this.validator = validator;
        this.reloj = reloj;
    }

    @PostMapping("/validar")
    public ResponseEntity<RespuestaValidacion> validar(@RequestBody SolicitudPrestamo solicitud) {
        Instant ahora = reloj.instant().truncatedTo(ChronoUnit.SECONDS);
        List<ErrorCampo> errores = validator.validar(solicitud.cadena());
        if (errores.isEmpty()) {
            return ResponseEntity.ok(RespuestaValidacion.exitosa(ahora));
        }
        RespuestaValidacion respuesta = RespuestaValidacion.fallida(errores, ahora);
        boolean cadenaMalFormada = PrestamoValidator.CAMPO_CADENA.equals(errores.getFirst().campo());
        return cadenaMalFormada
                ? ResponseEntity.badRequest().body(respuesta)
                : ResponseEntity.ok(respuesta);
    }
}

package cl.ufro.prestamos;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

public class PrestamoValidator {

    public static final String CAMPO_CADENA = "cadena";

    private static final int CANTIDAD_CAMPOS = 5;
    private static final String CODIGO_LIBRO = "codigo_libro";
    private static final String RUT_USUARIO = "rut_usuario";
    private static final String TIPO_USUARIO = "tipo_usuario";
    private static final String FECHA_PRESTAMO = "fecha_prestamo";
    private static final String FECHA_DEVOLUCION = "fecha_devolucion";

    private static final Pattern FORMATO_CODIGO = Pattern.compile("[A-Z]{3}-\\d{4}");
    private static final Pattern FORMATO_RUT = Pattern.compile("\\d{2}\\.\\d{3}\\.\\d{3}-[\\dK]");
    private static final Pattern FORMATO_FECHA = Pattern.compile("\\d{4}-\\d{2}-\\d{2}");

    private final Set<String> codigosCatalogo;
    private final Clock reloj;

    public PrestamoValidator(Set<String> codigosCatalogo, Clock reloj) {
        this.codigosCatalogo = Set.copyOf(codigosCatalogo);
        this.reloj = reloj;
    }

    public List<ErrorCampo> validar(String cadena) {
        // El límite -1 conserva los campos vacíos del final
        String[] campos = cadena == null ? new String[0] : cadena.split(",", -1);
        if (campos.length != CANTIDAD_CAMPOS) {
            return List.of(new ErrorCampo(CAMPO_CADENA, "La cadena debe contener exactamente 5 campos"));
        }

        List<ErrorCampo> errores = new ArrayList<>();
        validarCodigo(campos[0], errores);
        validarRut(campos[1], errores);
        Optional<TipoUsuario> tipo = validarTipo(campos[2], errores);
        Optional<LocalDate> prestamo = validarFechaPrestamo(campos[3], errores);
        Optional<LocalDate> devolucion = validarFormatoFecha(FECHA_DEVOLUCION, campos[4], errores);

        if (tipo.isPresent() && prestamo.isPresent() && devolucion.isPresent()) {
            validarPlazo(prestamo.get(), devolucion.get(), tipo.get(), errores);
        }
        return errores;
    }

    private void validarCodigo(String codigo, List<ErrorCampo> errores) {
        if (!FORMATO_CODIGO.matcher(codigo).matches()) {
            errores.add(new ErrorCampo(CODIGO_LIBRO, "Formato de código no válido"));
        } else if (!codigosCatalogo.contains(codigo)) {
            errores.add(new ErrorCampo(CODIGO_LIBRO, "Código no encontrado en el catálogo"));
        }
    }

    private void validarRut(String rut, List<ErrorCampo> errores) {
        if (!FORMATO_RUT.matcher(rut).matches()) {
            errores.add(new ErrorCampo(RUT_USUARIO, "Formato de RUT no válido"));
            return;
        }
        int guion = rut.indexOf('-');
        String numero = rut.substring(0, guion).replace(".", "");
        if (rut.charAt(guion + 1) != ModuloOnce.digitoVerificador(numero)) {
            errores.add(new ErrorCampo(RUT_USUARIO, "Dígito verificador incorrecto"));
        }
    }

    private Optional<TipoUsuario> validarTipo(String valor, List<ErrorCampo> errores) {
        Optional<TipoUsuario> tipo = TipoUsuario.desde(valor);
        if (tipo.isEmpty()) {
            errores.add(new ErrorCampo(TIPO_USUARIO, "Tipo de usuario no válido"));
        }
        return tipo;
    }

    private Optional<LocalDate> validarFechaPrestamo(String texto, List<ErrorCampo> errores) {
        Optional<LocalDate> fecha = validarFormatoFecha(FECHA_PRESTAMO, texto, errores);
        if (fecha.isPresent() && fecha.get().isAfter(LocalDate.now(reloj))) {
            errores.add(new ErrorCampo(FECHA_PRESTAMO,
                    "La fecha de préstamo no puede ser posterior a la fecha actual"));
            return Optional.empty();
        }
        return fecha;
    }

    private void validarPlazo(LocalDate prestamo, LocalDate devolucion, TipoUsuario tipo, List<ErrorCampo> errores) {
        if (!devolucion.isAfter(prestamo)) {
            errores.add(new ErrorCampo(FECHA_DEVOLUCION,
                    "La fecha de devolución debe ser posterior a la fecha de préstamo"));
        } else if (ChronoUnit.DAYS.between(prestamo, devolucion) > tipo.plazoMaximoDias()) {
            errores.add(new ErrorCampo(FECHA_DEVOLUCION,
                    "El plazo excede el máximo permitido para el tipo de usuario"));
        }
    }

    private Optional<LocalDate> validarFormatoFecha(String campo, String texto, List<ErrorCampo> errores) {
        Optional<LocalDate> fecha = parsearFecha(texto);
        if (fecha.isEmpty()) {
            errores.add(new ErrorCampo(campo, "Formato de fecha no válido"));
        }
        return fecha;
    }

    private static Optional<LocalDate> parsearFecha(String texto) {
        if (!FORMATO_FECHA.matcher(texto).matches()) {
            return Optional.empty();
        }
        try {
            return Optional.of(LocalDate.parse(texto));
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }
}

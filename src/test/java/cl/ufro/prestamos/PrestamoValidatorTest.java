package cl.ufro.prestamos;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class PrestamoValidatorTest {

    /** "Hoy" fijo para que las pruebas no dependan del día en que se ejecutan. */
    private static final Clock HOY_30_NOVIEMBRE =
            Clock.fixed(Instant.parse("2026-11-30T12:00:00Z"), ZoneOffset.UTC);

    private final PrestamoValidator validator =
            new PrestamoValidator(Set.of("INF-0042", "MAT-0107"), HOY_30_NOVIEMBRE);

    private void assertValida(String cadena) {
        assertEquals(List.of(), validator.validar(cadena));
    }

    private void assertUnicoError(String cadena, String campo, String mensaje) {
        assertEquals(List.of(new ErrorCampo(campo, mensaje)), validator.validar(cadena));
    }

    // ---------- Estructura de la cadena ----------

    @Test
    @DisplayName("Acepta el ejemplo de solicitud válida del enunciado")
    void aceptaSolicitudDelEnunciado() {
        assertValida("INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {
            "",
            "INF-0042,20.345.678-6,estudiante,2026-11-10",
            "INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17,extra",
            "INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17,"
    })
    @DisplayName("Rechaza cadenas que no tienen exactamente 5 campos")
    void rechazaCantidadDeCamposIncorrecta(String cadena) {
        assertUnicoError(cadena, "cadena", "La cadena debe contener exactamente 5 campos");
    }

    // ---------- Regla 1: codigo_libro ----------

    @ParameterizedTest
    @ValueSource(strings = {"INF-0042", "MAT-0107"})
    @DisplayName("Regla 1: acepta códigos del catálogo")
    void aceptaCodigoDelCatalogo(String codigo) {
        assertValida(codigo + ",20.345.678-6,estudiante,2026-11-10,2026-11-17");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "inf-0042", "IN-0042", "INF0042", "INF-42", "INF-00421", " INF-0042"})
    @DisplayName("Regla 1: rechaza códigos con formato incorrecto")
    void rechazaFormatoDeCodigo(String codigo) {
        assertUnicoError(codigo + ",20.345.678-6,estudiante,2026-11-10,2026-11-17",
                "codigo_libro", "Formato de código no válido");
    }

    @Test
    @DisplayName("Regla 1: rechaza un código que no está en el catálogo")
    void rechazaCodigoFueraDelCatalogo() {
        assertUnicoError("INF-9999,20.345.678-6,estudiante,2026-11-10,2026-11-17",
                "codigo_libro", "Código no encontrado en el catálogo");
    }

    // ---------- Regla 2: rut_usuario ----------

    @ParameterizedTest
    @ValueSource(strings = {"20.345.678-6", "12.345.670-K", "15.432.102-0"})
    @DisplayName("Regla 2: acepta RUT con dígito verificador numérico, K y 0")
    void aceptaRutCorrecto(String rut) {
        assertValida("INF-0042," + rut + ",estudiante,2026-11-10,2026-11-17");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "20345678-6", "20.345.6786", "2.345.678-6", "12.345.670-k", "20.345.678-X"})
    @DisplayName("Regla 2: rechaza RUT con formato incorrecto")
    void rechazaFormatoDeRut(String rut) {
        assertUnicoError("INF-0042," + rut + ",estudiante,2026-11-10,2026-11-17",
                "rut_usuario", "Formato de RUT no válido");
    }

    @ParameterizedTest
    @ValueSource(strings = {"20.345.678-5", "20.345.678-K", "12.345.670-0"})
    @DisplayName("Regla 2: rechaza RUT con dígito verificador incorrecto")
    void rechazaDigitoVerificador(String rut) {
        assertUnicoError("INF-0042," + rut + ",estudiante,2026-11-10,2026-11-17",
                "rut_usuario", "Dígito verificador incorrecto");
    }

    // ---------- Regla 3: tipo_usuario ----------

    @ParameterizedTest
    @ValueSource(strings = {"estudiante", "docente", "funcionario"})
    @DisplayName("Regla 3: acepta los tres tipos de usuario")
    void aceptaTipoDeUsuario(String tipo) {
        assertValida("INF-0042,20.345.678-6," + tipo + ",2026-11-10,2026-11-17");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "Estudiante", "DOCENTE", "externo", "docente "})
    @DisplayName("Regla 3: rechaza tipos de usuario fuera de la lista")
    void rechazaTipoDeUsuario(String tipo) {
        assertUnicoError("INF-0042,20.345.678-6," + tipo + ",2026-11-10,2026-11-17",
                "tipo_usuario", "Tipo de usuario no válido");
    }

    // ---------- Regla 4: fecha_prestamo ----------

    @ParameterizedTest
    @CsvSource({
            "2026-11-29, 2026-12-01",
            "2026-11-30, 2026-12-01",
            "2024-02-29, 2024-03-01"
    })
    @DisplayName("Regla 4: acepta fechas pasadas, la de hoy y un 29 de febrero bisiesto")
    void aceptaFechaDePrestamo(String prestamo, String devolucion) {
        assertValida("INF-0042,20.345.678-6,estudiante," + prestamo + "," + devolucion);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "10-11-2026", "2026/11/10", "2026-1-5", "2026-02-30", "2025-02-29", "2026-13-01"})
    @DisplayName("Regla 4: rechaza formato incorrecto o fecha inexistente")
    void rechazaFormatoDeFechaDePrestamo(String prestamo) {
        assertUnicoError("INF-0042,20.345.678-6,estudiante," + prestamo + ",2026-11-17",
                "fecha_prestamo", "Formato de fecha no válido");
    }

    @Test
    @DisplayName("Regla 4: rechaza una fecha de préstamo posterior a hoy")
    void rechazaFechaDePrestamoFutura() {
        assertUnicoError("INF-0042,20.345.678-6,estudiante,2026-12-01,2026-12-05",
                "fecha_prestamo", "La fecha de préstamo no puede ser posterior a la fecha actual");
    }

    // ---------- Regla 5: fecha_devolucion ----------

    @ParameterizedTest
    @CsvSource({
            "estudiante,  2026-11-17",
            "funcionario, 2026-11-20",
            "docente,     2026-11-24"
    })
    @DisplayName("Regla 5: acepta el plazo máximo exacto de cada tipo de usuario")
    void aceptaPlazoMaximo(String tipo, String devolucion) {
        assertValida("INF-0042,20.345.678-6," + tipo + ",2026-11-10," + devolucion);
    }

    @ParameterizedTest
    @CsvSource({
            "estudiante,  2026-11-18",
            "funcionario, 2026-11-21",
            "docente,     2026-11-25"
    })
    @DisplayName("Regla 5: rechaza el plazo excedido por un día")
    void rechazaPlazoExcedido(String tipo, String devolucion) {
        assertUnicoError("INF-0042,20.345.678-6," + tipo + ",2026-11-10," + devolucion,
                "fecha_devolucion", "El plazo excede el máximo permitido para el tipo de usuario");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "17-11-2026", "2026-11-31"})
    @DisplayName("Regla 5: rechaza formato incorrecto o fecha inexistente")
    void rechazaFormatoDeFechaDeDevolucion(String devolucion) {
        assertUnicoError("INF-0042,20.345.678-6,estudiante,2026-11-10," + devolucion,
                "fecha_devolucion", "Formato de fecha no válido");
    }

    @ParameterizedTest
    @ValueSource(strings = {"2026-11-10", "2026-11-09"})
    @DisplayName("Regla 5: rechaza devolución igual o anterior al préstamo")
    void rechazaDevolucionNoPosterior(String devolucion) {
        assertUnicoError("INF-0042,20.345.678-6,estudiante,2026-11-10," + devolucion,
                "fecha_devolucion", "La fecha de devolución debe ser posterior a la fecha de préstamo");
    }

    // ---------- Combinación de reglas ----------

    @ParameterizedTest
    @CsvSource({
            "externo,    2026-11-10, tipo_usuario,   Tipo de usuario no válido",
            "estudiante, 2026-02-30, fecha_prestamo, Formato de fecha no válido",
            "estudiante, 2026-12-25, fecha_prestamo, La fecha de préstamo no puede ser posterior a la fecha actual"
    })
    @DisplayName("No reporta errores derivados en fecha_devolucion si falla tipo_usuario o fecha_prestamo")
    void noReportaErroresDerivados(String tipo, String prestamo, String campo, String mensaje) {
        assertUnicoError("INF-0042,20.345.678-6," + tipo + "," + prestamo + ",2020-01-01", campo, mensaje);
    }

    @Test
    @DisplayName("Informa todos los campos con error en el orden de la cadena")
    void informaTodosLosErroresEnOrden() {
        assertEquals(List.of(
                new ErrorCampo("codigo_libro", "Formato de código no válido"),
                new ErrorCampo("rut_usuario", "Formato de RUT no válido"),
                new ErrorCampo("tipo_usuario", "Tipo de usuario no válido"),
                new ErrorCampo("fecha_prestamo", "Formato de fecha no válido"),
                new ErrorCampo("fecha_devolucion", "Formato de fecha no válido")),
                validator.validar("x,x,x,x,x"));
    }
}

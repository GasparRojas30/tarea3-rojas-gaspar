package cl.ufro.prestamos;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class PrestamoValidator {

    private final Set<String> codigosCatalogo;
    private final Clock reloj;

    public PrestamoValidator(Set<String> codigosCatalogo, Clock reloj) {
        this.codigosCatalogo = codigosCatalogo;
        this.reloj = reloj;
    }

    public List<ErrorCampo> validar(String cadena) {
        String[] campos = cadena == null ? new String[0] : cadena.split(",", -1);
        if (campos.length != 5) {
            return List.of(new ErrorCampo("cadena", "La cadena debe contener exactamente 5 campos"));
        }
        List<ErrorCampo> errores = new ArrayList<>();

        String codigo = campos[0];
        if (!codigo.matches("[A-Z]{3}-\\d{4}")) {
            errores.add(new ErrorCampo("codigo_libro", "Formato de código no válido"));
        } else if (!codigosCatalogo.contains(codigo)) {
            errores.add(new ErrorCampo("codigo_libro", "Código no encontrado en el catálogo"));
        }

        String rut = campos[1];
        if (!rut.matches("\\d{2}\\.\\d{3}\\.\\d{3}-[\\dK]")) {
            errores.add(new ErrorCampo("rut_usuario", "Formato de RUT no válido"));
        } else {
            String numero = rut.substring(0, 10).replace(".", "");
            int suma = 0;
            int factor = 2;
            for (int i = numero.length() - 1; i >= 0; i--) {
                suma += (numero.charAt(i) - '0') * factor;
                factor = factor == 7 ? 2 : factor + 1;
            }
            int resto = 11 - suma % 11;
            String esperado = resto == 11 ? "0" : resto == 10 ? "K" : String.valueOf(resto);
            if (!rut.substring(11).equals(esperado)) {
                errores.add(new ErrorCampo("rut_usuario", "Dígito verificador incorrecto"));
            }
        }

        String tipo = campos[2];
        boolean tipoValido = tipo.equals("estudiante") || tipo.equals("docente") || tipo.equals("funcionario");
        if (!tipoValido) {
            errores.add(new ErrorCampo("tipo_usuario", "Tipo de usuario no válido"));
        }

        LocalDate prestamo = parsearFecha(campos[3]);
        boolean prestamoValido = false;
        if (prestamo == null) {
            errores.add(new ErrorCampo("fecha_prestamo", "Formato de fecha no válido"));
        } else if (prestamo.isAfter(LocalDate.now(reloj))) {
            errores.add(new ErrorCampo("fecha_prestamo", "La fecha de préstamo no puede ser posterior a la fecha actual"));
        } else {
            prestamoValido = true;
        }

        LocalDate devolucion = parsearFecha(campos[4]);
        if (devolucion == null) {
            errores.add(new ErrorCampo("fecha_devolucion", "Formato de fecha no válido"));
        } else if (prestamoValido && tipoValido) {
            int plazo = tipo.equals("estudiante") ? 7 : tipo.equals("funcionario") ? 10 : 14;
            if (!devolucion.isAfter(prestamo)) {
                errores.add(new ErrorCampo("fecha_devolucion", "La fecha de devolución debe ser posterior a la fecha de préstamo"));
            } else if (ChronoUnit.DAYS.between(prestamo, devolucion) > plazo) {
                errores.add(new ErrorCampo("fecha_devolucion", "El plazo excede el máximo permitido para el tipo de usuario"));
            }
        }

        return errores;
    }

    private LocalDate parsearFecha(String texto) {
        try {
            return texto.matches("\\d{4}-\\d{2}-\\d{2}") ? LocalDate.parse(texto) : null;
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}

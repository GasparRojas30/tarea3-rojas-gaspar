package cl.ufro.prestamos;

import java.util.Arrays;
import java.util.Optional;

public enum TipoUsuario {

    ESTUDIANTE("estudiante", 7),
    FUNCIONARIO("funcionario", 10),
    DOCENTE("docente", 14);

    private final String valor;
    private final int plazoMaximoDias;

    TipoUsuario(String valor, int plazoMaximoDias) {
        this.valor = valor;
        this.plazoMaximoDias = plazoMaximoDias;
    }

    public int plazoMaximoDias() {
        return plazoMaximoDias;
    }

    public static Optional<TipoUsuario> desde(String valor) {
        return Arrays.stream(values()).filter(tipo -> tipo.valor.equals(valor)).findFirst();
    }
}

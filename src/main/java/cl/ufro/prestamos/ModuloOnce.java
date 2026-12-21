package cl.ufro.prestamos;

final class ModuloOnce {

    private static final int FACTOR_INICIAL = 2;
    private static final int FACTOR_FINAL = 7;

    private ModuloOnce() {
    }

    static char digitoVerificador(String numero) {
        int suma = 0;
        int factor = FACTOR_INICIAL;
        for (int i = numero.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(numero.charAt(i)) * factor;
            factor = factor == FACTOR_FINAL ? FACTOR_INICIAL : factor + 1;
        }
        int resultado = 11 - suma % 11;
        return switch (resultado) {
            case 11 -> '0';
            case 10 -> 'K';
            default -> Character.forDigit(resultado, 10);
        };
    }
}

package cl.ufro.prestamos;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.core.io.Resource;

final class CatalogoLibros {

    private CatalogoLibros() {
    }

    static Set<String> leerCodigos(Resource csv) {
        try {
            return csv.getContentAsString(StandardCharsets.UTF_8).lines()
                    .skip(1)
                    .filter(linea -> !linea.isBlank())
                    .map(linea -> linea.split(",", 2)[0].trim())
                    .collect(Collectors.toUnmodifiableSet());
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer el catálogo de libros", e);
        }
    }
}

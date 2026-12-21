package cl.ufro.prestamos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

class CatalogoLibrosTest {

    @Test
    @DisplayName("Lee los códigos ignorando el encabezado y las líneas vacías")
    void leeCodigosIgnorandoLineasVacias() {
        Resource csv = new ByteArrayResource(
                "codigo,titulo\nINF-0001,Introducción\n\nMAT-0107,Cálculo\n".getBytes(StandardCharsets.UTF_8));
        assertEquals(Set.of("INF-0001", "MAT-0107"), CatalogoLibros.leerCodigos(csv));
    }

    @Test
    @DisplayName("Informa un error si no puede leer el archivo")
    void fallaSiNoPuedeLeerElArchivo() {
        Resource inexistente = new ClassPathResource("no-existe.csv");
        assertThrows(UncheckedIOException.class, () -> CatalogoLibros.leerCodigos(inexistente));
    }
}
package cl.ufro.prestamos;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

@Configuration
public class PrestamoConfig {

    @Bean
    public Clock reloj() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public PrestamoValidator prestamoValidator(Clock reloj) {
        return new PrestamoValidator(CatalogoLibros.leerCodigos(new ClassPathResource("libros.csv")), reloj);
    }
}

package cl.ufro.prestamos;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class PrestamoControllerTest {

    @TestConfiguration
    static class RelojFijo {
        @Bean
        @Primary
        Clock relojDePrueba() {
            return Clock.fixed(Instant.parse("2026-12-20T10:20:00.123Z"), ZoneOffset.UTC);
        }
    }

    @Autowired
    private WebApplicationContext contexto;

    private MockMvc mockMvc;

    @BeforeEach
    void configurar() {
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).build();
    }

    private ResultActions validar(String cuerpo) throws Exception {
        return mockMvc.perform(post("/api/prestamos/validar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(cuerpo));
    }

    @Test
    @DisplayName("Solicitud válida: HTTP 200 con mensaje y sin errores")
    void respondeSolicitudValida() throws Exception {
        validar("""
                { "cadena": "INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17" }""")
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {
                          "valido": true,
                          "mensaje": "Préstamo validado correctamente",
                          "timestamp": "2026-12-20T10:20:00Z"
                        }""", JsonCompareMode.STRICT));
    }

    @Test
    @DisplayName("Solicitud con errores: HTTP 200 con todos los campos en orden")
    void respondeSolicitudConErrores() throws Exception {
        validar("""
                { "cadena": "INF-0042,20.345.678-5,estudiante,2026-11-10,2026-11-18" }""")
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {
                          "valido": false,
                          "errores": [
                            { "campo": "rut_usuario", "mensaje": "Dígito verificador incorrecto" },
                            { "campo": "fecha_devolucion", "mensaje": "El plazo excede el máximo permitido para el tipo de usuario" }
                          ],
                          "timestamp": "2026-12-20T10:20:00Z"
                        }""", JsonCompareMode.STRICT));
    }

    @Test
    @DisplayName("Cadena sin 5 campos: HTTP 400 con un único error de campo cadena")
    void respondeCadenaMalFormada() throws Exception {
        String esperado = """
                {
                  "valido": false,
                  "errores": [
                    { "campo": "cadena", "mensaje": "La cadena debe contener exactamente 5 campos" }
                  ],
                  "timestamp": "2026-12-20T10:20:00Z"
                }""";
        validar("{ \"cadena\": \"INF-0042,20.345.678-6\" }")
                .andExpect(status().isBadRequest())
                .andExpect(content().json(esperado, JsonCompareMode.STRICT));
        validar("{}")
                .andExpect(status().isBadRequest())
                .andExpect(content().json(esperado, JsonCompareMode.STRICT));
    }
}

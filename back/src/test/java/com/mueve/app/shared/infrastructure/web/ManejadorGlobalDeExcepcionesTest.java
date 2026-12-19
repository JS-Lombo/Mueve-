package com.mueve.app.shared.infrastructure.web;

import com.mueve.app.shared.domain.errorcode.ErrorCodeDePrueba;
import com.mueve.app.shared.domain.exception.DomainException;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ManejadorGlobalDeExcepcionesTest {

    @RestController
    static class ControladorDePrueba {

        @GetMapping("/no-encontrado")
        void noEncontrado() {
            throw new DomainException(ErrorCodeDePrueba.RECURSO_DE_PRUEBA_NO_ENCONTRADO, "No existe el recurso 42");
        }

        @GetMapping("/valor-invalido")
        void valorInvalido() {
            throw new ValorInvalidoException("telefono", "es obligatorio");
        }

        @GetMapping("/inesperado")
        void inesperado() {
            throw new IllegalStateException("detalle interno que no debe salir");
        }

        @PostMapping("/eco")
        String eco(@RequestBody Datos datos) {
            return datos.nombre();
        }

        record Datos(String nombre) {
        }
    }

    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new ControladorDePrueba())
            .setControllerAdvice(new ManejadorGlobalDeExcepciones())
            .build();

    @Test
    void debeResponderUnaExcepcionDeDominioConSuEstadoYCodigo() throws Exception {
        mockMvc.perform(get("/no-encontrado"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("RECURSO_DE_PRUEBA_NO_ENCONTRADO"))
                .andExpect(jsonPath("$.title").value("El recurso de prueba no existe"))
                .andExpect(jsonPath("$.detail").value("No existe el recurso 42"));
    }

    @Test
    void debeIndicarElCampoDeUnValorInvalido() throws Exception {
        mockMvc.perform(get("/valor-invalido"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALOR_INVALIDO"))
                .andExpect(jsonPath("$.campo").value("telefono"));
    }

    @Test
    void debeOcultarElDetalleDeUnErrorInesperado() throws Exception {
        mockMvc.perform(get("/inesperado"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.codigo").value("ERROR_INTERNO"))
                .andExpect(jsonPath("$.detail").value("Ocurrió un error inesperado"));
    }

    @Test
    void debeAgregarElCodigoAUnJsonMalFormado() throws Exception {
        mockMvc.perform(post("/eco").contentType(MediaType.APPLICATION_JSON).content("{ no es json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));
    }

    @Test
    void debeAgregarElCodigoAUnMetodoNoPermitido() throws Exception {
        mockMvc.perform(post("/no-encontrado"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.codigo").value("METODO_NO_PERMITIDO"));
    }
}

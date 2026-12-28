package com.mueve.app.shared.infrastructure.security;

import com.mueve.app.autenticacion.shared.domain.token.EmisorDeTokenDeAcceso;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import com.mueve.app.soporte.PruebaIntegracion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * La cadena de seguridad real acepta el token que emite Mueve y rechaza todo lo demás. Usa
 * {@code /actuator/info}, que es una ruta protegida.
 */
class TokenDeAccesoIT extends PruebaIntegracion {

    private static final String RUTA_PROTEGIDA = "/actuator/info";

    @Autowired
    private WebApplicationContext contexto;

    @Autowired
    private EmisorDeTokenDeAcceso emisorDeTokenDeAcceso;

    private MockMvc mockMvc;

    @BeforeEach
    void prepararMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
    }

    @Test
    void sinTokenRespondeNoAutenticado() throws Exception {
        mockMvc.perform(get(RUTA_PROTEGIDA))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("NO_AUTENTICADO"));
    }

    @Test
    void conUnTokenInvalidoRespondeNoAutenticado() throws Exception {
        mockMvc.perform(get(RUTA_PROTEGIDA).header(HttpHeaders.AUTHORIZATION, "Bearer no-es-un-jwt"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("NO_AUTENTICADO"));
    }

    @Test
    void conUnTokenFirmadoPorOtraClaveRespondeNoAutenticado() throws Exception {
        String ajeno = new EmisorDeTokenDeAccesoParaPruebas().tokenFirmadoConOtraClave();

        mockMvc.perform(get(RUTA_PROTEGIDA).header(HttpHeaders.AUTHORIZATION, "Bearer " + ajeno))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void conElTokenQueEmiteMuevePeroSinCuentaRespondeAccesoDenegado() throws Exception {
        // El token es válido (autentica), pero la persona no tiene una cuenta que pueda usar la aplicación.
        // El caso con cuenta activa está en AccesoPorRequestIT.
        String token = emisorDeTokenDeAcceso.emitirPara(UsuarioId.nuevo()).valor();

        mockMvc.perform(get(RUTA_PROTEGIDA).header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("ACCESO_DENEGADO"));
    }

    @Test
    void lasClavesPublicasSonAccesiblesSinToken() throws Exception {
        mockMvc.perform(get(ClavesPublicasController.RUTA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.keys[0].kid").value("mueve-1"))
                .andExpect(jsonPath("$.keys[0].d").doesNotExist());
    }
}

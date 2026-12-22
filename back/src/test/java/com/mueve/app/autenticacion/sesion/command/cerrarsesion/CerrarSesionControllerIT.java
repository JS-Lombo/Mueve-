package com.mueve.app.autenticacion.sesion.command.cerrarsesion;

import com.mueve.app.autenticacion.sesion.command.renovarsesion.RenovarSesionController;
import com.mueve.app.autenticacion.sesion.command.shared.domain.MotivoDeCierreDeSesion;
import com.mueve.app.autenticacion.sesion.command.shared.domain.Sesion;
import com.mueve.app.autenticacion.sesion.command.shared.domain.SesionId;
import com.mueve.app.autenticacion.sesion.command.shared.domain.SesionRepositorio;
import com.mueve.app.autenticacion.sesion.command.shared.domain.TokenDeRenovacion;
import com.mueve.app.autenticacion.usuario.command.shared.domain.Usuario;
import com.mueve.app.autenticacion.usuario.command.shared.domain.UsuarioMadre;
import com.mueve.app.autenticacion.usuario.command.shared.domain.UsuarioRepositorio;
import com.mueve.app.soporte.PruebaIntegracion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CerrarSesionControllerIT extends PruebaIntegracion {

    @Autowired
    private WebApplicationContext contexto;

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    @Autowired
    private SesionRepositorio sesionRepositorio;

    private MockMvc mockMvc;
    private TokenDeRenovacion vigente;

    @BeforeEach
    void personaConSesionAbierta() {
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
        Usuario persona = UsuarioMadre.unUsuarioNuevo();
        usuarioRepositorio.guardar(persona);
        vigente = TokenDeRenovacion.generarPara(SesionId.nuevo());
        sesionRepositorio.guardar(Sesion.iniciar(vigente.sesionId(), persona.getId(), vigente.hash(),
                Instant.now().minusSeconds(60), Duration.ofDays(30)));
    }

    private ResultActions enviar(String ruta, String refreshToken) throws Exception {
        return mockMvc.perform(post(ruta)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"refreshToken\": \"%s\"}".formatted(refreshToken)));
    }

    @Test
    void cierraLaSesionYElRefreshTokenDejaDeServir() throws Exception {
        enviar(CerrarSesionController.RUTA, vigente.valor()).andExpect(status().isNoContent());
        enviar(CerrarSesionController.RUTA, vigente.valor()).andExpect(status().isNoContent());

        Sesion sesion = sesionRepositorio.buscarPorId(vigente.sesionId()).orElseThrow();
        assertThat(sesion.getMotivoDeCierre()).contains(MotivoDeCierreDeSesion.CERRADA_POR_LA_PERSONA);
        enviar(RenovarSesionController.RUTA, vigente.valor())
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("TOKEN_DE_RENOVACION_INVALIDO"));
    }

    @Test
    void unTokenInventadoRecibe204SinCerrarNada() throws Exception {
        enviar(CerrarSesionController.RUTA, TokenDeRenovacion.generarPara(vigente.sesionId()).valor())
                .andExpect(status().isNoContent());

        assertThat(sesionRepositorio.buscarPorId(vigente.sesionId()).orElseThrow().estaVigente(Instant.now())).isTrue();
    }
}

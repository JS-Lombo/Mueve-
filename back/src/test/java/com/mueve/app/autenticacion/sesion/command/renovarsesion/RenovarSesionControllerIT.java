package com.mueve.app.autenticacion.sesion.command.renovarsesion;

import com.jayway.jsonpath.JsonPath;
import com.mueve.app.autenticacion.sesion.command.shared.domain.MotivoDeCierreDeSesion;
import com.mueve.app.autenticacion.sesion.command.shared.domain.Sesion;
import com.mueve.app.autenticacion.sesion.command.shared.domain.SesionId;
import com.mueve.app.autenticacion.sesion.command.shared.domain.SesionRepositorio;
import com.mueve.app.autenticacion.sesion.command.shared.domain.TokenDeRenovacion;
import com.mueve.app.autenticacion.usuario.command.shared.domain.Usuario;
import com.mueve.app.autenticacion.usuario.command.shared.domain.UsuarioMadre;
import com.mueve.app.autenticacion.usuario.command.shared.domain.UsuarioRepositorio;
import com.mueve.app.autorizacion.rol.command.shared.domain.RolRepositorio;
import com.mueve.app.autorizacion.shared.domain.vo.MotivoBloqueoVO;
import com.mueve.app.autorizacion.shared.domain.vo.NombreRolVO;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistema;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistemaId;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistemaRepositorio;
import com.mueve.app.soporte.PruebaIntegracion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.Duration;
import java.time.Instant;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Renovación de punta a punta contra la base de escritura: rotación, detección de reutilización (el cierre
 * queda guardado aunque la respuesta sea un error) y cuenta bloqueada.
 */
class RenovarSesionControllerIT extends PruebaIntegracion {

    @Autowired
    private WebApplicationContext contexto;

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    @Autowired
    private UsuarioSistemaRepositorio usuarioSistemaRepositorio;

    @Autowired
    private RolRepositorio rolRepositorio;

    @Autowired
    private SesionRepositorio sesionRepositorio;

    private MockMvc mockMvc;
    private UsuarioSistema cuenta;
    private TokenDeRenovacion vigente;

    @BeforeEach
    void personaConSesionAbierta() {
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
        Usuario persona = UsuarioMadre.unUsuarioNuevo();
        usuarioRepositorio.guardar(persona);
        cuenta = UsuarioSistema.crearPara(UsuarioSistemaId.nuevo(), persona.getId(),
                Set.of(rolRepositorio.buscarPorNombre(NombreRolVO.of("CLIENTE")).orElseThrow().getId()));
        usuarioSistemaRepositorio.guardar(cuenta);
        vigente = TokenDeRenovacion.generarPara(SesionId.nuevo());
        sesionRepositorio.guardar(Sesion.iniciar(vigente.sesionId(), persona.getId(), vigente.hash(),
                Instant.now().minusSeconds(60), Duration.ofDays(30)));
    }

    private ResultActions renovar(String refreshToken) throws Exception {
        return mockMvc.perform(post(RenovarSesionController.RUTA)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"refreshToken\": \"%s\"}".formatted(refreshToken)));
    }

    @Test
    void entregaTokensNuevosYElDeAccesoSirve() throws Exception {
        String cuerpo = renovar(vigente.valor())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andReturn().getResponse().getContentAsString();

        String nuevo = JsonPath.read(cuerpo, "$.refreshToken");
        assertThat(nuevo).isNotEqualTo(vigente.valor()).startsWith(vigente.sesionId().valor() + ".");
        Sesion sesion = sesionRepositorio.buscarPorId(vigente.sesionId()).orElseThrow();
        assertThat(sesion.getHashTokenVigente()).isEqualTo(TokenDeRenovacion.leer(nuevo).orElseThrow().hash());

        mockMvc.perform(get("/actuator/info")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + JsonPath.read(cuerpo, "$.accessToken")))
                .andExpect(status().isOk());
    }

    @Test
    void reutilizarElTokenAnteriorCierraLaSesionAunqueLaRespuestaSeaUnError() throws Exception {
        String nuevo = JsonPath.read(renovar(vigente.valor()).andReturn().getResponse().getContentAsString(),
                "$.refreshToken");

        renovar(vigente.valor())
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("TOKEN_DE_RENOVACION_INVALIDO"));

        Sesion sesion = sesionRepositorio.buscarPorId(vigente.sesionId()).orElseThrow();
        assertThat(sesion.getMotivoDeCierre()).contains(MotivoDeCierreDeSesion.TOKEN_REUTILIZADO);
        renovar(nuevo)
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("TOKEN_DE_RENOVACION_INVALIDO"));
    }

    @Test
    void unTokenInventadoRecibe401() throws Exception {
        renovar(TokenDeRenovacion.generarPara(SesionId.nuevo()).valor())
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("TOKEN_DE_RENOVACION_INVALIDO"));
    }

    @Test
    void unaCuentaBloqueadaRecibe403YLaSesionNoRota() throws Exception {
        UsuarioSistema cargada = usuarioSistemaRepositorio.buscarPorId(cuenta.getId()).orElseThrow();
        cargada.bloquear(MotivoBloqueoVO.of("Suplantación de identidad"));
        usuarioSistemaRepositorio.guardar(cargada);

        renovar(vigente.valor())
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("CUENTA_SIN_ACCESO"));

        assertThat(sesionRepositorio.buscarPorId(vigente.sesionId()).orElseThrow().getHashTokenVigente())
                .isEqualTo(vigente.hash());
    }
}

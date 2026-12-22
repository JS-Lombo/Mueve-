package com.mueve.app.autenticacion.sesion.command.iniciarsesioncongoogle;

import com.jayway.jsonpath.JsonPath;
import com.mueve.app.autenticacion.sesion.command.shared.domain.Sesion;
import com.mueve.app.autenticacion.sesion.command.shared.domain.SesionRepositorio;
import com.mueve.app.autenticacion.sesion.command.shared.domain.TokenDeRenovacion;
import com.mueve.app.autenticacion.shared.domain.exception.TokenGoogleInvalidoException;
import com.mueve.app.autenticacion.shared.domain.google.IdentidadGoogle;
import com.mueve.app.autenticacion.shared.domain.google.VerificadorDeCuentaGoogle;
import com.mueve.app.autenticacion.shared.domain.vo.IdentificadorGoogleVO;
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
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Inicio de sesión de punta a punta: HTTP → caso de uso → cuenta en {@code autorizacion} → sesión en la base de
 * escritura, y el token de acceso emitido sirve en una ruta protegida. Solo se reemplaza la verificación con
 * Google, que necesitaría un token real.
 */
class IniciarSesionConGoogleControllerIT extends PruebaIntegracion {

    @MockitoBean
    private VerificadorDeCuentaGoogle verificadorDeCuentaGoogle;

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
    private IdentificadorGoogleVO cuentaGoogle;

    @BeforeEach
    void prepararCuentaDeGoogle() {
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
        cuentaGoogle = IdentificadorGoogleVO.of("google-" + ThreadLocalRandom.current().nextLong(1_000_000L, 9_999_999L));
        when(verificadorDeCuentaGoogle.verificar(anyString()))
                .thenAnswer(invocacion -> new IdentidadGoogle(cuentaGoogle,
                        UsuarioMadre.unUsuarioNuevo().getCorreoElectronico(), "Ana", "Gómez"));
    }

    private UsuarioSistema registrarCliente() {
        Usuario persona = UsuarioMadre.unUsuarioConGoogle(cuentaGoogle, LocalDate.of(1995, 4, 12), LocalDate.now());
        usuarioRepositorio.guardar(persona);
        UsuarioSistema cuenta = UsuarioSistema.crearPara(UsuarioSistemaId.nuevo(), persona.getId(),
                Set.of(rolRepositorio.buscarPorNombre(NombreRolVO.of("CLIENTE")).orElseThrow().getId()));
        usuarioSistemaRepositorio.guardar(cuenta);
        return cuenta;
    }

    private ResultActions iniciarSesion() throws Exception {
        return mockMvc.perform(post(IniciarSesionConGoogleController.RUTA)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"tokenGoogle\": \"token-de-google\"}"));
    }

    @Test
    void abreLaSesionYElTokenDeAccesoSirveEnLasRutasProtegidas() throws Exception {
        UsuarioSistema cuenta = registrarCliente();

        String cuerpo = iniciarSesion()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(org.hamcrest.Matchers.both(
                        org.hamcrest.Matchers.greaterThanOrEqualTo(890)).and(org.hamcrest.Matchers.lessThanOrEqualTo(900))))
                .andExpect(jsonPath("$.refreshToken").value(org.hamcrest.Matchers.matchesPattern(
                        "[0-9a-f-]{36}\\.[A-Za-z0-9_-]{43}")))
                .andReturn().getResponse().getContentAsString();

        TokenDeRenovacion refresh = TokenDeRenovacion.leer(JsonPath.read(cuerpo, "$.refreshToken")).orElseThrow();
        Sesion sesion = sesionRepositorio.buscarPorId(refresh.sesionId()).orElseThrow();
        assertThat(sesion.getUsuarioId()).isEqualTo(cuenta.getUsuarioId());
        assertThat(sesion.getHashTokenVigente()).isEqualTo(refresh.hash());

        String accessToken = JsonPath.read(cuerpo, "$.accessToken");
        mockMvc.perform(get("/actuator/info").header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken))
                .andExpect(status().isOk());
    }

    @Test
    void unaCuentaDeGoogleNoRegistradaRecibe404() throws Exception {
        iniciarSesion()
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("CUENTA_GOOGLE_NO_REGISTRADA"));
    }

    @Test
    void unaCuentaBloqueadaRecibe403() throws Exception {
        UsuarioSistema cuenta = registrarCliente();
        UsuarioSistema cargada = usuarioSistemaRepositorio.buscarPorId(cuenta.getId()).orElseThrow();
        cargada.bloquear(MotivoBloqueoVO.of("Suplantación de identidad"));
        usuarioSistemaRepositorio.guardar(cargada);

        iniciarSesion()
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("CUENTA_SIN_ACCESO"));
    }

    @Test
    void unTokenDeGoogleInvalidoRecibe401() throws Exception {
        when(verificadorDeCuentaGoogle.verificar(anyString())).thenThrow(new TokenGoogleInvalidoException());

        iniciarSesion()
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("TOKEN_GOOGLE_INVALIDO"));
    }
}

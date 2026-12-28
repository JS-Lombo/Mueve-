package com.mueve.app.autenticacion.usuario.command.registrarconductorcongoogle;

import com.jayway.jsonpath.JsonPath;
import com.mueve.app.autenticacion.shared.domain.google.IdentidadGoogle;
import com.mueve.app.autenticacion.shared.domain.google.VerificadorDeCuentaGoogle;
import com.mueve.app.autenticacion.shared.domain.vo.CorreoElectronicoVO;
import com.mueve.app.autenticacion.shared.domain.vo.IdentificadorGoogleVO;
import com.mueve.app.autenticacion.usuario.command.registrarclientecongoogle.RegistrarClienteConGoogleController;
import com.mueve.app.autenticacion.usuario.command.shared.domain.UsuarioRepositorio;
import com.mueve.app.autorizacion.rol.command.shared.domain.RolRepositorio;
import com.mueve.app.autorizacion.shared.domain.identificador.RolId;
import com.mueve.app.autorizacion.shared.domain.vo.MotivoBloqueoVO;
import com.mueve.app.autorizacion.shared.domain.vo.NombreRolVO;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistema;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistemaRepositorio;
import com.mueve.app.shared.domain.acceso.ConsultaDeAcceso;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import com.mueve.app.soporte.PruebaIntegracion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Registro de conductores de punta a punta, incluido el cliente que se hace conductor. Solo se reemplaza la
 * verificación con Google, que necesitaría un token real.
 */
class RegistrarConductorConGoogleControllerIT extends PruebaIntegracion {

    private static final String SOLO_EL_TOKEN = "{\"tokenGoogle\": \"token-de-google\"}";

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
    private ConsultaDeAcceso consultaDeAcceso;

    private MockMvc mockMvc;
    private String registroCompleto;

    @BeforeEach
    void prepararCuentaDeGoogle() {
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
        long sufijo = ThreadLocalRandom.current().nextLong(10_000_000L, 99_999_999L);
        when(verificadorDeCuentaGoogle.verificar(anyString())).thenReturn(new IdentidadGoogle(
                IdentificadorGoogleVO.of("google-" + sufijo), CorreoElectronicoVO.of("ana." + sufijo + "@gmail.com"),
                "Ana", "Gómez"));
        registroCompleto = """
                {
                  "tokenGoogle": "token-de-google",
                  "tipoDocumento": "DNI",
                  "numeroDocumento": "%d",
                  "telefono": "+5491123456789",
                  "fechaNacimiento": "1995-04-12"
                }
                """.formatted(sufijo);
    }

    private ResultActions registrar(String ruta, String cuerpo) throws Exception {
        return mockMvc.perform(post(ruta).contentType(MediaType.APPLICATION_JSON).content(cuerpo));
    }

    private UsuarioId registrado(String ruta, String cuerpo) throws Exception {
        String respuesta = registrar(ruta, cuerpo).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return UsuarioId.of(UUID.fromString(JsonPath.read(respuesta, "$.usuarioId")));
    }

    private RolId rol(String nombre) {
        return rolRepositorio.buscarPorNombre(NombreRolVO.of(nombre)).orElseThrow().getId();
    }

    private UsuarioSistema cuentaDe(UsuarioId usuarioId) {
        return usuarioSistemaRepositorio.buscarPorUsuarioId(usuarioId).orElseThrow();
    }

    @Test
    void debeRegistrarAUnaPersonaNuevaConElRolConductor() throws Exception {
        UsuarioId usuarioId = registrado(RegistrarConductorConGoogleController.RUTA, registroCompleto);

        assertThat(usuarioRepositorio.buscarPorId(usuarioId)).isPresent();
        assertThat(cuentaDe(usuarioId).getRoles()).containsExactly(rol("CONDUCTOR"));
    }

    @Test
    void unClientePuedeHacerseConductorYConservaSuRolAunqueRepitaElRegistro() throws Exception {
        UsuarioId cliente = registrado(RegistrarClienteConGoogleController.RUTA, registroCompleto);
        assertThat(consultaDeAcceso.accesoDe(cliente).orElseThrow().permisos()).doesNotContain("ENVIO_ACTUALIZAR_ESTADO");

        assertThat(registrado(RegistrarConductorConGoogleController.RUTA, SOLO_EL_TOKEN)).isEqualTo(cliente);
        assertThat(registrado(RegistrarConductorConGoogleController.RUTA, SOLO_EL_TOKEN)).isEqualTo(cliente);

        assertThat(cuentaDe(cliente).getRoles()).containsExactlyInAnyOrder(rol("CLIENTE"), rol("CONDUCTOR"));
        assertThat(consultaDeAcceso.accesoDe(cliente).orElseThrow().permisos())
                .contains("ENVIO_CREAR", "ENVIO_ACTUALIZAR_ESTADO");
    }

    @Test
    void unaCuentaBloqueadaNoPuedeHacerseConductor() throws Exception {
        UsuarioId cliente = registrado(RegistrarClienteConGoogleController.RUTA, registroCompleto);
        UsuarioSistema cuenta = cuentaDe(cliente);
        cuenta.bloquear(MotivoBloqueoVO.of("Suplantación de identidad"));
        usuarioSistemaRepositorio.guardar(cuenta);

        registrar(RegistrarConductorConGoogleController.RUTA, SOLO_EL_TOKEN)
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("CUENTA_SIN_ACCESO"));

        assertThat(cuentaDe(cliente).getRoles()).containsExactly(rol("CLIENTE"));
    }

    @Test
    void aUnaPersonaNuevaLeFaltanDatosSiSoloMandaElToken() throws Exception {
        registrar(RegistrarConductorConGoogleController.RUTA, SOLO_EL_TOKEN)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALOR_INVALIDO"));
    }
}

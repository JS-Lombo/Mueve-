package com.mueve.app.autenticacion.usuario.command.registrarclientecongoogle;

import com.mueve.app.autenticacion.shared.domain.exception.TokenGoogleInvalidoException;
import com.mueve.app.autenticacion.shared.domain.google.IdentidadGoogle;
import com.mueve.app.autenticacion.shared.domain.google.VerificadorDeCuentaGoogle;
import com.mueve.app.autenticacion.shared.domain.vo.CorreoElectronicoVO;
import com.mueve.app.autenticacion.shared.domain.vo.IdentificadorGoogleVO;
import com.mueve.app.autenticacion.usuario.command.shared.domain.Usuario;
import com.mueve.app.autenticacion.usuario.command.shared.domain.UsuarioRepositorio;
import com.mueve.app.autorizacion.rol.command.shared.domain.Rol;
import com.mueve.app.autorizacion.rol.command.shared.domain.RolRepositorio;
import com.mueve.app.autorizacion.shared.domain.vo.NombreRolVO;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistema;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistemaRepositorio;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import com.mueve.app.soporte.PruebaIntegracion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.mueve.app.autorizacion.shared.domain.Permiso.ENVIO_CREAR;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Registro de punta a punta: HTTP (con la cadena de seguridad real) → caso de uso → base de escritura, y
 * asignación del rol CLIENTE por el evento de integración. Solo se reemplaza la verificación con Google,
 * que necesitaría un token real.
 */
class RegistrarClienteConGoogleControllerIT extends PruebaIntegracion {

    private static final Pattern USUARIO_ID = Pattern.compile("\"usuarioId\"\\s*:\\s*\"([0-9a-f-]{36})\"");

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

    private MockMvc mockMvc;
    private long sufijo;

    @BeforeEach
    void prepararCuentaDeGoogle() {
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
        sufijo = ThreadLocalRandom.current().nextLong(10_000_000L, 99_999_999L);
        when(verificadorDeCuentaGoogle.verificar(anyString())).thenReturn(new IdentidadGoogle(
                IdentificadorGoogleVO.of("google-" + sufijo), CorreoElectronicoVO.of("ana." + sufijo + "@gmail.com"),
                "Ana", "Gómez"));
    }

    private String registro(String numeroDocumento, String fechaNacimiento) {
        return """
                {
                  "tokenGoogle": "token-de-google",
                  "tipoDocumento": "CEDULA_CIUDADANIA",
                  "numeroDocumento": "%s",
                  "telefono": "+5491123456789",
                  "fechaNacimiento": "%s"
                }
                """.formatted(numeroDocumento, fechaNacimiento);
    }

    private MvcResult registrar(String cuerpo) throws Exception {
        return mockMvc.perform(post(RegistrarClienteConGoogleController.RUTA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andReturn();
    }

    @Test
    void debeRegistrarAlClienteSinSesionYDarleElRolCliente() throws Exception {
        MvcResult respuesta = registrar(registro(String.valueOf(sufijo), "1995-04-12"));

        assertThat(respuesta.getResponse().getStatus()).isEqualTo(201);
        Matcher id = USUARIO_ID.matcher(respuesta.getResponse().getContentAsString());
        assertThat(id.find()).isTrue();
        UsuarioId usuarioId = UsuarioId.of(UUID.fromString(id.group(1)));

        Usuario cliente = usuarioRepositorio.buscarPorId(usuarioId).orElseThrow();
        assertThat(cliente.getCuentaGoogle()).contains(IdentificadorGoogleVO.of("google-" + sufijo));
        assertThat(cliente.nombreCompleto()).isEqualTo("Ana Gómez");

        Rol rolCliente = rolRepositorio.buscarPorNombre(NombreRolVO.of("CLIENTE")).orElseThrow();
        UsuarioSistema cuenta = usuarioSistemaRepositorio.buscarPorUsuarioId(usuarioId).orElseThrow();
        assertThat(cuenta.getRoles()).containsExactly(rolCliente.getId());
        assertThat(cuenta.puede(ENVIO_CREAR, Set.of(rolCliente))).isTrue();
    }

    @Test
    void laMismaCuentaDeGoogleNoSePuedeRegistrarDosVeces() throws Exception {
        registrar(registro(String.valueOf(sufijo), "1995-04-12"));

        mockMvc.perform(post(RegistrarClienteConGoogleController.RUTA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registro(String.valueOf(sufijo + 1), "1995-04-12")))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.codigo").value("CUENTA_GOOGLE_YA_REGISTRADA"));
    }

    @Test
    void unMenorDeEdadRecibe422ConSuCodigoDeError() throws Exception {
        mockMvc.perform(post(RegistrarClienteConGoogleController.RUTA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registro(String.valueOf(sufijo), "2015-01-01")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.codigo").value("EDAD_MINIMA_NO_CUMPLIDA"))
                .andExpect(jsonPath("$.detail").value("Para registrarse hay que tener al menos 18 años"));
    }

    @Test
    void unDatoInvalidoRecibe400ConElCampo() throws Exception {
        mockMvc.perform(post(RegistrarClienteConGoogleController.RUTA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registro("12ab", "1995-04-12")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALOR_INVALIDO"))
                .andExpect(jsonPath("$.campo").exists());
    }

    @Test
    void unTokenDeGoogleInvalidoRecibe401() throws Exception {
        when(verificadorDeCuentaGoogle.verificar(anyString())).thenThrow(new TokenGoogleInvalidoException());

        mockMvc.perform(post(RegistrarClienteConGoogleController.RUTA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registro(String.valueOf(sufijo), "1995-04-12")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("TOKEN_GOOGLE_INVALIDO"));
    }

    @Test
    void lasDemasRutasExigenSesion() throws Exception {
        mockMvc.perform(get("/api/autenticacion/usuarios"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.codigo").value("NO_AUTENTICADO"));
    }
}

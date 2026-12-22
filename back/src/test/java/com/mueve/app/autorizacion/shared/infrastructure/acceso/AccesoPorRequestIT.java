package com.mueve.app.autorizacion.shared.infrastructure.acceso;

import com.mueve.app.autenticacion.shared.domain.token.EmisorDeTokenDeAcceso;
import com.mueve.app.autenticacion.usuario.command.shared.domain.Usuario;
import com.mueve.app.autenticacion.usuario.command.shared.domain.UsuarioMadre;
import com.mueve.app.autenticacion.usuario.command.shared.domain.UsuarioRepositorio;
import com.mueve.app.autorizacion.rol.command.shared.domain.Rol;
import com.mueve.app.autorizacion.rol.command.shared.domain.RolRepositorio;
import com.mueve.app.autorizacion.shared.domain.identificador.RolId;
import com.mueve.app.autorizacion.shared.domain.vo.DescripcionRolVO;
import com.mueve.app.autorizacion.shared.domain.vo.MotivoBloqueoVO;
import com.mueve.app.autorizacion.shared.domain.vo.NombreRolVO;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistema;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistemaId;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistemaRepositorio;
import com.mueve.app.shared.domain.acceso.ConsultaDeAcceso;
import com.mueve.app.soporte.PruebaIntegracion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

import static com.mueve.app.autorizacion.shared.domain.Permiso.ENVIO_CONSULTAR;
import static com.mueve.app.autorizacion.shared.domain.Permiso.ENVIO_CREAR;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * El acceso se comprueba en cada request contra la caché, y la caché se invalida al guardar una cuenta o un
 * rol: un bloqueo se aplica en el siguiente request aunque el token de acceso siga vigente.
 */
class AccesoPorRequestIT extends PruebaIntegracion {

    private static final String RUTA_PROTEGIDA = "/actuator/info";

    @Autowired
    private WebApplicationContext contexto;

    @Autowired
    private EmisorDeTokenDeAcceso emisorDeTokenDeAcceso;

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    @Autowired
    private UsuarioSistemaRepositorio usuarioSistemaRepositorio;

    @Autowired
    private RolRepositorio rolRepositorio;

    @Autowired
    private ConsultaDeAcceso consultaDeAcceso;

    @Autowired
    private CacheManager cacheManager;

    private MockMvc mockMvc;
    private Rol rol;
    private UsuarioSistema cuenta;
    private String token;

    @BeforeEach
    void personaConCuentaActiva() {
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
        rol = Rol.crear(RolId.nuevo(), NombreRolVO.of("PRUEBA_" + ThreadLocalRandom.current().nextLong(1_000_000_000L)),
                DescripcionRolVO.of("Rol de prueba de la caché de accesos"), List.of(ENVIO_CREAR, ENVIO_CONSULTAR));
        rolRepositorio.guardar(rol);
        Usuario persona = UsuarioMadre.unUsuarioNuevo();
        usuarioRepositorio.guardar(persona);
        cuenta = UsuarioSistema.crearPara(UsuarioSistemaId.nuevo(), persona.getId(), Set.of(rol.getId()));
        usuarioSistemaRepositorio.guardar(cuenta);
        token = emisorDeTokenDeAcceso.emitirPara(persona.getId()).valor();
    }

    private ResultActions pedirConToken() throws Exception {
        return mockMvc.perform(get(RUTA_PROTEGIDA).header(HttpHeaders.AUTHORIZATION, "Bearer " + token));
    }

    private Cache cache() {
        return cacheManager.getCache(CacheDeAccesos.NOMBRE);
    }

    @Test
    void unaCuentaActivaPasaYSuAccesoQuedaEnCache() throws Exception {
        pedirConToken().andExpect(status().isOk());

        assertThat(cache().get(cuenta.getUsuarioId())).isNotNull();
    }

    @Test
    void bloquearLaCuentaSeAplicaEnElSiguienteRequest() throws Exception {
        pedirConToken().andExpect(status().isOk());

        UsuarioSistema cargada = usuarioSistemaRepositorio.buscarPorId(cuenta.getId()).orElseThrow();
        cargada.bloquear(MotivoBloqueoVO.of("Suplantación de identidad"));
        usuarioSistemaRepositorio.guardar(cargada);

        assertThat(cache().get(cuenta.getUsuarioId())).isNull();
        pedirConToken()
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("ACCESO_DENEGADO"));
    }

    @Test
    void cambiarUnRolInvalidaElAccesoDeTodos() {
        assertThat(consultaDeAcceso.accesoDe(cuenta.getUsuarioId()).orElseThrow().permisos())
                .contains("ENVIO_CREAR");

        Rol cargado = rolRepositorio.buscarPorId(rol.getId()).orElseThrow();
        cargado.quitarPermiso(ENVIO_CREAR);
        rolRepositorio.guardar(cargado);

        assertThat(cache().get(cuenta.getUsuarioId())).isNull();
        assertThat(consultaDeAcceso.accesoDe(cuenta.getUsuarioId()).orElseThrow().permisos())
                .containsExactly("ENVIO_CONSULTAR");
    }
}

package com.mueve.app.conductor.conductor.command.shared;

import com.mueve.app.conductor.conductor.command.shared.domain.Conductor;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorRepositorio;
import com.jayway.jsonpath.JsonPath;
import com.mueve.app.autenticacion.shared.domain.token.EmisorDeTokenDeAcceso;
import com.mueve.app.autorizacion.rol.command.shared.domain.Rol;
import com.mueve.app.autorizacion.rol.command.shared.domain.RolRepositorio;
import com.mueve.app.autorizacion.shared.domain.vo.NombreRolVO;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistema;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistemaId;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistemaRepositorio;
import com.mueve.app.conductor.shared.domain.archivo.ArchivoDeDocumento;
import com.mueve.app.shared.domain.acceso.PerfilDeAcceso;
import com.mueve.app.shared.domain.evento.PersonaRegistrada;
import com.mueve.app.shared.domain.evento.PublicadorDeEventos;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import com.mueve.app.soporte.PruebaIntegracion;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

/**
 * Base de las pruebas de presentación y revisión de documentos: solicitudes autenticadas con un token real y acceso al
 * almacén para comprobar qué archivos quedaron.
 */
public abstract class PruebaDeDocumentos extends PruebaIntegracion {

    @Autowired
    private WebApplicationContext contexto;

    @Autowired
    private EmisorDeTokenDeAcceso emisorDeTokenDeAcceso;

    @Autowired
    private PublicadorDeEventos publicadorDeEventos;

    @Autowired
    private RolRepositorio rolRepositorio;

    @Autowired
    private UsuarioSistemaRepositorio usuarioSistemaRepositorio;

    @Autowired
    private S3Client clienteS3;

    @Value("${mueve.almacen.bucket}")
    private String bucket;

    @Autowired
    protected ConductorRepositorio conductorRepositorio;

    private MockMvc mockMvc;

    @BeforeEach
    void prepararMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
    }

    /** Persona con una cuenta activa y el rol de ese perfil. */
    protected UsuarioId unaPersonaCon(PerfilDeAcceso perfil) {
        UsuarioId usuarioId = UsuarioId.nuevo();
        publicadorDeEventos.publicar(new PersonaRegistrada(usuarioId, perfil, Instant.now()));
        return usuarioId;
    }

    /** Persona de Mueve con una cuenta activa y el rol REVISOR. */
    protected UsuarioId unRevisor() {
        UsuarioId usuarioId = UsuarioId.nuevo();
        Rol rolRevisor = rolRepositorio.buscarPorNombre(NombreRolVO.of("REVISOR")).orElseThrow();
        usuarioSistemaRepositorio.guardar(
                UsuarioSistema.crearPara(UsuarioSistemaId.nuevo(), usuarioId, Set.of(rolRevisor.getId())));
        return usuarioId;
    }

    protected static MockMultipartFile archivo(String campo, byte[] contenido) {
        return new MockMultipartFile(campo, contenido);
    }

    protected ResultActions enviarComo(UsuarioId usuarioId, AbstractMockHttpServletRequestBuilder<?> solicitud)
            throws Exception {
        return mockMvc.perform(solicitud.header(HttpHeaders.AUTHORIZATION,
                "Bearer " + emisorDeTokenDeAcceso.emitirPara(usuarioId).valor()));
    }

    protected static UUID presentacionDe(ResultActions respuesta) throws Exception {
        return UUID.fromString(JsonPath.read(respuesta.andReturn().getResponse().getContentAsString(),
                "$.presentacionId"));
    }

    protected Conductor conductorDe(UsuarioId usuarioId) {
        return conductorRepositorio.buscarPorUsuarioId(usuarioId).orElseThrow();
    }

    protected byte[] contenidoGuardado(ArchivoDeDocumento archivo) {
        return clienteS3.getObjectAsBytes(solicitud -> solicitud.bucket(bucket).key(archivo.clave())).asByteArray();
    }

    protected boolean estaGuardado(ArchivoDeDocumento archivo) {
        try {
            clienteS3.headObject(solicitud -> solicitud.bucket(bucket).key(archivo.clave()));
            return true;
        } catch (NoSuchKeyException noExiste) {
            return false;
        }
    }
}

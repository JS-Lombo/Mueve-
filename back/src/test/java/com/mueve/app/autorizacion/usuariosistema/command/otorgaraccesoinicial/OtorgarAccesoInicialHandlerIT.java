package com.mueve.app.autorizacion.usuariosistema.command.otorgaraccesoinicial;

import com.mueve.app.autorizacion.rol.command.shared.domain.Rol;
import com.mueve.app.autorizacion.rol.command.shared.domain.RolRepositorio;
import com.mueve.app.autorizacion.shared.domain.vo.NombreRolVO;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistema;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistemaRepositorio;
import com.mueve.app.shared.domain.acceso.PerfilDeAcceso;
import com.mueve.app.shared.domain.evento.PersonaRegistrada;
import com.mueve.app.shared.domain.evento.PublicadorDeEventos;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import com.mueve.app.soporte.PruebaIntegracion;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprueba que el evento {@link PersonaRegistrada}, publicado por el puerto compartido, llega a
 * {@code autorizacion} y deja la cuenta con los roles en la base de escritura.
 */
class OtorgarAccesoInicialHandlerIT extends PruebaIntegracion {

    @Autowired
    private PublicadorDeEventos publicadorDeEventos;

    @Autowired
    private UsuarioSistemaRepositorio usuarioSistemaRepositorio;

    @Autowired
    private RolRepositorio rolRepositorio;

    @Test
    void unClienteQueSeHaceConductorConservaUnaSolaCuentaConAmbosRoles() {
        UsuarioId usuarioId = UsuarioId.nuevo();

        publicadorDeEventos.publicar(new PersonaRegistrada(usuarioId, PerfilDeAcceso.CLIENTE, Instant.now()));
        publicadorDeEventos.publicar(new PersonaRegistrada(usuarioId, PerfilDeAcceso.CONDUCTOR, Instant.now()));

        Rol cliente = rolRepositorio.buscarPorNombre(NombreRolVO.of("CLIENTE")).orElseThrow();
        Rol conductor = rolRepositorio.buscarPorNombre(NombreRolVO.of("CONDUCTOR")).orElseThrow();
        UsuarioSistema cuenta = usuarioSistemaRepositorio.buscarPorUsuarioId(usuarioId).orElseThrow();
        assertThat(cuenta.getRoles()).containsExactlyInAnyOrder(cliente.getId(), conductor.getId());
    }
}

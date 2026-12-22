package com.mueve.app.autorizacion.usuariosistema.command.shared.infrastructure.acceso;

import com.mueve.app.autorizacion.rol.command.shared.domain.RolRepositorio;
import com.mueve.app.autorizacion.shared.infrastructure.acceso.CacheDeAccesos;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistema;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistemaRepositorio;
import com.mueve.app.shared.domain.acceso.AccesoDeUsuario;
import com.mueve.app.shared.domain.acceso.ConsultaDeAcceso;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Adaptador de {@link ConsultaDeAcceso}: calcula el acceso de una persona con su {@link UsuarioSistema} y
 * sus roles. Lee de la base de escritura a propósito: un bloqueo o un permiso revocado tiene que aplicarse
 * en el acto, sin la demora de la base de lectura.
 *
 * <p>El resultado se guarda en la {@link CacheDeAccesos}, que se invalida al guardar una cuenta o un rol.
 */
@Component
public class ConsultaDeAccesoAdapter implements ConsultaDeAcceso {

    private final UsuarioSistemaRepositorio usuarioSistemaRepositorio;
    private final RolRepositorio rolRepositorio;

    public ConsultaDeAccesoAdapter(UsuarioSistemaRepositorio usuarioSistemaRepositorio,
                                   RolRepositorio rolRepositorio) {
        this.usuarioSistemaRepositorio = usuarioSistemaRepositorio;
        this.rolRepositorio = rolRepositorio;
    }

    @Override
    @Cacheable(cacheNames = CacheDeAccesos.NOMBRE, key = "#usuarioId")
    public Optional<AccesoDeUsuario> accesoDe(UsuarioId usuarioId) {
        return usuarioSistemaRepositorio.buscarPorUsuarioId(usuarioId).map(this::accesoDe);
    }

    private AccesoDeUsuario accesoDe(UsuarioSistema cuenta) {
        return new AccesoDeUsuario(
                cuenta.getUsuarioId(),
                cuenta.puedeOperar(),
                cuenta.permisos(rolRepositorio.buscarPorIds(cuenta.getRoles())).stream()
                        .map(Enum::name)
                        .collect(Collectors.toUnmodifiableSet()));
    }
}

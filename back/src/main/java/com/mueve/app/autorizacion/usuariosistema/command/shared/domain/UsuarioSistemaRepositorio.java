package com.mueve.app.autorizacion.usuariosistema.command.shared.domain;

import com.mueve.app.shared.domain.identificador.UsuarioId;

import java.util.Optional;

/**
 * Puerto de salida: persistencia del agregado {@link UsuarioSistema}.
 */
public interface UsuarioSistemaRepositorio {

    void guardar(UsuarioSistema usuarioSistema);

    Optional<UsuarioSistema> buscarPorId(UsuarioSistemaId id);

    Optional<UsuarioSistema> buscarPorUsuarioId(UsuarioId usuarioId);

    boolean existeParaUsuario(UsuarioId usuarioId);
}

package com.mueve.app.autorizacion.usuariosistema.command.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.escritura.RepositorioEscritura;

import java.util.Optional;
import java.util.UUID;

/**
 * Repositorio Spring Data de {@link UsuarioSistemaEntity} sobre la base de datos de ESCRITURA.
 */
public interface UsuarioSistemaJpaRepository extends RepositorioEscritura<UsuarioSistemaEntity, UUID> {

    Optional<UsuarioSistemaEntity> findByUsuarioId(UUID usuarioId);

    boolean existsByUsuarioId(UUID usuarioId);
}

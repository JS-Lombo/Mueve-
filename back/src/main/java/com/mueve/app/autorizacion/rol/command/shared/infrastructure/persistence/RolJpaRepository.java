package com.mueve.app.autorizacion.rol.command.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.escritura.RepositorioEscritura;

import java.util.Optional;
import java.util.UUID;

/**
 * Repositorio Spring Data de {@link RolEntity} sobre la base de datos de ESCRITURA.
 */
public interface RolJpaRepository extends RepositorioEscritura<RolEntity, UUID> {

    Optional<RolEntity> findByNombre(String nombre);

    boolean existsByNombre(String nombre);
}

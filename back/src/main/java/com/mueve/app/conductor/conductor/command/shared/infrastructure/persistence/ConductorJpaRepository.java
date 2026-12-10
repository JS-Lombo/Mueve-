package com.mueve.app.conductor.conductor.command.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.escritura.RepositorioEscritura;

import java.util.UUID;

/**
 * Repositorio Spring Data de {@link ConductorEntity} sobre la base de datos de ESCRITURA.
 */
public interface ConductorJpaRepository extends RepositorioEscritura<ConductorEntity, UUID> {
}

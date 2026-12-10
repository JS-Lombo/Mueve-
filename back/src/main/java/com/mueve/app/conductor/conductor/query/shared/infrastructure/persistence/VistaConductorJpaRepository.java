package com.mueve.app.conductor.conductor.query.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.lectura.RepositorioLectura;

import java.util.UUID;

/**
 * Repositorio Spring Data (solo lectura) de {@link VistaConductorEntity} sobre la base de datos de LECTURA.
 */
public interface VistaConductorJpaRepository extends RepositorioLectura<VistaConductorEntity, UUID> {
}

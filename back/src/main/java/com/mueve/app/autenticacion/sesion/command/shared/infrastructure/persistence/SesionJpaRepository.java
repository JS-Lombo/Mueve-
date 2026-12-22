package com.mueve.app.autenticacion.sesion.command.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.escritura.RepositorioEscritura;

import java.util.UUID;

/**
 * Repositorio Spring Data de {@link SesionEntity} en la base de escritura.
 */
public interface SesionJpaRepository extends RepositorioEscritura<SesionEntity, UUID> {
}

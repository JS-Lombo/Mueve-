package com.mueve.app.conductor.vehiculo.command.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.escritura.RepositorioEscritura;

import java.util.Optional;
import java.util.UUID;

/**
 * Repositorio Spring Data de {@link VehiculoEntity} sobre la base de datos de ESCRITURA.
 */
public interface VehiculoJpaRepository extends RepositorioEscritura<VehiculoEntity, UUID> {

    Optional<VehiculoEntity> findByConductorId(UUID conductorId);

    boolean existsByPatente(String patente);

    boolean existsByConductorId(UUID conductorId);
}

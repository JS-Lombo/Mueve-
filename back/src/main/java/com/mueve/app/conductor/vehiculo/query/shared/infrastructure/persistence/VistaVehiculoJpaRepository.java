package com.mueve.app.conductor.vehiculo.query.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.lectura.RepositorioLectura;

import java.util.UUID;

/**
 * Repositorio Spring Data (solo lectura) de {@link VistaVehiculoEntity} sobre la base de datos de LECTURA.
 */
public interface VistaVehiculoJpaRepository extends RepositorioLectura<VistaVehiculoEntity, UUID> {
}

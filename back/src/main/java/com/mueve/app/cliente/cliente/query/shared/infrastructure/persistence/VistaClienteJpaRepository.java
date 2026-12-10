package com.mueve.app.cliente.cliente.query.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.lectura.RepositorioLectura;

import java.util.UUID;

/**
 * Repositorio Spring Data (solo lectura) de {@link VistaClienteEntity} sobre la base de datos de LECTURA.
 */
public interface VistaClienteJpaRepository extends RepositorioLectura<VistaClienteEntity, UUID> {
}

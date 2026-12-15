package com.mueve.app.autorizacion.rol.query.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.lectura.RepositorioLectura;

import java.util.UUID;

/**
 * Repositorio Spring Data (solo lectura) de {@link VistaRolEntity} sobre la base de datos de LECTURA.
 */
public interface VistaRolJpaRepository extends RepositorioLectura<VistaRolEntity, UUID> {
}

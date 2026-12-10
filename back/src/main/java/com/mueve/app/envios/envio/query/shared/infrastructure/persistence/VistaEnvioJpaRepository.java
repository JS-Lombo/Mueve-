package com.mueve.app.envios.envio.query.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.lectura.RepositorioLectura;

import java.util.UUID;

/**
 * Repositorio Spring Data (solo lectura) de {@link VistaEnvioEntity} sobre la base de datos de LECTURA.
 */
public interface VistaEnvioJpaRepository extends RepositorioLectura<VistaEnvioEntity, UUID> {
}

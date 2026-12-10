package com.mueve.app.envios.envio.command.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.escritura.RepositorioEscritura;

import java.util.UUID;

/**
 * Repositorio Spring Data de {@link EnvioEntity} sobre la base de datos de ESCRITURA.
 */
public interface EnvioJpaRepository extends RepositorioEscritura<EnvioEntity, UUID> {
}

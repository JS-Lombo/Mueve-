package com.mueve.app.cliente.cliente.command.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.escritura.RepositorioEscritura;

import java.util.UUID;

/**
 * Repositorio Spring Data de {@link ClienteEntity} sobre la base de datos de ESCRITURA.
 */
public interface ClienteJpaRepository extends RepositorioEscritura<ClienteEntity, UUID> {
}

package com.mueve.app.pagos.pago.command.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.escritura.RepositorioEscritura;

import java.util.UUID;

/**
 * Repositorio Spring Data de {@link PagoEntity} sobre la base de datos de ESCRITURA.
 */
public interface PagoJpaRepository extends RepositorioEscritura<PagoEntity, UUID> {
}

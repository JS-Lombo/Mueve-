package com.mueve.app.pagos.pago.query.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.lectura.RepositorioLectura;

import java.util.UUID;

/**
 * Repositorio Spring Data (solo lectura) de {@link VistaPagoEntity} sobre la base de datos de LECTURA.
 */
public interface VistaPagoJpaRepository extends RepositorioLectura<VistaPagoEntity, UUID> {
}

package com.mueve.app.autenticacion.usuario.query.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.lectura.RepositorioLectura;

import java.util.UUID;

/**
 * Repositorio Spring Data (solo lectura) de {@link VistaUsuarioEntity} sobre la base de datos de LECTURA.
 */
public interface VistaUsuarioJpaRepository extends RepositorioLectura<VistaUsuarioEntity, UUID> {
}

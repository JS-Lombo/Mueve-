package com.mueve.app.autorizacion.usuariosistema.query.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.lectura.RepositorioLectura;

import java.util.UUID;

/**
 * Repositorio Spring Data (solo lectura) de {@link VistaUsuarioSistemaEntity} sobre la base de datos de LECTURA.
 */
public interface VistaUsuarioSistemaJpaRepository extends RepositorioLectura<VistaUsuarioSistemaEntity, UUID> {
}

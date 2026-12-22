package com.mueve.app.autenticacion.usuario.command.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.escritura.RepositorioEscritura;

import java.util.Optional;
import java.util.UUID;

/**
 * Repositorio Spring Data de {@link UsuarioEntity} sobre la base de datos de ESCRITURA.
 */
public interface UsuarioJpaRepository extends RepositorioEscritura<UsuarioEntity, UUID> {

    boolean existsByCorreoElectronico(String correoElectronico);

    boolean existsByTipoDocumentoAndNumeroDocumento(String tipoDocumento, String numeroDocumento);

    boolean existsByCuentaGoogle(String cuentaGoogle);

    Optional<UsuarioEntity> findByCuentaGoogle(String cuentaGoogle);
}

package com.mueve.app.autorizacion.usuariosistema.command.shared.domain.exception;

import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistemaId;
import com.mueve.app.shared.domain.errorcode.CodigoError;
import com.mueve.app.shared.domain.exception.ReglaDeNegocioException;

/**
 * Se intentó retirar el último rol de una cuenta.
 */
public class UsuarioSistemaSinRolesException extends ReglaDeNegocioException {

    public UsuarioSistemaSinRolesException(UsuarioSistemaId id) {
        super(CodigoError.USUARIO_SISTEMA_SIN_ROLES, "La cuenta " + id + " debe conservar al menos un rol");
    }
}

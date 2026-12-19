package com.mueve.app.autorizacion.usuariosistema.command.shared.domain.exception;

import com.mueve.app.autorizacion.shared.domain.errorcode.AutorizacionErrorCode;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistemaId;
import com.mueve.app.shared.domain.exception.DomainException;

/**
 * Se intentó retirar el último rol de una cuenta.
 */
public class UsuarioSistemaSinRolesException extends DomainException {

    public UsuarioSistemaSinRolesException(UsuarioSistemaId id) {
        super(AutorizacionErrorCode.USUARIO_SISTEMA_SIN_ROLES, "La cuenta " + id + " debe conservar al menos un rol");
    }
}

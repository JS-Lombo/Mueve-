package com.mueve.app.autorizacion.usuariosistema.command.shared.domain.exception;

import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.UsuarioSistemaId;
import com.mueve.app.shared.domain.exception.ReglaDeNegocioException;

/**
 * Se intentó retirar el último rol de una cuenta.
 */
public class UsuarioSistemaSinRolesException extends ReglaDeNegocioException {

    public UsuarioSistemaSinRolesException(UsuarioSistemaId id) {
        super("La cuenta " + id + " debe conservar al menos un rol");
    }
}

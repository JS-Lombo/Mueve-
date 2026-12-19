package com.mueve.app.autenticacion.usuario.command.shared.domain.exception;

import com.mueve.app.autenticacion.shared.domain.errorcode.AutenticacionErrorCode;
import com.mueve.app.shared.domain.exception.DomainException;

/**
 * La cuenta de Google ya pertenece a una persona registrada: debe iniciar sesión en lugar de registrarse.
 */
public class CuentaGoogleYaRegistradaException extends DomainException {

    public CuentaGoogleYaRegistradaException() {
        super(AutenticacionErrorCode.CUENTA_GOOGLE_YA_REGISTRADA, AutenticacionErrorCode.CUENTA_GOOGLE_YA_REGISTRADA.getDescripcion());
    }
}

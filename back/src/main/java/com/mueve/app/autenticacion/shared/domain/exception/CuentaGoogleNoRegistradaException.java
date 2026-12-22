package com.mueve.app.autenticacion.shared.domain.exception;

import com.mueve.app.autenticacion.shared.domain.errorcode.AutenticacionErrorCode;
import com.mueve.app.shared.domain.exception.DomainException;

/**
 * Se intentó iniciar sesión con una cuenta de Google que no está registrada: la app debe llevar a la persona
 * al registro.
 */
public class CuentaGoogleNoRegistradaException extends DomainException {

    public CuentaGoogleNoRegistradaException() {
        super(AutenticacionErrorCode.CUENTA_GOOGLE_NO_REGISTRADA);
    }
}

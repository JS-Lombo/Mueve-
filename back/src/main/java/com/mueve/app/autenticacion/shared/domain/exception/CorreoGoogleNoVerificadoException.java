package com.mueve.app.autenticacion.shared.domain.exception;

import com.mueve.app.autenticacion.shared.domain.errorcode.AutenticacionErrorCode;
import com.mueve.app.shared.domain.exception.DomainException;

/**
 * La cuenta de Google no tiene el correo verificado: Mueve no la acepta porque no se puede confiar en él.
 */
public class CorreoGoogleNoVerificadoException extends DomainException {

    public CorreoGoogleNoVerificadoException() {
        super(AutenticacionErrorCode.CORREO_GOOGLE_NO_VERIFICADO, AutenticacionErrorCode.CORREO_GOOGLE_NO_VERIFICADO.getDescripcion());
    }
}

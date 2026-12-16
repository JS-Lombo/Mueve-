package com.mueve.app.autenticacion.shared.domain.exception;

import com.mueve.app.shared.domain.errorcode.CodigoError;
import com.mueve.app.shared.domain.exception.ReglaDeNegocioException;

/**
 * La cuenta de Google no tiene el correo verificado: Mueve no la acepta porque no se puede confiar en él.
 */
public class CorreoGoogleNoVerificadoException extends ReglaDeNegocioException {

    public CorreoGoogleNoVerificadoException() {
        super(CodigoError.CORREO_GOOGLE_NO_VERIFICADO, CodigoError.CORREO_GOOGLE_NO_VERIFICADO.getDescripcion());
    }
}

package com.mueve.app.autenticacion.usuario.command.shared.domain.exception;

import com.mueve.app.shared.domain.errorcode.CodigoError;
import com.mueve.app.shared.domain.exception.ReglaDeNegocioException;

/**
 * La cuenta de Google ya pertenece a una persona registrada: debe iniciar sesión en lugar de registrarse.
 */
public class CuentaGoogleYaRegistradaException extends ReglaDeNegocioException {

    public CuentaGoogleYaRegistradaException() {
        super(CodigoError.CUENTA_GOOGLE_YA_REGISTRADA, CodigoError.CUENTA_GOOGLE_YA_REGISTRADA.getDescripcion());
    }
}

package com.mueve.app.autenticacion.usuario.command.shared.domain.exception;

import com.mueve.app.shared.domain.errorcode.CodigoError;
import com.mueve.app.shared.domain.exception.ReglaDeNegocioException;

/**
 * La persona no tiene la edad mínima para registrarse en Mueve.
 */
public class EdadMinimaNoCumplidaException extends ReglaDeNegocioException {

    public EdadMinimaNoCumplidaException(int edadMinima) {
        super(CodigoError.EDAD_MINIMA_NO_CUMPLIDA, "Para registrarse hay que tener al menos " + edadMinima + " años");
    }
}

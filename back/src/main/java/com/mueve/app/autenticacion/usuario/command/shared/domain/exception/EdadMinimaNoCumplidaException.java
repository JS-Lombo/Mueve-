package com.mueve.app.autenticacion.usuario.command.shared.domain.exception;

import com.mueve.app.autenticacion.shared.domain.errorcode.AutenticacionErrorCode;
import com.mueve.app.shared.domain.exception.DomainException;

/**
 * La persona no tiene la edad mínima para registrarse en Mueve.
 */
public class EdadMinimaNoCumplidaException extends DomainException {

    public EdadMinimaNoCumplidaException(int edadMinima) {
        super(AutenticacionErrorCode.EDAD_MINIMA_NO_CUMPLIDA, "Para registrarse hay que tener al menos " + edadMinima + " años");
    }
}

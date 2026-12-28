package com.mueve.app.conductor.conductor.command.shared.domain.exception;

import com.mueve.app.conductor.shared.domain.errorcode.ConductorErrorCode;
import com.mueve.app.shared.domain.exception.DomainException;

/**
 * La persona todavía no presentó su identidad, que es lo que la registra como conductor.
 */
public class ConductorNoRegistradoException extends DomainException {

    public ConductorNoRegistradoException() {
        super(ConductorErrorCode.CONDUCTOR_NO_REGISTRADO);
    }
}

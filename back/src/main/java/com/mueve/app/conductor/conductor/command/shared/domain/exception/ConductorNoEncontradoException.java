package com.mueve.app.conductor.conductor.command.shared.domain.exception;

import com.mueve.app.conductor.shared.domain.errorcode.ConductorErrorCode;
import com.mueve.app.shared.domain.exception.DomainException;

/**
 * No existe un conductor con ese id.
 */
public class ConductorNoEncontradoException extends DomainException {

    public ConductorNoEncontradoException() {
        super(ConductorErrorCode.CONDUCTOR_NO_ENCONTRADO);
    }
}

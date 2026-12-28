package com.mueve.app.conductor.conductor.command.shared.domain.exception;

import com.mueve.app.conductor.shared.domain.errorcode.ConductorErrorCode;
import com.mueve.app.shared.domain.exception.DomainException;

/**
 * Otro conductor ya presentó ese DNI.
 */
public class DniDeConductorYaRegistradoException extends DomainException {

    public DniDeConductorYaRegistradoException() {
        super(ConductorErrorCode.DNI_DE_CONDUCTOR_YA_REGISTRADO);
    }
}

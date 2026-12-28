package com.mueve.app.conductor.conductor.command.shared.domain.exception;

import com.mueve.app.conductor.shared.domain.errorcode.ConductorErrorCode;
import com.mueve.app.shared.domain.exception.DomainException;

/**
 * Otro conductor ya presentó esa licencia.
 */
public class LicenciaYaRegistradaException extends DomainException {

    public LicenciaYaRegistradaException() {
        super(ConductorErrorCode.LICENCIA_YA_REGISTRADA);
    }
}

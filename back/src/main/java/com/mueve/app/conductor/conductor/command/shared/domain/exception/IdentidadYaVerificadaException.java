package com.mueve.app.conductor.conductor.command.shared.domain.exception;

import com.mueve.app.conductor.shared.domain.errorcode.ConductorErrorCode;
import com.mueve.app.shared.domain.exception.DomainException;

/**
 * La identidad del conductor ya fue aprobada: su DNI y su CUIL no cambian.
 */
public class IdentidadYaVerificadaException extends DomainException {

    public IdentidadYaVerificadaException() {
        super(ConductorErrorCode.IDENTIDAD_YA_VERIFICADA, "El DNI y el CUIL ya fueron verificados y no se pueden cambiar");
    }
}

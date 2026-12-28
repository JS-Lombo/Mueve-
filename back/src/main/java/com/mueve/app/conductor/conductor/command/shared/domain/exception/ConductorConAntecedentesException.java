package com.mueve.app.conductor.conductor.command.shared.domain.exception;

import com.mueve.app.conductor.shared.domain.errorcode.ConductorErrorCode;
import com.mueve.app.shared.domain.exception.DomainException;
import com.mueve.app.shared.domain.identificador.ConductorId;

/**
 * Se intentó habilitar a un conductor cuyo certificado de antecedentes penales registra antecedentes.
 */
public class ConductorConAntecedentesException extends DomainException {

    public ConductorConAntecedentesException(ConductorId id) {
        super(ConductorErrorCode.CONDUCTOR_CON_ANTECEDENTES, "No se puede habilitar al conductor " + id + ": su certificado registra antecedentes penales");
    }
}

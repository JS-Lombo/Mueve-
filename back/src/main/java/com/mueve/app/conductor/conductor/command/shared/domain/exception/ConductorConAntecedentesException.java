package com.mueve.app.conductor.conductor.command.shared.domain.exception;

import com.mueve.app.shared.domain.errorcode.CodigoError;
import com.mueve.app.shared.domain.exception.ReglaDeNegocioException;
import com.mueve.app.shared.domain.identificador.ConductorId;

/**
 * Se intentó aprobar a un conductor cuyo certificado de antecedentes penales registra antecedentes.
 */
public class ConductorConAntecedentesException extends ReglaDeNegocioException {

    public ConductorConAntecedentesException(ConductorId id) {
        super(CodigoError.CONDUCTOR_CON_ANTECEDENTES, "No se puede aprobar al conductor " + id + ": su certificado registra antecedentes penales");
    }
}

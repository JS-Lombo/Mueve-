package com.mueve.app.conductor.shared.domain.exception;

import com.mueve.app.conductor.shared.domain.errorcode.ConductorErrorCode;
import com.mueve.app.shared.domain.exception.DomainException;

/**
 * La presentación que se quiso revisar ya fue revisada o la persona la reemplazó por otra.
 */
public class DocumentoSinRevisionPendienteException extends DomainException {

    public DocumentoSinRevisionPendienteException(String documento) {
        super(ConductorErrorCode.DOCUMENTO_SIN_REVISION_PENDIENTE, "Esa presentación de " + documento + " ya no espera revisión");
    }
}

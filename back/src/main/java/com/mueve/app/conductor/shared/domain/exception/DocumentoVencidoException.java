package com.mueve.app.conductor.shared.domain.exception;

import com.mueve.app.conductor.shared.domain.errorcode.ConductorErrorCode;
import com.mueve.app.shared.domain.exception.DomainException;

/**
 * Se presentó o se quiso aprobar un documento que ya no está vigente.
 */
public class DocumentoVencidoException extends DomainException {

    public DocumentoVencidoException(String documento) {
        super(ConductorErrorCode.DOCUMENTO_VENCIDO, "No está vigente " + documento);
    }
}

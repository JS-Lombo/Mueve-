package com.mueve.app.conductor.shared.domain.exception;

import com.mueve.app.conductor.shared.domain.errorcode.ConductorErrorCode;
import com.mueve.app.shared.domain.exception.DomainException;

/**
 * Una persona quiso revisar sus propios documentos.
 */
public class RevisionDeDocumentoPropioException extends DomainException {

    public RevisionDeDocumentoPropioException() {
        super(ConductorErrorCode.REVISION_DE_DOCUMENTO_PROPIO, "Nadie puede revisar sus propios documentos");
    }
}

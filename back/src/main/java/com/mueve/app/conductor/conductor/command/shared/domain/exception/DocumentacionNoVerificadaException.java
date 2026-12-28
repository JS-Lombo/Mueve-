package com.mueve.app.conductor.conductor.command.shared.domain.exception;

import com.mueve.app.conductor.shared.domain.errorcode.ConductorErrorCode;
import com.mueve.app.shared.domain.exception.DomainException;

import java.util.Collection;

/**
 * Se quiso habilitar a un conductor con documentos sin aprobar o vencidos.
 */
public class DocumentacionNoVerificadaException extends DomainException {

    public DocumentacionNoVerificadaException(Collection<String> documentos) {
        super(ConductorErrorCode.DOCUMENTACION_NO_VERIFICADA, "Faltan aprobar o no están vigentes: " + String.join(", ", documentos));
    }
}

package com.mueve.app.conductor.shared.domain.exception;

import com.mueve.app.conductor.shared.domain.errorcode.ConductorErrorCode;
import com.mueve.app.shared.domain.exception.DomainException;

/**
 * Se intentó renovar un documento (licencia, certificado de antecedentes, documentos del vehículo) con un vencimiento
 * que no es posterior al actual.
 */
public class RenovacionDeDocumentoInvalidaException extends DomainException {

    public RenovacionDeDocumentoInvalidaException(String documento) {
        super(ConductorErrorCode.RENOVACION_DE_DOCUMENTO_INVALIDA, "La nueva fecha de vencimiento de " + documento + " debe ser posterior a la actual");
    }
}

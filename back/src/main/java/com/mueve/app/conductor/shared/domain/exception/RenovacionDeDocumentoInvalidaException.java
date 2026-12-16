package com.mueve.app.conductor.shared.domain.exception;

import com.mueve.app.shared.domain.exception.ReglaDeNegocioException;

/**
 * Se intentó renovar un documento (licencia, certificado de antecedentes, documentos del vehículo) con un vencimiento
 * que no es posterior al actual.
 */
public class RenovacionDeDocumentoInvalidaException extends ReglaDeNegocioException {

    public RenovacionDeDocumentoInvalidaException(String documento) {
        super("La nueva fecha de vencimiento de " + documento + " debe ser posterior a la actual");
    }
}

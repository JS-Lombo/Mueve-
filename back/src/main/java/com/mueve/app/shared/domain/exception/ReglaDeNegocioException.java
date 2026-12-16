package com.mueve.app.shared.domain.exception;

import com.mueve.app.shared.domain.errorcode.CodigoError;

/**
 * Base de las violaciones de reglas de negocio (por ejemplo, una transición de estado no permitida).
 * Se distingue de {@link ValorInvalidoException}, que indica un dato mal formado.
 */
public abstract class ReglaDeNegocioException extends DomainException {

    protected ReglaDeNegocioException(CodigoError codigo, String mensaje) {
        super(codigo, mensaje);
    }
}

package com.mueve.app.shared.domain.exception;

/**
 * Base de las violaciones de reglas de negocio (por ejemplo, una transición de estado no permitida).
 * Se distingue de {@link ValorInvalidoException}, que indica un dato mal formado.
 */
public abstract class ReglaDeNegocioException extends RuntimeException {

    protected ReglaDeNegocioException(String mensaje) {
        super(mensaje);
    }
}

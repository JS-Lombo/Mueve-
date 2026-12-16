package com.mueve.app.shared.domain.exception;

import com.mueve.app.shared.domain.errorcode.CodigoError;

import java.util.Objects;

/**
 * Excepción base del dominio: toda excepción de la aplicación se crea con su {@link CodigoError}, que decide
 * el código y el estado HTTP de la respuesta.
 *
 * <pre>{@code throw new DomainException(CodigoError.USUARIO_NO_ENCONTRADO);}</pre>
 */
public class DomainException extends RuntimeException {

    private final CodigoError codigo;

    /** Usa la descripción general del código como mensaje. */
    public DomainException(CodigoError codigo) {
        this(codigo, Objects.requireNonNull(codigo, "codigo").getDescripcion());
    }

    /** Con un mensaje que detalla el caso concreto. */
    public DomainException(CodigoError codigo, String mensaje) {
        super(mensaje);
        this.codigo = Objects.requireNonNull(codigo, "codigo");
    }

    public CodigoError getCodigo() {
        return codigo;
    }
}

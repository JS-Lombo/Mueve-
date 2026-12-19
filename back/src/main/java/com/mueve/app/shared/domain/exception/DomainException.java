package com.mueve.app.shared.domain.exception;

import com.mueve.app.shared.domain.errorcode.ErrorCode;

import java.util.Objects;

/**
 * Excepción base del dominio: toda excepción de la aplicación la extiende y se crea con su {@link ErrorCode},
 * que decide el código y el estado HTTP de la respuesta. El código sale del enum del bounded context al que
 * pertenece la excepción:
 *
 * <pre>{@code
 * public class ConductorConAntecedentesException extends DomainException {
 *     public ConductorConAntecedentesException(ConductorId id) {
 *         super(ConductorErrorCode.CONDUCTOR_CON_ANTECEDENTES, "No se puede aprobar al conductor " + id);
 *     }
 * }
 * }</pre>
 */
public class DomainException extends RuntimeException {

    private final ErrorCode codigo;

    /** Usa la descripción general del código como mensaje. */
    public DomainException(ErrorCode codigo) {
        this(codigo, Objects.requireNonNull(codigo, "codigo").getDescripcion());
    }

    /** Con un mensaje que detalla el caso concreto. */
    public DomainException(ErrorCode codigo, String mensaje) {
        super(mensaje);
        this.codigo = Objects.requireNonNull(codigo, "codigo");
    }

    public ErrorCode getCodigo() {
        return codigo;
    }
}

package com.mueve.app.conductor.shared.domain.exception;

import com.mueve.app.conductor.shared.domain.errorcode.ConductorErrorCode;
import com.mueve.app.shared.domain.exception.DomainException;

/**
 * El almacén de archivos no respondió o rechazó la operación.
 */
public class AlmacenDeArchivosNoDisponibleException extends DomainException {

    public AlmacenDeArchivosNoDisponibleException(Throwable causa) {
        super(ConductorErrorCode.ALMACEN_DE_ARCHIVOS_NO_DISPONIBLE, "El almacén de archivos no está disponible");
        initCause(causa);
    }
}

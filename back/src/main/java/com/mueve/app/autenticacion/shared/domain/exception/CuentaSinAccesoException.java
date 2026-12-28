package com.mueve.app.autenticacion.shared.domain.exception;

import com.mueve.app.autenticacion.shared.domain.errorcode.AutenticacionErrorCode;
import com.mueve.app.shared.domain.exception.DomainException;

/**
 * La persona está registrada pero su cuenta no puede usar la aplicación (desactivada o bloqueada), así que
 * no se le abre ni se le renueva la sesión.
 */
public class CuentaSinAccesoException extends DomainException {

    public CuentaSinAccesoException() {
        super(AutenticacionErrorCode.CUENTA_SIN_ACCESO);
    }
}

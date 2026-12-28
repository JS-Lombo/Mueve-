package com.mueve.app.autenticacion.sesion.command.shared.domain.exception;

import com.mueve.app.autenticacion.shared.domain.errorcode.AutenticacionErrorCode;
import com.mueve.app.shared.domain.exception.DomainException;

/**
 * La sesión venció o fue cerrada: la persona tiene que volver a iniciar sesión. El mensaje no dice cuál de
 * las dos para no dar pistas a quien intente usar un token ajeno.
 */
public class SesionNoVigenteException extends DomainException {

    public SesionNoVigenteException() {
        super(AutenticacionErrorCode.TOKEN_DE_RENOVACION_INVALIDO);
    }
}

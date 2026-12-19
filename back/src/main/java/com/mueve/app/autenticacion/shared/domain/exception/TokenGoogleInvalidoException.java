package com.mueve.app.autenticacion.shared.domain.exception;

import com.mueve.app.autenticacion.shared.domain.errorcode.AutenticacionErrorCode;
import com.mueve.app.shared.domain.exception.DomainException;

/**
 * El ID token de Google no es válido: mal formado, con firma incorrecta, de otro emisor o app, o vencido.
 */
public class TokenGoogleInvalidoException extends DomainException {

    public TokenGoogleInvalidoException() {
        super(AutenticacionErrorCode.TOKEN_GOOGLE_INVALIDO);
    }
}

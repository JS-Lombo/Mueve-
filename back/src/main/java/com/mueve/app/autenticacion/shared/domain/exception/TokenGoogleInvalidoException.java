package com.mueve.app.autenticacion.shared.domain.exception;

import com.mueve.app.shared.domain.errorcode.CodigoError;
import com.mueve.app.shared.domain.exception.DomainException;

/**
 * El ID token de Google no es válido: mal formado, con firma incorrecta, de otro emisor o app, o vencido.
 */
public class TokenGoogleInvalidoException extends DomainException {

    public TokenGoogleInvalidoException() {
        super(CodigoError.TOKEN_GOOGLE_INVALIDO);
    }
}

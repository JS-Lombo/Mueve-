package com.mueve.app.autenticacion.shared.domain.exception;

import com.mueve.app.shared.domain.errorcode.CodigoError;
import com.mueve.app.shared.domain.exception.MueveException;

/**
 * El ID token de Google no es válido: mal formado, con firma incorrecta, de otro emisor o app, o vencido.
 */
public class TokenGoogleInvalidoException extends MueveException {

    public TokenGoogleInvalidoException() {
        super(CodigoError.TOKEN_GOOGLE_INVALIDO);
    }
}

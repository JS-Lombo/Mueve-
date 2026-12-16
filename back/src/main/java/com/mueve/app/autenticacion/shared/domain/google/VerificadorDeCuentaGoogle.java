package com.mueve.app.autenticacion.shared.domain.google;

import com.mueve.app.autenticacion.shared.domain.exception.CorreoGoogleNoVerificadoException;
import com.mueve.app.autenticacion.shared.domain.exception.TokenGoogleInvalidoException;

/**
 * Puerto de salida: comprueba con Google el ID token que obtuvo la app al iniciar sesión con Google.
 */
public interface VerificadorDeCuentaGoogle {

    /**
     * @param tokenId ID token de Google (un JWT firmado por Google) que envía la app
     * @return la cuenta de Google verificada
     * @throws TokenGoogleInvalidoException si la firma, el emisor, la audiencia o el vencimiento no son válidos
     * @throws CorreoGoogleNoVerificadoException si Google no verificó el correo de la cuenta
     */
    IdentidadGoogle verificar(String tokenId);
}

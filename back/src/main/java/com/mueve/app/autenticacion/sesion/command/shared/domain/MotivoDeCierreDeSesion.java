package com.mueve.app.autenticacion.sesion.command.shared.domain;

/**
 * Por qué una {@link Sesion} dejó de valer antes de vencer.
 */
public enum MotivoDeCierreDeSesion {

    /** La persona cerró sesión en la app. */
    CERRADA_POR_LA_PERSONA,

    /**
     * Llegó un refresh token que ya había sido rotado: alguien más lo tiene (robo o copia del dispositivo),
     * así que se corta la sesión para ambos.
     */
    TOKEN_REUTILIZADO
}

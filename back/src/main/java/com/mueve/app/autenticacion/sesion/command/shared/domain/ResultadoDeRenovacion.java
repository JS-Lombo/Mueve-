package com.mueve.app.autenticacion.sesion.command.shared.domain;

/**
 * Resultado de {@link Sesion#renovar}. Una reutilización no se informa con una excepción porque la sesión
 * cambia (queda cerrada) y ese cambio tiene que guardarse.
 */
public enum ResultadoDeRenovacion {

    /** El token era el vigente: la sesión tiene un token nuevo y se extendió su vencimiento. */
    RENOVADA,

    /** El token ya había sido rotado: la sesión quedó cerrada por {@link MotivoDeCierreDeSesion#TOKEN_REUTILIZADO}. */
    RECHAZADA_POR_REUTILIZACION
}

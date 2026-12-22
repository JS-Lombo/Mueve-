package com.mueve.app.autenticacion.sesion.command.cerrarsesion;

/**
 * Datos para cerrar una sesión.
 *
 * @param refreshToken el refresh token vigente de la sesión que se cierra
 */
public record CerrarSesionCommand(String refreshToken) {
}

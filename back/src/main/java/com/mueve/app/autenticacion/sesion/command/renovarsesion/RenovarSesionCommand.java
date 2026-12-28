package com.mueve.app.autenticacion.sesion.command.renovarsesion;

/**
 * Datos para renovar una sesión.
 *
 * @param refreshToken el refresh token vigente de la sesión
 */
public record RenovarSesionCommand(String refreshToken) {
}

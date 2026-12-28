package com.mueve.app.autenticacion.sesion.command.iniciarsesioncongoogle;

/**
 * Datos para iniciar sesión con Google desde cualquiera de las apps.
 *
 * @param tokenGoogle ID token que la app obtuvo de Google
 */
public record IniciarSesionConGoogleCommand(String tokenGoogle) {
}

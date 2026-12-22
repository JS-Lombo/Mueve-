package com.mueve.app.autenticacion.sesion.command.shared.infrastructure.web;

import com.mueve.app.autenticacion.sesion.command.shared.domain.CredencialesDeSesion;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

/**
 * Respuesta JSON de iniciar o renovar una sesión. Sigue los nombres habituales de OAuth 2 para que las apps
 * puedan usar librerías estándar.
 *
 * @param accessToken     token para el encabezado {@code Authorization: Bearer ...}
 * @param tokenType       siempre {@code Bearer}
 * @param expiresIn       segundos que le quedan al token de acceso (redondeados hacia arriba)
 * @param refreshToken    token para pedir el siguiente; guardarlo en el almacenamiento seguro del celular
 * @param sesionVenceEn   hasta cuándo vale la sesión si no se renueva
 */
public record RespuestaDeSesion(String accessToken, String tokenType, long expiresIn, String refreshToken,
                                Instant sesionVenceEn) {

    public static RespuestaDeSesion de(CredencialesDeSesion credenciales, Clock reloj) {
        long milisegundos = Duration.between(reloj.instant(), credenciales.tokenDeAcceso().venceEn()).toMillis();
        long segundos = Math.max(0, (milisegundos + 999) / 1000);
        return new RespuestaDeSesion(credenciales.tokenDeAcceso().valor(), "Bearer", segundos,
                credenciales.tokenDeRenovacion().valor(), credenciales.sesionVenceEn());
    }
}

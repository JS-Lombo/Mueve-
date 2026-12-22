package com.mueve.app.autenticacion.sesion.command.shared.domain;

import com.mueve.app.autenticacion.shared.domain.token.TokenDeAcceso;
import com.mueve.app.shared.domain.vo.Valores;

import java.time.Instant;

/**
 * Lo que recibe la app al iniciar o renovar una sesión: el token de acceso, el refresh token y hasta cuándo
 * vale la sesión si no se renueva.
 */
public record CredencialesDeSesion(TokenDeAcceso tokenDeAcceso, TokenDeRenovacion tokenDeRenovacion,
                                   Instant sesionVenceEn) {

    public CredencialesDeSesion {
        Valores.requerido("tokenDeAcceso", tokenDeAcceso);
        Valores.requerido("tokenDeRenovacion", tokenDeRenovacion);
        Valores.requerido("sesionVenceEn", sesionVenceEn);
    }
}

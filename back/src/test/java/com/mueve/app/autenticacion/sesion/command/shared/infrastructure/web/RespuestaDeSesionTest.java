package com.mueve.app.autenticacion.sesion.command.shared.infrastructure.web;

import com.mueve.app.autenticacion.sesion.command.shared.domain.CredencialesDeSesion;
import com.mueve.app.autenticacion.sesion.command.shared.domain.SesionId;
import com.mueve.app.autenticacion.sesion.command.shared.domain.TokenDeRenovacion;
import com.mueve.app.autenticacion.shared.domain.token.TokenDeAcceso;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class RespuestaDeSesionTest {

    private static final Instant AHORA = Instant.parse("2026-12-22T12:00:00Z");

    @Test
    void usaLosNombresDeOAuthYCalculaLosSegundosQueLeQuedanAlToken() {
        TokenDeRenovacion refresh = TokenDeRenovacion.generarPara(SesionId.nuevo());
        Instant sesionVenceEn = AHORA.plus(Duration.ofDays(30));
        CredencialesDeSesion credenciales = new CredencialesDeSesion(
                new TokenDeAcceso("jwt", AHORA.plus(Duration.ofMinutes(15))), refresh, sesionVenceEn);

        RespuestaDeSesion respuesta = RespuestaDeSesion.de(credenciales, Clock.fixed(AHORA, ZoneOffset.UTC));

        assertThat(respuesta.accessToken()).isEqualTo("jwt");
        assertThat(respuesta.tokenType()).isEqualTo("Bearer");
        assertThat(respuesta.expiresIn()).isEqualTo(900);
        assertThat(respuesta.refreshToken()).isEqualTo(refresh.valor());
        assertThat(respuesta.sesionVenceEn()).isEqualTo(sesionVenceEn);
    }
}

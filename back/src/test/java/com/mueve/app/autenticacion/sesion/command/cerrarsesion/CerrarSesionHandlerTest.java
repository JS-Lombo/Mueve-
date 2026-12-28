package com.mueve.app.autenticacion.sesion.command.cerrarsesion;

import com.mueve.app.autenticacion.sesion.command.shared.domain.MotivoDeCierreDeSesion;
import com.mueve.app.autenticacion.sesion.command.shared.domain.Sesion;
import com.mueve.app.autenticacion.sesion.command.shared.domain.SesionId;
import com.mueve.app.autenticacion.sesion.command.shared.domain.SesionRepositorio;
import com.mueve.app.autenticacion.sesion.command.shared.domain.TokenDeRenovacion;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CerrarSesionHandlerTest {

    private static final Instant AHORA = Instant.parse("2026-12-22T12:00:00Z");

    private final SesionRepositorio sesionRepositorio = mock(SesionRepositorio.class);
    private final CerrarSesionHandler handler =
            new CerrarSesionHandler(sesionRepositorio, Clock.fixed(AHORA, ZoneOffset.UTC));

    private final TokenDeRenovacion vigente = TokenDeRenovacion.generarPara(SesionId.nuevo());
    private Sesion sesion;

    @BeforeEach
    void sesionAbierta() {
        sesion = Sesion.iniciar(vigente.sesionId(), UsuarioId.nuevo(), vigente.hash(), AHORA.minusSeconds(60),
                Duration.ofDays(30));
        when(sesionRepositorio.buscarPorId(vigente.sesionId())).thenReturn(Optional.of(sesion));
    }

    @Test
    void cierraLaSesionYEsIdempotente() {
        handler.cerrarSesion(new CerrarSesionCommand(vigente.valor()));
        handler.cerrarSesion(new CerrarSesionCommand(vigente.valor()));

        assertThat(sesion.getMotivoDeCierre()).contains(MotivoDeCierreDeSesion.CERRADA_POR_LA_PERSONA);
        assertThat(sesion.getCerradaEn()).contains(AHORA);
        verify(sesionRepositorio, times(1)).guardar(sesion);
    }

    @Test
    void unTokenQueNoEsElVigenteNoCierraNada() {
        TokenDeRenovacion otro = TokenDeRenovacion.generarPara(vigente.sesionId());

        handler.cerrarSesion(new CerrarSesionCommand(otro.valor()));
        handler.cerrarSesion(new CerrarSesionCommand("cualquier-cosa"));

        assertThat(sesion.estaVigente(AHORA)).isTrue();
        verify(sesionRepositorio, never()).guardar(any());
    }
}

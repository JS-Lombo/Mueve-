package com.mueve.app.autenticacion.sesion.command.shared.domain;

import com.mueve.app.autenticacion.sesion.command.shared.domain.evento.SesionCerrada;
import com.mueve.app.autenticacion.sesion.command.shared.domain.evento.SesionIniciada;
import com.mueve.app.autenticacion.sesion.command.shared.domain.evento.SesionRenovada;
import com.mueve.app.autenticacion.sesion.command.shared.domain.exception.SesionNoVigenteException;
import com.mueve.app.autenticacion.shared.domain.vo.HashTokenDeRenovacionVO;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static com.mueve.app.autenticacion.sesion.command.shared.domain.MotivoDeCierreDeSesion.CERRADA_POR_LA_PERSONA;
import static com.mueve.app.autenticacion.sesion.command.shared.domain.MotivoDeCierreDeSesion.TOKEN_REUTILIZADO;
import static com.mueve.app.autenticacion.sesion.command.shared.domain.ResultadoDeRenovacion.RECHAZADA_POR_REUTILIZACION;
import static com.mueve.app.autenticacion.sesion.command.shared.domain.ResultadoDeRenovacion.RENOVADA;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SesionTest {

    private static final Duration TREINTA_DIAS = Duration.ofDays(30);
    private static final Instant INICIO = Instant.parse("2026-12-22T12:00:00Z");

    private static HashTokenDeRenovacionVO hash(char caracter) {
        return HashTokenDeRenovacionVO.of(String.valueOf(caracter).repeat(64));
    }

    private static Sesion unaSesionIniciada() {
        Sesion sesion = Sesion.iniciar(SesionId.nuevo(), UsuarioId.nuevo(), hash('a'), INICIO, TREINTA_DIAS);
        sesion.extraerEventos();
        return sesion;
    }

    @Test
    void iniciarLaDejaVigenteTreintaDias() {
        UsuarioId usuarioId = UsuarioId.nuevo();

        Sesion sesion = Sesion.iniciar(SesionId.nuevo(), usuarioId, hash('a'), INICIO, TREINTA_DIAS);

        assertThat(sesion.getVenceEn()).isEqualTo(INICIO.plus(TREINTA_DIAS));
        assertThat(sesion.getRenovadaEn()).isEqualTo(INICIO);
        assertThat(sesion.estaVigente(INICIO.plus(Duration.ofDays(29)))).isTrue();
        assertThat(sesion.estaVigente(INICIO.plus(TREINTA_DIAS))).isFalse();
        assertThat(sesion.getCerradaEn()).isEmpty();
        assertThat(sesion.extraerEventos()).singleElement().isInstanceOfSatisfying(SesionIniciada.class, evento -> {
            assertThat(evento.usuarioId()).isEqualTo(usuarioId.valor());
            assertThat(evento.venceEn()).isEqualTo(sesion.getVenceEn());
        });
    }

    @Test
    void renovarConElTokenVigenteLoRotaYExtiendeElVencimiento() {
        Sesion sesion = unaSesionIniciada();
        Instant dentroDeDiezDias = INICIO.plus(Duration.ofDays(10));

        ResultadoDeRenovacion resultado = sesion.renovar(hash('a'), hash('b'), dentroDeDiezDias, TREINTA_DIAS);

        assertThat(resultado).isEqualTo(RENOVADA);
        assertThat(sesion.getHashTokenVigente()).isEqualTo(hash('b'));
        assertThat(sesion.getRenovadaEn()).isEqualTo(dentroDeDiezDias);
        assertThat(sesion.getVenceEn()).isEqualTo(dentroDeDiezDias.plus(TREINTA_DIAS));
        assertThat(sesion.extraerEventos()).singleElement().isInstanceOf(SesionRenovada.class);
    }

    @Test
    void usarUnTokenYaRotadoCierraLaSesion() {
        Sesion sesion = unaSesionIniciada();
        sesion.renovar(hash('a'), hash('b'), INICIO.plusSeconds(60), TREINTA_DIAS);
        sesion.extraerEventos();

        ResultadoDeRenovacion resultado = sesion.renovar(hash('a'), hash('c'), INICIO.plusSeconds(120), TREINTA_DIAS);

        assertThat(resultado).isEqualTo(RECHAZADA_POR_REUTILIZACION);
        assertThat(sesion.getMotivoDeCierre()).contains(TOKEN_REUTILIZADO);
        assertThat(sesion.getHashTokenVigente()).isEqualTo(hash('b'));
        assertThat(sesion.estaVigente(INICIO.plusSeconds(121))).isFalse();
        assertThat(sesion.extraerEventos()).singleElement().isInstanceOfSatisfying(SesionCerrada.class,
                evento -> assertThat(evento.motivo()).isEqualTo(TOKEN_REUTILIZADO));
    }

    @Test
    void despuesDeUnaReutilizacionNiElTokenVigenteSirve() {
        Sesion sesion = unaSesionIniciada();
        sesion.renovar(hash('a'), hash('b'), INICIO.plusSeconds(60), TREINTA_DIAS);
        sesion.renovar(hash('a'), hash('c'), INICIO.plusSeconds(120), TREINTA_DIAS);

        assertThatThrownBy(() -> sesion.renovar(hash('b'), hash('d'), INICIO.plusSeconds(180), TREINTA_DIAS))
                .isInstanceOf(SesionNoVigenteException.class);
    }

    @Test
    void unaSesionVencidaNoSeRenueva() {
        Sesion sesion = unaSesionIniciada();

        assertThatThrownBy(() -> sesion.renovar(hash('a'), hash('b'), INICIO.plus(TREINTA_DIAS), TREINTA_DIAS))
                .isInstanceOf(SesionNoVigenteException.class)
                .extracting("codigo").hasToString("TOKEN_DE_RENOVACION_INVALIDO");
        assertThat(sesion.getHashTokenVigente()).isEqualTo(hash('a'));
        assertThat(sesion.extraerEventos()).isEmpty();
    }

    @Test
    void cerrarSesionLaDejaSinValorYEsIdempotente() {
        Sesion sesion = unaSesionIniciada();

        assertThat(sesion.cerrarPorLaPersona(hash('a'), INICIO.plusSeconds(60))).isTrue();
        assertThat(sesion.cerrarPorLaPersona(hash('a'), INICIO.plusSeconds(120))).isFalse();

        assertThat(sesion.getMotivoDeCierre()).contains(CERRADA_POR_LA_PERSONA);
        assertThat(sesion.getCerradaEn()).contains(INICIO.plusSeconds(60));
        assertThat(sesion.estaVigente(INICIO.plusSeconds(61))).isFalse();
        assertThat(sesion.extraerEventos()).singleElement().isInstanceOf(SesionCerrada.class);
        assertThatThrownBy(() -> sesion.renovar(hash('a'), hash('b'), INICIO.plusSeconds(180), TREINTA_DIAS))
                .isInstanceOf(SesionNoVigenteException.class);
    }

    @Test
    void soloSeCierraConElTokenVigente() {
        Sesion sesion = unaSesionIniciada();

        assertThat(sesion.cerrarPorLaPersona(hash('f'), INICIO.plusSeconds(60))).isFalse();

        assertThat(sesion.estaVigente(INICIO.plusSeconds(61))).isTrue();
        assertThat(sesion.extraerEventos()).isEmpty();
    }

    @Test
    void exigeUnaDuracionPositiva() {
        assertThatThrownBy(() -> Sesion.iniciar(SesionId.nuevo(), UsuarioId.nuevo(), hash('a'), INICIO, Duration.ZERO))
                .isInstanceOf(ValorInvalidoException.class);
        Sesion sesion = unaSesionIniciada();
        assertThatThrownBy(() -> sesion.renovar(hash('a'), hash('b'), INICIO, Duration.ofDays(-1)))
                .isInstanceOf(ValorInvalidoException.class);
    }

    @Test
    void reconstituirExigeMotivoSoloSiEstaCerrada() {
        assertThatThrownBy(() -> Sesion.reconstituir(SesionId.nuevo(), 0L, UsuarioId.nuevo(), hash('a'), INICIO,
                INICIO, INICIO.plus(TREINTA_DIAS), INICIO, null))
                .isInstanceOf(ValorInvalidoException.class);
        assertThatThrownBy(() -> Sesion.reconstituir(SesionId.nuevo(), 0L, UsuarioId.nuevo(), hash('a'), INICIO,
                INICIO, INICIO.plus(TREINTA_DIAS), null, TOKEN_REUTILIZADO))
                .isInstanceOf(ValorInvalidoException.class);
        assertThatThrownBy(() -> Sesion.reconstituir(SesionId.nuevo(), 0L, UsuarioId.nuevo(), hash('a'), INICIO,
                INICIO, INICIO, null, null))
                .isInstanceOf(ValorInvalidoException.class);
    }
}

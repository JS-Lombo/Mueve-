package com.mueve.app.autenticacion.sesion.command.shared.infrastructure.persistence;

import com.mueve.app.autenticacion.sesion.command.shared.domain.ResultadoDeRenovacion;
import com.mueve.app.autenticacion.sesion.command.shared.domain.Sesion;
import com.mueve.app.autenticacion.sesion.command.shared.domain.SesionId;
import com.mueve.app.autenticacion.sesion.command.shared.domain.SesionRepositorio;
import com.mueve.app.autenticacion.sesion.command.shared.domain.TokenDeRenovacion;
import com.mueve.app.autenticacion.usuario.command.shared.domain.Usuario;
import com.mueve.app.autenticacion.usuario.command.shared.domain.UsuarioMadre;
import com.mueve.app.autenticacion.usuario.command.shared.domain.UsuarioRepositorio;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import com.mueve.app.soporte.PruebaIntegracion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static com.mueve.app.autenticacion.sesion.command.shared.domain.MotivoDeCierreDeSesion.TOKEN_REUTILIZADO;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SesionRepositorioAdapterIT extends PruebaIntegracion {

    private static final Duration TREINTA_DIAS = Duration.ofDays(30);

    @Autowired
    private SesionRepositorio sesionRepositorio;

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    private Usuario persona;
    private final Instant ahora = Instant.now().truncatedTo(ChronoUnit.MICROS);

    @BeforeEach
    void registrarPersona() {
        persona = UsuarioMadre.unUsuarioNuevo();
        usuarioRepositorio.guardar(persona);
    }

    @Test
    void debeGuardarYRecuperarUnaSesion() {
        SesionId sesionId = SesionId.nuevo();
        TokenDeRenovacion token = TokenDeRenovacion.generarPara(sesionId);
        Sesion sesion = Sesion.iniciar(sesionId, persona.getId(), token.hash(), ahora, TREINTA_DIAS);

        sesionRepositorio.guardar(sesion);

        Sesion cargada = sesionRepositorio.buscarPorId(sesionId).orElseThrow();
        assertThat(cargada.getUsuarioId()).isEqualTo(persona.getId());
        assertThat(cargada.getHashTokenVigente()).isEqualTo(token.hash());
        assertThat(cargada.getIniciadaEn()).isEqualTo(ahora);
        assertThat(cargada.getVenceEn()).isEqualTo(ahora.plus(TREINTA_DIAS));
        assertThat(cargada.estaVigente(ahora)).isTrue();
        assertThat(sesionRepositorio.buscarPorId(SesionId.nuevo())).isEmpty();
    }

    @Test
    void debePersistirLaRotacionYElCierrePorReutilizacion() {
        SesionId sesionId = SesionId.nuevo();
        TokenDeRenovacion primero = TokenDeRenovacion.generarPara(sesionId);
        TokenDeRenovacion segundo = TokenDeRenovacion.generarPara(sesionId);
        sesionRepositorio.guardar(Sesion.iniciar(sesionId, persona.getId(), primero.hash(), ahora, TREINTA_DIAS));

        Sesion cargada = sesionRepositorio.buscarPorId(sesionId).orElseThrow();
        assertThat(cargada.renovar(primero.hash(), segundo.hash(), ahora.plusSeconds(60), TREINTA_DIAS))
                .isEqualTo(ResultadoDeRenovacion.RENOVADA);
        sesionRepositorio.guardar(cargada);

        Sesion renovada = sesionRepositorio.buscarPorId(sesionId).orElseThrow();
        assertThat(renovada.getHashTokenVigente()).isEqualTo(segundo.hash());
        assertThat(renovada.getVersion()).isEqualTo(1L);
        renovada.renovar(primero.hash(), TokenDeRenovacion.generarPara(sesionId).hash(), ahora.plusSeconds(120),
                TREINTA_DIAS);
        sesionRepositorio.guardar(renovada);

        Sesion cerrada = sesionRepositorio.buscarPorId(sesionId).orElseThrow();
        assertThat(cerrada.getMotivoDeCierre()).contains(TOKEN_REUTILIZADO);
        assertThat(cerrada.getCerradaEn()).contains(ahora.plusSeconds(120));
        assertThat(cerrada.estaVigente(ahora.plusSeconds(121))).isFalse();
    }

    @Test
    void unaSesionDebePertenecerAUnaPersonaRegistrada() {
        Sesion huerfana = Sesion.iniciar(SesionId.nuevo(), UsuarioId.nuevo(),
                TokenDeRenovacion.generarPara(SesionId.nuevo()).hash(), ahora, TREINTA_DIAS);

        assertThatThrownBy(() -> sesionRepositorio.guardar(huerfana))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}

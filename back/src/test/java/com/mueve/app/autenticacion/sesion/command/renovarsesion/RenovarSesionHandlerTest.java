package com.mueve.app.autenticacion.sesion.command.renovarsesion;

import com.mueve.app.autenticacion.sesion.command.shared.domain.CredencialesDeSesion;
import com.mueve.app.autenticacion.sesion.command.shared.domain.MotivoDeCierreDeSesion;
import com.mueve.app.autenticacion.sesion.command.shared.domain.PoliticaDeSesion;
import com.mueve.app.autenticacion.sesion.command.shared.domain.Sesion;
import com.mueve.app.autenticacion.sesion.command.shared.domain.SesionId;
import com.mueve.app.autenticacion.sesion.command.shared.domain.SesionRepositorio;
import com.mueve.app.autenticacion.sesion.command.shared.domain.TokenDeRenovacion;
import com.mueve.app.autenticacion.sesion.command.shared.domain.exception.SesionNoVigenteException;
import com.mueve.app.autenticacion.shared.domain.exception.CuentaSinAccesoException;
import com.mueve.app.autenticacion.shared.domain.token.EmisorDeTokenDeAcceso;
import com.mueve.app.autenticacion.shared.domain.token.TokenDeAcceso;
import com.mueve.app.shared.domain.acceso.AccesoDeUsuario;
import com.mueve.app.shared.domain.acceso.ConsultaDeAcceso;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class RenovarSesionHandlerTest {

    private static final Instant INICIO = Instant.parse("2026-12-01T12:00:00Z");
    private static final Instant AHORA = INICIO.plus(Duration.ofDays(10));
    private static final Duration TREINTA_DIAS = Duration.ofDays(30);

    private final SesionRepositorio sesionRepositorio = mock(SesionRepositorio.class);
    private final ConsultaDeAcceso consultaDeAcceso = mock(ConsultaDeAcceso.class);
    private final EmisorDeTokenDeAcceso emisor = mock(EmisorDeTokenDeAcceso.class);
    private final RenovarSesionHandler handler = new RenovarSesionHandler(sesionRepositorio, consultaDeAcceso, emisor,
            new PoliticaDeSesion(TREINTA_DIAS), Clock.fixed(AHORA, ZoneOffset.UTC));

    private final UsuarioId usuarioId = UsuarioId.nuevo();
    private final TokenDeRenovacion vigente = TokenDeRenovacion.generarPara(SesionId.nuevo());
    private Sesion sesion;

    @BeforeEach
    void sesionAbiertaDeUnaCuentaActiva() {
        sesion = Sesion.iniciar(vigente.sesionId(), usuarioId, vigente.hash(), INICIO, TREINTA_DIAS);
        sesion.extraerEventos();
        when(sesionRepositorio.buscarPorId(vigente.sesionId())).thenReturn(Optional.of(sesion));
        cuentaQuePuedeOperar(true);
        when(emisor.emitirPara(usuarioId)).thenReturn(new TokenDeAcceso("jwt", AHORA.plus(Duration.ofMinutes(15))));
    }

    private void cuentaQuePuedeOperar(boolean puedeOperar) {
        when(consultaDeAcceso.accesoDe(usuarioId))
                .thenReturn(Optional.of(new AccesoDeUsuario(usuarioId, puedeOperar, Set.of())));
    }

    @Test
    void rotaElTokenYExtiendeLaSesion() {
        CredencialesDeSesion credenciales = handler.renovarSesion(new RenovarSesionCommand(vigente.valor())).orElseThrow();

        verify(sesionRepositorio).guardar(sesion);
        assertThat(credenciales.tokenDeRenovacion().valor()).isNotEqualTo(vigente.valor());
        assertThat(credenciales.tokenDeRenovacion().sesionId()).isEqualTo(sesion.getId());
        assertThat(sesion.getHashTokenVigente()).isEqualTo(credenciales.tokenDeRenovacion().hash());
        assertThat(credenciales.sesionVenceEn()).isEqualTo(AHORA.plus(TREINTA_DIAS));
        assertThat(credenciales.tokenDeAcceso().valor()).isEqualTo("jwt");
    }

    @Test
    void reutilizarUnTokenYaRotadoCierraLaSesionYLoGuarda() {
        CredencialesDeSesion primera = handler.renovarSesion(new RenovarSesionCommand(vigente.valor())).orElseThrow();

        Optional<CredencialesDeSesion> reutilizada = handler.renovarSesion(new RenovarSesionCommand(vigente.valor()));

        assertThat(reutilizada).isEmpty();
        assertThat(sesion.getMotivoDeCierre()).contains(MotivoDeCierreDeSesion.TOKEN_REUTILIZADO);
        assertThatThrownBy(() -> handler.renovarSesion(new RenovarSesionCommand(primera.tokenDeRenovacion().valor())))
                .isInstanceOf(SesionNoVigenteException.class);
    }

    @Test
    void unTokenMalFormadoOSinSesionNoRenueva() {
        when(sesionRepositorio.buscarPorId(any())).thenReturn(Optional.empty());

        assertThat(handler.renovarSesion(new RenovarSesionCommand("cualquier-cosa"))).isEmpty();
        assertThat(handler.renovarSesion(new RenovarSesionCommand(null))).isEmpty();
        assertThat(handler.renovarSesion(new RenovarSesionCommand(
                TokenDeRenovacion.generarPara(SesionId.nuevo()).valor()))).isEmpty();
        verify(sesionRepositorio, never()).guardar(any());
        verifyNoInteractions(emisor);
    }

    @Test
    void unaSesionVencidaNoSeRenueva() {
        Sesion vencida = Sesion.iniciar(vigente.sesionId(), usuarioId, vigente.hash(), AHORA.minus(Duration.ofDays(31)),
                TREINTA_DIAS);
        when(sesionRepositorio.buscarPorId(vigente.sesionId())).thenReturn(Optional.of(vencida));

        assertThatThrownBy(() -> handler.renovarSesion(new RenovarSesionCommand(vigente.valor())))
                .isInstanceOf(SesionNoVigenteException.class);
        verifyNoInteractions(emisor);
    }

    @Test
    void unaCuentaBloqueadaNoRenueva() {
        cuentaQuePuedeOperar(false);

        assertThatThrownBy(() -> handler.renovarSesion(new RenovarSesionCommand(vigente.valor())))
                .isInstanceOf(CuentaSinAccesoException.class);
        verify(sesionRepositorio, never()).guardar(any());
        verifyNoInteractions(emisor);
    }
}

package com.mueve.app.autenticacion.sesion.command.iniciarsesioncongoogle;

import com.mueve.app.autenticacion.sesion.command.shared.domain.CredencialesDeSesion;
import com.mueve.app.autenticacion.sesion.command.shared.domain.PoliticaDeSesion;
import com.mueve.app.autenticacion.sesion.command.shared.domain.Sesion;
import com.mueve.app.autenticacion.sesion.command.shared.domain.SesionRepositorio;
import com.mueve.app.autenticacion.shared.domain.exception.CuentaGoogleNoRegistradaException;
import com.mueve.app.autenticacion.shared.domain.exception.CuentaSinAccesoException;
import com.mueve.app.autenticacion.shared.domain.exception.TokenGoogleInvalidoException;
import com.mueve.app.autenticacion.shared.domain.google.IdentidadGoogle;
import com.mueve.app.autenticacion.shared.domain.google.VerificadorDeCuentaGoogle;
import com.mueve.app.autenticacion.shared.domain.token.EmisorDeTokenDeAcceso;
import com.mueve.app.autenticacion.shared.domain.token.TokenDeAcceso;
import com.mueve.app.autenticacion.shared.domain.vo.CorreoElectronicoVO;
import com.mueve.app.autenticacion.shared.domain.vo.IdentificadorGoogleVO;
import com.mueve.app.autenticacion.usuario.command.shared.domain.Usuario;
import com.mueve.app.autenticacion.usuario.command.shared.domain.UsuarioMadre;
import com.mueve.app.autenticacion.usuario.command.shared.domain.UsuarioRepositorio;
import com.mueve.app.shared.domain.acceso.AccesoDeUsuario;
import com.mueve.app.shared.domain.acceso.ConsultaDeAcceso;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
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

class IniciarSesionConGoogleHandlerTest {

    private static final Instant AHORA = Instant.parse("2026-12-22T12:00:00Z");
    private static final String TOKEN = "token-de-google";
    private static final IdentificadorGoogleVO CUENTA = IdentificadorGoogleVO.of("110169484474386276334");
    private static final IdentidadGoogle CUENTA_GOOGLE =
            new IdentidadGoogle(CUENTA, CorreoElectronicoVO.of("ana.gomez@gmail.com"), "Ana", "Gómez");

    private final VerificadorDeCuentaGoogle verificador = mock(VerificadorDeCuentaGoogle.class);
    private final UsuarioRepositorio usuarioRepositorio = mock(UsuarioRepositorio.class);
    private final ConsultaDeAcceso consultaDeAcceso = mock(ConsultaDeAcceso.class);
    private final SesionRepositorio sesionRepositorio = mock(SesionRepositorio.class);
    private final EmisorDeTokenDeAcceso emisor = mock(EmisorDeTokenDeAcceso.class);
    private final IniciarSesionConGoogleHandler handler = new IniciarSesionConGoogleHandler(verificador,
            usuarioRepositorio, consultaDeAcceso, sesionRepositorio, emisor,
            new PoliticaDeSesion(Duration.ofDays(30)), Clock.fixed(AHORA, ZoneOffset.UTC));

    private final Usuario persona = UsuarioMadre.unUsuarioConGoogle(CUENTA, LocalDate.of(1995, 4, 12),
            LocalDate.of(2026, 12, 22));
    private final TokenDeAcceso tokenDeAcceso = new TokenDeAcceso("jwt", AHORA.plus(Duration.ofMinutes(15)));

    @BeforeEach
    void personaRegistradaConCuentaActiva() {
        when(verificador.verificar(TOKEN)).thenReturn(CUENTA_GOOGLE);
        when(usuarioRepositorio.buscarPorCuentaGoogle(CUENTA)).thenReturn(Optional.of(persona));
        when(consultaDeAcceso.accesoDe(persona.getId()))
                .thenReturn(Optional.of(new AccesoDeUsuario(persona.getId(), true, Set.of("ENVIO_CREAR"))));
        when(emisor.emitirPara(persona.getId())).thenReturn(tokenDeAcceso);
    }

    @Test
    void abreUnaSesionYDevuelveLosTokens() {
        CredencialesDeSesion credenciales = handler.iniciarSesionConGoogle(new IniciarSesionConGoogleCommand(TOKEN));

        ArgumentCaptor<Sesion> guardada = ArgumentCaptor.forClass(Sesion.class);
        verify(sesionRepositorio).guardar(guardada.capture());
        Sesion sesion = guardada.getValue();
        assertThat(sesion.getUsuarioId()).isEqualTo(persona.getId());
        assertThat(sesion.getVenceEn()).isEqualTo(AHORA.plus(Duration.ofDays(30)));
        assertThat(credenciales.tokenDeAcceso()).isEqualTo(tokenDeAcceso);
        assertThat(credenciales.tokenDeRenovacion().sesionId()).isEqualTo(sesion.getId());
        assertThat(credenciales.tokenDeRenovacion().hash()).isEqualTo(sesion.getHashTokenVigente());
        assertThat(credenciales.sesionVenceEn()).isEqualTo(sesion.getVenceEn());
    }

    @Test
    void cadaInicioAbreUnaSesionDistinta() {
        CredencialesDeSesion primera = handler.iniciarSesionConGoogle(new IniciarSesionConGoogleCommand(TOKEN));
        CredencialesDeSesion segunda = handler.iniciarSesionConGoogle(new IniciarSesionConGoogleCommand(TOKEN));

        assertThat(primera.tokenDeRenovacion().sesionId()).isNotEqualTo(segunda.tokenDeRenovacion().sesionId());
    }

    @Test
    void unaCuentaDeGoogleNoRegistradaNoAbreSesion() {
        when(usuarioRepositorio.buscarPorCuentaGoogle(CUENTA)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.iniciarSesionConGoogle(new IniciarSesionConGoogleCommand(TOKEN)))
                .isInstanceOf(CuentaGoogleNoRegistradaException.class);
        verifyNoInteractions(sesionRepositorio, emisor);
    }

    @Test
    void unaCuentaBloqueadaODesactivadaNoAbreSesion() {
        when(consultaDeAcceso.accesoDe(persona.getId()))
                .thenReturn(Optional.of(new AccesoDeUsuario(persona.getId(), false, Set.of("ENVIO_CREAR"))));

        assertThatThrownBy(() -> handler.iniciarSesionConGoogle(new IniciarSesionConGoogleCommand(TOKEN)))
                .isInstanceOf(CuentaSinAccesoException.class);
        verify(sesionRepositorio, never()).guardar(any());
        verifyNoInteractions(emisor);
    }

    @Test
    void unaPersonaSinCuentaEnLaAplicacionNoAbreSesion() {
        when(consultaDeAcceso.accesoDe(persona.getId())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.iniciarSesionConGoogle(new IniciarSesionConGoogleCommand(TOKEN)))
                .isInstanceOf(CuentaSinAccesoException.class);
        verifyNoInteractions(sesionRepositorio, emisor);
    }

    @Test
    void unTokenDeGoogleInvalidoNoLlegaABuscarAPersona() {
        when(verificador.verificar("falso")).thenThrow(new TokenGoogleInvalidoException());

        assertThatThrownBy(() -> handler.iniciarSesionConGoogle(new IniciarSesionConGoogleCommand("falso")))
                .isInstanceOf(TokenGoogleInvalidoException.class);
        verifyNoInteractions(usuarioRepositorio, sesionRepositorio, emisor);
    }
}

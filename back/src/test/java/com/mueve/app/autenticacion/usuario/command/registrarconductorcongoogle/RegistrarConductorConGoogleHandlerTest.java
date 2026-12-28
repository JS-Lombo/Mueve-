package com.mueve.app.autenticacion.usuario.command.registrarconductorcongoogle;

import com.mueve.app.autenticacion.shared.domain.exception.CuentaSinAccesoException;
import com.mueve.app.autenticacion.shared.domain.exception.TokenGoogleInvalidoException;
import com.mueve.app.autenticacion.shared.domain.google.IdentidadGoogle;
import com.mueve.app.autenticacion.shared.domain.google.VerificadorDeCuentaGoogle;
import com.mueve.app.autenticacion.shared.domain.vo.CorreoElectronicoVO;
import com.mueve.app.autenticacion.shared.domain.vo.IdentificadorGoogleVO;
import com.mueve.app.autenticacion.shared.domain.vo.TipoDocumento;
import com.mueve.app.autenticacion.usuario.command.shared.domain.Usuario;
import com.mueve.app.autenticacion.usuario.command.shared.domain.UsuarioMadre;
import com.mueve.app.autenticacion.usuario.command.shared.domain.UsuarioRepositorio;
import com.mueve.app.autenticacion.usuario.command.shared.domain.exception.DocumentoIdentidadYaRegistradoException;
import com.mueve.app.autenticacion.usuario.command.shared.domain.exception.EdadMinimaNoCumplidaException;
import com.mueve.app.autenticacion.usuario.command.shared.registro.RegistroDePersonaConGoogle;
import com.mueve.app.shared.domain.acceso.AccesoDeUsuario;
import com.mueve.app.shared.domain.acceso.ConsultaDeAcceso;
import com.mueve.app.shared.domain.acceso.PerfilDeAcceso;
import com.mueve.app.shared.domain.evento.PersonaRegistrada;
import com.mueve.app.shared.domain.evento.PublicadorDeEventos;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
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

class RegistrarConductorConGoogleHandlerTest {

    private static final ZoneId ZONA = ZoneId.of("America/Argentina/Buenos_Aires");
    private static final LocalDate HOY = LocalDate.of(2026, 12, 28);
    private static final Clock RELOJ = Clock.fixed(HOY.atStartOfDay(ZONA).toInstant(), ZONA);
    private static final String TOKEN = "token-de-google";
    private static final IdentidadGoogle CUENTA_GOOGLE = new IdentidadGoogle(
            IdentificadorGoogleVO.of("110169484474386276334"), CorreoElectronicoVO.of("ana.gomez@gmail.com"),
            "Ana", "Gómez");

    private final VerificadorDeCuentaGoogle verificador = mock(VerificadorDeCuentaGoogle.class);
    private final UsuarioRepositorio usuarioRepositorio = mock(UsuarioRepositorio.class);
    private final ConsultaDeAcceso consultaDeAcceso = mock(ConsultaDeAcceso.class);
    private final PublicadorDeEventos publicadorDeEventos = mock(PublicadorDeEventos.class);
    private final RegistrarConductorConGoogleHandler handler = new RegistrarConductorConGoogleHandler(verificador,
            usuarioRepositorio, consultaDeAcceso,
            new RegistroDePersonaConGoogle(usuarioRepositorio, publicadorDeEventos, RELOJ), publicadorDeEventos, RELOJ);

    @BeforeEach
    void cuentaDeGoogleValidaSinRegistrar() {
        when(verificador.verificar(TOKEN)).thenReturn(CUENTA_GOOGLE);
        when(usuarioRepositorio.buscarPorCuentaGoogle(CUENTA_GOOGLE.identificador())).thenReturn(Optional.empty());
    }

    private static RegistrarConductorConGoogleCommand unRegistro(LocalDate fechaNacimiento) {
        return new RegistrarConductorConGoogleCommand(TOKEN, null, null, TipoDocumento.DNI, "30111222",
                "+5491123456789", fechaNacimiento);
    }

    private static RegistrarConductorConGoogleCommand soloElToken() {
        return new RegistrarConductorConGoogleCommand(TOKEN, null, null, null, null, null, null);
    }

    private Usuario personaYaRegistrada(boolean puedeOperar) {
        Usuario persona = UsuarioMadre.unUsuarioConGoogle(CUENTA_GOOGLE.identificador(), LocalDate.of(1995, 4, 12), HOY);
        when(usuarioRepositorio.buscarPorCuentaGoogle(CUENTA_GOOGLE.identificador())).thenReturn(Optional.of(persona));
        when(consultaDeAcceso.accesoDe(persona.getId()))
                .thenReturn(Optional.of(new AccesoDeUsuario(persona.getId(), puedeOperar, Set.of())));
        return persona;
    }

    private PersonaRegistrada eventoPublicado() {
        ArgumentCaptor<PersonaRegistrada> publicado = ArgumentCaptor.forClass(PersonaRegistrada.class);
        verify(publicadorDeEventos).publicar(publicado.capture());
        return publicado.getValue();
    }

    @Test
    void debeRegistrarAUnaPersonaNuevaComoConductor() {
        UsuarioId usuarioId = handler.registrarConductorConGoogle(unRegistro(LocalDate.of(1995, 4, 12)));

        ArgumentCaptor<Usuario> guardado = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepositorio).guardar(guardado.capture());
        assertThat(guardado.getValue().getId()).isEqualTo(usuarioId);
        assertThat(guardado.getValue().nombreCompleto()).isEqualTo("Ana Gómez");
        assertThat(eventoPublicado().usuarioId()).isEqualTo(usuarioId);
        assertThat(eventoPublicado().perfil()).isEqualTo(PerfilDeAcceso.CONDUCTOR);
    }

    @Test
    void debeAgregarElPerfilDeConductorAQuienYaEstabaRegistradoSinTocarSusDatos() {
        Usuario persona = personaYaRegistrada(true);

        UsuarioId usuarioId = handler.registrarConductorConGoogle(soloElToken());

        assertThat(usuarioId).isEqualTo(persona.getId());
        assertThat(eventoPublicado().usuarioId()).isEqualTo(persona.getId());
        assertThat(eventoPublicado().perfil()).isEqualTo(PerfilDeAcceso.CONDUCTOR);
        verify(usuarioRepositorio, never()).guardar(any());
    }

    @Test
    void debeRechazarAQuienTieneSuCuentaBloqueadaODesactivada() {
        personaYaRegistrada(false);

        assertThatThrownBy(() -> handler.registrarConductorConGoogle(soloElToken()))
                .isInstanceOf(CuentaSinAccesoException.class);
        verifyNoInteractions(publicadorDeEventos);
    }

    @Test
    void debeRechazarUnDocumentoYaRegistradoConOtraCuentaDeGoogle() {
        when(usuarioRepositorio.existeConDocumentoIdentidad(any())).thenReturn(true);

        assertThatThrownBy(() -> handler.registrarConductorConGoogle(unRegistro(LocalDate.of(1995, 4, 12))))
                .isInstanceOf(DocumentoIdentidadYaRegistradoException.class);
        verifyNoInteractions(publicadorDeEventos);
    }

    @Test
    void debeRechazarAUnMenorDeEdad() {
        assertThatThrownBy(() -> handler.registrarConductorConGoogle(unRegistro(LocalDate.of(2008, 12, 29))))
                .isInstanceOf(EdadMinimaNoCumplidaException.class);
        verify(usuarioRepositorio, never()).guardar(any());
        verifyNoInteractions(publicadorDeEventos);
    }

    @Test
    void conUnTokenInvalidoNoConsultaNadaMas() {
        when(verificador.verificar(TOKEN)).thenThrow(new TokenGoogleInvalidoException());

        assertThatThrownBy(() -> handler.registrarConductorConGoogle(soloElToken()))
                .isInstanceOf(TokenGoogleInvalidoException.class);
        verifyNoInteractions(usuarioRepositorio, consultaDeAcceso, publicadorDeEventos);
    }
}

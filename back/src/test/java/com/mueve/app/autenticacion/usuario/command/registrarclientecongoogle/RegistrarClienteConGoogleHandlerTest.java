package com.mueve.app.autenticacion.usuario.command.registrarclientecongoogle;

import com.mueve.app.autenticacion.shared.domain.exception.TokenGoogleInvalidoException;
import com.mueve.app.autenticacion.shared.domain.google.IdentidadGoogle;
import com.mueve.app.autenticacion.shared.domain.google.VerificadorDeCuentaGoogle;
import com.mueve.app.autenticacion.shared.domain.vo.CorreoElectronicoVO;
import com.mueve.app.autenticacion.shared.domain.vo.IdentificadorGoogleVO;
import com.mueve.app.autenticacion.shared.domain.vo.TipoDocumento;
import com.mueve.app.autenticacion.usuario.command.shared.domain.Usuario;
import com.mueve.app.autenticacion.usuario.command.shared.domain.UsuarioRepositorio;
import com.mueve.app.autenticacion.usuario.command.shared.domain.exception.CorreoElectronicoYaRegistradoException;
import com.mueve.app.autenticacion.usuario.command.shared.domain.exception.CuentaGoogleYaRegistradaException;
import com.mueve.app.autenticacion.usuario.command.shared.domain.exception.DocumentoIdentidadYaRegistradoException;
import com.mueve.app.autenticacion.usuario.command.shared.domain.exception.EdadMinimaNoCumplidaException;
import com.mueve.app.autenticacion.usuario.command.shared.registro.RegistroDePersonaConGoogle;
import com.mueve.app.shared.domain.acceso.PerfilDeAcceso;
import com.mueve.app.shared.domain.evento.PersonaRegistrada;
import com.mueve.app.shared.domain.evento.PublicadorDeEventos;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class RegistrarClienteConGoogleHandlerTest {

    private static final ZoneId ZONA = ZoneId.of("America/Argentina/Buenos_Aires");
    private static final Clock RELOJ = Clock.fixed(LocalDate.of(2026, 12, 16).atStartOfDay(ZONA).toInstant(), ZONA);
    private static final String TOKEN = "token-de-google";
    private static final IdentidadGoogle CUENTA_GOOGLE = new IdentidadGoogle(
            IdentificadorGoogleVO.of("110169484474386276334"), CorreoElectronicoVO.of("ana.gomez@gmail.com"),
            "Ana", "Gómez");

    private final VerificadorDeCuentaGoogle verificador = mock(VerificadorDeCuentaGoogle.class);
    private final UsuarioRepositorio usuarioRepositorio = mock(UsuarioRepositorio.class);
    private final PublicadorDeEventos publicadorDeEventos = mock(PublicadorDeEventos.class);
    private final RegistrarClienteConGoogleHandler handler =
            new RegistrarClienteConGoogleHandler(verificador,
                    new RegistroDePersonaConGoogle(usuarioRepositorio, publicadorDeEventos, RELOJ));

    @BeforeEach
    void cuentaDeGoogleValida() {
        when(verificador.verificar(TOKEN)).thenReturn(CUENTA_GOOGLE);
    }

    private static RegistrarClienteConGoogleCommand unRegistro(String nombre, String apellido, LocalDate fechaNacimiento) {
        return new RegistrarClienteConGoogleCommand(TOKEN, nombre, apellido, TipoDocumento.DNI,
                "30111222", "+5491123456789", fechaNacimiento);
    }

    private static RegistrarClienteConGoogleCommand unRegistroValido() {
        return unRegistro(null, null, LocalDate.of(1995, 4, 12));
    }

    @Test
    void debeRegistrarAlClienteConLosDatosDeGoogleYPublicarQueSeRegistroComoCliente() {
        UsuarioId usuarioId = handler.registrarClienteConGoogle(unRegistroValido());

        ArgumentCaptor<Usuario> guardado = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepositorio).guardar(guardado.capture());
        Usuario cliente = guardado.getValue();
        assertThat(cliente.getId()).isEqualTo(usuarioId);
        assertThat(cliente.getCuentaGoogle()).contains(CUENTA_GOOGLE.identificador());
        assertThat(cliente.getCorreoElectronico()).isEqualTo(CUENTA_GOOGLE.correoElectronico());
        assertThat(cliente.nombreCompleto()).isEqualTo("Ana Gómez");

        ArgumentCaptor<PersonaRegistrada> publicado = ArgumentCaptor.forClass(PersonaRegistrada.class);
        verify(publicadorDeEventos).publicar(publicado.capture());
        assertThat(publicado.getValue().usuarioId()).isEqualTo(usuarioId);
        assertThat(publicado.getValue().perfil()).isEqualTo(PerfilDeAcceso.CLIENTE);
    }

    @Test
    void elNombreYApellidoEscritosEnLaAppTienenPrioridadSobreLosDeGoogle() {
        handler.registrarClienteConGoogle(unRegistro("Ana María", "Gómez Pérez", LocalDate.of(1995, 4, 12)));

        ArgumentCaptor<Usuario> guardado = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepositorio).guardar(guardado.capture());
        assertThat(guardado.getValue().nombreCompleto()).isEqualTo("Ana María Gómez Pérez");
    }

    @Test
    void sinApellidoNiEnGoogleNiEnLaAppRechazaElRegistro() {
        when(verificador.verificar(TOKEN)).thenReturn(new IdentidadGoogle(CUENTA_GOOGLE.identificador(),
                CUENTA_GOOGLE.correoElectronico(), "Ana", null));

        assertThatThrownBy(() -> handler.registrarClienteConGoogle(unRegistroValido()))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("apellido");
        verify(usuarioRepositorio, never()).guardar(any());
    }

    @Test
    void noRegistraUnaCuentaDeGoogleYaRegistrada() {
        when(usuarioRepositorio.existeConCuentaGoogle(CUENTA_GOOGLE.identificador())).thenReturn(true);

        assertThatThrownBy(() -> handler.registrarClienteConGoogle(unRegistroValido()))
                .isInstanceOf(CuentaGoogleYaRegistradaException.class);
        verify(usuarioRepositorio, never()).guardar(any());
        verifyNoInteractions(publicadorDeEventos);
    }

    @Test
    void noRegistraUnCorreoYaRegistrado() {
        when(usuarioRepositorio.existeConCorreoElectronico(CUENTA_GOOGLE.correoElectronico())).thenReturn(true);

        assertThatThrownBy(() -> handler.registrarClienteConGoogle(unRegistroValido()))
                .isInstanceOf(CorreoElectronicoYaRegistradoException.class);
        verifyNoInteractions(publicadorDeEventos);
    }

    @Test
    void noRegistraUnDocumentoYaRegistrado() {
        when(usuarioRepositorio.existeConDocumentoIdentidad(any())).thenReturn(true);

        assertThatThrownBy(() -> handler.registrarClienteConGoogle(unRegistroValido()))
                .isInstanceOf(DocumentoIdentidadYaRegistradoException.class);
        verifyNoInteractions(publicadorDeEventos);
    }

    @Test
    void noRegistraAUnMenorDeEdad() {
        assertThatThrownBy(() -> handler.registrarClienteConGoogle(unRegistro(null, null, LocalDate.of(2008, 12, 17))))
                .isInstanceOf(EdadMinimaNoCumplidaException.class);
        verify(usuarioRepositorio, never()).guardar(any());
        verifyNoInteractions(publicadorDeEventos);
    }

    @Test
    void conUnTokenInvalidoNoConsultaNadaMas() {
        when(verificador.verificar(TOKEN)).thenThrow(new TokenGoogleInvalidoException());

        assertThatThrownBy(() -> handler.registrarClienteConGoogle(unRegistroValido()))
                .isInstanceOf(TokenGoogleInvalidoException.class);
        verifyNoInteractions(usuarioRepositorio, publicadorDeEventos);
    }
}

package com.mueve.app.autenticacion.usuario.command.shared.domain;

import com.mueve.app.autenticacion.shared.domain.errorcode.AutenticacionErrorCode;
import com.mueve.app.autenticacion.shared.domain.vo.ApellidoUsuarioVO;
import com.mueve.app.autenticacion.shared.domain.vo.CorreoElectronicoVO;
import com.mueve.app.autenticacion.shared.domain.vo.IdentificadorGoogleVO;
import com.mueve.app.autenticacion.shared.domain.vo.NombreUsuarioVO;
import com.mueve.app.autenticacion.shared.domain.vo.TelefonoVO;
import com.mueve.app.autenticacion.usuario.command.shared.domain.evento.CorreoElectronicoDeUsuarioCambiado;
import com.mueve.app.autenticacion.usuario.command.shared.domain.evento.UsuarioRegistrado;
import com.mueve.app.autenticacion.usuario.command.shared.domain.exception.EdadMinimaNoCumplidaException;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UsuarioTest {

    @Test
    void alRegistrarseEsNuevoYEmiteUsuarioRegistrado() {
        Usuario usuario = UsuarioMadre.unUsuarioNuevo();

        assertThat(usuario.esNuevo()).isTrue();
        assertThat(usuario.extraerEventos())
                .singleElement()
                .isInstanceOfSatisfying(UsuarioRegistrado.class, evento -> {
                    assertThat(evento.usuarioId()).isEqualTo(usuario.getId().valor());
                    assertThat(evento.correoElectronico()).isEqualTo(usuario.getCorreoElectronico().getValor());
                });
    }

    @Test
    void losEventosSeExtraenUnaSolaVez() {
        Usuario usuario = UsuarioMadre.unUsuarioNuevo();

        usuario.extraerEventos();

        assertThat(usuario.extraerEventos()).isEmpty();
    }

    @Test
    void noSePuedeRegistrarSinDatosObligatorios() {
        Usuario valido = UsuarioMadre.unUsuarioNuevo();

        assertThatThrownBy(() -> Usuario.registrar(valido.getId(), valido.getNombre(), valido.getApellido(),
                valido.getDocumentoIdentidad(), null, valido.getTelefono(), valido.getFechaNacimiento()))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("correoElectronico");
    }

    @Test
    void cambiarCorreoActualizaElValorYEmiteEvento() {
        Usuario usuario = UsuarioMadre.unUsuarioNuevo();
        String correoAnterior = usuario.getCorreoElectronico().getValor();
        usuario.extraerEventos();

        usuario.cambiarCorreoElectronico(CorreoElectronicoVO.of("nuevo@mueve.com"));

        assertThat(usuario.getCorreoElectronico().getValor()).isEqualTo("nuevo@mueve.com");
        assertThat(usuario.extraerEventos())
                .singleElement()
                .isInstanceOfSatisfying(CorreoElectronicoDeUsuarioCambiado.class, evento -> {
                    assertThat(evento.correoAnterior()).isEqualTo(correoAnterior);
                    assertThat(evento.correoNuevo()).isEqualTo("nuevo@mueve.com");
                });
    }

    @Test
    void cambiarAlMismoCorreoNoEmiteEvento() {
        Usuario usuario = UsuarioMadre.unUsuarioNuevo();
        usuario.extraerEventos();

        usuario.cambiarCorreoElectronico(CorreoElectronicoVO.of(usuario.getCorreoElectronico().getValor().toUpperCase()));

        assertThat(usuario.extraerEventos()).isEmpty();
    }

    @Test
    void actualizaNombreCompletoYTelefono() {
        Usuario usuario = UsuarioMadre.unUsuarioNuevo();

        usuario.actualizarNombreCompleto(NombreUsuarioVO.of("Lucía"), ApellidoUsuarioVO.of("Rojas"));
        usuario.cambiarTelefono(TelefonoVO.of("0351 987-6543"));

        assertThat(usuario.nombreCompleto()).isEqualTo("Lucía Rojas");
        assertThat(usuario.getTelefono().getValor()).isEqualTo("+5493519876543");
    }

    @Test
    void calculaSuEdadEnUnaFecha() {
        Usuario usuario = UsuarioMadre.unUsuarioNuevo(); // nació el 1995-04-12

        assertThat(usuario.edadEn(LocalDate.of(2026, 4, 11))).isEqualTo(30);
        assertThat(usuario.edadEn(LocalDate.of(2026, 4, 12))).isEqualTo(31);
    }

    @Test
    void reconstituirNoEmiteEventosYConservaLaVersion() {
        Usuario original = UsuarioMadre.unUsuarioNuevo();

        Usuario reconstituido = Usuario.reconstituir(original.getId(), 3L, original.getNombre(),
                original.getApellido(), original.getDocumentoIdentidad(), original.getCorreoElectronico(),
                original.getTelefono(), original.getFechaNacimiento(), null);

        assertThat(reconstituido.esNuevo()).isFalse();
        assertThat(reconstituido.getVersion()).isEqualTo(3L);
        assertThat(reconstituido.extraerEventos()).isEmpty();
    }

    @Test
    void alRegistrarseConGoogleConservaLaCuentaYEmiteEvento() {
        IdentificadorGoogleVO cuentaGoogle = IdentificadorGoogleVO.of("110169484474386276334");
        LocalDate hoy = LocalDate.of(2026, 12, 16);

        Usuario usuario = UsuarioMadre.unUsuarioConGoogle(cuentaGoogle, LocalDate.of(2008, 12, 16), hoy);

        assertThat(usuario.getCuentaGoogle()).contains(cuentaGoogle);
        assertThat(usuario.extraerEventos()).singleElement().isInstanceOf(UsuarioRegistrado.class);
        assertThat(UsuarioMadre.unUsuarioNuevo().getCuentaGoogle()).isEmpty();
    }

    @Test
    void paraRegistrarseConGoogleDebeTenerLaEdadMinima() {
        LocalDate hoy = LocalDate.of(2026, 12, 16);
        IdentificadorGoogleVO cuentaGoogle = IdentificadorGoogleVO.of("110169484474386276334");

        assertThatThrownBy(() -> UsuarioMadre.unUsuarioConGoogle(cuentaGoogle, LocalDate.of(2008, 12, 17), hoy))
                .isInstanceOf(EdadMinimaNoCumplidaException.class)
                .hasMessage("Para registrarse hay que tener al menos 18 años")
                .extracting("codigo").isEqualTo(AutenticacionErrorCode.EDAD_MINIMA_NO_CUMPLIDA);
    }

    @Test
    void reconstituirConservaLaCuentaDeGoogle() {
        Usuario original = UsuarioMadre.unUsuarioNuevo();
        IdentificadorGoogleVO cuentaGoogle = IdentificadorGoogleVO.of("123");

        Usuario reconstituido = Usuario.reconstituir(original.getId(), 0L, original.getNombre(),
                original.getApellido(), original.getDocumentoIdentidad(), original.getCorreoElectronico(),
                original.getTelefono(), original.getFechaNacimiento(), cuentaGoogle);

        assertThat(reconstituido.getCuentaGoogle()).contains(cuentaGoogle);
    }
}

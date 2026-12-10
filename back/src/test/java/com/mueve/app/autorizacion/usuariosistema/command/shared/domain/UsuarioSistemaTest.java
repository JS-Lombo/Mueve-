package com.mueve.app.autorizacion.usuariosistema.command.shared.domain;

import com.mueve.app.autorizacion.shared.domain.vo.MotivoBloqueoVO;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.evento.EstadoDeUsuarioSistemaCambiado;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.evento.UsuarioSistemaCreado;
import com.mueve.app.autorizacion.usuariosistema.command.shared.domain.exception.TransicionDeEstadoInvalidaException;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.junit.jupiter.api.Test;

import static com.mueve.app.autorizacion.usuariosistema.command.shared.domain.EstadoUsuarioSistema.ACTIVO;
import static com.mueve.app.autorizacion.usuariosistema.command.shared.domain.EstadoUsuarioSistema.BLOQUEADO;
import static com.mueve.app.autorizacion.usuariosistema.command.shared.domain.EstadoUsuarioSistema.DESACTIVADO;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UsuarioSistemaTest {

    private static final MotivoBloqueoVO MOTIVO = MotivoBloqueoVO.of("Suplantación de identidad");

    private static UsuarioSistema unUsuarioSistemaActivo() {
        UsuarioSistema usuarioSistema = UsuarioSistema.crearPara(UsuarioSistemaId.nuevo(), UsuarioId.nuevo());
        usuarioSistema.extraerEventos();
        return usuarioSistema;
    }

    @Test
    void naceActivoYPuedeOperar() {
        UsuarioId usuarioId = UsuarioId.nuevo();

        UsuarioSistema usuarioSistema = UsuarioSistema.crearPara(UsuarioSistemaId.nuevo(), usuarioId);

        assertThat(usuarioSistema.getEstado()).isEqualTo(ACTIVO);
        assertThat(usuarioSistema.puedeOperar()).isTrue();
        assertThat(usuarioSistema.getMotivoBloqueo()).isEmpty();
        assertThat(usuarioSistema.extraerEventos())
                .singleElement()
                .isInstanceOfSatisfying(UsuarioSistemaCreado.class,
                        evento -> assertThat(evento.usuarioId()).isEqualTo(usuarioId.valor()));
    }

    @Test
    void desactivarYReactivar() {
        UsuarioSistema usuarioSistema = unUsuarioSistemaActivo();

        usuarioSistema.desactivar();
        assertThat(usuarioSistema.getEstado()).isEqualTo(DESACTIVADO);
        assertThat(usuarioSistema.puedeOperar()).isFalse();

        usuarioSistema.reactivar();
        assertThat(usuarioSistema.getEstado()).isEqualTo(ACTIVO);
        assertThat(usuarioSistema.extraerEventos()).hasSize(2);
    }

    @Test
    void bloquearGuardaElMotivoYEmiteEvento() {
        UsuarioSistema usuarioSistema = unUsuarioSistemaActivo();

        usuarioSistema.bloquear(MOTIVO);

        assertThat(usuarioSistema.getEstado()).isEqualTo(BLOQUEADO);
        assertThat(usuarioSistema.puedeOperar()).isFalse();
        assertThat(usuarioSistema.getMotivoBloqueo()).contains(MOTIVO);
        assertThat(usuarioSistema.extraerEventos())
                .singleElement()
                .isInstanceOfSatisfying(EstadoDeUsuarioSistemaCambiado.class, evento -> {
                    assertThat(evento.estadoAnterior()).isEqualTo(ACTIVO);
                    assertThat(evento.estadoNuevo()).isEqualTo(BLOQUEADO);
                    assertThat(evento.motivo()).isEqualTo(MOTIVO.getValor());
                });
    }

    @Test
    void sePuedeBloquearUnaCuentaDesactivada() {
        UsuarioSistema usuarioSistema = unUsuarioSistemaActivo();
        usuarioSistema.desactivar();

        usuarioSistema.bloquear(MOTIVO);

        assertThat(usuarioSistema.getEstado()).isEqualTo(BLOQUEADO);
    }

    @Test
    void desbloquearVuelveAActivoYBorraElMotivo() {
        UsuarioSistema usuarioSistema = unUsuarioSistemaActivo();
        usuarioSistema.bloquear(MOTIVO);

        usuarioSistema.desbloquear();

        assertThat(usuarioSistema.getEstado()).isEqualTo(ACTIVO);
        assertThat(usuarioSistema.getMotivoBloqueo()).isEmpty();
    }

    @Test
    void unaCuentaBloqueadaNoSePuedeReactivarNiDesactivar() {
        UsuarioSistema usuarioSistema = unUsuarioSistemaActivo();
        usuarioSistema.bloquear(MOTIVO);

        assertThatThrownBy(usuarioSistema::reactivar)
                .isInstanceOf(TransicionDeEstadoInvalidaException.class)
                .hasMessage("No se puede reactivar un usuario del sistema en estado BLOQUEADO");
        assertThatThrownBy(usuarioSistema::desactivar).isInstanceOf(TransicionDeEstadoInvalidaException.class);
        assertThat(usuarioSistema.getEstado()).isEqualTo(BLOQUEADO);
    }

    @Test
    void noSePuedeRepetirLaMismaTransicion() {
        UsuarioSistema usuarioSistema = unUsuarioSistemaActivo();

        assertThatThrownBy(usuarioSistema::reactivar).isInstanceOf(TransicionDeEstadoInvalidaException.class);
        assertThatThrownBy(usuarioSistema::desbloquear).isInstanceOf(TransicionDeEstadoInvalidaException.class);
        usuarioSistema.bloquear(MOTIVO);
        assertThatThrownBy(() -> usuarioSistema.bloquear(MOTIVO)).isInstanceOf(TransicionDeEstadoInvalidaException.class);
    }

    @Test
    void bloquearExigeMotivo() {
        UsuarioSistema usuarioSistema = unUsuarioSistemaActivo();

        assertThatThrownBy(() -> usuarioSistema.bloquear(null))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("motivoBloqueo");
    }

    @Test
    void reconstituirExigeMotivoSoloSiEstaBloqueado() {
        assertThatThrownBy(() -> UsuarioSistema.reconstituir(UsuarioSistemaId.nuevo(), 0L, UsuarioId.nuevo(), BLOQUEADO, null))
                .isInstanceOf(ValorInvalidoException.class);
        assertThatThrownBy(() -> UsuarioSistema.reconstituir(UsuarioSistemaId.nuevo(), 0L, UsuarioId.nuevo(), ACTIVO, MOTIVO))
                .isInstanceOf(ValorInvalidoException.class);
    }
}

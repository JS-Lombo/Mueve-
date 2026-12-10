package com.mueve.app.conductor.conductor.command.shared.domain;

import com.mueve.app.conductor.conductor.command.shared.domain.evento.ConductorRegistrado;
import com.mueve.app.conductor.conductor.command.shared.domain.evento.EstadoDeConductorCambiado;
import com.mueve.app.conductor.conductor.command.shared.domain.exception.TransicionDeEstadoDeConductorInvalidaException;
import com.mueve.app.conductor.shared.domain.exception.RenovacionDeDocumentoInvalidaException;
import com.mueve.app.conductor.shared.domain.vo.LicenciaConduccionVO;
import com.mueve.app.conductor.shared.domain.vo.MotivoSuspensionVO;
import com.mueve.app.conductor.shared.domain.vo.TipoVehiculo;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.identificador.ConductorId;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static com.mueve.app.conductor.conductor.command.shared.domain.EstadoConductor.HABILITADO;
import static com.mueve.app.conductor.conductor.command.shared.domain.EstadoConductor.PENDIENTE_VERIFICACION;
import static com.mueve.app.conductor.conductor.command.shared.domain.EstadoConductor.SUSPENDIDO;
import static com.mueve.app.conductor.shared.domain.vo.CategoriaLicencia.A2;
import static com.mueve.app.conductor.shared.domain.vo.CategoriaLicencia.B1;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConductorTest {

    private static final MotivoSuspensionVO MOTIVO = MotivoSuspensionVO.of("Quejas reiteradas de clientes");
    private static final LocalDate HOY = LocalDate.of(2026, 12, 10);

    @Test
    void alRegistrarseQuedaPendienteDeVerificacionYEmiteEvento() {
        UsuarioId usuarioId = UsuarioId.nuevo();

        Conductor conductor = Conductor.registrar(ConductorId.nuevo(), usuarioId, ConductorMadre.unaLicencia(B1));

        assertThat(conductor.getEstado()).isEqualTo(PENDIENTE_VERIFICACION);
        assertThat(conductor.puedeRealizarEnviosEn(HOY)).isFalse();
        assertThat(conductor.extraerEventos())
                .singleElement()
                .isInstanceOfSatisfying(ConductorRegistrado.class,
                        evento -> assertThat(evento.usuarioId()).isEqualTo(usuarioId.valor()));
    }

    @Test
    void aprobadoYConLicenciaVigentePuedeRealizarEnvios() {
        Conductor conductor = ConductorMadre.unConductorHabilitado(B1);

        assertThat(conductor.getEstado()).isEqualTo(HABILITADO);
        assertThat(conductor.puedeRealizarEnviosEn(HOY)).isTrue();
    }

    @Test
    void conLaLicenciaVencidaNoPuedeRealizarEnvios() {
        Conductor conductor = ConductorMadre.unConductorHabilitado(B1);

        assertThat(conductor.puedeRealizarEnviosEn(ConductorMadre.VENCIMIENTO_LICENCIA)).isTrue();
        assertThat(conductor.puedeRealizarEnviosEn(ConductorMadre.VENCIMIENTO_LICENCIA.plusDays(1))).isFalse();
    }

    @Test
    void suspenderYRehabilitar() {
        Conductor conductor = ConductorMadre.unConductorHabilitado(B1);

        conductor.suspender(MOTIVO);
        assertThat(conductor.getEstado()).isEqualTo(SUSPENDIDO);
        assertThat(conductor.getMotivoSuspension()).contains(MOTIVO);
        assertThat(conductor.puedeRealizarEnviosEn(HOY)).isFalse();

        conductor.rehabilitar();
        assertThat(conductor.getEstado()).isEqualTo(HABILITADO);
        assertThat(conductor.getMotivoSuspension()).isEmpty();
        assertThat(conductor.extraerEventos())
                .hasSize(2)
                .allSatisfy(evento -> assertThat(evento).isInstanceOf(EstadoDeConductorCambiado.class));
    }

    @Test
    void noSePuedeSuspenderUnConductorPendienteNiAprobarDosVeces() {
        Conductor pendiente = ConductorMadre.unConductorPendiente(B1);
        assertThatThrownBy(() -> pendiente.suspender(MOTIVO))
                .isInstanceOf(TransicionDeEstadoDeConductorInvalidaException.class)
                .hasMessage("No se puede suspender un conductor en estado PENDIENTE_VERIFICACION");

        Conductor habilitado = ConductorMadre.unConductorHabilitado(B1);
        assertThatThrownBy(habilitado::aprobar).isInstanceOf(TransicionDeEstadoDeConductorInvalidaException.class);
        assertThatThrownBy(habilitado::rehabilitar).isInstanceOf(TransicionDeEstadoDeConductorInvalidaException.class);
    }

    @Test
    void puedeConducirSoloLosTiposQuePermiteSuLicencia() {
        Conductor conductor = ConductorMadre.unConductorHabilitado(A2);

        assertThat(conductor.puedeConducir(TipoVehiculo.MOTOCICLETA)).isTrue();
        assertThat(conductor.puedeConducir(TipoVehiculo.CARRO)).isFalse();
    }

    @Test
    void renovarLicenciaExigeUnVencimientoPosterior() {
        Conductor conductor = ConductorMadre.unConductorHabilitado(B1);
        LicenciaConduccionVO actual = conductor.getLicencia();

        assertThatThrownBy(() -> conductor.renovarLicencia(
                LicenciaConduccionVO.of(actual.getNumero(), Set.of(B1), actual.getFechaVencimiento())))
                .isInstanceOf(RenovacionDeDocumentoInvalidaException.class);

        LicenciaConduccionVO renovada = LicenciaConduccionVO.of(actual.getNumero(), Set.of(A2, B1), LocalDate.of(2040, 1, 1));
        conductor.renovarLicencia(renovada);
        assertThat(conductor.getLicencia()).isEqualTo(renovada);
        assertThat(conductor.puedeConducir(TipoVehiculo.MOTOCICLETA)).isTrue();
    }

    @Test
    void reconstituirExigeMotivoSoloSiEstaSuspendido() {
        LicenciaConduccionVO licencia = ConductorMadre.unaLicencia(B1);
        assertThatThrownBy(() -> Conductor.reconstituir(ConductorId.nuevo(), 0L, UsuarioId.nuevo(), licencia, SUSPENDIDO, null))
                .isInstanceOf(ValorInvalidoException.class);
        assertThatThrownBy(() -> Conductor.reconstituir(ConductorId.nuevo(), 0L, UsuarioId.nuevo(), licencia, HABILITADO, MOTIVO))
                .isInstanceOf(ValorInvalidoException.class);
    }
}

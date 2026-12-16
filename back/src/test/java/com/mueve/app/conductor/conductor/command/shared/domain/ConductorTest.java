package com.mueve.app.conductor.conductor.command.shared.domain;

import com.mueve.app.conductor.conductor.command.shared.domain.evento.ConductorRegistrado;
import com.mueve.app.conductor.conductor.command.shared.domain.evento.EstadoDeConductorCambiado;
import com.mueve.app.conductor.conductor.command.shared.domain.exception.ConductorConAntecedentesException;
import com.mueve.app.conductor.conductor.command.shared.domain.exception.TransicionDeEstadoDeConductorInvalidaException;
import com.mueve.app.conductor.shared.domain.exception.RenovacionDeDocumentoInvalidaException;
import com.mueve.app.conductor.shared.domain.vo.CertificadoAntecedentesVO;
import com.mueve.app.conductor.shared.domain.vo.CuilVO;
import com.mueve.app.conductor.shared.domain.vo.DniVO;
import com.mueve.app.conductor.shared.domain.vo.LicenciaConducirVO;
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
import static com.mueve.app.conductor.shared.domain.vo.ClaseLicencia.A_1_2;
import static com.mueve.app.conductor.shared.domain.vo.ClaseLicencia.B_1;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConductorTest {

    private static final MotivoSuspensionVO MOTIVO = MotivoSuspensionVO.of("Quejas reiteradas de clientes");
    private static final LocalDate HOY = LocalDate.of(2026, 12, 10);
    private static final DniVO DNI = DniVO.of("12.345.678");
    private static final CuilVO CUIL = CuilVO.of("20-12345678-6");

    @Test
    void alRegistrarseQuedaPendienteDeVerificacionYEmiteEvento() {
        UsuarioId usuarioId = UsuarioId.nuevo();

        Conductor conductor = Conductor.registrar(ConductorId.nuevo(), usuarioId, DNI, CUIL,
                ConductorMadre.unaLicencia(B_1), ConductorMadre.unCertificadoSinAntecedentes());

        assertThat(conductor.getEstado()).isEqualTo(PENDIENTE_VERIFICACION);
        assertThat(conductor.getDni()).isEqualTo(DNI);
        assertThat(conductor.getCuil()).isEqualTo(CUIL);
        assertThat(conductor.puedeRealizarEnviosEn(HOY)).isFalse();
        assertThat(conductor.extraerEventos())
                .singleElement()
                .isInstanceOfSatisfying(ConductorRegistrado.class,
                        evento -> assertThat(evento.usuarioId()).isEqualTo(usuarioId.valor()));
    }

    @Test
    void elCuilDebeCorresponderAlDni() {
        DniVO otroDni = DniVO.of("23456789");

        assertThatThrownBy(() -> Conductor.registrar(ConductorId.nuevo(), UsuarioId.nuevo(), otroDni, CUIL,
                ConductorMadre.unaLicencia(B_1), ConductorMadre.unCertificadoSinAntecedentes()))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("cuil");
    }

    @Test
    void aprobadoYConLaDocumentacionAlDiaPuedeRealizarEnvios() {
        Conductor conductor = ConductorMadre.unConductorHabilitado(B_1);

        assertThat(conductor.getEstado()).isEqualTo(HABILITADO);
        assertThat(conductor.tieneDocumentacionAlDiaEn(HOY)).isTrue();
        assertThat(conductor.puedeRealizarEnviosEn(HOY)).isTrue();
    }

    @Test
    void conLaLicenciaVencidaNoPuedeRealizarEnvios() {
        LocalDate venceLicencia = LocalDate.of(2027, 1, 15);
        DniVO dni = ConductorMadre.unDni();
        Conductor conductor = Conductor.registrar(ConductorId.nuevo(), UsuarioId.nuevo(), dni,
                ConductorMadre.unCuilPara(dni), LicenciaConducirVO.of("1020304050", Set.of(B_1), venceLicencia),
                ConductorMadre.unCertificadoSinAntecedentes());
        conductor.aprobar();

        assertThat(conductor.puedeRealizarEnviosEn(venceLicencia)).isTrue();
        assertThat(conductor.puedeRealizarEnviosEn(venceLicencia.plusDays(1))).isFalse();
    }

    @Test
    void conElCertificadoDeAntecedentesVencidoNoPuedeRealizarEnvios() {
        Conductor conductor = ConductorMadre.unConductorHabilitado(B_1);
        LocalDate vencimientoCertificado = ConductorMadre.EMISION_CERTIFICADO.plusYears(1);

        assertThat(conductor.puedeRealizarEnviosEn(vencimientoCertificado)).isTrue();
        assertThat(conductor.puedeRealizarEnviosEn(vencimientoCertificado.plusDays(1))).isFalse();
        assertThat(conductor.tieneDocumentacionAlDiaEn(vencimientoCertificado.plusDays(1))).isFalse();
    }

    @Test
    void noSeApruebaUnConductorConAntecedentes() {
        Conductor conductor = ConductorMadre.unConductorPendienteCon(ConductorMadre.unCertificadoConAntecedentes(), B_1);

        assertThatThrownBy(conductor::aprobar).isInstanceOf(ConductorConAntecedentesException.class);
        assertThat(conductor.getEstado()).isEqualTo(PENDIENTE_VERIFICACION);
        assertThat(conductor.tieneDocumentacionAlDiaEn(HOY)).isFalse();
    }

    @Test
    void siElNuevoCertificadoRegistraAntecedentesDejaDePoderRealizarEnvios() {
        Conductor conductor = ConductorMadre.unConductorHabilitado(B_1);

        conductor.actualizarCertificadoAntecedentes(
                CertificadoAntecedentesVO.of("RNR-888888", LocalDate.of(2026, 12, 1), true));

        assertThat(conductor.getEstado()).isEqualTo(HABILITADO);
        assertThat(conductor.puedeRealizarEnviosEn(HOY)).isFalse();
    }

    @Test
    void actualizarElCertificadoExigeUnaEmisionPosterior() {
        Conductor conductor = ConductorMadre.unConductorHabilitado(B_1);

        assertThatThrownBy(() -> conductor.actualizarCertificadoAntecedentes(
                CertificadoAntecedentesVO.of("RNR-999999", ConductorMadre.EMISION_CERTIFICADO, false)))
                .isInstanceOf(RenovacionDeDocumentoInvalidaException.class);
    }

    @Test
    void suspenderYRehabilitar() {
        Conductor conductor = ConductorMadre.unConductorHabilitado(B_1);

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
        Conductor pendiente = ConductorMadre.unConductorPendiente(B_1);
        assertThatThrownBy(() -> pendiente.suspender(MOTIVO))
                .isInstanceOf(TransicionDeEstadoDeConductorInvalidaException.class)
                .hasMessage("No se puede suspender un conductor en estado PENDIENTE_VERIFICACION");

        Conductor habilitado = ConductorMadre.unConductorHabilitado(B_1);
        assertThatThrownBy(habilitado::aprobar).isInstanceOf(TransicionDeEstadoDeConductorInvalidaException.class);
        assertThatThrownBy(habilitado::rehabilitar).isInstanceOf(TransicionDeEstadoDeConductorInvalidaException.class);
    }

    @Test
    void puedeConducirSoloLosTiposQuePermiteSuLicencia() {
        Conductor conductor = ConductorMadre.unConductorHabilitado(A_1_2);

        assertThat(conductor.puedeConducir(TipoVehiculo.MOTOCICLETA)).isTrue();
        assertThat(conductor.puedeConducir(TipoVehiculo.AUTO)).isFalse();
    }

    @Test
    void renovarLicenciaExigeUnVencimientoPosterior() {
        Conductor conductor = ConductorMadre.unConductorHabilitado(B_1);
        LicenciaConducirVO actual = conductor.getLicencia();

        assertThatThrownBy(() -> conductor.renovarLicencia(
                LicenciaConducirVO.of(actual.getNumero(), Set.of(B_1), actual.getFechaVencimiento())))
                .isInstanceOf(RenovacionDeDocumentoInvalidaException.class);

        LicenciaConducirVO renovada = LicenciaConducirVO.of(actual.getNumero(), Set.of(A_1_2, B_1), LocalDate.of(2040, 1, 1));
        conductor.renovarLicencia(renovada);
        assertThat(conductor.getLicencia()).isEqualTo(renovada);
        assertThat(conductor.puedeConducir(TipoVehiculo.MOTOCICLETA)).isTrue();
    }

    @Test
    void reconstituirExigeMotivoSoloSiEstaSuspendido() {
        LicenciaConducirVO licencia = ConductorMadre.unaLicencia(B_1);
        CertificadoAntecedentesVO certificado = ConductorMadre.unCertificadoSinAntecedentes();
        assertThatThrownBy(() -> Conductor.reconstituir(ConductorId.nuevo(), 0L, UsuarioId.nuevo(), DNI, CUIL,
                licencia, certificado, SUSPENDIDO, null))
                .isInstanceOf(ValorInvalidoException.class);
        assertThatThrownBy(() -> Conductor.reconstituir(ConductorId.nuevo(), 0L, UsuarioId.nuevo(), DNI, CUIL,
                licencia, certificado, HABILITADO, MOTIVO))
                .isInstanceOf(ValorInvalidoException.class);
    }
}

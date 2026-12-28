package com.mueve.app.conductor.conductor.command.shared.domain;

import com.mueve.app.conductor.conductor.command.shared.domain.evento.ConductorRegistrado;
import com.mueve.app.conductor.conductor.command.shared.domain.evento.DocumentoDeConductorPresentado;
import com.mueve.app.conductor.conductor.command.shared.domain.evento.DocumentoDeConductorRevisado;
import com.mueve.app.conductor.conductor.command.shared.domain.evento.EstadoDeConductorCambiado;
import com.mueve.app.conductor.conductor.command.shared.domain.exception.ConductorConAntecedentesException;
import com.mueve.app.conductor.conductor.command.shared.domain.exception.DocumentacionNoVerificadaException;
import com.mueve.app.conductor.conductor.command.shared.domain.exception.IdentidadYaVerificadaException;
import com.mueve.app.conductor.conductor.command.shared.domain.exception.TransicionDeEstadoDeConductorInvalidaException;
import com.mueve.app.conductor.shared.domain.archivo.ArchivoDeDocumento;
import com.mueve.app.conductor.shared.domain.exception.DocumentoVencidoException;
import com.mueve.app.conductor.shared.domain.exception.RenovacionDeDocumentoInvalidaException;
import com.mueve.app.conductor.shared.domain.exception.RevisionDeDocumentoPropioException;
import com.mueve.app.conductor.shared.domain.revision.CausaDeRechazo;
import com.mueve.app.conductor.shared.domain.revision.EstadoDeRevision;
import com.mueve.app.conductor.shared.domain.revision.MotivoDeRechazoVO;
import com.mueve.app.conductor.shared.domain.revision.Revisor;
import com.mueve.app.conductor.shared.domain.vo.CertificadoAntecedentesVO;
import com.mueve.app.conductor.shared.domain.vo.IdentidadVO;
import com.mueve.app.conductor.shared.domain.vo.LicenciaConducirVO;
import com.mueve.app.conductor.shared.domain.vo.MotivoSuspensionVO;
import com.mueve.app.conductor.shared.domain.vo.TipoVehiculo;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import com.mueve.app.shared.domain.identificador.ConductorId;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static com.mueve.app.conductor.conductor.command.shared.domain.ConductorMadre.HOY;
import static com.mueve.app.conductor.conductor.command.shared.domain.ConductorMadre.RELOJ;
import static com.mueve.app.conductor.conductor.command.shared.domain.ConductorMadre.REVISOR;
import static com.mueve.app.conductor.conductor.command.shared.domain.ConductorMadre.aprobar;
import static com.mueve.app.conductor.conductor.command.shared.domain.ConductorMadre.unosArchivos;
import static com.mueve.app.conductor.conductor.command.shared.domain.EstadoConductor.HABILITADO;
import static com.mueve.app.conductor.conductor.command.shared.domain.EstadoConductor.PENDIENTE_VERIFICACION;
import static com.mueve.app.conductor.conductor.command.shared.domain.EstadoConductor.SUSPENDIDO;
import static com.mueve.app.conductor.conductor.command.shared.domain.TipoDocumentoConductor.ANTECEDENTES;
import static com.mueve.app.conductor.conductor.command.shared.domain.TipoDocumentoConductor.IDENTIDAD;
import static com.mueve.app.conductor.conductor.command.shared.domain.TipoDocumentoConductor.LICENCIA;
import static com.mueve.app.conductor.shared.domain.vo.ClaseLicencia.A_1_2;
import static com.mueve.app.conductor.shared.domain.vo.ClaseLicencia.B_1;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConductorTest {

    private static final MotivoSuspensionVO MOTIVO = MotivoSuspensionVO.of("Quejas reiteradas de clientes");
    private static final CertificadoAntecedentesVO CERTIFICADO_NUEVO =
            CertificadoAntecedentesVO.of("RNR-888888", LocalDate.of(2026, 12, 1), RELOJ);

    private static void rechazarCertificado(Conductor conductor, CausaDeRechazo causa) {
        conductor.rechazarDocumento(ANTECEDENTES, conductor.getHistorialCertificadoAntecedentes().ultima().orElseThrow().getId(),
                REVISOR, MotivoDeRechazoVO.por(causa), RELOJ);
    }

    @Test
    void seRegistraConSuIdentidadYFaltanLosDemasDocumentos() {
        UsuarioId usuarioId = UsuarioId.nuevo();
        IdentidadVO identidad = ConductorMadre.unaIdentidad();
        List<ArchivoDeDocumento> fotos = ConductorMadre.unosArchivos();

        Conductor conductor = Conductor.registrar(ConductorId.nuevo(), usuarioId, identidad, fotos, RELOJ);

        assertThat(conductor.getEstado()).isEqualTo(PENDIENTE_VERIFICACION);
        assertThat(conductor.getIdentidad()).isEqualTo(identidad);
        assertThat(conductor.getHistorialIdentidad().ultima().orElseThrow().getArchivos()).isEqualTo(fotos);
        assertThat(conductor.getLicencia()).isEmpty();
        assertThat(conductor.puedeConducir(TipoVehiculo.AUTO)).isFalse();
        assertThat(conductor.puedeRealizarEnviosEn(HOY)).isFalse();
        assertThat(conductor.extraerEventos()).satisfiesExactly(
                registrado -> assertThat(registrado).isInstanceOfSatisfying(ConductorRegistrado.class,
                        evento -> assertThat(evento.usuarioId()).isEqualTo(usuarioId.valor())),
                presentado -> assertThat(presentado).isInstanceOf(DocumentoDeConductorPresentado.class));
        assertThatThrownBy(() -> conductor.habilitar(HOY)).isInstanceOf(DocumentacionNoVerificadaException.class)
                .hasMessageContaining("el DNI, la licencia de conducir, el certificado de antecedentes penales");
    }

    @Test
    void cadaDocumentoSePresentaConSusArchivos() {
        Conductor conductor = ConductorMadre.unConductorRecienRegistrado(UsuarioId.nuevo());

        assertThatThrownBy(() -> conductor.presentarLicencia(ConductorMadre.unaLicencia(B_1), List.of(), RELOJ))
                .isInstanceOf(ValorInvalidoException.class)
                .extracting("campo").isEqualTo("archivos");
    }

    @Test
    void noSeRegistraConUnDocumentoVencido() {
        LicenciaConducirVO vencida = LicenciaConducirVO.of("1020304050", Set.of(B_1), HOY.minusDays(1));

        assertThatThrownBy(() -> ConductorMadre.unConductorPendienteCon(vencida))
                .isInstanceOf(DocumentoVencidoException.class);
    }

    @Test
    void soloSeHabilitaConTodosLosDocumentosAprobados() {
        Conductor conductor = ConductorMadre.unConductorPendiente(B_1);
        aprobar(conductor, IDENTIDAD);
        aprobar(conductor, LICENCIA);

        assertThatThrownBy(() -> conductor.habilitar(HOY))
                .isInstanceOf(DocumentacionNoVerificadaException.class)
                .hasMessage("Faltan aprobar o no están vigentes: el certificado de antecedentes penales");
        assertThat(conductor.getEstado()).isEqualTo(PENDIENTE_VERIFICACION);

        aprobar(conductor, ANTECEDENTES);
        conductor.habilitar(HOY);

        assertThat(conductor.getEstado()).isEqualTo(HABILITADO);
        assertThat(conductor.puedeRealizarEnviosEn(HOY)).isTrue();
    }

    @Test
    void noSeHabilitaSiUnDocumentoAprobadoYaVencio() {
        Conductor conductor = ConductorMadre.unConductorPendiente(B_1);
        aprobar(conductor, IDENTIDAD);
        aprobar(conductor, LICENCIA);
        aprobar(conductor, ANTECEDENTES);

        assertThatThrownBy(() -> conductor.habilitar(ConductorMadre.EMISION_CERTIFICADO.plusYears(1).plusDays(1)))
                .isInstanceOf(DocumentacionNoVerificadaException.class);
    }

    @Test
    void conUnDocumentoVencidoNoPuedeRealizarEnvios() {
        Conductor conductor = ConductorMadre.unConductorHabilitado(B_1);
        LocalDate vencimientoCertificado = ConductorMadre.EMISION_CERTIFICADO.plusYears(1);

        assertThat(conductor.puedeRealizarEnviosEn(vencimientoCertificado)).isTrue();
        assertThat(conductor.puedeRealizarEnviosEn(vencimientoCertificado.plusDays(1))).isFalse();
    }

    @Test
    void noSeHabilitaAQuienRegistraAntecedentes() {
        Conductor conductor = ConductorMadre.unConductorPendiente(B_1);
        aprobar(conductor, IDENTIDAD);
        aprobar(conductor, LICENCIA);
        rechazarCertificado(conductor, CausaDeRechazo.REGISTRA_ANTECEDENTES);

        assertThatThrownBy(() -> conductor.habilitar(HOY)).isInstanceOf(ConductorConAntecedentesException.class);
    }

    @Test
    void siElNuevoCertificadoRegistraAntecedentesDejaDePoderRealizarEnvios() {
        Conductor conductor = ConductorMadre.unConductorHabilitado(B_1);
        conductor.presentarCertificadoAntecedentes(CERTIFICADO_NUEVO, unosArchivos(), RELOJ);
        assertThat(conductor.puedeRealizarEnviosEn(HOY)).isTrue();

        rechazarCertificado(conductor, CausaDeRechazo.REGISTRA_ANTECEDENTES);

        assertThat(conductor.getEstado()).isEqualTo(HABILITADO);
        assertThat(conductor.puedeRealizarEnviosEn(HOY)).isFalse();
    }

    @Test
    void siElNuevoCertificadoEsIlegibleSigueValiendoElAnterior() {
        Conductor conductor = ConductorMadre.unConductorHabilitado(B_1);
        conductor.presentarCertificadoAntecedentes(CERTIFICADO_NUEVO, unosArchivos(), RELOJ);

        rechazarCertificado(conductor, CausaDeRechazo.ILEGIBLE);

        assertThat(conductor.puedeRealizarEnviosEn(HOY)).isTrue();
    }

    @Test
    void laLicenciaRenovadaValeCuandoSeAprueba() {
        Conductor conductor = ConductorMadre.unConductorHabilitado(B_1);
        LicenciaConducirVO actual = conductor.getLicencia().orElseThrow();
        LicenciaConducirVO renovada = LicenciaConducirVO.of(actual.getNumero(), Set.of(A_1_2, B_1), LocalDate.of(2040, 1, 1));

        conductor.presentarLicencia(renovada, unosArchivos(), RELOJ);
        assertThat(conductor.getLicencia().orElseThrow()).isEqualTo(actual);
        assertThat(conductor.puedeConducir(TipoVehiculo.MOTOCICLETA)).isFalse();

        aprobar(conductor, LICENCIA);
        assertThat(conductor.getLicencia().orElseThrow()).isEqualTo(renovada);
        assertThat(conductor.puedeConducir(TipoVehiculo.MOTOCICLETA)).isTrue();
        assertThat(conductor.extraerEventos()).hasSize(2)
                .satisfiesExactly(
                        presentado -> assertThat(presentado).isInstanceOf(DocumentoDeConductorPresentado.class),
                        revisado -> assertThat(revisado).isInstanceOfSatisfying(DocumentoDeConductorRevisado.class, evento -> {
                            assertThat(evento.tipo()).isEqualTo(LICENCIA);
                            assertThat(evento.resultado()).isEqualTo(EstadoDeRevision.APROBADO);
                            assertThat(evento.causaDeRechazo()).isNull();
                            assertThat(evento.revisor()).isEqualTo(REVISOR);
                        }));
    }

    @Test
    void renovarExigeUnDocumentoPosteriorAlAprobado() {
        Conductor conductor = ConductorMadre.unConductorHabilitado(B_1);

        assertThatThrownBy(() -> conductor.presentarLicencia(conductor.getLicencia().orElseThrow(), unosArchivos(), RELOJ))
                .isInstanceOf(RenovacionDeDocumentoInvalidaException.class);
        assertThatThrownBy(() -> conductor.presentarCertificadoAntecedentes(ConductorMadre.unCertificado(), unosArchivos(), RELOJ))
                .isInstanceOf(RenovacionDeDocumentoInvalidaException.class);
    }

    @Test
    void laIdentidadSeCorrigeSoloMientrasNoEsteAprobada() {
        Conductor conductor = ConductorMadre.unConductorPendiente(B_1);
        IdentidadVO corregida = ConductorMadre.unaIdentidad();

        conductor.presentarIdentidad(corregida, unosArchivos(), RELOJ);
        assertThat(conductor.getIdentidad()).isEqualTo(corregida);

        aprobar(conductor, IDENTIDAD);
        assertThatThrownBy(() -> conductor.presentarIdentidad(ConductorMadre.unaIdentidad(), unosArchivos(), RELOJ))
                .isInstanceOf(IdentidadYaVerificadaException.class);
    }

    @Test
    void nadieRevisaSusPropiosDocumentos() {
        Conductor conductor = ConductorMadre.unConductorPendiente(B_1);

        assertThatThrownBy(() -> conductor.aprobarDocumento(LICENCIA, conductor.getHistorialLicencia().ultima().orElseThrow().getId(),
                Revisor.persona(conductor.getUsuarioId()), RELOJ)).isInstanceOf(RevisionDeDocumentoPropioException.class);
        assertThatThrownBy(() -> conductor.rechazarDocumento(LICENCIA, conductor.getHistorialLicencia().ultima().orElseThrow().getId(),
                Revisor.persona(conductor.getUsuarioId()), MotivoDeRechazoVO.por(CausaDeRechazo.ILEGIBLE), RELOJ))
                .isInstanceOf(RevisionDeDocumentoPropioException.class);
    }

    @Test
    void elSistemaTambienPuedeAprobarUnDocumento() {
        Conductor conductor = ConductorMadre.unConductorPendiente(B_1);
        Revisor sistema = Revisor.sistema("RENAPER");

        conductor.aprobarDocumento(IDENTIDAD, conductor.getHistorialIdentidad().ultima().orElseThrow().getId(), sistema, RELOJ);

        assertThat(conductor.getHistorialIdentidad().estaAlDiaEn(HOY)).isTrue();
        assertThat(conductor.getHistorialIdentidad().ultima().orElseThrow().getRevisadoPor()).contains(sistema);
    }

    @Test
    void soloElCertificadoPuedeRechazarsePorAntecedentes() {
        Conductor conductor = ConductorMadre.unConductorPendiente(B_1);

        assertThatThrownBy(() -> conductor.rechazarDocumento(LICENCIA, conductor.getHistorialLicencia().ultima().orElseThrow().getId(),
                REVISOR, MotivoDeRechazoVO.por(CausaDeRechazo.REGISTRA_ANTECEDENTES), RELOJ))
                .isInstanceOf(ValorInvalidoException.class);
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
    void noSePuedeSuspenderUnConductorPendienteNiHabilitarDosVeces() {
        Conductor pendiente = ConductorMadre.unConductorPendiente(B_1);
        assertThatThrownBy(() -> pendiente.suspender(MOTIVO))
                .isInstanceOf(TransicionDeEstadoDeConductorInvalidaException.class)
                .hasMessage("No se puede suspender un conductor en estado PENDIENTE_VERIFICACION");

        Conductor habilitado = ConductorMadre.unConductorHabilitado(B_1);
        assertThatThrownBy(() -> habilitado.habilitar(HOY)).isInstanceOf(TransicionDeEstadoDeConductorInvalidaException.class);
        assertThatThrownBy(habilitado::rehabilitar).isInstanceOf(TransicionDeEstadoDeConductorInvalidaException.class);
    }

    @Test
    void puedeConducirSoloLosTiposQuePermiteSuLicencia() {
        Conductor conductor = ConductorMadre.unConductorHabilitado(A_1_2);

        assertThat(conductor.puedeConducir(TipoVehiculo.MOTOCICLETA)).isTrue();
        assertThat(conductor.puedeConducir(TipoVehiculo.AUTO)).isFalse();
    }

    @Test
    void reconstituirExigeMotivoSoloSiEstaSuspendido() {
        Conductor c = ConductorMadre.unConductorHabilitado(B_1);
        assertThatThrownBy(() -> Conductor.reconstituir(c.getId(), 0L, c.getUsuarioId(), c.getHistorialIdentidad(),
                c.getHistorialLicencia(), c.getHistorialCertificadoAntecedentes(), SUSPENDIDO, null))
                .isInstanceOf(ValorInvalidoException.class);
        assertThatThrownBy(() -> Conductor.reconstituir(c.getId(), 0L, c.getUsuarioId(), c.getHistorialIdentidad(),
                c.getHistorialLicencia(), c.getHistorialCertificadoAntecedentes(), HABILITADO, MOTIVO))
                .isInstanceOf(ValorInvalidoException.class);
    }
}

package com.mueve.app.conductor.conductor.command.shared.infrastructure.persistence;

import com.mueve.app.conductor.conductor.command.shared.domain.Conductor;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorMadre;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorRepositorio;
import com.mueve.app.conductor.conductor.command.shared.domain.EstadoConductor;
import com.mueve.app.conductor.conductor.command.shared.domain.TipoDocumentoConductor;
import com.mueve.app.conductor.shared.domain.revision.CausaDeRechazo;
import com.mueve.app.conductor.shared.domain.revision.MotivoDeRechazoVO;
import com.mueve.app.conductor.shared.domain.revision.Revisor;
import com.mueve.app.conductor.shared.domain.vo.CertificadoAntecedentesVO;
import com.mueve.app.conductor.shared.domain.vo.MotivoSuspensionVO;
import com.mueve.app.shared.domain.identificador.ConductorId;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import com.mueve.app.soporte.PruebaIntegracion;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDate;

import static com.mueve.app.conductor.shared.domain.vo.ClaseLicencia.A_1_2;
import static com.mueve.app.conductor.shared.domain.vo.ClaseLicencia.B_1;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConductorRepositorioAdapterIT extends PruebaIntegracion {

    @Autowired
    private ConductorRepositorio conductorRepositorio;

    @Test
    void debeGuardarYRecuperarTodaLaDocumentacion() {
        Conductor conductor = ConductorMadre.unConductorPendiente(A_1_2, B_1);

        conductorRepositorio.guardar(conductor);

        Conductor recuperado = conductorRepositorio.buscarPorId(conductor.getId()).orElseThrow();
        assertThat(recuperado.getHistorialIdentidad()).isEqualTo(conductor.getHistorialIdentidad());
        assertThat(recuperado.getHistorialLicencia()).isEqualTo(conductor.getHistorialLicencia());
        assertThat(recuperado.getHistorialCertificadoAntecedentes()).isEqualTo(conductor.getHistorialCertificadoAntecedentes());
        assertThat(conductorRepositorio.existeConDni(conductor.getIdentidad().getDni())).isTrue();
        assertThat(conductorRepositorio.existeConCuil(conductor.getIdentidad().getCuil())).isTrue();
        assertThat(conductorRepositorio.existeConNumeroDeLicencia(conductor.getLicencia().orElseThrow().getNumero())).isTrue();
        assertThat(conductorRepositorio.existeConDni(ConductorMadre.unDni())).isFalse();
        assertThat(recuperado.getEstado()).isEqualTo(EstadoConductor.PENDIENTE_VERIFICACION);
        assertThat(conductorRepositorio.buscarPorUsuarioId(conductor.getUsuarioId())).isPresent();
        assertThat(conductorRepositorio.existeParaUsuario(conductor.getUsuarioId())).isTrue();
        assertThat(conductorRepositorio.existeParaUsuario(UsuarioId.nuevo())).isFalse();
    }

    @Test
    void debePersistirLaSuspensionConSuMotivo() {
        Conductor conductor = ConductorMadre.unConductorHabilitado(B_1);
        conductorRepositorio.guardar(conductor);

        Conductor cargado = conductorRepositorio.buscarPorId(conductor.getId()).orElseThrow();
        cargado.suspender(MotivoSuspensionVO.of("Documentos en revisión"));
        conductorRepositorio.guardar(cargado);

        Conductor suspendido = conductorRepositorio.buscarPorId(conductor.getId()).orElseThrow();
        assertThat(suspendido.getEstado()).isEqualTo(EstadoConductor.SUSPENDIDO);
        assertThat(suspendido.getMotivoSuspension()).contains(MotivoSuspensionVO.of("Documentos en revisión"));
        assertThat(suspendido.getVersion()).isEqualTo(1L);
    }

    @Test
    void unUsuarioNoPuedeTenerDosPerfilesDeConductor() {
        Conductor primero = ConductorMadre.unConductorPendiente(B_1);
        conductorRepositorio.guardar(primero);
        Conductor segundo = Conductor.registrar(ConductorId.nuevo(), primero.getUsuarioId(), ConductorMadre.unaIdentidad(),
                ConductorMadre.unosArchivos(), ConductorMadre.RELOJ);

        assertThatThrownBy(() -> conductorRepositorio.guardar(segundo))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void dosConductoresNoPuedenTenerElMismoDni() {
        Conductor primero = ConductorMadre.unConductorPendiente(B_1);
        conductorRepositorio.guardar(primero);
        Conductor segundo = Conductor.registrar(ConductorId.nuevo(), UsuarioId.nuevo(), primero.getIdentidad(),
                ConductorMadre.unosArchivos(), ConductorMadre.RELOJ);

        assertThatThrownBy(() -> conductorRepositorio.guardar(segundo))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void debePersistirElHistorialDeRevisionesEnOrden() {
        Conductor conductor = ConductorMadre.unConductorHabilitado(B_1);
        conductorRepositorio.guardar(conductor);

        Conductor cargado = conductorRepositorio.buscarPorId(conductor.getId()).orElseThrow();
        cargado.presentarCertificadoAntecedentes(
                CertificadoAntecedentesVO.of("RNR-424242", LocalDate.of(2026, 12, 1)), ConductorMadre.unosArchivos(), ConductorMadre.RELOJ);
        cargado.rechazarDocumento(TipoDocumentoConductor.ANTECEDENTES,
                cargado.getHistorialCertificadoAntecedentes().ultima().orElseThrow().getId(), ConductorMadre.REVISOR,
                MotivoDeRechazoVO.of(CausaDeRechazo.NO_AUTENTICO, "El QR no coincide"), ConductorMadre.RELOJ);
        cargado.presentarCertificadoAntecedentes(
                CertificadoAntecedentesVO.of("RNR-515151", LocalDate.of(2026, 12, 5)), ConductorMadre.unosArchivos(), ConductorMadre.RELOJ);
        conductorRepositorio.guardar(cargado);

        Conductor actualizado = conductorRepositorio.buscarPorId(conductor.getId()).orElseThrow();
        assertThat(actualizado.getHistorialCertificadoAntecedentes().getPresentaciones()).hasSize(3);
        assertThat(actualizado.getHistorialCertificadoAntecedentes())
                .isEqualTo(cargado.getHistorialCertificadoAntecedentes());
        assertThat(actualizado.puedeRealizarEnviosEn(ConductorMadre.HOY)).isFalse();
        assertThat(actualizado.getVersion()).isEqualTo(1L);
    }

    @Test
    void debePersistirLaIdentidadCorregida() {
        Conductor conductor = ConductorMadre.unConductorPendiente(B_1);
        conductorRepositorio.guardar(conductor);

        Conductor cargado = conductorRepositorio.buscarPorId(conductor.getId()).orElseThrow();
        cargado.presentarIdentidad(ConductorMadre.unaIdentidad(), ConductorMadre.unosArchivos(), ConductorMadre.RELOJ);
        conductorRepositorio.guardar(cargado);

        assertThat(conductorRepositorio.existeConDni(conductor.getIdentidad().getDni())).isFalse();
        assertThat(conductorRepositorio.existeConDni(cargado.getIdentidad().getDni())).isTrue();
    }

    @Test
    void debePersistirUnConductorQueSoloPresentoSuIdentidad() {
        Conductor conductor = ConductorMadre.unConductorRecienRegistrado(UsuarioId.nuevo());

        conductorRepositorio.guardar(conductor);

        Conductor recuperado = conductorRepositorio.buscarPorId(conductor.getId()).orElseThrow();
        assertThat(recuperado.getHistorialIdentidad()).isEqualTo(conductor.getHistorialIdentidad());
        assertThat(recuperado.getLicencia()).isEmpty();
        assertThat(recuperado.getHistorialCertificadoAntecedentes().getPresentaciones()).isEmpty();
    }

    @Test
    void debePersistirUnaRevisionDelSistema() {
        Conductor conductor = ConductorMadre.unConductorPendiente(B_1);
        conductor.aprobarDocumento(TipoDocumentoConductor.IDENTIDAD,
                conductor.getHistorialIdentidad().ultima().orElseThrow().getId(), Revisor.sistema("RENAPER"),
                ConductorMadre.RELOJ);

        conductorRepositorio.guardar(conductor);

        Conductor recuperado = conductorRepositorio.buscarPorId(conductor.getId()).orElseThrow();
        assertThat(recuperado.getHistorialIdentidad()).isEqualTo(conductor.getHistorialIdentidad());
    }
}

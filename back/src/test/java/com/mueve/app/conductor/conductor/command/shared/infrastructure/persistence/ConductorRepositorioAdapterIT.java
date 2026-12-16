package com.mueve.app.conductor.conductor.command.shared.infrastructure.persistence;

import com.mueve.app.conductor.conductor.command.shared.domain.Conductor;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorMadre;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorRepositorio;
import com.mueve.app.conductor.conductor.command.shared.domain.EstadoConductor;
import com.mueve.app.conductor.shared.domain.vo.CertificadoAntecedentesVO;
import com.mueve.app.conductor.shared.domain.vo.DniVO;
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
        assertThat(recuperado.getDni()).isEqualTo(conductor.getDni());
        assertThat(recuperado.getCuil()).isEqualTo(conductor.getCuil());
        assertThat(recuperado.getLicencia()).isEqualTo(conductor.getLicencia());
        assertThat(recuperado.getCertificadoAntecedentes()).isEqualTo(conductor.getCertificadoAntecedentes());
        assertThat(conductorRepositorio.existeConDni(conductor.getDni())).isTrue();
        assertThat(conductorRepositorio.existeConCuil(conductor.getCuil())).isTrue();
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
        DniVO dni = ConductorMadre.unDni();
        Conductor segundo = Conductor.registrar(ConductorId.nuevo(), primero.getUsuarioId(), dni,
                ConductorMadre.unCuilPara(dni), ConductorMadre.unaLicencia(B_1), ConductorMadre.unCertificadoSinAntecedentes());

        assertThatThrownBy(() -> conductorRepositorio.guardar(segundo))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void dosConductoresNoPuedenTenerElMismoDni() {
        Conductor primero = ConductorMadre.unConductorPendiente(B_1);
        conductorRepositorio.guardar(primero);
        Conductor segundo = Conductor.registrar(ConductorId.nuevo(), UsuarioId.nuevo(), primero.getDni(),
                primero.getCuil(), ConductorMadre.unaLicencia(B_1), ConductorMadre.unCertificadoSinAntecedentes());

        assertThatThrownBy(() -> conductorRepositorio.guardar(segundo))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void debePersistirElCertificadoDeAntecedentesActualizado() {
        Conductor conductor = ConductorMadre.unConductorHabilitado(B_1);
        conductorRepositorio.guardar(conductor);
        CertificadoAntecedentesVO nuevo = CertificadoAntecedentesVO.of("RNR-424242", LocalDate.of(2026, 12, 1), true);

        Conductor cargado = conductorRepositorio.buscarPorId(conductor.getId()).orElseThrow();
        cargado.actualizarCertificadoAntecedentes(nuevo);
        conductorRepositorio.guardar(cargado);

        Conductor actualizado = conductorRepositorio.buscarPorId(conductor.getId()).orElseThrow();
        assertThat(actualizado.getCertificadoAntecedentes()).isEqualTo(nuevo);
        assertThat(actualizado.getCertificadoAntecedentes().registraAntecedentes()).isTrue();
    }
}

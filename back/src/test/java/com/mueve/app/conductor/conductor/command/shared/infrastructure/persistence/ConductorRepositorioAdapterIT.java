package com.mueve.app.conductor.conductor.command.shared.infrastructure.persistence;

import com.mueve.app.conductor.conductor.command.shared.domain.Conductor;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorMadre;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorRepositorio;
import com.mueve.app.conductor.conductor.command.shared.domain.EstadoConductor;
import com.mueve.app.conductor.shared.domain.vo.MotivoSuspensionVO;
import com.mueve.app.shared.domain.identificador.ConductorId;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import com.mueve.app.soporte.PruebaIntegracion;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

import static com.mueve.app.conductor.shared.domain.vo.CategoriaLicencia.A2;
import static com.mueve.app.conductor.shared.domain.vo.CategoriaLicencia.B1;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConductorRepositorioAdapterIT extends PruebaIntegracion {

    @Autowired
    private ConductorRepositorio conductorRepositorio;

    @Test
    void debeGuardarYRecuperarLaLicenciaConTodasSusCategorias() {
        Conductor conductor = ConductorMadre.unConductorPendiente(A2, B1);

        conductorRepositorio.guardar(conductor);

        Conductor recuperado = conductorRepositorio.buscarPorId(conductor.getId()).orElseThrow();
        assertThat(recuperado.getLicencia()).isEqualTo(conductor.getLicencia());
        assertThat(recuperado.getEstado()).isEqualTo(EstadoConductor.PENDIENTE_VERIFICACION);
        assertThat(conductorRepositorio.buscarPorUsuarioId(conductor.getUsuarioId())).isPresent();
        assertThat(conductorRepositorio.existeParaUsuario(conductor.getUsuarioId())).isTrue();
        assertThat(conductorRepositorio.existeParaUsuario(UsuarioId.nuevo())).isFalse();
    }

    @Test
    void debePersistirLaSuspensionConSuMotivo() {
        Conductor conductor = ConductorMadre.unConductorHabilitado(B1);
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
        Conductor primero = ConductorMadre.unConductorPendiente(B1);
        conductorRepositorio.guardar(primero);
        Conductor segundo = Conductor.registrar(ConductorId.nuevo(), primero.getUsuarioId(), ConductorMadre.unaLicencia(B1));

        assertThatThrownBy(() -> conductorRepositorio.guardar(segundo))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}

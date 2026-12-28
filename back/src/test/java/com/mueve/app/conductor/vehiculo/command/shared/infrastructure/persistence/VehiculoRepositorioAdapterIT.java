package com.mueve.app.conductor.vehiculo.command.shared.infrastructure.persistence;

import com.mueve.app.conductor.conductor.command.shared.domain.Conductor;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorMadre;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorRepositorio;
import com.mueve.app.conductor.shared.domain.revision.CausaDeRechazo;
import com.mueve.app.conductor.shared.domain.revision.MotivoDeRechazoVO;
import com.mueve.app.conductor.shared.domain.vo.RevisionTecnicaVO;
import com.mueve.app.conductor.shared.domain.vo.SeguroObligatorioVO;
import com.mueve.app.conductor.shared.domain.vo.TipoRevisionTecnica;
import com.mueve.app.conductor.vehiculo.command.shared.domain.TipoDocumentoVehiculo;
import com.mueve.app.conductor.vehiculo.command.shared.domain.Vehiculo;
import com.mueve.app.conductor.vehiculo.command.shared.domain.VehiculoMadre;
import com.mueve.app.conductor.vehiculo.command.shared.domain.VehiculoRepositorio;
import com.mueve.app.shared.domain.identificador.ConductorId;
import com.mueve.app.soporte.PruebaIntegracion;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDate;

import static com.mueve.app.conductor.shared.domain.vo.ClaseLicencia.B_1;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class VehiculoRepositorioAdapterIT extends PruebaIntegracion {

    @Autowired
    private VehiculoRepositorio vehiculoRepositorio;

    @Autowired
    private ConductorRepositorio conductorRepositorio;

    private Conductor unConductorGuardado() {
        Conductor conductor = ConductorMadre.unConductorHabilitado(B_1);
        conductorRepositorio.guardar(conductor);
        return conductor;
    }

    @Test
    void debeGuardarYRecuperarElVehiculoDeUnConductor() {
        Conductor conductor = unConductorGuardado();
        Vehiculo vehiculo = VehiculoMadre.unAutoDe(conductor);

        vehiculoRepositorio.guardar(vehiculo);

        Vehiculo recuperado = vehiculoRepositorio.buscarPorConductorId(conductor.getId()).orElseThrow();
        assertThat(recuperado.getId()).isEqualTo(vehiculo.getId());
        assertThat(recuperado.getPatente()).isEqualTo(vehiculo.getPatente());
        assertThat(recuperado.getCaracteristicas()).isEqualTo(vehiculo.getCaracteristicas());
        assertThat(recuperado.getHistorialSeguro()).isEqualTo(vehiculo.getHistorialSeguro());
        assertThat(recuperado.getHistorialRevisionTecnica()).isEqualTo(vehiculo.getHistorialRevisionTecnica());
        assertThat(recuperado.getHistorialCedula()).isEqualTo(vehiculo.getHistorialCedula());
        assertThat(vehiculoRepositorio.existeConPatente(vehiculo.getPatente())).isTrue();
        assertThat(vehiculoRepositorio.existeParaConductor(conductor.getId())).isTrue();
    }

    @Test
    void debePersistirElHistorialDeRevisiones() {
        Conductor conductor = unConductorGuardado();
        Vehiculo vehiculo = VehiculoMadre.unAutoEnReglaDe(conductor);
        vehiculoRepositorio.guardar(vehiculo);

        Vehiculo cargado = vehiculoRepositorio.buscarPorId(vehiculo.getId()).orElseThrow();
        cargado.presentarSeguro(SeguroObligatorioVO.of("Sancor Seguros", "POL-777", LocalDate.of(2028, 3, 31)),
                ConductorMadre.RELOJ);
        cargado.rechazarDocumento(TipoDocumentoVehiculo.SEGURO, cargado.getHistorialSeguro().ultima().orElseThrow().getId(), conductor,
                ConductorMadre.REVISOR, MotivoDeRechazoVO.of(CausaDeRechazo.NO_AUTENTICO, "La póliza no existe"),
                ConductorMadre.RELOJ);
        cargado.presentarRevisionTecnica(RevisionTecnicaVO.of(TipoRevisionTecnica.RTO, LocalDate.of(2028, 8, 15)),
                ConductorMadre.RELOJ);
        vehiculoRepositorio.guardar(cargado);

        Vehiculo actualizado = vehiculoRepositorio.buscarPorId(vehiculo.getId()).orElseThrow();
        assertThat(actualizado.getHistorialSeguro().getPresentaciones()).hasSize(2);
        assertThat(actualizado.getHistorialSeguro()).isEqualTo(cargado.getHistorialSeguro());
        assertThat(actualizado.getHistorialRevisionTecnica()).isEqualTo(cargado.getHistorialRevisionTecnica());
        assertThat(actualizado.getHistorialCedula()).isEqualTo(vehiculo.getHistorialCedula());
        assertThat(actualizado.estaEnReglaEn(ConductorMadre.HOY)).isFalse();
    }

    @Test
    void unConductorNoPuedeTenerDosVehiculos() {
        Conductor conductor = unConductorGuardado();
        vehiculoRepositorio.guardar(VehiculoMadre.unAutoDe(conductor));

        assertThatThrownBy(() -> vehiculoRepositorio.guardar(VehiculoMadre.unAutoDe(conductor)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void noSePuedeGuardarUnVehiculoDeUnConductorInexistente() {
        Conductor noGuardado = ConductorMadre.unConductorHabilitado(B_1);

        assertThatThrownBy(() -> vehiculoRepositorio.guardar(VehiculoMadre.unAutoDe(noGuardado)))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThat(vehiculoRepositorio.existeParaConductor(ConductorId.nuevo())).isFalse();
    }
}

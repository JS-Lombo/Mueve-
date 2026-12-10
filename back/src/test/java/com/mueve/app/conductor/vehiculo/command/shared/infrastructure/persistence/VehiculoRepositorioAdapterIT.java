package com.mueve.app.conductor.vehiculo.command.shared.infrastructure.persistence;

import com.mueve.app.conductor.conductor.command.shared.domain.Conductor;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorMadre;
import com.mueve.app.conductor.conductor.command.shared.domain.ConductorRepositorio;
import com.mueve.app.conductor.vehiculo.command.shared.domain.Vehiculo;
import com.mueve.app.conductor.vehiculo.command.shared.domain.VehiculoMadre;
import com.mueve.app.conductor.vehiculo.command.shared.domain.VehiculoRepositorio;
import com.mueve.app.shared.domain.identificador.ConductorId;
import com.mueve.app.soporte.PruebaIntegracion;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDate;

import static com.mueve.app.conductor.shared.domain.vo.CategoriaLicencia.B1;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class VehiculoRepositorioAdapterIT extends PruebaIntegracion {

    @Autowired
    private VehiculoRepositorio vehiculoRepositorio;

    @Autowired
    private ConductorRepositorio conductorRepositorio;

    private Conductor unConductorGuardado() {
        Conductor conductor = ConductorMadre.unConductorHabilitado(B1);
        conductorRepositorio.guardar(conductor);
        return conductor;
    }

    @Test
    void debeGuardarYRecuperarElVehiculoDeUnConductor() {
        Conductor conductor = unConductorGuardado();
        Vehiculo vehiculo = VehiculoMadre.unCarroDe(conductor);

        vehiculoRepositorio.guardar(vehiculo);

        Vehiculo recuperado = vehiculoRepositorio.buscarPorConductorId(conductor.getId()).orElseThrow();
        assertThat(recuperado.getId()).isEqualTo(vehiculo.getId());
        assertThat(recuperado.getPlaca()).isEqualTo(vehiculo.getPlaca());
        assertThat(recuperado.getCaracteristicas()).isEqualTo(vehiculo.getCaracteristicas());
        assertThat(recuperado.getDocumentacion()).isEqualTo(vehiculo.getDocumentacion());
        assertThat(vehiculoRepositorio.existeConPlaca(vehiculo.getPlaca())).isTrue();
        assertThat(vehiculoRepositorio.existeParaConductor(conductor.getId())).isTrue();
    }

    @Test
    void debePersistirLaRenovacionDelSoat() {
        Vehiculo vehiculo = VehiculoMadre.unCarroDe(unConductorGuardado());
        vehiculoRepositorio.guardar(vehiculo);

        Vehiculo cargado = vehiculoRepositorio.buscarPorId(vehiculo.getId()).orElseThrow();
        cargado.renovarSoat(LocalDate.of(2028, 3, 31));
        vehiculoRepositorio.guardar(cargado);

        assertThat(vehiculoRepositorio.buscarPorId(vehiculo.getId()).orElseThrow()
                .getDocumentacion().getVencimientoSoat()).isEqualTo(LocalDate.of(2028, 3, 31));
    }

    @Test
    void unConductorNoPuedeTenerDosVehiculos() {
        Conductor conductor = unConductorGuardado();
        vehiculoRepositorio.guardar(VehiculoMadre.unCarroDe(conductor));

        assertThatThrownBy(() -> vehiculoRepositorio.guardar(VehiculoMadre.unCarroDe(conductor)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void noSePuedeGuardarUnVehiculoDeUnConductorInexistente() {
        Conductor noGuardado = ConductorMadre.unConductorHabilitado(B1);

        assertThatThrownBy(() -> vehiculoRepositorio.guardar(VehiculoMadre.unCarroDe(noGuardado)))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThat(vehiculoRepositorio.existeParaConductor(ConductorId.nuevo())).isFalse();
    }
}

package com.mueve.app.conductor.vehiculo.command.shared.infrastructure.persistence;

import com.mueve.app.conductor.shared.domain.vo.CaracteristicasVehiculoVO;
import com.mueve.app.conductor.shared.domain.vo.DocumentacionVehiculoVO;
import com.mueve.app.conductor.shared.domain.vo.PlacaVO;
import com.mueve.app.conductor.shared.domain.vo.TipoVehiculo;
import com.mueve.app.conductor.vehiculo.command.shared.domain.Vehiculo;
import com.mueve.app.conductor.vehiculo.command.shared.domain.VehiculoId;
import com.mueve.app.shared.domain.identificador.ConductorId;
import org.springframework.stereotype.Component;

/**
 * Traduce el modelo {@link Vehiculo} a/desde {@link VehiculoEntity}.
 */
@Component
public class VehiculoMapper {

    public VehiculoEntity aEntidad(Vehiculo vehiculo) {
        CaracteristicasVehiculoVO caracteristicas = vehiculo.getCaracteristicas();
        DocumentacionVehiculoVO documentacion = vehiculo.getDocumentacion();
        return new VehiculoEntity(
                vehiculo.getId().valor(),
                vehiculo.getVersion(),
                vehiculo.getConductorId().valor(),
                vehiculo.getPlaca().getValor(),
                vehiculo.getTipo().name(),
                caracteristicas.getMarca(),
                caracteristicas.getLinea(),
                caracteristicas.getColor(),
                caracteristicas.getAnioModelo(),
                caracteristicas.getCapacidadCargaKg(),
                documentacion.getVencimientoSoat(),
                documentacion.getVencimientoRevisionTecnicoMecanica());
    }

    public Vehiculo aModelo(VehiculoEntity entidad) {
        return Vehiculo.reconstituir(
                VehiculoId.of(entidad.getId()),
                entidad.getVersion(),
                ConductorId.of(entidad.getConductorId()),
                PlacaVO.of(entidad.getPlaca()),
                TipoVehiculo.valueOf(entidad.getTipo()),
                CaracteristicasVehiculoVO.of(entidad.getMarca(), entidad.getLinea(), entidad.getColor(),
                        entidad.getAnioModelo(), entidad.getCapacidadCargaKg()),
                DocumentacionVehiculoVO.of(entidad.getVencimientoSoat(), entidad.getVencimientoRevisionTecnicoMecanica()));
    }
}

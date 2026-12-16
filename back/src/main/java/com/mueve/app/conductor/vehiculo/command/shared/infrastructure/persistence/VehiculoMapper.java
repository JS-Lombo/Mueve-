package com.mueve.app.conductor.vehiculo.command.shared.infrastructure.persistence;

import com.mueve.app.conductor.shared.domain.vo.CaracteristicasVehiculoVO;
import com.mueve.app.conductor.shared.domain.vo.CedulaVehiculoVO;
import com.mueve.app.conductor.shared.domain.vo.DocumentacionVehiculoVO;
import com.mueve.app.conductor.shared.domain.vo.PatenteVO;
import com.mueve.app.conductor.shared.domain.vo.RevisionTecnicaVO;
import com.mueve.app.conductor.shared.domain.vo.SeguroObligatorioVO;
import com.mueve.app.conductor.shared.domain.vo.TipoRevisionTecnica;
import com.mueve.app.conductor.shared.domain.vo.TipoVehiculo;
import com.mueve.app.conductor.vehiculo.command.shared.domain.Vehiculo;
import com.mueve.app.conductor.vehiculo.command.shared.domain.VehiculoId;
import com.mueve.app.shared.domain.identificador.ConductorId;
import org.springframework.stereotype.Component;

/**
 * Traduce el modelo {@link Vehiculo} a/desde {@link VehiculoEntity}.
 */
@Component
class VehiculoMapper {

    VehiculoEntity aEntidad(Vehiculo vehiculo) {
        CaracteristicasVehiculoVO caracteristicas = vehiculo.getCaracteristicas();
        DocumentacionVehiculoVO documentacion = vehiculo.getDocumentacion();
        SeguroObligatorioVO seguro = documentacion.getSeguro();
        RevisionTecnicaVO revision = documentacion.getRevisionTecnica();
        CedulaVehiculoVO cedula = documentacion.getCedula();
        return new VehiculoEntity(
                vehiculo.getId().valor(),
                vehiculo.getVersion(),
                vehiculo.getConductorId().valor(),
                vehiculo.getPatente().getValor(),
                vehiculo.getTipo().name(),
                caracteristicas.getMarca(),
                caracteristicas.getLinea(),
                caracteristicas.getColor(),
                caracteristicas.getAnioModelo(),
                caracteristicas.getCapacidadCargaKg(),
                seguro.getAseguradora(),
                seguro.getNumeroPoliza(),
                seguro.getFechaVencimiento(),
                revision.getTipo().name(),
                revision.getFechaVencimiento(),
                cedula.getNumero(),
                cedula.conductorEsTitular());
    }

    Vehiculo aModelo(VehiculoEntity entidad) {
        DocumentacionVehiculoVO documentacion = DocumentacionVehiculoVO.of(
                SeguroObligatorioVO.of(entidad.getAseguradora(), entidad.getNumeroPolizaSeguro(),
                        entidad.getVencimientoSeguro()),
                RevisionTecnicaVO.of(TipoRevisionTecnica.valueOf(entidad.getTipoRevisionTecnica()),
                        entidad.getVencimientoRevisionTecnica()),
                CedulaVehiculoVO.of(entidad.getNumeroCedula(), entidad.isConductorEsTitular()));
        return Vehiculo.reconstituir(
                VehiculoId.of(entidad.getId()),
                entidad.getVersion(),
                ConductorId.of(entidad.getConductorId()),
                PatenteVO.of(entidad.getPatente()),
                TipoVehiculo.valueOf(entidad.getTipo()),
                CaracteristicasVehiculoVO.of(entidad.getMarca(), entidad.getLinea(), entidad.getColor(),
                        entidad.getAnioModelo(), entidad.getCapacidadCargaKg()),
                documentacion);
    }
}

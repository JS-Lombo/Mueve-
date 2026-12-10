package com.mueve.app.conductor.vehiculo.command.shared.domain.exception;

import com.mueve.app.conductor.shared.domain.vo.CategoriaLicencia;
import com.mueve.app.conductor.shared.domain.vo.TipoVehiculo;
import com.mueve.app.shared.domain.exception.ReglaDeNegocioException;

import java.util.Set;

/**
 * La licencia del conductor no le permite conducir el tipo de vehículo que intenta registrar.
 */
public class VehiculoNoCompatibleConLicenciaException extends ReglaDeNegocioException {

    public VehiculoNoCompatibleConLicenciaException(TipoVehiculo tipoVehiculo, Set<CategoriaLicencia> categorias) {
        super("Una licencia con categorías " + categorias + " no permite conducir un vehículo de tipo " + tipoVehiculo);
    }
}

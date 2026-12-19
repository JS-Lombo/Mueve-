package com.mueve.app.conductor.vehiculo.command.shared.domain.exception;

import com.mueve.app.conductor.shared.domain.errorcode.ConductorErrorCode;
import com.mueve.app.conductor.shared.domain.vo.ClaseLicencia;
import com.mueve.app.conductor.shared.domain.vo.TipoVehiculo;
import com.mueve.app.shared.domain.exception.DomainException;

import java.util.Set;

/**
 * La licencia del conductor no le permite conducir el tipo de vehículo que intenta registrar.
 */
public class VehiculoNoCompatibleConLicenciaException extends DomainException {

    public VehiculoNoCompatibleConLicenciaException(TipoVehiculo tipoVehiculo, Set<ClaseLicencia> clases) {
        super(ConductorErrorCode.VEHICULO_NO_COMPATIBLE_CON_LICENCIA, "Una licencia con clases " + clases + " no permite conducir un vehículo de tipo " + tipoVehiculo);
    }
}

package com.mueve.app.conductor.vehiculo.command.shared.domain;

/**
 * Documentos que un vehículo tiene que tener aprobados para hacer envíos.
 */
public enum TipoDocumentoVehiculo {
    SEGURO,
    /** VTV o RTO. */
    REVISION_TECNICA,
    CEDULA
}

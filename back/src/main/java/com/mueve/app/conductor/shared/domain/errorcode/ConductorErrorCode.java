package com.mueve.app.conductor.shared.domain.errorcode;

import com.mueve.app.shared.domain.errorcode.ErrorCode;

/**
 * Códigos de error del bounded context {@code conductor}: el conductor, su documentación y su vehículo.
 */
public enum ConductorErrorCode implements ErrorCode {

    // 409: choca con el estado actual
    TRANSICION_DE_ESTADO_DE_CONDUCTOR_INVALIDA(409, "El conductor no admite ese cambio de estado"),

    // 422: incumple una regla de negocio
    CONDUCTOR_CON_ANTECEDENTES(422, "El conductor registra antecedentes penales"),
    RENOVACION_DE_DOCUMENTO_INVALIDA(422, "El documento renovado debe vencer después del actual"),
    VEHICULO_NO_COMPATIBLE_CON_LICENCIA(422, "La licencia del conductor no permite conducir ese vehículo");

    private final int estadoHttp;
    private final String descripcion;

    ConductorErrorCode(int estadoHttp, String descripcion) {
        this.estadoHttp = estadoHttp;
        this.descripcion = descripcion;
    }

    @Override
    public int getEstadoHttp() {
        return estadoHttp;
    }

    @Override
    public String getDescripcion() {
        return descripcion;
    }
}

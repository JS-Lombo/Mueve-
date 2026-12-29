package com.mueve.app.conductor.shared.domain.errorcode;

import com.mueve.app.shared.domain.errorcode.ErrorCode;

/**
 * Códigos de error del bounded context {@code conductor}: el conductor, su documentación y su vehículo.
 */
public enum ConductorErrorCode implements ErrorCode {

    // 404: no existe
    CONDUCTOR_NO_ENCONTRADO(404, "No existe ese conductor"),
    CONDUCTOR_NO_REGISTRADO(404, "Presente primero su DNI para registrarse como conductor"),

    // 409: choca con el estado actual
    TRANSICION_DE_ESTADO_DE_CONDUCTOR_INVALIDA(409, "El conductor no admite ese cambio de estado"),
    DOCUMENTO_SIN_REVISION_PENDIENTE(409, "El documento ya no espera revisión"),
    DNI_DE_CONDUCTOR_YA_REGISTRADO(409, "Ya hay un conductor registrado con ese DNI"),
    LICENCIA_YA_REGISTRADA(409, "Ya hay un conductor registrado con esa licencia"),
    IDENTIDAD_YA_VERIFICADA(409, "La identidad del conductor ya fue verificada"),

    // 422: incumple una regla de negocio
    CONDUCTOR_CON_ANTECEDENTES(422, "El conductor registra antecedentes penales"),
    DOCUMENTO_VENCIDO(422, "El documento no está vigente"),
    DOCUMENTACION_NO_VERIFICADA(422, "Falta aprobar documentos del conductor"),
    REVISION_DE_DOCUMENTO_PROPIO(422, "Nadie puede revisar sus propios documentos"),
    RENOVACION_DE_DOCUMENTO_INVALIDA(422, "El documento renovado debe vencer después del actual"),
    VEHICULO_NO_COMPATIBLE_CON_LICENCIA(422, "La licencia del conductor no permite conducir ese vehículo"),

    // 503: falla un servicio externo
    ALMACEN_DE_ARCHIVOS_NO_DISPONIBLE(503, "No se pudieron guardar los archivos. Intente de nuevo");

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

package com.mueve.app.shared.domain.errorcode;

/**
 * Códigos de error generales, que no pertenecen a ningún bounded context: datos mal formados, seguridad
 * HTTP, rutas y errores inesperados.
 */
public enum ComunErrorCode implements ErrorCode {

    // 400: la solicitud o un dato no son válidos
    VALOR_INVALIDO(400, "Uno de los datos enviados no es válido"),
    SOLICITUD_INVALIDA(400, "La solicitud está mal formada o le faltan datos"),

    // 401 / 403: seguridad HTTP
    NO_AUTENTICADO(401, "Hace falta iniciar sesión para acceder a este recurso"),
    ACCESO_DENEGADO(403, "No tiene permiso para realizar esta acción"),

    // 404 / 405: rutas
    RUTA_NO_ENCONTRADA(404, "La ruta solicitada no existe"),
    METODO_NO_PERMITIDO(405, "El método HTTP no está permitido en esta ruta"),

    // 500: fallo inesperado
    ERROR_INTERNO(500, "Ocurrió un error inesperado");

    private final int estadoHttp;
    private final String descripcion;

    ComunErrorCode(int estadoHttp, String descripcion) {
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

package com.mueve.app.shared.domain.errorcode;

/**
 * Catálogo de códigos de error de Mueve. Cada excepción de la aplicación lleva uno: el nombre del código
 * es lo que el cliente recibe en la respuesta para reconocer el error, y {@link #getEstadoHttp()} el
 * estado HTTP con el que se responde.
 *
 * <p>El estado se guarda como número para que el dominio no dependa de Spring.
 */
public enum CodigoError {

    // 400: la solicitud o un dato no son válidos
    VALOR_INVALIDO(400, "Uno de los datos enviados no es válido"),
    SOLICITUD_INVALIDA(400, "La solicitud está mal formada o le faltan datos"),

    // 401: no se pudo comprobar la identidad
    TOKEN_GOOGLE_INVALIDO(401, "El token de Google no es válido o está vencido"),
    NO_AUTENTICADO(401, "Hace falta iniciar sesión para acceder a este recurso"),

    // 403: identificado, pero sin permiso
    ACCESO_DENEGADO(403, "No tiene permiso para realizar esta acción"),

    // 404: lo buscado no existe
    USUARIO_NO_ENCONTRADO(404, "El usuario no existe"),
    RUTA_NO_ENCONTRADA(404, "La ruta solicitada no existe"),

    // 405: método HTTP no permitido en la ruta
    METODO_NO_PERMITIDO(405, "El método HTTP no está permitido en esta ruta"),

    // 409: choca con el estado actual
    TRANSICION_DE_ESTADO_DE_USUARIO_SISTEMA_INVALIDA(409, "La cuenta no admite ese cambio de estado"),
    TRANSICION_DE_ESTADO_DE_CONDUCTOR_INVALIDA(409, "El conductor no admite ese cambio de estado"),
    CUENTA_GOOGLE_YA_REGISTRADA(409, "Esa cuenta de Google ya está registrada en Mueve"),
    CORREO_ELECTRONICO_YA_REGISTRADO(409, "El correo electrónico ya está registrado"),
    DOCUMENTO_IDENTIDAD_YA_REGISTRADO(409, "El documento de identidad ya está registrado"),

    // 422: la solicitud es válida pero incumple una regla de negocio
    ROL_SIN_PERMISOS(422, "Un rol debe conservar al menos un permiso"),
    USUARIO_SISTEMA_SIN_ROLES(422, "Una cuenta debe conservar al menos un rol"),
    CONDUCTOR_CON_ANTECEDENTES(422, "El conductor registra antecedentes penales"),
    RENOVACION_DE_DOCUMENTO_INVALIDA(422, "El documento renovado debe vencer después del actual"),
    VEHICULO_NO_COMPATIBLE_CON_LICENCIA(422, "La licencia del conductor no permite conducir ese vehículo"),
    CORREO_GOOGLE_NO_VERIFICADO(422, "La cuenta de Google no tiene el correo electrónico verificado"),
    EDAD_MINIMA_NO_CUMPLIDA(422, "La persona no tiene la edad mínima para registrarse"),

    // 500: fallo inesperado
    ERROR_INTERNO(500, "Ocurrió un error inesperado"),
    ROL_INICIAL_NO_CONFIGURADO(500, "No existe el rol que corresponde asignar al registrarse");

    private final int estadoHttp;
    private final String descripcion;

    CodigoError(int estadoHttp, String descripcion) {
        this.estadoHttp = estadoHttp;
        this.descripcion = descripcion;
    }

    public int getEstadoHttp() {
        return estadoHttp;
    }

    /** Descripción general del error; la excepción puede dar un detalle más concreto. */
    public String getDescripcion() {
        return descripcion;
    }
}

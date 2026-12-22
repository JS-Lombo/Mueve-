package com.mueve.app.autenticacion.shared.domain.errorcode;

import com.mueve.app.shared.domain.errorcode.ErrorCode;

/**
 * Códigos de error del bounded context {@code autenticacion}: la persona ({@code Usuario}), su registro y
 * el inicio de sesión con Google y la sesión.
 */
public enum AutenticacionErrorCode implements ErrorCode {

    // 401: no se pudo comprobar la identidad
    TOKEN_GOOGLE_INVALIDO(401, "El token de Google no es válido o está vencido"),
    TOKEN_DE_RENOVACION_INVALIDO(401, "La sesión venció o no es válida: hay que iniciar sesión de nuevo"),

    // 403: la persona está identificada pero no puede usar la aplicación
    CUENTA_SIN_ACCESO(403, "La cuenta no puede usar la aplicación: está desactivada o bloqueada"),

    // 404: lo buscado no existe
    CUENTA_GOOGLE_NO_REGISTRADA(404, "Esa cuenta de Google no está registrada en Mueve"),
    USUARIO_NO_ENCONTRADO(404, "El usuario no existe"),

    // 409: choca con lo ya registrado
    CUENTA_GOOGLE_YA_REGISTRADA(409, "Esa cuenta de Google ya está registrada en Mueve"),
    CORREO_ELECTRONICO_YA_REGISTRADO(409, "El correo electrónico ya está registrado"),
    DOCUMENTO_IDENTIDAD_YA_REGISTRADO(409, "El documento de identidad ya está registrado"),

    // 422: incumple una regla de negocio
    CORREO_GOOGLE_NO_VERIFICADO(422, "La cuenta de Google no tiene el correo electrónico verificado"),
    EDAD_MINIMA_NO_CUMPLIDA(422, "La persona no tiene la edad mínima para registrarse");

    private final int estadoHttp;
    private final String descripcion;

    AutenticacionErrorCode(int estadoHttp, String descripcion) {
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

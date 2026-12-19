package com.mueve.app.autorizacion.shared.domain.errorcode;

import com.mueve.app.shared.domain.errorcode.ErrorCode;

/**
 * Códigos de error del bounded context {@code autorizacion}: roles, permisos y cuentas
 * ({@code UsuarioSistema}).
 */
public enum AutorizacionErrorCode implements ErrorCode {

    // 409: choca con el estado actual
    TRANSICION_DE_ESTADO_DE_USUARIO_SISTEMA_INVALIDA(409, "La cuenta no admite ese cambio de estado"),

    // 422: incumple una regla de negocio
    ROL_SIN_PERMISOS(422, "Un rol debe conservar al menos un permiso"),
    USUARIO_SISTEMA_SIN_ROLES(422, "Una cuenta debe conservar al menos un rol"),

    // 500: falta configuración del servidor
    ROL_INICIAL_NO_CONFIGURADO(500, "No existe el rol que corresponde asignar al registrarse");

    private final int estadoHttp;
    private final String descripcion;

    AutorizacionErrorCode(int estadoHttp, String descripcion) {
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

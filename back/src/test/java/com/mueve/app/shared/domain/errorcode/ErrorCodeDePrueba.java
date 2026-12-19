package com.mueve.app.shared.domain.errorcode;

/**
 * Códigos de error que solo usan las pruebas del shared kernel, para no depender del enum de ningún
 * bounded context (lo que impide {@code ArquitecturaTest}).
 */
public enum ErrorCodeDePrueba implements ErrorCode {

    RECURSO_DE_PRUEBA_NO_ENCONTRADO(404, "El recurso de prueba no existe");

    private final int estadoHttp;
    private final String descripcion;

    ErrorCodeDePrueba(int estadoHttp, String descripcion) {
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

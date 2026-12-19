package com.mueve.app.shared.domain.errorcode;

/**
 * Contrato de un código de error. Cada bounded context declara los suyos en un enum propio
 * ({@code <Contexto>ErrorCode}, en su paquete {@code shared.domain.errorcode}) que implementa esta
 * interfaz; aquí solo quedan los generales ({@link ComunErrorCode}).
 *
 * <p>El nombre del valor del enum ({@link #name()}) es el código que recibe el cliente en la respuesta,
 * y {@link #getEstadoHttp()} el estado HTTP con el que se responde. El estado se guarda como número para
 * que el dominio no dependa de Spring. Los nombres no se repiten entre contextos (lo comprueba
 * {@code ErrorCodeTest}).
 */
public interface ErrorCode {

    /** Nombre del código, el que recibe el cliente (lo implementan los enums). */
    String name();

    int getEstadoHttp();

    /** Descripción general del error; la excepción puede dar un detalle más concreto. */
    String getDescripcion();
}

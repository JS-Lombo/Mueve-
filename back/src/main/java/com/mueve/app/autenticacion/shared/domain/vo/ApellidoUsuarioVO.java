package com.mueve.app.autenticacion.shared.domain.vo;

import lombok.EqualsAndHashCode;

/**
 * Apellido (o apellidos) de una persona usuaria.
 */
@EqualsAndHashCode
public final class ApellidoUsuarioVO {

    public static final int MIN = ReglasDeNombrePersona.MIN;
    public static final int MAX = ReglasDeNombrePersona.MAX;

    private final String valor;

    private ApellidoUsuarioVO(String raw) {
        this.valor = ReglasDeNombrePersona.validar("apellido", raw);
    }

    public static ApellidoUsuarioVO of(String raw) {
        return new ApellidoUsuarioVO(raw);
    }

    public String getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return valor;
    }
}

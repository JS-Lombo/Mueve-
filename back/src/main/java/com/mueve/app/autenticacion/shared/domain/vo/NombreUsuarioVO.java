package com.mueve.app.autenticacion.shared.domain.vo;

import lombok.EqualsAndHashCode;

/**
 * Nombre (o nombres) de una persona usuaria. Value Object de dominio puro: no conoce JPA ni Spring.
 * La conversión a columna la hace el adaptador de persistencia (mapper), no el modelo.
 */
@EqualsAndHashCode
public final class NombreUsuarioVO {

    public static final int MIN = ReglasDeNombrePersona.MIN;
    public static final int MAX = ReglasDeNombrePersona.MAX;

    private final String valor;

    private NombreUsuarioVO(String raw) {
        this.valor = ReglasDeNombrePersona.validar("nombre", raw);
    }

    public static NombreUsuarioVO of(String raw) {
        return new NombreUsuarioVO(raw);
    }

    public String getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return valor;
    }
}

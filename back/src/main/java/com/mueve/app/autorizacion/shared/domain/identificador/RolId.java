package com.mueve.app.autorizacion.shared.domain.identificador;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;

import java.util.UUID;

/**
 * Identidad de un rol. Vive en el kernel del bounded context porque las cuentas
 * ({@code UsuarioSistema}) referencian sus roles solo por identidad.
 */
public record RolId(UUID valor) {

    public RolId {
        if (valor == null) {
            throw new ValorInvalidoException("rolId", "es obligatorio");
        }
    }

    public static RolId nuevo() {
        return new RolId(UUID.randomUUID());
    }

    public static RolId of(UUID valor) {
        return new RolId(valor);
    }

    @Override
    public String toString() {
        return valor.toString();
    }
}

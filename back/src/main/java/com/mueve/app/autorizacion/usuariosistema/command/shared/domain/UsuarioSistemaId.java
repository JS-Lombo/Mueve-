package com.mueve.app.autorizacion.usuariosistema.command.shared.domain;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;

import java.util.UUID;

/**
 * Identidad de la cuenta de un usuario dentro de la aplicación.
 */
public record UsuarioSistemaId(UUID valor) {

    public UsuarioSistemaId {
        if (valor == null) {
            throw new ValorInvalidoException("usuarioSistemaId", "es obligatorio");
        }
    }

    public static UsuarioSistemaId nuevo() {
        return new UsuarioSistemaId(UUID.randomUUID());
    }

    public static UsuarioSistemaId of(UUID valor) {
        return new UsuarioSistemaId(valor);
    }

    @Override
    public String toString() {
        return valor.toString();
    }
}

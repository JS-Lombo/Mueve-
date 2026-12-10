package com.mueve.app.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;

/**
 * Utilidades de normalización y validación reutilizables por los Value Objects de todos los bounded contexts.
 */
public final class Valores {

    private Valores() {
    }

    /**
     * Normaliza un texto obligatorio (recorta y colapsa espacios) y valida su longitud.
     */
    public static String texto(String campo, String raw, int min, int max) {
        if (raw == null || raw.isBlank()) {
            throw new ValorInvalidoException(campo, "es obligatorio");
        }
        String valor = normalizar(raw);
        if (valor.length() < min || valor.length() > max) {
            throw new ValorInvalidoException(campo, "debe tener entre " + min + " y " + max + " caracteres");
        }
        return valor;
    }

    /**
     * Normaliza un texto opcional; devuelve {@code null} si viene vacío.
     */
    public static String textoOpcional(String campo, String raw, int max) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String valor = normalizar(raw);
        if (valor.length() > max) {
            throw new ValorInvalidoException(campo, "no puede superar " + max + " caracteres");
        }
        return valor;
    }

    /**
     * Exige que un valor obligatorio no sea {@code null}.
     */
    public static <T> T requerido(String campo, T valor) {
        if (valor == null) {
            throw new ValorInvalidoException(campo, "es obligatorio");
        }
        return valor;
    }

    private static String normalizar(String raw) {
        return raw.trim().replaceAll("\\s+", " ");
    }
}

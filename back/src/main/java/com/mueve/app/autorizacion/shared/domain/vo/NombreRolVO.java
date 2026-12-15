package com.mueve.app.autorizacion.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import lombok.EqualsAndHashCode;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Nombre único de un rol, normalizado como código: mayúsculas, sin tildes y con guion bajo entre
 * palabras ({@code " conductor  líder "} → {@code CONDUCTOR_LIDER}).
 */
@EqualsAndHashCode
public final class NombreRolVO {

    public static final int MIN = 3;
    public static final int MAX = 50;

    private static final String CAMPO = "nombreRol";
    private static final Pattern FORMATO = Pattern.compile("^[A-Z][A-Z0-9_]*$");

    private final String valor;

    private NombreRolVO(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new ValorInvalidoException(CAMPO, "es obligatorio");
        }
        String v = Normalizer.normalize(raw.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceAll("[\\s\\-]+", "_")
                .toUpperCase(Locale.ROOT);
        if (v.length() < MIN || v.length() > MAX) {
            throw new ValorInvalidoException(CAMPO, "debe tener entre " + MIN + " y " + MAX + " caracteres");
        }
        if (!FORMATO.matcher(v).matches()) {
            throw new ValorInvalidoException(CAMPO, "solo admite letras, números y guion bajo, y debe empezar por una letra");
        }
        this.valor = v;
    }

    public static NombreRolVO of(String raw) {
        return new NombreRolVO(raw);
    }

    public String getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return valor;
    }
}

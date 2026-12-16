package com.mueve.app.conductor.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import lombok.EqualsAndHashCode;

import java.util.regex.Pattern;

/**
 * Documento Nacional de Identidad argentino: 7 u 8 dígitos, sin puntos ni espacios
 * ({@code "12.345.678"} → {@code 12345678}).
 */
@EqualsAndHashCode
public final class DniVO {

    private static final String CAMPO = "dni";
    private static final Pattern FORMATO = Pattern.compile("^[1-9][0-9]{6,7}$");

    private final String valor;

    private DniVO(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new ValorInvalidoException(CAMPO, "es obligatorio");
        }
        String v = raw.replaceAll("[\\s.]", "").replaceFirst("^0+", "");
        if (!FORMATO.matcher(v).matches()) {
            throw new ValorInvalidoException(CAMPO, "debe tener 7 u 8 dígitos");
        }
        this.valor = v;
    }

    public static DniVO of(String raw) {
        return new DniVO(raw);
    }

    /** El número completado con ceros a la izquierda hasta 8 dígitos, como aparece dentro del CUIL. */
    public String conOchoDigitos() {
        return String.format("%8s", valor).replace(' ', '0');
    }

    public String getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return valor;
    }
}

package com.mueve.app.conductor.shared.domain.vo;

import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import lombok.EqualsAndHashCode;

import java.util.Set;
import java.util.regex.Pattern;

/**
 * Código Único de Identificación Laboral (CUIL) de una persona: 11 dígitos con la forma
 * {@code XX-DNI-D}, donde {@code XX} es 20, 23, 24 o 27, el centro es el DNI con 8 dígitos y
 * {@code D} el dígito verificador (módulo 11). Se guarda sin guiones.
 */
@EqualsAndHashCode
public final class CuilVO {

    private static final String CAMPO = "cuil";
    private static final Pattern FORMATO = Pattern.compile("^[0-9]{11}$");
    private static final Set<String> PREFIJOS_DE_PERSONA = Set.of("20", "23", "24", "27");
    private static final int[] PESOS = {5, 4, 3, 2, 7, 6, 5, 4, 3, 2};

    private final String valor;

    private CuilVO(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new ValorInvalidoException(CAMPO, "es obligatorio");
        }
        String v = raw.replaceAll("[\\s.\\-]", "");
        if (!FORMATO.matcher(v).matches()) {
            throw new ValorInvalidoException(CAMPO, "debe tener 11 dígitos (XX-XXXXXXXX-X)");
        }
        if (!PREFIJOS_DE_PERSONA.contains(v.substring(0, 2))) {
            throw new ValorInvalidoException(CAMPO, "debe empezar por 20, 23, 24 o 27");
        }
        if (digitoVerificador(v) != Character.getNumericValue(v.charAt(10))) {
            throw new ValorInvalidoException(CAMPO, "el dígito verificador no es válido");
        }
        this.valor = v;
    }

    public static CuilVO of(String raw) {
        return new CuilVO(raw);
    }

    private static int digitoVerificador(String cuil) {
        int suma = 0;
        for (int i = 0; i < PESOS.length; i++) {
            suma += Character.getNumericValue(cuil.charAt(i)) * PESOS[i];
        }
        int resto = 11 - suma % 11;
        return resto == 11 ? 0 : resto;
    }

    /** Si el DNI que contiene el CUIL es el indicado. */
    public boolean correspondeA(DniVO dni) {
        return valor.substring(2, 10).equals(dni.conOchoDigitos());
    }

    /** Con guiones, como se imprime: {@code 20-12345678-6}. */
    public String formateado() {
        return valor.substring(0, 2) + "-" + valor.substring(2, 10) + "-" + valor.substring(10);
    }

    public String getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return formateado();
    }
}

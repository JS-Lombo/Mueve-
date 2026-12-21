package com.mueve.app.autenticacion.shared.domain.vo;

import java.util.regex.Pattern;

/**
 * Tipos de documento de identidad aceptados en Argentina, cada uno con su formato (ya normalizado: sin
 * espacios, puntos ni guiones y en mayúsculas).
 */
public enum TipoDocumento {

    /** Documento Nacional de Identidad: argentinos y extranjeros con residencia. 7 u 8 dígitos. */
    DNI("^[1-9][0-9]{6,7}$", "debe tener 7 u 8 dígitos"),

    /** Pasaporte: extranjeros sin DNI. Entre 6 y 20 letras o dígitos. */
    PASAPORTE("^[A-Z0-9]{6,20}$", "debe tener entre 6 y 20 letras o dígitos");

    private final Pattern formato;
    private final String reglaDeFormato;

    TipoDocumento(String formato, String reglaDeFormato) {
        this.formato = Pattern.compile(formato);
        this.reglaDeFormato = reglaDeFormato;
    }

    boolean admite(String numeroNormalizado) {
        return formato.matcher(numeroNormalizado).matches();
    }

    /** Explicación del formato para el mensaje de error. */
    String getReglaDeFormato() {
        return reglaDeFormato;
    }
}

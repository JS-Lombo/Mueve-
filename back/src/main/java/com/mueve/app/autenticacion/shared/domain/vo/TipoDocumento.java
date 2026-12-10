package com.mueve.app.autenticacion.shared.domain.vo;

/**
 * Tipos de documento de identidad aceptados.
 */
public enum TipoDocumento {

    CEDULA_CIUDADANIA(true),
    CEDULA_EXTRANJERIA(false),
    TARJETA_IDENTIDAD(true),
    PASAPORTE(false);

    private final boolean soloNumerico;

    TipoDocumento(boolean soloNumerico) {
        this.soloNumerico = soloNumerico;
    }

    public boolean esSoloNumerico() {
        return soloNumerico;
    }
}

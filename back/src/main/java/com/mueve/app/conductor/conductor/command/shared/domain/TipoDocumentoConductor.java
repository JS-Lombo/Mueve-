package com.mueve.app.conductor.conductor.command.shared.domain;

/**
 * Documentos que un conductor tiene que tener aprobados para hacer envíos.
 */
public enum TipoDocumentoConductor {
    /** DNI y CUIL. */
    IDENTIDAD("el DNI"),
    LICENCIA("la licencia de conducir"),
    ANTECEDENTES("el certificado de antecedentes penales");

    private final String nombre;

    TipoDocumentoConductor(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }
}

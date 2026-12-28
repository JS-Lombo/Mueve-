package com.mueve.app.conductor.shared.domain.revision;

/**
 * Por qué se rechaza un documento.
 *
 * <p>Las causas <b>graves</b> ponen en duda a la persona y no solo al papel: mientras no se apruebe una nueva
 * presentación, dejan sin efecto al documento aprobado antes.
 */
public enum CausaDeRechazo {

    ILEGIBLE(false),
    DATOS_NO_COINCIDEN(false),
    VENCIDO(false),
    NO_AUTENTICO(true),
    REGISTRA_ANTECEDENTES(true),
    /** Exige explicar el motivo en el detalle. */
    OTRA(false);

    private final boolean grave;

    CausaDeRechazo(boolean grave) {
        this.grave = grave;
    }

    public boolean esGrave() {
        return grave;
    }
}

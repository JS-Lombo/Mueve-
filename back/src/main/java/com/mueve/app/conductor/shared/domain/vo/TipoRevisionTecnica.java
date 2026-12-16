package com.mueve.app.conductor.shared.domain.vo;

/**
 * Inspección técnica obligatoria del vehículo según su jurisdicción y uso.
 */
public enum TipoRevisionTecnica {
    /** Verificación Técnica Vehicular, a cargo de cada provincia. */
    VTV,
    /** Revisión Técnica Obligatoria, para vehículos de transporte de carga de jurisdicción nacional. */
    RTO
}

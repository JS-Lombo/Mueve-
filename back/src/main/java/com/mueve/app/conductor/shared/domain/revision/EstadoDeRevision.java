package com.mueve.app.conductor.shared.domain.revision;

/**
 * En qué quedó la revisión de un documento presentado.
 */
public enum EstadoDeRevision {
    /** Todavía nadie comprobó que sea real. */
    PENDIENTE,
    /** El revisor comprobó que es real y que sus datos coinciden. */
    APROBADO,
    /** El revisor lo rechazó, con un motivo. */
    RECHAZADO
}

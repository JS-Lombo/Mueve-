package com.mueve.app.conductor.shared.domain.revision;

/**
 * En qué quedó la revisión de un documento presentado.
 */
public enum EstadoDeRevision {
    /** Todavía nadie comprobó que sea real. */
    PENDIENTE,
    /** Un revisor comprobó que es real y que sus datos coinciden. */
    APROBADO,
    /** Un revisor lo rechazó, con un motivo. */
    RECHAZADO
}

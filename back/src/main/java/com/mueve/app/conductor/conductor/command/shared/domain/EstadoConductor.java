package com.mueve.app.conductor.conductor.command.shared.domain;

/**
 * Estado del conductor dentro de la operación de envíos.
 *
 * <pre>
 *   PENDIENTE_VERIFICACION ──aprobar──► HABILITADO ──suspender(motivo)──► SUSPENDIDO ──rehabilitar──► HABILITADO
 * </pre>
 */
public enum EstadoConductor {

    /** Registró sus datos; falta verificar licencia y documentos. */
    PENDIENTE_VERIFICACION,
    /** Verificado: puede tomar envíos si su licencia está vigente. */
    HABILITADO,
    /** Retirado temporalmente de la operación por un motivo. */
    SUSPENDIDO
}

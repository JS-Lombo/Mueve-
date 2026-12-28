package com.mueve.app.conductor.conductor.command.shared.domain;

/**
 * Estado del conductor dentro de la operación de envíos.
 *
 * <pre>
 *   PENDIENTE_VERIFICACION ──habilitar──► HABILITADO ──suspender(motivo)──► SUSPENDIDO ──rehabilitar──► HABILITADO
 * </pre>
 */
public enum EstadoConductor {

    /** Registró sus datos; faltan aprobar sus documentos. */
    PENDIENTE_VERIFICACION,
    /** Verificado: puede tomar envíos si sus documentos siguen vigentes. */
    HABILITADO,
    /** Retirado temporalmente de la operación por un motivo. */
    SUSPENDIDO
}

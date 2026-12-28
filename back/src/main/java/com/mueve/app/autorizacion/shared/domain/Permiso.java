package com.mueve.app.autorizacion.shared.domain;

/**
 * Catálogo de permisos de Mueve. Es fijo en el código porque cada permiso solo tiene efecto si algún
 * caso de uso o endpoint lo comprueba; los roles que los agrupan sí se crean y modifican en ejecución.
 *
 * <p>Agregar un permiso es un cambio de código (y su verificación donde corresponda), no de datos.
 */
public enum Permiso {

    USUARIO_CONSULTAR("Consultar los datos de las personas usuarias"),
    USUARIO_DESACTIVAR("Desactivar y reactivar cuentas"),
    USUARIO_BLOQUEAR("Bloquear y desbloquear cuentas"),
    ROL_GESTIONAR("Crear roles y agregarles o quitarles permisos"),
    ROL_ASIGNAR("Asignar y retirar roles a las cuentas"),
    CONDUCTOR_PRESENTAR_DOCUMENTOS("Presentar su propia documentación de conductor"),
    CONDUCTOR_REVISAR_DOCUMENTOS("Aprobar y rechazar los documentos de los conductores"),
    CONDUCTOR_HABILITAR("Habilitar y suspender conductores"),
    ENVIO_CREAR("Solicitar envíos"),
    ENVIO_CONSULTAR("Consultar envíos"),
    ENVIO_ASIGNAR_CONDUCTOR("Asignar un conductor a un envío"),
    ENVIO_ACTUALIZAR_ESTADO("Cambiar el estado de un envío"),
    PAGO_CONSULTAR("Consultar pagos"),
    PAGO_REEMBOLSAR("Reembolsar pagos");

    private final String descripcion;

    Permiso(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}

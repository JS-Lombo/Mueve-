package com.mueve.app.shared.domain.acceso;

/**
 * Con qué perfil se registra una persona, según la app desde la que lo hace. Lo decide el servidor (el
 * endpoint de registro de cada app), nunca un dato que envía la app.
 *
 * <p>Vive en el shared kernel porque lo comparten {@code autenticacion} (quien registra a la persona) y
 * {@code autorizacion} (quien le asigna el rol con el mismo nombre).
 */
public enum PerfilDeAcceso {
    /** App de clientes: solicita envíos. */
    CLIENTE,
    /** App de conductores: realiza envíos. */
    CONDUCTOR;

    /** Nombre del rol que se asigna a quien se registra con este perfil. */
    public String nombreDeRol() {
        return name();
    }
}

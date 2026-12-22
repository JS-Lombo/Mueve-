package com.mueve.app.autenticacion.sesion.command.shared.infrastructure.configuracion;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * Configuración de las sesiones ({@code mueve.seguridad.sesion.*}).
 *
 * @param duracion cuánto vale una sesión sin renovarse (por defecto 30 días)
 */
@ConfigurationProperties("mueve.seguridad.sesion")
public record PropiedadesSesion(Duration duracion) {

    static final Duration DURACION_POR_DEFECTO = Duration.ofDays(30);

    public PropiedadesSesion {
        duracion = duracion == null ? DURACION_POR_DEFECTO : duracion;
    }
}

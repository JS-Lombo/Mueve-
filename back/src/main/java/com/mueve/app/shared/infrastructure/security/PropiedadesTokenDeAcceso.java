package com.mueve.app.shared.infrastructure.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * Configuración del token de acceso propio de Mueve ({@code mueve.seguridad.token-de-acceso.*}): un JWT
 * firmado con RS256 que las apps envían en cada request como {@code Authorization: Bearer ...}.
 *
 * @param emisor       claim {@code iss}: quién emite el token
 * @param audiencia    claim {@code aud}: para quién es válido (la API de Mueve)
 * @param duracion     cuánto vive un token de acceso; corto, porque no se puede revocar
 * @param idClave      {@code kid} de la clave de firma, para poder rotarla sin cortar sesiones
 * @param clavePrivada clave privada RSA en PEM (PKCS#8). Vacía en desarrollo: se genera una al arrancar
 * @param clavePublica clave pública RSA en PEM (X.509) que corresponde a la privada
 */
@ConfigurationProperties("mueve.seguridad.token-de-acceso")
public record PropiedadesTokenDeAcceso(String emisor, String audiencia, Duration duracion, String idClave,
                                       String clavePrivada, String clavePublica) {

    static final String EMISOR_POR_DEFECTO = "mueve";
    static final String AUDIENCIA_POR_DEFECTO = "mueve-api";
    static final Duration DURACION_POR_DEFECTO = Duration.ofMinutes(15);
    static final String ID_CLAVE_POR_DEFECTO = "mueve-1";

    public PropiedadesTokenDeAcceso {
        emisor = vacio(emisor) ? EMISOR_POR_DEFECTO : emisor.trim();
        audiencia = vacio(audiencia) ? AUDIENCIA_POR_DEFECTO : audiencia.trim();
        duracion = duracion == null ? DURACION_POR_DEFECTO : duracion;
        if (duracion.isNegative() || duracion.isZero()) {
            throw new IllegalArgumentException("mueve.seguridad.token-de-acceso.duracion debe ser positiva");
        }
        idClave = vacio(idClave) ? ID_CLAVE_POR_DEFECTO : idClave.trim();
        clavePrivada = vacio(clavePrivada) ? null : clavePrivada;
        clavePublica = vacio(clavePublica) ? null : clavePublica;
        if ((clavePrivada == null) != (clavePublica == null)) {
            throw new IllegalArgumentException(
                    "mueve.seguridad.token-de-acceso: configura la clave privada y la pública juntas, o ninguna");
        }
    }

    /** Si no hay claves configuradas, la aplicación genera un par al arrancar (solo para desarrollo). */
    public boolean tieneClavesConfiguradas() {
        return clavePrivada != null;
    }

    private static boolean vacio(String valor) {
        return valor == null || valor.isBlank();
    }
}

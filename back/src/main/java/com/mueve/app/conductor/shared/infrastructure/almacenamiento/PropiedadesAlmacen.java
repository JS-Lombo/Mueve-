package com.mueve.app.conductor.shared.infrastructure.almacenamiento;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.net.URI;

/**
 * Almacenamiento de objetos compatible con S3 ({@code mueve.almacen.*}).
 *
 * @param endpoint      dirección del servicio; vacía para usar AWS S3
 * @param region        región del bucket
 * @param bucket        bucket privado, sin acceso público
 * @param claveDeAcceso vacía para tomar las credenciales del entorno (rol IAM, variables de AWS…)
 * @param claveSecreta  va junto con la clave de acceso
 */
@ConfigurationProperties("mueve.almacen")
public record PropiedadesAlmacen(URI endpoint, String region, String bucket, String claveDeAcceso, String claveSecreta) {

    public PropiedadesAlmacen {
        if (vacio(region) || vacio(bucket)) {
            throw new IllegalArgumentException("mueve.almacen: configura la región y el bucket");
        }
        if (vacio(claveDeAcceso) != vacio(claveSecreta)) {
            throw new IllegalArgumentException("mueve.almacen: configura la clave de acceso y la secreta juntas, o ninguna");
        }
    }

    boolean tieneEndpoint() {
        return endpoint != null && !vacio(endpoint.toString());
    }

    boolean tieneCredenciales() {
        return !vacio(claveDeAcceso);
    }

    private static boolean vacio(String valor) {
        return valor == null || valor.isBlank();
    }

    /** Sin la clave secreta, para que no llegue al log. */
    @Override
    public String toString() {
        return "PropiedadesAlmacen[endpoint=" + endpoint + ", region=" + region + ", bucket=" + bucket + "]";
    }
}

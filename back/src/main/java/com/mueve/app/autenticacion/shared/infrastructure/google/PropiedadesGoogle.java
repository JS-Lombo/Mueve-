package com.mueve.app.autenticacion.shared.infrastructure.google;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Configuración del inicio de sesión con Google ({@code mueve.autenticacion.google.*}).
 *
 * @param clientIds IDs de cliente OAuth de las apps de Mueve (Android, iOS…): solo se aceptan tokens emitidos
 *                  para alguno de ellos
 * @param jwkSetUri dónde publica Google sus claves públicas
 */
@ConfigurationProperties("mueve.autenticacion.google")
public record PropiedadesGoogle(List<String> clientIds, String jwkSetUri) {

    static final String JWK_SET_URI_DE_GOOGLE = "https://www.googleapis.com/oauth2/v3/certs";

    public PropiedadesGoogle {
        clientIds = clientIds == null ? List.of()
                : clientIds.stream().filter(id -> id != null && !id.isBlank()).map(String::trim).toList();
        jwkSetUri = jwkSetUri == null || jwkSetUri.isBlank() ? JWK_SET_URI_DE_GOOGLE : jwkSetUri;
    }
}

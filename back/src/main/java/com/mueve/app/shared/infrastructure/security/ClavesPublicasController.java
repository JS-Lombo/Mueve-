package com.mueve.app.shared.infrastructure.security;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Publica la clave pública con la que se verifican los tokens de acceso (formato JWKS, RFC 7517), para que
 * otros servicios puedan validarlos sin conocer la privada. Es pública: no expone nada secreto.
 */
@RestController
public class ClavesPublicasController {

    public static final String RUTA = "/.well-known/jwks.json";

    private final Map<String, Object> clavesPublicas;

    public ClavesPublicasController(RSAKey claveDeFirma) {
        this.clavesPublicas = new JWKSet(claveDeFirma.toPublicJWK()).toJSONObject();
    }

    @GetMapping(RUTA)
    public Map<String, Object> clavesPublicas() {
        return clavesPublicas;
    }
}

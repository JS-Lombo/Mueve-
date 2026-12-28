package com.mueve.app.shared.infrastructure.security;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** Fabrica tokens con apariencia válida pero firmados con una clave que Mueve no conoce. */
class EmisorDeTokenDeAccesoParaPruebas {

    String tokenFirmadoConOtraClave() {
        RSAKey otraClave = ConfiguracionDeTokenDeAcceso.claveGenerada("mueve-1");
        JwtClaimsSet datos = JwtClaimsSet.builder()
                .issuer("mueve").audience(List.of("mueve-api")).subject("intruso")
                .issuedAt(Instant.now()).expiresAt(Instant.now().plus(10, ChronoUnit.MINUTES)).build();
        return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(otraClave)))
                .encode(JwtEncoderParameters.from(JwsHeader.with(SignatureAlgorithm.RS256).keyId("mueve-1").build(), datos))
                .getTokenValue();
    }
}

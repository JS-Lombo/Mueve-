package com.mueve.app.shared.infrastructure.security;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Collection;

/**
 * Claves y codificadores del token de acceso de Mueve (JWT RS256).
 *
 * <p>El backend firma con la clave privada y verifica con la pública, que se publica en
 * {@code /.well-known/jwks.json} para que cualquier otro servicio pueda verificar sin poder emitir.
 *
 * <p>El {@link JwtDecoder} de este archivo es el que usa la cadena de seguridad en cada request: solo acepta
 * tokens firmados con nuestra clave, de nuestro emisor, para nuestra audiencia y vigentes. Los ID tokens de
 * Google tienen su propio decodificador privado y nunca sirven como credencial de la API.
 */
@Configuration
public class ConfiguracionDeTokenDeAcceso {

    private static final Logger log = LoggerFactory.getLogger(ConfiguracionDeTokenDeAcceso.class);
    private static final int BITS_DE_CLAVE_GENERADA = 2048;

    @Bean
    public RSAKey claveDeFirma(PropiedadesTokenDeAcceso propiedades) {
        if (propiedades.tieneClavesConfiguradas()) {
            return claveDesdePem(propiedades.idClave(), propiedades.clavePrivada(), propiedades.clavePublica());
        }
        log.warn("No hay claves del token de acceso configuradas (mueve.seguridad.token-de-acceso.clave-privada y "
                + "clave-publica): se generó un par temporal. Los tokens dejan de valer al reiniciar; "
                + "configúralas en cualquier entorno que no sea de desarrollo");
        return claveGenerada(propiedades.idClave());
    }

    @Bean
    public JwtEncoder codificadorDeTokensDeAcceso(RSAKey claveDeFirma) {
        return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(claveDeFirma)));
    }

    @Bean
    public JwtDecoder decodificadorDeTokensDeAcceso(RSAKey claveDeFirma, PropiedadesTokenDeAcceso propiedades) {
        return decodificadorPara(claveDeFirma, propiedades);
    }

    static JwtDecoder decodificadorPara(RSAKey claveDeFirma, PropiedadesTokenDeAcceso propiedades) {
        NimbusJwtDecoder decodificador;
        try {
            decodificador = NimbusJwtDecoder.withPublicKey(claveDeFirma.toRSAPublicKey())
                    .signatureAlgorithm(SignatureAlgorithm.RS256)
                    .build();
        } catch (JOSEException claveInvalida) {
            throw new IllegalStateException("La clave pública del token de acceso no es válida", claveInvalida);
        }
        decodificador.setJwtValidator(validadorPara(propiedades));
        return decodificador;
    }

    /** Vigencia, emisor y audiencia (además de la firma, que comprueba el decodificador). */
    static OAuth2TokenValidator<Jwt> validadorPara(PropiedadesTokenDeAcceso propiedades) {
        return new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(propiedades.emisor()),
                new JwtClaimValidator<Collection<String>>(JwtClaimNames.AUD,
                        audiencia -> audiencia != null && audiencia.contains(propiedades.audiencia())));
    }

    static RSAKey claveDesdePem(String idClave, String clavePrivadaPem, String clavePublicaPem) {
        try {
            RSAPrivateKey clavePrivada = RsaKeyConverters.pkcs8().convert(flujo(clavePrivadaPem));
            RSAPublicKey clavePublica = RsaKeyConverters.x509().convert(flujo(clavePublicaPem));
            return new RSAKey.Builder(clavePublica).privateKey(clavePrivada)
                    .keyID(idClave).keyUse(KeyUse.SIGNATURE).algorithm(JWSAlgorithm.RS256).build();
        } catch (RuntimeException pemInvalido) {
            throw new IllegalStateException("Las claves PEM del token de acceso no son válidas", pemInvalido);
        }
    }

    static RSAKey claveGenerada(String idClave) {
        try {
            return new RSAKeyGenerator(BITS_DE_CLAVE_GENERADA)
                    .keyID(idClave).keyUse(KeyUse.SIGNATURE).algorithm(JWSAlgorithm.RS256).generate();
        } catch (JOSEException sinGenerador) {
            throw new IllegalStateException("No se pudo generar la clave del token de acceso", sinGenerador);
        }
    }

    private static ByteArrayInputStream flujo(String pem) {
        return new ByteArrayInputStream(pem.replace("\\n", "\n").getBytes(StandardCharsets.US_ASCII));
    }
}

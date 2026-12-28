package com.mueve.app.shared.infrastructure.security;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.time.Instant;
import java.util.Base64;
import java.util.List;

import static java.time.temporal.ChronoUnit.MINUTES;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConfiguracionDeTokenDeAccesoTest {

    private static final PropiedadesTokenDeAcceso PROPIEDADES =
            new PropiedadesTokenDeAcceso(null, null, null, null, null, null);
    private static final RSAKey CLAVE = ConfiguracionDeTokenDeAcceso.claveGenerada("clave-de-prueba");
    private static final JwtDecoder DECODIFICADOR = ConfiguracionDeTokenDeAcceso.decodificadorPara(CLAVE, PROPIEDADES);

    private static String token(RSAKey clave, String emisor, String audiencia, Instant venceEn) {
        JwtClaimsSet datos = JwtClaimsSet.builder()
                .issuer(emisor).audience(List.of(audiencia)).subject("persona")
                .issuedAt(venceEn.minus(15, MINUTES)).expiresAt(venceEn).build();
        JwsHeader cabecera = JwsHeader.with(SignatureAlgorithm.RS256).keyId(clave.getKeyID()).build();
        return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(clave)))
                .encode(JwtEncoderParameters.from(cabecera, datos)).getTokenValue();
    }

    private static String pem(String tipo, byte[] contenido) {
        return "-----BEGIN " + tipo + "-----\n" + Base64.getMimeEncoder().encodeToString(contenido)
                + "\n-----END " + tipo + "-----\n";
    }

    @Test
    void aceptaUnTokenPropioVigente() {
        Jwt jwt = DECODIFICADOR.decode(token(CLAVE, "mueve", "mueve-api", Instant.now().plus(10, MINUTES)));

        assertThat(jwt.getSubject()).isEqualTo("persona");
    }

    @Test
    void rechazaTokensDeOtroEmisorOtraAudienciaVencidosOFirmadosConOtraClave() {
        Instant vigente = Instant.now().plus(10, MINUTES);
        RSAKey otraClave = ConfiguracionDeTokenDeAcceso.claveGenerada("clave-de-prueba");

        assertThatThrownBy(() -> DECODIFICADOR.decode(token(CLAVE, "otro", "mueve-api", vigente)))
                .isInstanceOf(JwtException.class);
        assertThatThrownBy(() -> DECODIFICADOR.decode(token(CLAVE, "mueve", "otra-api", vigente)))
                .isInstanceOf(JwtException.class);
        assertThatThrownBy(() -> DECODIFICADOR.decode(token(CLAVE, "mueve", "mueve-api", Instant.now().minus(5, MINUTES))))
                .isInstanceOf(JwtException.class);
        assertThatThrownBy(() -> DECODIFICADOR.decode(token(otraClave, "mueve", "mueve-api", vigente)))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void leeLasClavesDesdePem() throws Exception {
        KeyPairGenerator generador = KeyPairGenerator.getInstance("RSA");
        generador.initialize(2048);
        KeyPair par = generador.generateKeyPair();

        RSAKey clave = ConfiguracionDeTokenDeAcceso.claveDesdePem("mueve-2",
                pem("PRIVATE KEY", par.getPrivate().getEncoded()), pem("PUBLIC KEY", par.getPublic().getEncoded()));

        assertThat(clave.getKeyID()).isEqualTo("mueve-2");
        assertThat(clave.isPrivate()).isTrue();
        assertThat(clave.toRSAPublicKey()).isEqualTo(par.getPublic());
        JwtDecoder decodificador = ConfiguracionDeTokenDeAcceso.decodificadorPara(clave, PROPIEDADES);
        assertThat(decodificador.decode(token(clave, "mueve", "mueve-api", Instant.now().plus(1, MINUTES))))
                .isNotNull();
    }

    @Test
    void aceptaPemConSaltosDeLineaEscapadosComoEnUnaVariableDeEntorno() throws Exception {
        KeyPairGenerator generador = KeyPairGenerator.getInstance("RSA");
        generador.initialize(2048);
        KeyPair par = generador.generateKeyPair();

        RSAKey clave = ConfiguracionDeTokenDeAcceso.claveDesdePem("mueve-1",
                pem("PRIVATE KEY", par.getPrivate().getEncoded()).replace("\n", "\\n"),
                pem("PUBLIC KEY", par.getPublic().getEncoded()).replace("\n", "\\n"));

        assertThat(clave.toRSAPublicKey()).isEqualTo(par.getPublic());
    }

    @Test
    void fallaConUnPemInvalido() {
        assertThatThrownBy(() -> ConfiguracionDeTokenDeAcceso.claveDesdePem("mueve-1", "no es pem", "tampoco"))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void laClavePublicadaNoIncluyeLaParteSecreta() {
        ClavesPublicasController controlador = new ClavesPublicasController(CLAVE);

        @SuppressWarnings("unchecked")
        List<java.util.Map<String, Object>> claves =
                (List<java.util.Map<String, Object>>) controlador.clavesPublicas().get("keys");
        assertThat(claves).singleElement().satisfies(clave -> {
            assertThat(clave).containsEntry("kid", "clave-de-prueba").containsEntry("kty", "RSA")
                    .containsKeys("n", "e").doesNotContainKeys("d", "p", "q");
        });
    }
}

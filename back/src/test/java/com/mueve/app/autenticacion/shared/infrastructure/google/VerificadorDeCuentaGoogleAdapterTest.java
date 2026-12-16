package com.mueve.app.autenticacion.shared.infrastructure.google;

import com.mueve.app.autenticacion.shared.domain.exception.CorreoGoogleNoVerificadoException;
import com.mueve.app.autenticacion.shared.domain.exception.TokenGoogleInvalidoException;
import com.mueve.app.autenticacion.shared.domain.google.IdentidadGoogle;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.function.UnaryOperator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Prueba el adaptador con tokens firmados por una clave propia en lugar de la de Google: así se ejercitan
 * las mismas validaciones (firma, emisor, audiencia, vencimiento) sin depender de la red.
 */
class VerificadorDeCuentaGoogleAdapterTest {

    private static final String CLIENT_ID = "app-clientes.apps.googleusercontent.com";
    private static final KeyPair CLAVES = generarClaves();
    private static final KeyPair OTRAS_CLAVES = generarClaves();

    private final VerificadorDeCuentaGoogleAdapter verificador = verificadorQueConfiaEn(CLAVES);

    private static KeyPair generarClaves() {
        try {
            KeyPairGenerator generador = KeyPairGenerator.getInstance("RSA");
            generador.initialize(2048);
            return generador.generateKeyPair();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static VerificadorDeCuentaGoogleAdapter verificadorQueConfiaEn(KeyPair claves) {
        NimbusJwtDecoder decodificador = NimbusJwtDecoder.withPublicKey((RSAPublicKey) claves.getPublic()).build();
        decodificador.setJwtValidator(VerificadorDeCuentaGoogleAdapter.validadorPara(List.of(CLIENT_ID)));
        return new VerificadorDeCuentaGoogleAdapter(decodificador);
    }

    private static JWTClaimsSet.Builder reclamosValidos() {
        Instant ahora = Instant.now();
        return new JWTClaimsSet.Builder()
                .issuer("https://accounts.google.com")
                .audience(CLIENT_ID)
                .subject("110169484474386276334")
                .issueTime(Date.from(ahora))
                .expirationTime(Date.from(ahora.plus(1, ChronoUnit.HOURS)))
                .claim("email", "Ana.Gomez@Gmail.com")
                .claim("email_verified", true)
                .claim("given_name", "Ana")
                .claim("family_name", "Gómez");
    }

    private static String tokenFirmado(KeyPair claves, UnaryOperator<JWTClaimsSet.Builder> ajuste) {
        try {
            SignedJWT token = new SignedJWT(new JWSHeader(JWSAlgorithm.RS256), ajuste.apply(reclamosValidos()).build());
            token.sign(new RSASSASigner(claves.getPrivate()));
            return token.serialize();
        } catch (JOSEException e) {
            throw new IllegalStateException(e);
        }
    }

    @Test
    void debeDevolverLaIdentidadDeUnTokenValido() {
        IdentidadGoogle identidad = verificador.verificar(tokenFirmado(CLAVES, r -> r));

        assertThat(identidad.identificador().getValor()).isEqualTo("110169484474386276334");
        assertThat(identidad.correoElectronico().getValor()).isEqualTo("ana.gomez@gmail.com");
        assertThat(identidad.nombre()).isEqualTo("Ana");
        assertThat(identidad.apellido()).isEqualTo("Gómez");
    }

    @Test
    void debeAceptarElEmisorSinEsquema() {
        assertThat(verificador.verificar(tokenFirmado(CLAVES, r -> r.issuer("accounts.google.com")))).isNotNull();
    }

    @Test
    void debeRechazarUnTokenEmitidoParaOtraApp() {
        String token = tokenFirmado(CLAVES, r -> r.audience("otra-app.apps.googleusercontent.com"));

        assertThatThrownBy(() -> verificador.verificar(token)).isInstanceOf(TokenGoogleInvalidoException.class);
    }

    @Test
    void debeRechazarUnTokenDeOtroEmisor() {
        String token = tokenFirmado(CLAVES, r -> r.issuer("https://emisor-falso.example.com"));

        assertThatThrownBy(() -> verificador.verificar(token)).isInstanceOf(TokenGoogleInvalidoException.class);
    }

    @Test
    void debeRechazarUnTokenVencido() {
        Instant hace2Horas = Instant.now().minus(2, ChronoUnit.HOURS);
        String token = tokenFirmado(CLAVES, r -> r.issueTime(Date.from(hace2Horas))
                .expirationTime(Date.from(hace2Horas.plus(1, ChronoUnit.HOURS))));

        assertThatThrownBy(() -> verificador.verificar(token)).isInstanceOf(TokenGoogleInvalidoException.class);
    }

    @Test
    void debeRechazarUnTokenFirmadoConOtraClave() {
        String token = tokenFirmado(OTRAS_CLAVES, r -> r);

        assertThatThrownBy(() -> verificador.verificar(token)).isInstanceOf(TokenGoogleInvalidoException.class);
    }

    @Test
    void debeRechazarUnTokenMalFormadoOVacio() {
        assertThatThrownBy(() -> verificador.verificar("no-es-un-jwt")).isInstanceOf(TokenGoogleInvalidoException.class);
        assertThatThrownBy(() -> verificador.verificar(" ")).isInstanceOf(TokenGoogleInvalidoException.class);
        assertThatThrownBy(() -> verificador.verificar(null)).isInstanceOf(TokenGoogleInvalidoException.class);
    }

    @Test
    void debeRechazarUnaCuentaConElCorreoSinVerificar() {
        String token = tokenFirmado(CLAVES, r -> r.claim("email_verified", false));

        assertThatThrownBy(() -> verificador.verificar(token)).isInstanceOf(CorreoGoogleNoVerificadoException.class);
    }

    @Test
    void debeAceptarUnaCuentaSinNombreNiApellido() {
        IdentidadGoogle identidad = verificador.verificar(
                tokenFirmado(CLAVES, r -> r.claim("given_name", null).claim("family_name", null)));

        assertThat(identidad.nombre()).isNull();
        assertThat(identidad.apellido()).isNull();
    }
}

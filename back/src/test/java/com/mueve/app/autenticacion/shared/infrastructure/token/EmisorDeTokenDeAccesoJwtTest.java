package com.mueve.app.autenticacion.shared.infrastructure.token;

import com.mueve.app.autenticacion.shared.domain.token.TokenDeAcceso;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import com.mueve.app.shared.infrastructure.security.ConfiguracionDeTokenDeAcceso;
import com.mueve.app.shared.infrastructure.security.PropiedadesTokenDeAcceso;
import com.nimbusds.jose.jwk.RSAKey;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;

class EmisorDeTokenDeAccesoJwtTest {

    private final PropiedadesTokenDeAcceso propiedades = new PropiedadesTokenDeAcceso(null, null, null, null, null, null);
    private final ConfiguracionDeTokenDeAcceso configuracion = new ConfiguracionDeTokenDeAcceso();
    private final RSAKey clave = configuracion.claveDeFirma(propiedades);
    private final JwtDecoder decodificador = configuracion.decodificadorDeTokensDeAcceso(clave, propiedades);
    private final Instant ahora = Instant.now().truncatedTo(ChronoUnit.SECONDS);
    private final EmisorDeTokenDeAccesoJwt emisor = new EmisorDeTokenDeAccesoJwt(
            configuracion.codificadorDeTokensDeAcceso(clave), propiedades, Clock.fixed(ahora, ZoneOffset.UTC));

    @Test
    void emiteUnJwtQueIdentificaALaPersonaYVenceEnQuinceMinutos() {
        UsuarioId usuarioId = UsuarioId.nuevo();

        TokenDeAcceso token = emisor.emitirPara(usuarioId);

        assertThat(token.venceEn()).isEqualTo(ahora.plus(Duration.ofMinutes(15)));
        Jwt jwt = decodificador.decode(token.valor());
        assertThat(jwt.getSubject()).isEqualTo(usuarioId.valor().toString());
        assertThat(jwt.getClaimAsString("iss")).isEqualTo("mueve");
        assertThat(jwt.getAudience()).containsExactly("mueve-api");
        assertThat(jwt.getIssuedAt()).isEqualTo(ahora);
        assertThat(jwt.getExpiresAt()).isEqualTo(token.venceEn());
        assertThat(jwt.getId()).isNotBlank();
        assertThat(jwt.getHeaders()).containsEntry("kid", "mueve-1");
        assertThat(jwt.getHeaders().get("alg")).hasToString("RS256");
    }

    @Test
    void cadaTokenTieneUnIdentificadorDistinto() {
        UsuarioId usuarioId = UsuarioId.nuevo();

        String primero = decodificador.decode(emisor.emitirPara(usuarioId).valor()).getId();
        String segundo = decodificador.decode(emisor.emitirPara(usuarioId).valor()).getId();

        assertThat(primero).isNotEqualTo(segundo);
    }

    @Test
    void noIncluyePermisosNiDatosPersonales() {
        Jwt jwt = decodificador.decode(emisor.emitirPara(UsuarioId.nuevo()).valor());

        assertThat(jwt.getClaims()).containsOnlyKeys("iss", "aud", "sub", "iat", "exp", "jti");
    }
}

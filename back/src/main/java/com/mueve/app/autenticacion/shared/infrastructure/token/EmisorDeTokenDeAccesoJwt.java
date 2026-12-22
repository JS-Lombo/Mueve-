package com.mueve.app.autenticacion.shared.infrastructure.token;

import com.mueve.app.autenticacion.shared.domain.token.EmisorDeTokenDeAcceso;
import com.mueve.app.autenticacion.shared.domain.token.TokenDeAcceso;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import com.mueve.app.shared.infrastructure.security.PropiedadesTokenDeAcceso;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Adaptador de {@link EmisorDeTokenDeAcceso}: un JWT firmado con RS256 con emisor, audiencia, la persona
 * ({@code sub}), emisión, vencimiento y un identificador único ({@code jti}).
 */
@Component
public class EmisorDeTokenDeAccesoJwt implements EmisorDeTokenDeAcceso {

    private final JwtEncoder codificador;
    private final PropiedadesTokenDeAcceso propiedades;
    private final Clock reloj;

    public EmisorDeTokenDeAccesoJwt(JwtEncoder codificador, PropiedadesTokenDeAcceso propiedades, Clock reloj) {
        this.codificador = codificador;
        this.propiedades = propiedades;
        this.reloj = reloj;
    }

    @Override
    public TokenDeAcceso emitirPara(UsuarioId usuarioId) {
        Instant ahora = reloj.instant();
        Instant venceEn = ahora.plus(propiedades.duracion());
        JwsHeader cabecera = JwsHeader.with(SignatureAlgorithm.RS256).keyId(propiedades.idClave()).build();
        JwtClaimsSet datos = JwtClaimsSet.builder()
                .issuer(propiedades.emisor())
                .audience(List.of(propiedades.audiencia()))
                .subject(usuarioId.valor().toString())
                .issuedAt(ahora)
                .expiresAt(venceEn)
                .id(UUID.randomUUID().toString())
                .build();
        String valor = codificador.encode(JwtEncoderParameters.from(cabecera, datos)).getTokenValue();
        return new TokenDeAcceso(valor, venceEn);
    }
}

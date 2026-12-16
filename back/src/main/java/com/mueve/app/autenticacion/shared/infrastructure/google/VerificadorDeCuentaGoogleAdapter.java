package com.mueve.app.autenticacion.shared.infrastructure.google;

import com.mueve.app.autenticacion.shared.domain.exception.CorreoGoogleNoVerificadoException;
import com.mueve.app.autenticacion.shared.domain.exception.TokenGoogleInvalidoException;
import com.mueve.app.autenticacion.shared.domain.google.IdentidadGoogle;
import com.mueve.app.autenticacion.shared.domain.google.VerificadorDeCuentaGoogle;
import com.mueve.app.autenticacion.shared.domain.vo.CorreoElectronicoVO;
import com.mueve.app.autenticacion.shared.domain.vo.IdentificadorGoogleVO;
import com.mueve.app.shared.domain.exception.ValorInvalidoException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * Adaptador de {@link VerificadorDeCuentaGoogle}: valida el ID token con las claves públicas de Google
 * (firma) y comprueba emisor, audiencia (una de nuestras apps) y vencimiento.
 *
 * <p>El decodificador no se publica como bean a propósito: así la API no acepta tokens de Google como
 * credencial, solo este adaptador los usa para identificar a la persona.
 */
@Component
public class VerificadorDeCuentaGoogleAdapter implements VerificadorDeCuentaGoogle {

    static final Set<String> EMISORES_DE_GOOGLE = Set.of("accounts.google.com", "https://accounts.google.com");

    private static final Logger log = LoggerFactory.getLogger(VerificadorDeCuentaGoogleAdapter.class);

    private final JwtDecoder decodificador;

    @Autowired
    public VerificadorDeCuentaGoogleAdapter(PropiedadesGoogle propiedades) {
        this(decodificadorPara(propiedades));
        if (propiedades.clientIds().isEmpty()) {
            log.warn("No hay IDs de cliente de Google configurados (mueve.autenticacion.google.client-ids): "
                    + "se rechazará todo inicio de sesión con Google");
        }
    }

    VerificadorDeCuentaGoogleAdapter(JwtDecoder decodificador) {
        this.decodificador = decodificador;
    }

    private static JwtDecoder decodificadorPara(PropiedadesGoogle propiedades) {
        NimbusJwtDecoder decodificador = NimbusJwtDecoder.withJwkSetUri(propiedades.jwkSetUri()).build();
        decodificador.setJwtValidator(validadorPara(propiedades.clientIds()));
        return decodificador;
    }

    /** Vigencia, emisor de Google y audiencia: el token debe haberse emitido para una de nuestras apps. */
    static OAuth2TokenValidator<Jwt> validadorPara(Collection<String> clientIds) {
        List<String> aceptados = List.copyOf(clientIds);
        return new DelegatingOAuth2TokenValidator<>(
                new JwtTimestampValidator(),
                new JwtClaimValidator<Object>(JwtClaimNames.ISS,
                        emisor -> emisor != null && EMISORES_DE_GOOGLE.contains(emisor.toString())),
                new JwtClaimValidator<Collection<String>>(JwtClaimNames.AUD,
                        audiencia -> audiencia != null && audiencia.stream().anyMatch(aceptados::contains)));
    }

    @Override
    public IdentidadGoogle verificar(String tokenId) {
        if (tokenId == null || tokenId.isBlank()) {
            throw new TokenGoogleInvalidoException();
        }
        Jwt token;
        try {
            token = decodificador.decode(tokenId);
        } catch (JwtException tokenRechazado) {
            log.debug("Token de Google rechazado: {}", tokenRechazado.getMessage());
            throw new TokenGoogleInvalidoException();
        }
        if (!Boolean.TRUE.equals(token.getClaimAsBoolean("email_verified"))) {
            throw new CorreoGoogleNoVerificadoException();
        }
        try {
            return new IdentidadGoogle(
                    IdentificadorGoogleVO.of(token.getSubject()),
                    CorreoElectronicoVO.of(token.getClaimAsString("email")),
                    token.getClaimAsString("given_name"),
                    token.getClaimAsString("family_name"));
        } catch (ValorInvalidoException datosIncompletos) {
            throw new TokenGoogleInvalidoException();
        }
    }
}

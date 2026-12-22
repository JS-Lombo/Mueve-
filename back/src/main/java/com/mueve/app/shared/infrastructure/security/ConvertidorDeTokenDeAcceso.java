package com.mueve.app.shared.infrastructure.security;

import com.mueve.app.shared.domain.acceso.AccesoDeUsuario;
import com.mueve.app.shared.domain.acceso.ConsultaDeAcceso;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Convierte un token de acceso válido en la identidad del request, con el acceso <b>actual</b> de la persona.
 *
 * <p>El token no lleva permisos: se consultan en cada request con {@link ConsultaDeAcceso} (en caché), así un
 * bloqueo o un permiso revocado se aplica sin esperar a que el token venza. Las autoridades son:
 * <ul>
 *   <li>{@value #CUENTA_ACTIVA}, si la cuenta puede usar la aplicación;</li>
 *   <li>el nombre de cada permiso efectivo (por ejemplo {@code ENVIO_CREAR}), solo si la cuenta está activa.</li>
 * </ul>
 */
@Component
public class ConvertidorDeTokenDeAcceso implements Converter<Jwt, AbstractAuthenticationToken> {

    /** Autoridad de quien tiene una cuenta que puede usar la aplicación (no desactivada ni bloqueada). */
    public static final String CUENTA_ACTIVA = "CUENTA_ACTIVA";

    private final ConsultaDeAcceso consultaDeAcceso;

    public ConvertidorDeTokenDeAcceso(ConsultaDeAcceso consultaDeAcceso) {
        this.consultaDeAcceso = consultaDeAcceso;
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt token) {
        List<GrantedAuthority> autoridades = new ArrayList<>();
        usuarioDe(token).flatMap(consultaDeAcceso::accesoDe)
                .filter(AccesoDeUsuario::puedeOperar)
                .ifPresent(acceso -> {
                    autoridades.add(new SimpleGrantedAuthority(CUENTA_ACTIVA));
                    acceso.permisos().stream().sorted().map(SimpleGrantedAuthority::new).forEach(autoridades::add);
                });
        return new JwtAuthenticationToken(token, autoridades, token.getSubject());
    }

    private static Optional<UsuarioId> usuarioDe(Jwt token) {
        try {
            return Optional.of(UsuarioId.of(UUID.fromString(token.getSubject())));
        } catch (IllegalArgumentException | NullPointerException sujetoInvalido) {
            return Optional.empty();
        }
    }
}

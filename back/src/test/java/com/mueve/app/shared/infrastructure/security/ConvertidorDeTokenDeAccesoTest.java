package com.mueve.app.shared.infrastructure.security;

import com.mueve.app.shared.domain.acceso.AccesoDeUsuario;
import com.mueve.app.shared.domain.acceso.ConsultaDeAcceso;
import com.mueve.app.shared.domain.identificador.UsuarioId;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ConvertidorDeTokenDeAccesoTest {

    private final ConsultaDeAcceso consultaDeAcceso = mock(ConsultaDeAcceso.class);
    private final ConvertidorDeTokenDeAcceso convertidor = new ConvertidorDeTokenDeAcceso(consultaDeAcceso);

    private static Jwt tokenDe(String sujeto) {
        return Jwt.withTokenValue("jwt").header("alg", "RS256").subject(sujeto)
                .issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(900)).build();
    }

    private static Set<String> autoridades(AbstractAuthenticationToken autenticacion) {
        return autenticacion.getAuthorities().stream().map(GrantedAuthority::getAuthority)
                .collect(java.util.stream.Collectors.toSet());
    }

    @Test
    void unaCuentaActivaRecibeCuentaActivaYSusPermisos() {
        UsuarioId usuarioId = UsuarioId.nuevo();
        when(consultaDeAcceso.accesoDe(usuarioId))
                .thenReturn(Optional.of(new AccesoDeUsuario(usuarioId, true, Set.of("ENVIO_CREAR", "ENVIO_CONSULTAR"))));

        AbstractAuthenticationToken autenticacion = convertidor.convert(tokenDe(usuarioId.valor().toString()));

        assertThat(autenticacion.getName()).isEqualTo(usuarioId.valor().toString());
        assertThat(autoridades(autenticacion))
                .containsExactlyInAnyOrder(ConvertidorDeTokenDeAcceso.CUENTA_ACTIVA, "ENVIO_CREAR", "ENVIO_CONSULTAR");
    }

    @Test
    void unaCuentaBloqueadaNoRecibeNingunaAutoridad() {
        UsuarioId usuarioId = UsuarioId.nuevo();
        when(consultaDeAcceso.accesoDe(usuarioId))
                .thenReturn(Optional.of(new AccesoDeUsuario(usuarioId, false, Set.of("ENVIO_CREAR"))));

        assertThat(convertidor.convert(tokenDe(usuarioId.valor().toString())).getAuthorities()).isEmpty();
    }

    @Test
    void sinCuentaNoRecibeNingunaAutoridad() {
        when(consultaDeAcceso.accesoDe(any())).thenReturn(Optional.empty());

        assertThat(convertidor.convert(tokenDe(UsuarioId.nuevo().valor().toString())).getAuthorities()).isEmpty();
    }

    @Test
    void unSujetoQueNoEsUnIdNoConsultaNada() {
        assertThat(convertidor.convert(tokenDe("no-es-un-uuid")).getAuthorities()).isEmpty();
        verifyNoInteractions(consultaDeAcceso);
    }
}

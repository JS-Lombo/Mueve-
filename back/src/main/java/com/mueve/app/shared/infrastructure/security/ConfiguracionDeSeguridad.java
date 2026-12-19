package com.mueve.app.shared.infrastructure.security;

import com.mueve.app.shared.domain.errorcode.ComunErrorCode;
import com.mueve.app.shared.domain.errorcode.ErrorCode;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Seguridad HTTP de la API: sin sesiones ni formularios (la usan apps móviles), con el registro público
 * y todo lo demás protegido. Los rechazos responden en el mismo formato que el resto de los errores, con
 * los códigos {@code NO_AUTENTICADO} y {@code ACCESO_DENEGADO}.
 *
 * <p>La autenticación con el token propio de Mueve (JWT) se agrega en un cambio posterior.
 */
@Configuration
public class ConfiguracionDeSeguridad {

    /** Rutas de registro: se llaman antes de tener sesión. */
    public static final String RUTAS_DE_REGISTRO = "/api/autenticacion/registro/**";

    @Bean
    public SecurityFilterChain cadenaDeSeguridad(HttpSecurity http) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(rutas -> rutas
                        .requestMatchers(HttpMethod.POST, RUTAS_DE_REGISTRO).permitAll()
                        .requestMatchers("/actuator/health/**", "/error").permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(errores -> errores
                        .authenticationEntryPoint((solicitud, respuesta, excepcion) ->
                                responderError(respuesta, ComunErrorCode.NO_AUTENTICADO))
                        .accessDeniedHandler((solicitud, respuesta, excepcion) ->
                                responderError(respuesta, ComunErrorCode.ACCESO_DENEGADO)));
        return http.build();
    }

    /** Responde problem+json desde el filtro de seguridad, donde no llega el manejador global de MVC. */
    static void responderError(HttpServletResponse respuesta, ErrorCode codigo) throws IOException {
        respuesta.setStatus(codigo.getEstadoHttp());
        respuesta.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        respuesta.setCharacterEncoding(StandardCharsets.UTF_8.name());
        respuesta.getWriter().write("{\"status\":" + codigo.getEstadoHttp()
                + ",\"title\":\"" + codigo.getDescripcion().replace("\"", "\\\"")
                + "\",\"codigo\":\"" + codigo.name() + "\"}");
    }
}

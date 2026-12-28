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
 * <p>Cada request protegido debe traer el token de acceso de Mueve ({@code Authorization: Bearer <jwt>}),
 * que valida el decodificador de {@link ConfiguracionDeTokenDeAcceso}. Un token ausente, mal firmado,
 * vencido o de otro emisor responde {@code NO_AUTENTICADO}.
 *
 * <p>Además, la cuenta tiene que poder usar la aplicación: {@link ConvertidorDeTokenDeAcceso} consulta su acceso
 * actual en cada request (en caché) y una cuenta desactivada, bloqueada o inexistente responde
 * {@code ACCESO_DENEGADO} aunque su token siga vigente. Los permisos quedan como autoridades para proteger
 * cada endpoint con {@code hasAuthority("ENVIO_CREAR")}.
 */
@Configuration
public class ConfiguracionDeSeguridad {

    /** Rutas de registro: se llaman antes de tener sesión. */
    public static final String RUTAS_DE_REGISTRO = "/api/autenticacion/registro/**";

    /** Rutas para iniciar, renovar y cerrar sesión: se identifican con Google o con el refresh token. */
    public static final String RUTAS_DE_SESION = "/api/autenticacion/sesion/**";

    /** Rutas con las que un conductor presenta su documentación, y el permiso que exigen. */
    public static final String RUTAS_DE_DOCUMENTACION = "/api/conductor/documentacion/**";
    static final String PERMISO_PRESENTAR_DOCUMENTOS = "CONDUCTOR_PRESENTAR_DOCUMENTOS";

    /** Rutas con las que un revisor aprueba o rechaza documentos, y el permiso que exigen. */
    public static final String RUTAS_DE_REVISION = "/api/revision/**";
    static final String PERMISO_REVISAR_DOCUMENTOS = "CONDUCTOR_REVISAR_DOCUMENTOS";

    @Bean
    public SecurityFilterChain cadenaDeSeguridad(HttpSecurity http, ConvertidorDeTokenDeAcceso convertidorDeTokenDeAcceso) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(rutas -> rutas
                        .requestMatchers(HttpMethod.POST, RUTAS_DE_REGISTRO, RUTAS_DE_SESION).permitAll()
                        .requestMatchers(HttpMethod.GET, ClavesPublicasController.RUTA).permitAll()
                        .requestMatchers("/actuator/health/**", "/error").permitAll()
                        .requestMatchers(RUTAS_DE_DOCUMENTACION).hasAuthority(PERMISO_PRESENTAR_DOCUMENTOS)
                        .requestMatchers(RUTAS_DE_REVISION).hasAuthority(PERMISO_REVISAR_DOCUMENTOS)
                        .anyRequest().hasAuthority(ConvertidorDeTokenDeAcceso.CUENTA_ACTIVA))
                .oauth2ResourceServer(servidorDeRecursos -> servidorDeRecursos
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(convertidorDeTokenDeAcceso))
                        .authenticationEntryPoint((solicitud, respuesta, excepcion) ->
                                responderError(respuesta, ComunErrorCode.NO_AUTENTICADO))
                        .accessDeniedHandler((solicitud, respuesta, excepcion) ->
                                responderError(respuesta, ComunErrorCode.ACCESO_DENEGADO)))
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

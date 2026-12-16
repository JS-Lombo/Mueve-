package com.mueve.app.shared.infrastructure.reloj;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/**
 * Reloj de la aplicación. Las reglas que dependen de "hoy" (edad mínima, vencimientos) lo reciben
 * inyectado para que las pruebas puedan fijar la fecha. Usa la hora de Argentina, no la del servidor.
 */
@Configuration
public class ConfiguracionDeReloj {

    public static final ZoneId ZONA_HORARIA = ZoneId.of("America/Argentina/Buenos_Aires");

    @Bean
    public Clock reloj() {
        return Clock.system(ZONA_HORARIA);
    }
}

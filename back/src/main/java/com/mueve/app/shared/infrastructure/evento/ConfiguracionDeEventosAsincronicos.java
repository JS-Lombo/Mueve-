package com.mueve.app.shared.infrastructure.evento;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Permite que un listener de eventos se ejecute en segundo plano con {@code @Async}. Si la aplicación se apaga antes
 * de que termine, ese trabajo se pierde: usarlo solo para lo que se pueda resolver de otra forma.
 */
@Configuration
@EnableAsync
public class ConfiguracionDeEventosAsincronicos {
}

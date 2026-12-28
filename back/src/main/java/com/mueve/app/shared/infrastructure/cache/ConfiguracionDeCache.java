package com.mueve.app.shared.infrastructure.cache;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

/**
 * Habilita la caché en memoria (Caffeine). Los nombres, el tamaño y la vigencia de cada caché se configuran en
 * {@code spring.cache.*}; ver docs/autenticacion.md.
 */
@Configuration
@EnableCaching
public class ConfiguracionDeCache {
}

package com.mueve.app.autenticacion.sesion.command.shared.infrastructure.configuracion;

import com.mueve.app.autenticacion.sesion.command.shared.domain.PoliticaDeSesion;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Expone la {@link PoliticaDeSesion} configurada para los casos de uso de sesión.
 */
@Configuration
public class ConfiguracionDeSesion {

    @Bean
    public PoliticaDeSesion politicaDeSesion(PropiedadesSesion propiedades) {
        return new PoliticaDeSesion(propiedades.duracion());
    }
}

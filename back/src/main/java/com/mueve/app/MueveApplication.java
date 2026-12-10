package com.mueve.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Punto de entrada del backend de Mueve.
 *
 * <p>Vive en el paquete raíz {@code com.mueve.app} para que el escaneo de componentes
 * cubra todos los bounded contexts (autenticacion, autorizacion, cliente, conductor, envios, pagos).
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class MueveApplication {

	public static void main(String[] args) {
		SpringApplication.run(MueveApplication.class, args);
	}

}

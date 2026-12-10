package com.mueve.app.soporte;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Base de las pruebas de integración: levanta dos PostgreSQL reales con Testcontainers
 * (escritura y lectura) y apunta la configuración CQRS de la aplicación hacia ellos.
 *
 * <p>Los contenedores se comparten entre todas las clases de prueba (patrón singleton)
 * para que la suite sea rápida. Requiere Docker en ejecución.
 */
@SpringBootTest
public abstract class PruebaIntegracion {

    private static final String IMAGEN_POSTGRES = "postgres:17-alpine";

    protected static final PostgreSQLContainer POSTGRES_ESCRITURA =
            new PostgreSQLContainer(IMAGEN_POSTGRES).withDatabaseName("mueve_escritura");

    protected static final PostgreSQLContainer POSTGRES_LECTURA =
            new PostgreSQLContainer(IMAGEN_POSTGRES).withDatabaseName("mueve_lectura");

    static {
        if (!DockerClientFactory.instance().isDockerAvailable()) {
            throw new IllegalStateException(
                    "Docker no está en ejecución. Inicia Docker Desktop y vuelve a ejecutar las pruebas de integración "
                            + "(o ejecuta solo las unitarias con 'mvnw test').");
        }
        POSTGRES_ESCRITURA.start();
        POSTGRES_LECTURA.start();
    }

    @DynamicPropertySource
    static void configurarBasesDeDatos(DynamicPropertyRegistry registro) {
        registrar(registro, "escritura", POSTGRES_ESCRITURA);
        registrar(registro, "lectura", POSTGRES_LECTURA);
    }

    private static void registrar(DynamicPropertyRegistry registro, String lado, PostgreSQLContainer postgres) {
        String prefijo = "mueve.persistencia." + lado + ".";
        registro.add(prefijo + "url", postgres::getJdbcUrl);
        registro.add(prefijo + "usuario", postgres::getUsername);
        registro.add(prefijo + "contrasena", postgres::getPassword);
    }
}

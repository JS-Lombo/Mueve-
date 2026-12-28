package com.mueve.app.soporte;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.lifecycle.Startables;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Base de las pruebas de integración: levanta dos PostgreSQL reales con Testcontainers
 * (escritura y lectura) y un almacén de archivos compatible con S3, y apunta la aplicación hacia ellos.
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

    private static final String BUCKET = "mueve-documentos";
    private static final int PUERTO_ALMACEN = 9090;

    protected static final GenericContainer<?> ALMACEN = new GenericContainer<>("adobe/s3mock:5.2.3")
            .withEnv("COM_ADOBE_TESTING_S3MOCK_STORE_INITIAL_BUCKETS", BUCKET)
            .withExposedPorts(PUERTO_ALMACEN)
            .waitingFor(Wait.forHttp("/favicon.ico").forPort(PUERTO_ALMACEN).forStatusCode(200));

    static {
        if (!DockerClientFactory.instance().isDockerAvailable()) {
            throw new IllegalStateException(
                    "Docker no está en ejecución. Inicia Docker Desktop y vuelve a ejecutar las pruebas de integración "
                            + "(o ejecuta solo las unitarias con 'mvnw test').");
        }
        Startables.deepStart(POSTGRES_ESCRITURA, POSTGRES_LECTURA, ALMACEN).join();
    }

    @DynamicPropertySource
    static void configurarInfraestructura(DynamicPropertyRegistry registro) {
        registrar(registro, "escritura", POSTGRES_ESCRITURA);
        registrar(registro, "lectura", POSTGRES_LECTURA);
        registro.add("mueve.almacen.endpoint",
                () -> "http://" + ALMACEN.getHost() + ":" + ALMACEN.getMappedPort(PUERTO_ALMACEN));
        registro.add("mueve.almacen.bucket", () -> BUCKET);
    }

    private static void registrar(DynamicPropertyRegistry registro, String lado, PostgreSQLContainer postgres) {
        String prefijo = "mueve.persistencia." + lado + ".";
        registro.add(prefijo + "url", postgres::getJdbcUrl);
        registro.add(prefijo + "usuario", postgres::getUsername);
        registro.add(prefijo + "contrasena", postgres::getPassword);
    }
}

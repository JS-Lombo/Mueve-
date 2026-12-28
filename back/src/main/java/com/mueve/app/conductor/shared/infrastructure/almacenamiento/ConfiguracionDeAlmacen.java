package com.mueve.app.conductor.shared.infrastructure.almacenamiento;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.checksums.RequestChecksumCalculation;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3ClientBuilder;

import java.time.Duration;

/**
 * Cliente S3. No se conecta al arrancar: si el almacén está caído, el resto de la aplicación funciona.
 */
@Configuration
public class ConfiguracionDeAlmacen {

    private static final Duration TIEMPO_MAXIMO = Duration.ofSeconds(20);

    @Bean
    public S3Client clienteS3(PropiedadesAlmacen propiedades) {
        S3ClientBuilder cliente = S3Client.builder()
                .httpClientBuilder(UrlConnectionHttpClient.builder())
                .region(Region.of(propiedades.region()))
                .overrideConfiguration(opciones -> opciones.apiCallTimeout(TIEMPO_MAXIMO));
        if (propiedades.tieneEndpoint()) {
            // Los servicios compatibles suelen usar rutas (host/bucket) y no aceptar los checksums propios de AWS.
            cliente.endpointOverride(propiedades.endpoint())
                    .forcePathStyle(true)
                    .requestChecksumCalculation(RequestChecksumCalculation.WHEN_REQUIRED);
        }
        if (propiedades.tieneCredenciales()) {
            cliente.credentialsProvider(StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(propiedades.claveDeAcceso(), propiedades.claveSecreta())));
        }
        return cliente.build();
    }
}

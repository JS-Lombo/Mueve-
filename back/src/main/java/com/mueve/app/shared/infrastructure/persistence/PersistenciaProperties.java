package com.mueve.app.shared.infrastructure.persistence;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Configuración de las dos bases de datos de CQRS ({@code mueve.persistencia.*}).
 *
 * @param escritura base de datos del lado de comandos (modelo transaccional, fuente de verdad)
 * @param lectura   base de datos del lado de consultas (modelos de lectura / vistas desnormalizadas)
 */
@Validated
@ConfigurationProperties("mueve.persistencia")
public record PersistenciaProperties(
        @NotNull @Valid BaseDeDatos escritura,
        @NotNull @Valid BaseDeDatos lectura) {

    /**
     * @param url        URL JDBC de PostgreSQL
     * @param usuario    usuario de la base de datos
     * @param contrasena contraseña de la base de datos
     * @param poolMaximo tamaño máximo del pool de conexiones Hikari
     * @param mostrarSql si Hibernate debe registrar el SQL generado
     */
    public record BaseDeDatos(
            @NotBlank String url,
            @NotBlank String usuario,
            @NotNull String contrasena,
            @Min(1) int poolMaximo,
            boolean mostrarSql) {
    }
}

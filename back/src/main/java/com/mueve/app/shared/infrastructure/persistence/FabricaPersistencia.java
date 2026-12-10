package com.mueve.app.shared.infrastructure.persistence;

import com.zaxxer.hikari.HikariDataSource;
import org.flywaydb.core.Flyway;
import org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;

import javax.sql.DataSource;
import java.util.Map;

/**
 * Construye las piezas de infraestructura comunes a las dos bases de datos de CQRS,
 * para que la configuración de escritura y la de lectura no dupliquen código (DRY).
 */
public final class FabricaPersistencia {

    private FabricaPersistencia() {
    }

    public static HikariDataSource crearDataSource(String nombrePool, PersistenciaProperties.BaseDeDatos baseDeDatos) {
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setPoolName(nombrePool);
        dataSource.setJdbcUrl(baseDeDatos.url());
        dataSource.setUsername(baseDeDatos.usuario());
        dataSource.setPassword(baseDeDatos.contrasena());
        dataSource.setMaximumPoolSize(baseDeDatos.poolMaximo());
        return dataSource;
    }

    public static Flyway crearFlyway(DataSource dataSource, String ubicacionMigraciones) {
        return Flyway.configure()
                .dataSource(dataSource)
                .locations(ubicacionMigraciones)
                .load();
    }

    public static LocalContainerEntityManagerFactoryBean crearEntityManagerFactory(
            String unidadPersistencia,
            DataSource dataSource,
            String paquetesEntidades,
            boolean mostrarSql) {

        LocalContainerEntityManagerFactoryBean fabrica = new LocalContainerEntityManagerFactoryBean();
        fabrica.setPersistenceUnitName(unidadPersistencia);
        fabrica.setDataSource(dataSource);
        fabrica.setPackagesToScan(paquetesEntidades);
        fabrica.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
        fabrica.setJpaPropertyMap(Map.of(
                // El esquema lo gobierna Flyway; Hibernate solo valida que las entidades coincidan.
                "hibernate.hbm2ddl.auto", "validate",
                "hibernate.physical_naming_strategy", CamelCaseToUnderscoresNamingStrategy.class.getName(),
                "hibernate.jdbc.time_zone", "UTC",
                "hibernate.show_sql", String.valueOf(mostrarSql),
                "hibernate.format_sql", String.valueOf(mostrarSql)));
        return fabrica;
    }
}

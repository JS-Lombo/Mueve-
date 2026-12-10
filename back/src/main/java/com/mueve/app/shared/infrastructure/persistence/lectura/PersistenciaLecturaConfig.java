package com.mueve.app.shared.infrastructure.persistence.lectura;

import com.mueve.app.shared.infrastructure.persistence.FabricaPersistencia;
import com.mueve.app.shared.infrastructure.persistence.PersistenciaProperties;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Base de datos de LECTURA (lado de consultas de CQRS).
 *
 * <ul>
 *   <li>Entidades: toda clase {@code @Entity} bajo un paquete {@code ..query..}.</li>
 *   <li>Repositorios: toda interfaz que extienda {@link RepositorioLectura}.</li>
 *   <li>Migraciones: {@code classpath:db/migration/lectura}.</li>
 * </ul>
 */
@Configuration(proxyBeanMethods = false)
@EnableJpaRepositories(
        basePackages = "com.mueve.app",
        includeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = RepositorioLectura.class),
        entityManagerFactoryRef = PersistenciaLecturaConfig.ENTITY_MANAGER_FACTORY,
        transactionManagerRef = PersistenciaLecturaConfig.TRANSACTION_MANAGER)
public class PersistenciaLecturaConfig {

    public static final String DATA_SOURCE = "lecturaDataSource";
    public static final String FLYWAY = "lecturaFlyway";
    public static final String ENTITY_MANAGER_FACTORY = "lecturaEntityManagerFactory";
    public static final String TRANSACTION_MANAGER = "lecturaTransactionManager";
    public static final String UNIDAD_PERSISTENCIA = "lectura";
    static final String PAQUETES_ENTIDADES = "com.mueve.app.**.query";
    static final String MIGRACIONES = "classpath:db/migration/lectura";

    @Bean(name = DATA_SOURCE, destroyMethod = "close")
    public HikariDataSource lecturaDataSource(PersistenciaProperties persistencia) {
        return FabricaPersistencia.crearDataSource("mueve-lectura", persistencia.lectura());
    }

    @Bean(name = FLYWAY, initMethod = "migrate")
    public Flyway lecturaFlyway(@Qualifier(DATA_SOURCE) HikariDataSource dataSource) {
        return FabricaPersistencia.crearFlyway(dataSource, MIGRACIONES);
    }

    @DependsOn(FLYWAY)
    @Bean(name = ENTITY_MANAGER_FACTORY)
    public LocalContainerEntityManagerFactoryBean lecturaEntityManagerFactory(
            @Qualifier(DATA_SOURCE) HikariDataSource dataSource, PersistenciaProperties persistencia) {
        return FabricaPersistencia.crearEntityManagerFactory(
                UNIDAD_PERSISTENCIA, dataSource, PAQUETES_ENTIDADES, persistencia.lectura().mostrarSql());
    }

    @Bean(name = TRANSACTION_MANAGER)
    public PlatformTransactionManager lecturaTransactionManager(
            @Qualifier(ENTITY_MANAGER_FACTORY) EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }
}

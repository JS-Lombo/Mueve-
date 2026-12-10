package com.mueve.app.shared.infrastructure.persistence.escritura;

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
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Base de datos de ESCRITURA (lado de comandos de CQRS).
 *
 * <ul>
 *   <li>Entidades: toda clase {@code @Entity} bajo un paquete {@code ..command..}.</li>
 *   <li>Repositorios: toda interfaz que extienda {@link RepositorioEscritura}.</li>
 *   <li>Migraciones: {@code classpath:db/migration/escritura}.</li>
 * </ul>
 *
 * <p>Es la base primaria ({@link Primary}): es la fuente de verdad del sistema.
 */
@Configuration(proxyBeanMethods = false)
@EnableJpaRepositories(
        basePackages = "com.mueve.app",
        includeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE, classes = RepositorioEscritura.class),
        entityManagerFactoryRef = PersistenciaEscrituraConfig.ENTITY_MANAGER_FACTORY,
        transactionManagerRef = PersistenciaEscrituraConfig.TRANSACTION_MANAGER)
public class PersistenciaEscrituraConfig {

    public static final String DATA_SOURCE = "escrituraDataSource";
    public static final String FLYWAY = "escrituraFlyway";
    public static final String ENTITY_MANAGER_FACTORY = "escrituraEntityManagerFactory";
    public static final String TRANSACTION_MANAGER = "escrituraTransactionManager";
    public static final String UNIDAD_PERSISTENCIA = "escritura";
    static final String PAQUETES_ENTIDADES = "com.mueve.app.**.command";
    static final String MIGRACIONES = "classpath:db/migration/escritura";

    @Primary
    @Bean(name = DATA_SOURCE, destroyMethod = "close")
    public HikariDataSource escrituraDataSource(PersistenciaProperties persistencia) {
        return FabricaPersistencia.crearDataSource("mueve-escritura", persistencia.escritura());
    }

    @Bean(name = FLYWAY, initMethod = "migrate")
    public Flyway escrituraFlyway(@Qualifier(DATA_SOURCE) HikariDataSource dataSource) {
        return FabricaPersistencia.crearFlyway(dataSource, MIGRACIONES);
    }

    @Primary
    @DependsOn(FLYWAY)
    @Bean(name = ENTITY_MANAGER_FACTORY)
    public LocalContainerEntityManagerFactoryBean escrituraEntityManagerFactory(
            @Qualifier(DATA_SOURCE) HikariDataSource dataSource, PersistenciaProperties persistencia) {
        return FabricaPersistencia.crearEntityManagerFactory(
                UNIDAD_PERSISTENCIA, dataSource, PAQUETES_ENTIDADES, persistencia.escritura().mostrarSql());
    }

    @Primary
    @Bean(name = TRANSACTION_MANAGER)
    public PlatformTransactionManager escrituraTransactionManager(
            @Qualifier(ENTITY_MANAGER_FACTORY) EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }
}

package com.mueve.app.shared.infrastructure.persistence;

import com.mueve.app.shared.infrastructure.persistence.escritura.PersistenciaEscrituraConfig;
import com.mueve.app.shared.infrastructure.persistence.escritura.RepositorioEscritura;
import com.mueve.app.shared.infrastructure.persistence.lectura.PersistenciaLecturaConfig;
import com.mueve.app.shared.infrastructure.persistence.lectura.RepositorioLectura;
import com.mueve.app.soporte.PruebaIntegracion;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.metamodel.EntityType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationContext;

import javax.sql.DataSource;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica el cableado de CQRS: cada lado tiene su propia base de datos, sus entidades y sus repositorios.
 */
class PersistenciaCqrsIT extends PruebaIntegracion {

    private static final Set<String> ENTIDADES_ESCRITURA = Set.of(
            "UsuarioEntity", "SesionEntity", "UsuarioSistemaEntity", "RolEntity", "ClienteEntity",
            "ConductorEntity", "VehiculoEntity", "EnvioEntity", "PagoEntity");

    private static final Set<String> ENTIDADES_LECTURA = Set.of(
            "VistaUsuarioEntity", "VistaUsuarioSistemaEntity", "VistaRolEntity", "VistaClienteEntity",
            "VistaConductorEntity", "VistaVehiculoEntity", "VistaEnvioEntity", "VistaPagoEntity");

    @Autowired
    private ApplicationContext contexto;

    @Autowired
    @Qualifier(PersistenciaEscrituraConfig.ENTITY_MANAGER_FACTORY)
    private EntityManagerFactory escrituraEntityManagerFactory;

    @Autowired
    @Qualifier(PersistenciaLecturaConfig.ENTITY_MANAGER_FACTORY)
    private EntityManagerFactory lecturaEntityManagerFactory;

    @Autowired
    @Qualifier(PersistenciaEscrituraConfig.DATA_SOURCE)
    private DataSource escrituraDataSource;

    @Autowired
    @Qualifier(PersistenciaLecturaConfig.DATA_SOURCE)
    private DataSource lecturaDataSource;

    @Test
    void laBaseDeEscrituraSoloGestionaEntidadesDelLadoDeComandos() {
        assertThat(nombresDeEntidades(escrituraEntityManagerFactory)).isEqualTo(ENTIDADES_ESCRITURA);
    }

    @Test
    void laBaseDeLecturaSoloGestionaVistasDelLadoDeConsultas() {
        assertThat(nombresDeEntidades(lecturaEntityManagerFactory)).isEqualTo(ENTIDADES_LECTURA);
    }

    @Test
    void cadaLadoUsaUnaBaseDeDatosDistinta() throws Exception {
        try (var escritura = escrituraDataSource.getConnection();
             var lectura = lecturaDataSource.getConnection()) {
            assertThat(escritura.getCatalog()).isEqualTo("mueve_escritura");
            assertThat(lectura.getCatalog()).isEqualTo("mueve_lectura");
        }
    }

    @Test
    void seRegistranLosRepositoriosDeEscrituraYDeLectura() {
        assertThat(contexto.getBeansOfType(RepositorioEscritura.class)).hasSize(ENTIDADES_ESCRITURA.size());
        assertThat(contexto.getBeansOfType(RepositorioLectura.class)).hasSize(ENTIDADES_LECTURA.size());
    }

    private static Set<String> nombresDeEntidades(EntityManagerFactory entityManagerFactory) {
        return entityManagerFactory.getMetamodel().getEntities().stream()
                .map(EntityType::getName)
                .collect(Collectors.toSet());
    }
}

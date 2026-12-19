package com.mueve.app;

import com.mueve.app.shared.domain.errorcode.ErrorCode;
import com.mueve.app.shared.domain.exception.DomainException;
import com.mueve.app.shared.infrastructure.persistence.escritura.EntidadEscrituraBase;
import com.mueve.app.shared.infrastructure.persistence.escritura.RepositorioEscritura;
import com.mueve.app.shared.infrastructure.persistence.lectura.EntidadLecturaBase;
import com.mueve.app.shared.infrastructure.persistence.lectura.RepositorioLectura;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import jakarta.persistence.Entity;

import static com.tngtech.archunit.base.DescribedPredicate.alwaysTrue;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.constructors;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

/**
 * Reglas de arquitectura (DDD + puertos y adaptadores + CQRS + vertical slices) verificadas en cada build.
 */
@AnalyzeClasses(packages = "com.mueve.app", importOptions = ImportOption.DoNotIncludeTests.class)
class ArquitecturaTest {

    @ArchTest
    static final ArchRule elDominioNoDependeDeInfraestructuraNiFrameworks = noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "..infrastructure..", "org.springframework..", "jakarta.persistence..", "org.hibernate..")
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule lasEntidadesJpaVivenEnInfraestructuraDePersistencia = classes()
            .that().areAnnotatedWith(Entity.class)
            .should().resideInAPackage("..infrastructure.persistence..");

    @ArchTest
    static final ArchRule lasEntidadesDeEscrituraVivenEnElLadoDeComandos = classes()
            .that().areAnnotatedWith(Entity.class).and().areAssignableTo(EntidadEscrituraBase.class)
            .should().resideInAPackage("..command..");

    @ArchTest
    static final ArchRule lasVistasDeLecturaVivenEnElLadoDeConsultas = classes()
            .that().areAnnotatedWith(Entity.class).and().areAssignableTo(EntidadLecturaBase.class)
            .should().resideInAPackage("..query..");

    @ArchTest
    static final ArchRule todaEntidadPerteneceAUnLadoDeCqrs = classes()
            .that().areAnnotatedWith(Entity.class)
            .should().beAssignableTo(EntidadEscrituraBase.class)
            .orShould().beAssignableTo(EntidadLecturaBase.class);

    /**
     * Solo el mapper de su paquete construye una entidad: nadie fuera de la persistencia puede
     * armar una fila saltándose el modelo de dominio.
     */
    @ArchTest
    static final ArchRule lasEntidadesJpaNoTienenConstructoresPublicos = constructors()
            .that().areDeclaredInClassesThat().areAnnotatedWith(Entity.class)
            .should().notBePublic();

    /**
     * Los mappers son un detalle del adaptador de persistencia: los usa solo el adaptador de su paquete.
     */
    @ArchTest
    static final ArchRule losMappersDePersistenciaNoSonPublicos = classes()
            .that().resideInAPackage("..infrastructure.persistence..")
            .and().haveSimpleNameEndingWith("Mapper")
            .should().notBePublic()
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule losRepositoriosDeEscrituraVivenEnElLadoDeComandos = classes()
            .that().areInterfaces().and().areAssignableTo(RepositorioEscritura.class)
            .and().doNotHaveFullyQualifiedName(RepositorioEscritura.class.getName())
            .should().resideInAPackage("..command..infrastructure.persistence..");

    @ArchTest
    static final ArchRule losRepositoriosDeLecturaVivenEnElLadoDeConsultas = classes()
            .that().areInterfaces().and().areAssignableTo(RepositorioLectura.class)
            .and().doNotHaveFullyQualifiedName(RepositorioLectura.class.getName())
            .should().resideInAPackage("..query..infrastructure.persistence..");

    @ArchTest
    static final ArchRule lasConsultasNoDependenDelLadoDeComandos = noClasses()
            .that().resideInAPackage("..query..")
            .should().dependOnClassesThat().resideInAPackage("..command..");

    @ArchTest
    static final ArchRule losComandosNoDependenDelLadoDeConsultas = noClasses()
            .that().resideInAPackage("..command..")
            .should().dependOnClassesThat().resideInAPackage("..query..");

    @ArchTest
    static final ArchRule losBoundedContextsNoDependenEntreSi = slices()
            .matching("com.mueve.app.(*)..")
            .should().notDependOnEachOther()
            .ignoreDependency(alwaysTrue(), resideInAPackage("com.mueve.app.shared.."));

    /** Toda excepción del dominio lleva un {@code ErrorCode}: el manejador global sabe cómo responderla. */
    @ArchTest
    static final ArchRule lasExcepcionesDelDominioExtiendenDomainException = classes()
            .that().resideInAPackage("..domain..").and().areAssignableTo(RuntimeException.class)
            .should().beAssignableTo(DomainException.class);

    /**
     * Los códigos de error son enums que implementan {@code ErrorCode} en el paquete
     * {@code shared.domain.errorcode} de su bounded context (o del shared kernel, si son generales).
     */
    @ArchTest
    static final ArchRule losCodigosDeErrorSonEnumsEnElPaqueteErrorcode = classes()
            .that().implement(ErrorCode.class)
            .should().beEnums()
            .andShould().resideInAPackage("..shared.domain.errorcode..")
            .andShould().haveSimpleNameEndingWith("ErrorCode");
}

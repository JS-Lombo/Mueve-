package com.mueve.app.shared.domain.errorcode;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Revisa juntos los enums de códigos de error de todos los bounded contexts: como cada contexto tiene el
 * suyo, aquí se comprueba que entre todos no repitan un código (el cliente solo recibe el nombre).
 */
class ErrorCodeTest {

    private static final List<ErrorCode> TODOS_LOS_CODIGOS = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages("com.mueve.app")
            .stream()
            .filter(clase -> clase.isEnum() && clase.isAssignableTo(ErrorCode.class))
            .map(JavaClass::reflect)
            .flatMap(enumDeCodigos -> Arrays.stream(enumDeCodigos.getEnumConstants()))
            .map(ErrorCode.class::cast)
            .toList();

    @Test
    void encuentraLosEnumsDeCadaBoundedContext() {
        assertThat(TODOS_LOS_CODIGOS).extracting(codigo -> codigo.getClass().getSimpleName()).contains(
                "ComunErrorCode", "AutenticacionErrorCode", "AutorizacionErrorCode", "ConductorErrorCode");
    }

    @Test
    void cadaCodigoTieneUnEstadoHttpDeErrorYUnaDescripcion() {
        assertThat(TODOS_LOS_CODIGOS).allSatisfy(codigo -> {
            assertThat(codigo.getEstadoHttp()).as(codigo.name()).isBetween(400, 599);
            assertThat(codigo.getDescripcion()).as(codigo.name()).isNotBlank();
        });
    }

    @Test
    void ningunCodigoSeRepiteEntreBoundedContexts() {
        Map<String, List<String>> repetidos = TODOS_LOS_CODIGOS.stream()
                .collect(Collectors.groupingBy(ErrorCode::name,
                        Collectors.mapping(codigo -> codigo.getClass().getSimpleName(), Collectors.toList())))
                .entrySet().stream()
                .filter(entrada -> entrada.getValue().size() > 1)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        assertThat(repetidos).as("códigos repetidos y los enums que los declaran").isEmpty();
    }
}

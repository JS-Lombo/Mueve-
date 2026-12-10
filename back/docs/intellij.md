# Configuración de IntelliJ IDEA

## Abrir el proyecto

1. `File > Open…` y elegir la **carpeta raíz del repositorio** (`Mueve/`).
   El `pom.xml` de la raíz es un agregador que importa `back/` como módulo Maven.
2. Si IntelliJ pregunta, elegir **Load Maven Project**. Si no, clic derecho sobre `pom.xml` → *Add as Maven Project*.
3. Pestaña Maven → **Reload All Maven Projects**.

> Antes las fuentes estaban marcadas desde `back/src`, por eso IntelliJ generaba paquetes como
> `main.java.com.mueve...` y el proyecto no compilaba. Con la importación Maven las raíces correctas son
> `back/src/main/java` y `back/src/test/java`.

## JDK

El proyecto usa **Java 21** (LTS). Spring Boot 4.2 lo soporta.

1. `File > Project Structure > SDKs > + > Download JDK…` → versión **21**, proveedor *Eclipse Temurin*.
2. Nombrar el SDK `21` (es el nombre que espera `.idea/misc.xml`) y seleccionarlo en *Project*.
3. `Settings > Build, Execution, Deployment > Build Tools > Maven > Runner > JRE`: *Use Project JDK*.

Mientras tanto, un JDK más nuevo (p. ej. 24) también compila, porque Maven usa `--release 21`.

## Procesadores de anotaciones

`Settings > Build, Execution, Deployment > Compiler > Annotation Processors`:
**Enable annotation processing** → *Obtain processors from project classpath*.
Necesario para Lombok, MapStruct y QueryDSL (genera las clases `Q*` en `target/generated-sources/annotations`).

Instalar/activar el plugin **Lombok** si no está.

## Codificación

UTF-8 para todo el proyecto (`.idea/encodings.xml`), necesario por los textos en español.

## Archivos de `.idea` versionados

Solo `misc.xml`, `encodings.xml`, `vcs.xml` (y `codeStyles/` si se agrega). El resto (`workspace.xml`,
`*.iml`, `modules.xml`…) es personal y está en `.gitignore`.

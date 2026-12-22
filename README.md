# Mueve

Plataforma de envíos que conecta **clientes** con **conductores**, con gestión de **pagos**.

## Backend (`back/`)

| | |
|---|---|
| Lenguaje | Java 21 |
| Framework | Spring Boot 4.2 (Web MVC, Data JPA, Security, Validation, Mail, Actuator) |
| Base de datos | PostgreSQL 17 ×2 (CQRS: escritura + lectura), migraciones con Flyway |
| Persistencia | Hibernate 7, QueryDSL (OpenFeign), MapStruct, Lombok |
| Observabilidad | Datadog (APM con dd-java-agent, métricas por DogStatsD, logs JSON) |
| Pruebas | JUnit 6, AssertJ, Mockito, Testcontainers, ArchUnit, JaCoCo |

### Arquitectura

DDD + screaming architecture + vertical slices + puertos y adaptadores + CQRS.

Bounded contexts: `autenticacion`, `autorizacion`, `cliente`, `conductor`, `envios`, `pagos`.

### Arranque rápido

```powershell
cd back; docker compose up -d
```

```powershell
cd back; .\mvnw.cmd spring-boot:run
```

```powershell
cd back; .\mvnw.cmd verify
```

`verify` ejecuta pruebas unitarias, de arquitectura y de integración (requiere Docker).

### Documentación

- [Arquitectura](back/docs/arquitectura.md): paquetes, modelo vs. entidad, SOLID, nombres, checklist de caso de uso.
- [Modelo de dominio](back/docs/modelo-dominio.md): agregados, Value Objects, estados y decisiones.
- [Persistencia CQRS](back/docs/persistencia-cqrs.md): las dos bases de datos y sus convenciones.
- [Autenticación y sesión](back/docs/autenticacion.md): token de acceso JWT, claves de firma y sesión.
- [Pruebas](back/docs/pruebas.md): unitarias, integración y arquitectura.
- [Observabilidad con Datadog](back/docs/observabilidad-datadog.md)
- [Configuración de IntelliJ IDEA](back/docs/intellij.md)
- [Guía de contribución](back/docs/contribucion.md)

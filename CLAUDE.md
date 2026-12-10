# Mueve: instrucciones para agentes

Backend en `back/` (Spring Boot 4.2, Java 21). Leer `back/docs/arquitectura.md` antes de crear código.

## Reglas
- Arquitectura: DDD + screaming architecture + vertical slices + puertos y adaptadores + CQRS con dos bases (escritura/lectura). Respetar SOLID.
- Nombres de negocio en español (paquetes, clases, métodos, variables, endpoints); capas técnicas en inglés (`domain`, `infrastructure`, `command`, `query`, `shared`).
- El comportamiento vive en el **modelo de dominio**; las entidades JPA (`*Entity`) no tienen lógica.
- Escritura: entidades en `..command..infrastructure.persistence`, repos extienden `RepositorioEscritura`. Lectura: `..query..infrastructure.persistence`, repos extienden `RepositorioLectura`.
- Cada caso de uso o query nuevo lleva **pruebas unitarias (`*Test`) y de integración (`*IT`)** en el mismo cambio.
- Cambios de esquema: migración Flyway en `db/migration/escritura` o `db/migration/lectura` (Hibernate solo valida).
- Ramas pequeñas: una rama `<tipo>/<kebab-case>` por cada cambio con sentido propio (un agregado, una pieza de infraestructura, docs), con commits chicos, para mergear a `develop` en PRs pequeños. Si depende de una rama aún no mergeada, se apila sobre ella. Cada rama debe compilar y pasar `verify` por sí sola.
- Commits: Conventional Commits en español, autor Juan Sebastian Lombo (la configuración git del repo), sin líneas de co-autoría.

## Comandos
- `cd back; .\mvnw.cmd test`: unitarias + arquitectura.
- `cd back; .\mvnw.cmd verify`: todo, incluida integración (requiere Docker).
- `cd back; docker compose up -d`: PostgreSQL de escritura (5432) y lectura (5433).

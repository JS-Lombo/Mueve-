# Persistencia: CQRS con dos bases de datos PostgreSQL

| | Escritura (comandos) | Lectura (consultas) |
|---|---|---|
| Base de datos | `mueve_escritura` (puerto local 5434) | `mueve_lectura` (puerto local 5433) |
| Propósito | Modelo transaccional, **fuente de verdad** | Vistas desnormalizadas, optimizadas para consultar |
| Entidades | `@Entity` en paquetes `..command..`, extienden `EntidadEscrituraBase` | `@Entity @Immutable` en paquetes `..query..`, extienden `EntidadLecturaBase` |
| Repositorios | extienden `RepositorioEscritura<T, ID>` (JpaRepository completo) | extienden `RepositorioLectura<T, ID>` (solo lecturas) |
| Transacciones | `@TransaccionEscritura` | `@TransaccionLectura` (readOnly) |
| Migraciones | `src/main/resources/db/migration/escritura` | `src/main/resources/db/migration/lectura` |
| Configuración | `PersistenciaEscrituraConfig` (**@Primary**) | `PersistenciaLecturaConfig` |

> La base de escritura usa el puerto **5434** (no el 5432 por defecto) para no chocar con un PostgreSQL
> instalado en Windows, que suele ocupar el 5432. Dentro del contenedor sigue siendo el 5432.

## Cómo se decide a qué base va cada cosa

No hay que registrar nada a mano:

- **Entidades**: cada `EntityManagerFactory` escanea su lado por paquete
  (`com.mueve.app.**.command` / `com.mueve.app.**.query`).
- **Repositorios**: cada `@EnableJpaRepositories` incluye solo las interfaces que extienden su
  interfaz base (`RepositorioEscritura` / `RepositorioLectura`).

`PersistenciaCqrsIT` verifica este cableado contra dos PostgreSQL reales.

## Esquemas

Cada bounded context tiene su propio **esquema** PostgreSQL (`autenticacion`, `autorizacion`,
`cliente`, `conductor`, `envios`, `pagos`) en ambas bases. Las tablas de lectura se llaman `vista_<agregado>`.

Columnas comunes:

- Escritura: `id UUID` (lo asigna el dominio), `version` (bloqueo optimista), `creado_en`, `actualizado_en`.
- Lectura: `id UUID`, `actualizado_en`.

Hibernate corre con `ddl-auto=validate`: **el esquema lo gobierna Flyway**, Hibernate solo valida.

## Sincronización escritura → lectura (pendiente)

Todavía no hay casos de uso, así que la base de lectura no se alimenta. El plan recomendado:

1. El modelo de dominio registra **eventos de dominio** (`EnvioSolicitado`, ...).
2. El handler los guarda en una tabla **outbox** dentro de la misma transacción de escritura.
3. Un **proyector** por vista consume el outbox y actualiza las tablas `vista_*` de la base de lectura
   (idempotente, usando `id` + `actualizado_en`).

Hasta entonces, la consistencia entre bases es eventual por diseño.

## Configuración

`application.yaml`, sección `mueve.persistencia` (validada al arrancar por `PersistenciaProperties`):

```yaml
mueve:
  persistencia:
    escritura:
      url: ${MUEVE_DB_ESCRITURA_URL:jdbc:postgresql://localhost:5434/mueve_escritura}
      usuario: ${MUEVE_DB_ESCRITURA_USUARIO:mueve}
      contrasena: ${MUEVE_DB_ESCRITURA_CONTRASENA:mueve}
      pool-maximo: 10
      mostrar-sql: false
    lectura: { ...igual, puerto 5433, base mueve_lectura }
```

Levantar las bases locales:

```powershell
cd back; docker compose up -d
```

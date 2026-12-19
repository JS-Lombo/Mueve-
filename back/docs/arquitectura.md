# Arquitectura del backend de Mueve

El backend combina cinco ideas que se refuerzan entre sí:

| Idea | Qué aporta | Dónde se ve |
|---|---|---|
| **DDD** (Domain-Driven Design) | El código se organiza por **bounded contexts** y **agregados** del negocio | `autenticacion`, `autorizacion`, `cliente`, `conductor`, `envios`, `pagos` |
| **Screaming architecture** | Los nombres de paquetes, clases, métodos y endpoints "gritan" el negocio, no el framework | `envios.envio.command.solicitar`, `SolicitarEnvioHandler`, `solicitarEnvio(...)` |
| **Vertical slices** | Cada caso de uso / consulta es un paquete autocontenido (controlador + comando + handler) | `command/<caso_de_uso>/`, `query/<consulta>/` |
| **Puertos y adaptadores** (hexagonal) | El dominio define interfaces (puertos); la infraestructura las implementa (adaptadores) | `command/shared/domain` ↔ `command/shared/infrastructure` |
| **CQRS** | Escritura y lectura separadas, cada una con **su propia base de datos** PostgreSQL | `..command..` → BD escritura, `..query..` → BD lectura |

## 1. Estructura de paquetes

```
com.mueve.app
├── MueveApplication.java                 # arranque (paquete raíz => escanea todo)
├── shared/                                # Shared kernel transversal
│   ├── domain/
│   │   ├── errorcode/                     # ErrorCode (contrato) y ComunErrorCode (códigos generales)
│   │   ├── exception/                     # DomainException (base de todas), ValorInvalidoException
│   │   └── vo/Valores                     # utilidades para Value Objects
│   └── infrastructure/
│       ├── persistence/                   # configuración CQRS (ver persistencia-cqrs.md)
│       │   ├── escritura/                 # DataSource, EMF, TM, Flyway, RepositorioEscritura...
│       │   └── lectura/                   # DataSource, EMF, TM, Flyway, RepositorioLectura...
│       ├── evento/PublicadorDeEventosSpring  # adaptador del puerto PublicadorDeEventos
│       ├── reloj/ConfiguracionDeReloj     # Clock de la aplicación (hora de Argentina)
│       ├── security/ConfiguracionDeSeguridad  # API sin sesión; registro público
│       └── web/ManejadorGlobalDeExcepciones  # excepción -> respuesta problem+json con su código
│
└── <bounded_context>/                     # p. ej. envios
    ├── shared/                            # shared kernel DEL contexto (VOs, excepciones del contexto)
    │   └── domain/
    │       ├── errorcode/<Contexto>ErrorCode  # p. ej. ConductorErrorCode: los códigos de error del contexto
    │       └── ...
    └── <agregado>/                        # p. ej. envio
        ├── command/                       # ===== LADO DE ESCRITURA =====
        │   ├── <caso_de_uso>/             # vertical slice, p. ej. solicitar/
        │   │   ├── SolicitarEnvioController.java     (adaptador de entrada HTTP)
        │   │   ├── SolicitarEnvioCommand.java        (record inmutable con los datos)
        │   │   └── SolicitarEnvioHandler.java        (caso de uso, @TransaccionEscritura)
        │   └── shared/                    # lo que comparten los slices de escritura del agregado
        │       ├── domain/
        │       │   ├── Envio.java                      (MODELO con comportamiento)
        │       │   ├── EnvioRepositorio.java           (PUERTO de salida)
        │       │   └── vo/, event/, exception/
        │       └── infrastructure/persistence/
        │           ├── EnvioEntity.java                (ENTIDAD JPA, sin comportamiento)
        │           ├── EnvioJpaRepository.java         (Spring Data, extiende RepositorioEscritura)
        │           ├── EnvioMapper.java                (modelo <-> entidad, de paquete)
        │           └── EnvioRepositorioAdapter.java    (ADAPTADOR: implementa EnvioRepositorio)
        └── query/                         # ===== LADO DE LECTURA =====
            ├── <consulta>/                # vertical slice, p. ej. consultar_por_id/
            │   ├── ConsultarEnvioPorIdController.java
            │   ├── ConsultarEnvioPorIdQuery.java
            │   └── ConsultarEnvioPorIdHandler.java     (@TransaccionLectura)
            └── shared/infrastructure/persistence/
                ├── VistaEnvioEntity.java               (modelo de lectura, @Immutable)
                └── VistaEnvioJpaRepository.java        (extiende RepositorioLectura: solo lectura)
```

> Convención de nombres de paquetes: minúsculas y sin guiones bajos cuando sea posible
> (`usuariosistema`), como exige la convención de Java. Las capas técnicas van en inglés
> (`domain`, `infrastructure`, `command`, `query`, `shared`) y **todo lo de negocio en español**.

## 2. Modelo vs. entidad

- **Modelo de dominio** (`Envio`): clase con **comportamiento** (`envio.asignarConductor(...)`,
  `envio.marcarComoEntregado()`), protege sus invariantes y usa Value Objects. No conoce JPA ni Spring.
- **Entidad JPA** (`EnvioEntity`): solo la forma de la fila en la tabla. Sin lógica de negocio.
  Su constructor es **de paquete**: solo la construye el mapper de su mismo paquete.
- **Mapper**: traduce modelo ↔ entidad dentro del adaptador. Es una clase **de paquete**;
  lo único público del paquete de persistencia es el adaptador que implementa el puerto del dominio.

`ArquitecturaTest` hace fallar el build si una entidad tiene un constructor público o un mapper es público.

Así el dominio puede evolucionar sin arrastrar anotaciones de persistencia (y viceversa).

## 3. Flujo de un caso de uso (comando)

```
HTTP ─► SolicitarEnvioController ─► SolicitarEnvioHandler ─► Envio (modelo) ─► EnvioRepositorio (puerto)
                                                                                   │
                                          EnvioRepositorioAdapter (adaptador) ◄────┘
                                                   │
                                   EnvioMapper + EnvioJpaRepository ─► BD ESCRITURA
```

## 4. Flujo de una consulta (query)

```
HTTP ─► ConsultarEnvioPorIdController ─► ConsultarEnvioPorIdHandler ─► VistaEnvioJpaRepository ─► BD LECTURA
```

Las consultas **nunca** tocan el modelo de dominio ni la base de escritura.

## 5. Principios SOLID aplicados

| Principio | Cómo se aplica |
|---|---|
| **S** – Responsabilidad única | Un handler por caso de uso; controlador, handler, modelo, entidad y mapper son clases distintas |
| **O** – Abierto/cerrado | Un caso de uso nuevo es un paquete nuevo (`command/<nuevo>/`), sin modificar los existentes |
| **L** – Sustitución de Liskov | Los adaptadores cumplen exactamente el contrato del puerto; las pruebas unitarias usan dobles del puerto |
| **I** – Segregación de interfaces | `RepositorioLectura` solo expone lecturas; los puertos son pequeños y específicos del agregado |
| **D** – Inversión de dependencias | El dominio define los puertos; la infraestructura depende del dominio, nunca al revés |

## 6. Reglas verificadas automáticamente

`src/test/java/com/mueve/app/ArquitecturaTest.java` (ArchUnit) falla el build si:

1. Algo en `..domain..` depende de `..infrastructure..`, Spring, JPA o Hibernate.
2. Una `@Entity` vive fuera de `..infrastructure.persistence..`.
3. Una entidad de escritura vive fuera de `..command..` o una vista de lectura fuera de `..query..`.
4. Una entidad no extiende `EntidadEscrituraBase` ni `EntidadLecturaBase`.
5. Un repositorio de escritura/lectura está en el lado equivocado.
6. `query` depende de `command` o viceversa.
7. Un bounded context depende de otro (solo pueden compartir `com.mueve.app.shared`).
8. Una excepción del dominio no extiende `DomainException`, o un código de error no es un enum `*ErrorCode` en
   un paquete `shared.domain.errorcode` (ver sección 9).

## 7. Screaming architecture: guía de nombres

| Elemento | Patrón | Ejemplo |
|---|---|---|
| Paquete de caso de uso | verbo en infinitivo | `command/solicitar`, `command/cancelar` |
| Comando | `<Verbo><Agregado>Command` | `SolicitarEnvioCommand` |
| Handler | `<Verbo><Agregado>Handler` | `SolicitarEnvioHandler` |
| Método del handler | verbo de negocio | `solicitarEnvio(command)` (no `execute`, `process`) |
| Controlador | `<Verbo><Agregado>Controller` | `SolicitarEnvioController` |
| Endpoint | recurso de negocio | `POST /envios`, `POST /envios/{id}/cancelacion` |
| Query | `Consultar<...>Query` | `ConsultarEnvioPorIdQuery` |
| Variable | sustantivo del dominio | `envioSolicitado`, no `obj`, `data`, `dto1` |
| Prueba | `debe<Comportamiento>` | `debeRechazarEnvioSinDireccionDeDestino` |

## 8. Cómo agregar un caso de uso (checklist)

1. Crear el paquete `command/<caso_de_uso>/` (o `query/<consulta>/`).
2. Comando/Query como `record` inmutable con validaciones de entrada.
3. Comportamiento en el **modelo de dominio**, no en el handler ni en la entidad.
4. Handler anotado con `@TransaccionEscritura` (o `@TransaccionLectura`) que solo orquesta.
5. Si hace falta, un puerto nuevo en `domain` y su adaptador en `infrastructure`.
6. Migración Flyway nueva si cambia el esquema (`db/migration/escritura` o `lectura`).
7. **Pruebas obligatorias** (ver `pruebas.md`):
   - Unitaria del modelo y del handler (`*Test.java`, sin Spring, con dobles de los puertos).
   - Integración del slice completo (`*IT.java`, con Testcontainers).

## 9. Errores y códigos de error

Toda excepción de la aplicación extiende **directamente** `DomainException` y se crea con un código de error,
que define **el código** que recibe el cliente y **el estado HTTP**.

Los códigos no están en un único enum: **cada bounded context tiene el suyo**, en su
`shared/domain/errorcode`, que implementa el contrato `ErrorCode` del shared kernel:

| Enum | Paquete | Ejemplos |
|---|---|---|
| `ComunErrorCode` | `shared.domain.errorcode` | `VALOR_INVALIDO`, `NO_AUTENTICADO`, `ERROR_INTERNO` (generales) |
| `AutenticacionErrorCode` | `autenticacion.shared.domain.errorcode` | `USUARIO_NO_ENCONTRADO`, `EDAD_MINIMA_NO_CUMPLIDA` |
| `AutorizacionErrorCode` | `autorizacion.shared.domain.errorcode` | `ROL_SIN_PERMISOS`, `USUARIO_SISTEMA_SIN_ROLES` |
| `ConductorErrorCode` | `conductor.shared.domain.errorcode` | `CONDUCTOR_CON_ANTECEDENTES` |

```java
// conductor/shared/domain/errorcode/ConductorErrorCode.java
public enum ConductorErrorCode implements ErrorCode {
    CONDUCTOR_CON_ANTECEDENTES(422, "El conductor registra antecedentes penales"),
    ...
}

// excepción del contexto, con un mensaje concreto
public class ConductorConAntecedentesException extends DomainException {
    public ConductorConAntecedentesException(ConductorId id) {
        super(ConductorErrorCode.CONDUCTOR_CON_ANTECEDENTES, "No se puede aprobar al conductor " + id + "...");
    }
}
```

`ManejadorGlobalDeExcepciones` responde en formato RFC 9457 (`application/problem+json`):

```json
{ "status": 422, "title": "El conductor registra antecedentes penales",
  "detail": "No se puede aprobar al conductor ...", "codigo": "CONDUCTOR_CON_ANTECEDENTES" }
```

- `ValorInvalidoException` agrega la propiedad `campo` con el dato que falló.
- Los errores de Spring MVC (JSON mal formado, ruta inexistente, método no permitido) conservan su estado y
  reciben `SOLICITUD_INVALIDA`, `RUTA_NO_ENCONTRADA` o `METODO_NO_PERMITIDO`.
- Cualquier otro error responde `ERROR_INTERNO` (500) sin exponer el detalle, que queda en el log.

Para un error nuevo: agregar el valor al enum `<Contexto>ErrorCode` de su bounded context (con su estado y
descripción) y una excepción que lo use. Un contexto nuevo crea su propio enum en `shared/domain/errorcode`.

- `ArquitecturaTest` falla si una excepción del dominio no extiende `DomainException`, o si un código de error
  no es un enum terminado en `ErrorCode` dentro de un paquete `shared.domain.errorcode`.
- `ErrorCodeTest` revisa juntos todos los enums: cada código tiene estado 4xx/5xx y descripción, y **ningún
  nombre se repite entre contextos**, porque el cliente solo recibe el nombre.

## 10. Comunicación entre bounded contexts

Un bounded context no puede usar clases de otro (`ArquitecturaTest`). Cuando uno necesita que otro reaccione,
publica un **evento de integración** del shared kernel (`shared/domain/evento`) por el puerto
`PublicadorDeEventos`, y el otro lo escucha con `@EventListener` en un slice propio:

```
autenticacion: RegistrarClienteConGoogleHandler ──PersonaRegistrada(usuarioId, CLIENTE)──►
autorizacion:  OtorgarAccesoInicialHandler (crea UsuarioSistema con el rol CLIENTE)
```

- El adaptador (`PublicadorDeEventosSpring`) usa los eventos de Spring: el suscriptor corre en el mismo hilo y
  la misma transacción de escritura, así que si falla se deshace todo.
- El evento lleva solo identificadores y tipos del shared kernel (`UsuarioId`, `PerfilDeAcceso`).
- Cuando haga falta procesarlo de forma asíncrona o en otro servicio, se cambia el adaptador (outbox) sin tocar
  los casos de uso.

## 11. Seguridad HTTP

`ConfiguracionDeSeguridad` (`shared/infrastructure/security`): API sin sesión (`STATELESS`), sin CSRF ni
formularios. Solo son públicas `POST /api/autenticacion/registro/**` y `/actuator/health`; el resto exige
autenticación y responde `401 NO_AUTENTICADO` o `403 ACCESO_DENEGADO` en el mismo formato problem+json.
La emisión y validación del token propio de Mueve (JWT) se agrega en un cambio posterior.


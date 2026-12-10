# Modelo de dominio

## Mapa de contextos (actual)

```
 autenticacion                 autorizacion                    conductor (pendiente)
┌──────────────────┐   1 : 1  ┌──────────────────────┐        ┌──────────────────┐  1 : 1  ┌──────────┐
│ Usuario (persona)│◄─────────│ UsuarioSistema       │        │ Conductor        │◄────────│ Vehiculo │
│  UsuarioId       │ usuarioId│  estado, permisos    │        │  usuarioId       │         └──────────┘
└──────────────────┘          └──────────────────────┘        └──────────────────┘
        ▲                                                             │ usuarioId
        └─────────────────────────────────────────────────────────────┘
```

Regla: **los agregados se referencian por identidad, nunca por objeto**. `UsuarioId` vive en el
shared kernel (`com.mueve.app.shared.domain.identificador`) para que otros contextos lo usen sin
depender de `autenticacion`. Entre bounded contexts no hay claves foráneas: la relación 1 a 1 la
garantiza una restricción `UNIQUE` en la columna `usuario_id`, más la validación del caso de uso.

## Bloques compartidos (`shared.domain`)

| Tipo | Para qué |
|---|---|
| `RaizDeAgregado` | Base de los agregados: acumula eventos de dominio (`extraerEventos()`) y guarda la `version` de concurrencia optimista (`null` = nuevo) |
| `EventoDeDominio` | Contrato de los eventos (`ocurridoEn()`); se publicarán con outbox para alimentar la base de lectura |
| `ValorInvalidoException` | Dato mal formado (lo lanzan los Value Objects) |
| `ReglaDeNegocioException` | Regla de negocio violada (p. ej. transición de estado no permitida) |
| `Valores` | Normalización de textos y `requerido(campo, valor)` |

## `Usuario` (bounded context `autenticacion`)

La **persona** que usa Mueve, sin decidir si es cliente o conductor.

| Atributo | Value Object | Reglas |
|---|---|---|
| `id` | `UsuarioId` | UUID obligatorio |
| `nombre` | `NombreUsuarioVO` | 2–50 caracteres, letras, espacios, `'`, `.`, `-` |
| `apellido` | `ApellidoUsuarioVO` | mismas reglas que el nombre |
| `documentoIdentidad` | `DocumentoIdentidadVO` (`TipoDocumento` + número) | 5–20 caracteres sin puntos ni guiones; CC y TI solo dígitos; CE y pasaporte alfanuméricos. **Inmutable** |
| `correoElectronico` | `CorreoElectronicoVO` | formato válido, máx. 254, en minúsculas. **Único** |
| `telefono` | `TelefonoVO` | E.164: `+` opcional y 7–15 dígitos |
| `fechaNacimiento` | `FechaNacimientoVO` | no futura, máx. 120 años. **Inmutable** |

Comportamiento: `registrar(...)` (emite `UsuarioRegistrado`), `actualizarNombreCompleto`,
`cambiarCorreoElectronico` (emite `CorreoElectronicoDeUsuarioCambiado` si cambia), `cambiarTelefono`,
`nombreCompleto()`, `edadEn(fecha)`. Puerto: `UsuarioRepositorio`.

Unicidad: correo y (tipo, número) de documento tienen `UNIQUE` en BD; el caso de uso de registro
debe consultar `existeConCorreoElectronico` / `existeConDocumentoIdentidad` antes de guardar.

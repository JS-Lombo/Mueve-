# Modelo de dominio

## Mapa de contextos (actual)

```
 autenticacion                 autorizacion                    conductor           
┌──────────────────┐   1 : 1  ┌──────────────────────┐        ┌──────────────────┐  1 : 1  ┌──────────┐
│ Usuario (persona)│◄─────────│ UsuarioSistema       │        │ Conductor        │◄────────│ Vehiculo │
│  UsuarioId       │ usuarioId│  estado, roles       │        │  usuarioId       │         └──────────┘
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
| `DomainException` | Base de todas las excepciones; lleva un `ErrorCode` del enum de su bounded context |
| `ErrorCode` / `ComunErrorCode` | Contrato de los códigos de error y los códigos generales (ver `arquitectura.md`, sección 9) |
| `Valores` | Normalización de textos y `requerido(campo, valor)` |

## `Usuario` (bounded context `autenticacion`)

La **persona** que usa Mueve, sin decidir si es cliente o conductor.

| Atributo | Value Object | Reglas |
|---|---|---|
| `id` | `UsuarioId` | UUID obligatorio |
| `nombre` | `NombreUsuarioVO` | 2–50 caracteres, letras, espacios, `'`, `.`, `-` |
| `apellido` | `ApellidoUsuarioVO` | mismas reglas que el nombre |
| `documentoIdentidad` | `DocumentoIdentidadVO` (`TipoDocumento` + número) | `DNI` (argentinos y extranjeros con residencia): 7 u 8 dígitos; `PASAPORTE` (extranjeros sin DNI): 6–20 letras o dígitos. Se guarda sin puntos, espacios ni guiones. **Inmutable** |
| `correoElectronico` | `CorreoElectronicoVO` | formato válido, máx. 254, en minúsculas. **Único** |
| `telefono` | `TelefonoVO` | Celular argentino, guardado como `+549` + 10 dígitos (código de área y número). Acepta `011 2345-6789`, `+54 9 11 2345 6789`, etc.; no admite el `15` ni números de otros países |
| `fechaNacimiento` | `FechaNacimientoVO` | no futura, máx. 120 años. **Inmutable** |
| `cuentaGoogle` (opcional) | `IdentificadorGoogleVO` | `sub` del ID token de Google. **Único e inmutable** |

Comportamiento: `registrar(...)` (emite `UsuarioRegistrado`), `registrarConGoogle(...)` (exige
`EDAD_MINIMA` = 18 años, si no lanza `EdadMinimaNoCumplidaException`), `actualizarNombreCompleto`,
`cambiarCorreoElectronico` (emite `CorreoElectronicoDeUsuarioCambiado` si cambia), `cambiarTelefono`,
`nombreCompleto()`, `edadEn(fecha)`. Puerto: `UsuarioRepositorio`.

Unicidad: correo, (tipo, número) de documento y cuenta de Google tienen `UNIQUE` en BD; el caso de uso
de registro consulta `existeConCuentaGoogle`, `existeConCorreoElectronico` y `existeConDocumentoIdentidad`
antes de guardar.

### Dónde va el registro de cada app

Registrarse crea la **cuenta de la persona** (`Usuario`), no un cliente ni un conductor. Por eso
`RegistrarCuentaDeCliente` y `RegistrarCuentaDeConductor` están en `autenticacion`, dueño de esos datos. El
`Conductor` nace después, en el bounded context `conductor`, cuando la persona presenta su documentación. Si
`cliente` llega a tener datos propios, los crea escuchando `PersonaRegistrada`.

### Registro de clientes con Google

`POST /api/autenticacion/registro/cliente` (público, lo llama la app de clientes):

```json
{ "tokenGoogle": "<ID token>", "tipoDocumento": "DNI", "numeroDocumento": "30111222",
  "telefono": "+5491123456789", "fechaNacimiento": "1995-04-12", "nombre": null, "apellido": null }
```

1. `VerificadorDeCuentaGoogle` valida el token (firma, emisor, audiencia = IDs de cliente de las apps en
   `MUEVE_GOOGLE_CLIENT_IDS`, vencimiento y correo verificado). Del token salen la cuenta, el correo y, si
   no vienen en la solicitud, el nombre y el apellido.
2. Rechaza la cuenta de Google, el correo o el documento si ya están registrados (409).
3. `Usuario.registrarConGoogle` exige 18 años, con la fecha de hoy en hora de Argentina.
4. Publica `PersonaRegistrada(usuarioId, CLIENTE)`. `autorizacion` (`OtorgarAccesoInicialHandler`) crea el
   `UsuarioSistema` con el rol `CLIENTE`, en la **misma transacción**: si falla, no queda nadie registrado
   a medias. Si la persona ya tenía cuenta (un cliente que se hace conductor), le agrega el rol.
5. Responde `201 {"usuarioId": "..."}`.

El rol lo decide el endpoint, nunca la app.

### Registro de conductores con Google

`POST /api/autenticacion/registro/conductor` (público, lo llama la app de conductores). Recibe los mismos datos
y responde igual que el de clientes; los dos comparten `RegistroDePersonaConGoogle`.

| Quién se registra | Qué pasa |
|---|---|
| Persona nueva | Se registra y su cuenta nace con el rol `CONDUCTOR` |
| Persona ya registrada con esa cuenta de Google (un cliente) | Alcanza con `tokenGoogle`: conserva sus datos y su rol, y se le agrega `CONDUCTOR`. Los demás datos que vengan se ignoran |
| Conductor que repite el registro | No cambia nada y recibe el mismo `usuarioId` |
| Persona con la cuenta desactivada o bloqueada | `403 CUENTA_SIN_ACCESO` |

El rol le permite entrar a la app, **no trabajar**: para eso tiene que presentar su documentación y ser habilitado
en el bounded context `conductor`.

### Errores de los registros

| Error | Código | HTTP |
|---|---|---|
| Token inválido o vencido | `TOKEN_GOOGLE_INVALIDO` | 401 |
| Correo de Google sin verificar | `CORREO_GOOGLE_NO_VERIFICADO` | 422 |
| Cuenta, correo o documento repetido | `CUENTA_GOOGLE_YA_REGISTRADA`, `CORREO_ELECTRONICO_YA_REGISTRADO`, `DOCUMENTO_IDENTIDAD_YA_REGISTRADO` | 409 |
| Menor de 18 años | `EDAD_MINIMA_NO_CUMPLIDA` | 422 |
| Dato con formato inválido | `VALOR_INVALIDO` (+ `campo`) | 400 |
| Falta el rol inicial en la base | `ROL_INICIAL_NO_CONFIGURADO` | 500 |

## `UsuarioSistema` (bounded context `autorizacion`)

La **cuenta de la persona dentro de la aplicación**. Aquí viven el estado, los roles y los permisos (no en
`Usuario`), porque bloquear o desactivar el acceso, o cambiar lo que puede hacer, no cambia quién es la persona.

```
ACTIVO ──desactivar()──► DESACTIVADO ──reactivar()──► ACTIVO
ACTIVO / DESACTIVADO ──bloquear(motivo)──► BLOQUEADO ──desbloquear()──► ACTIVO
```

- Solo `ACTIVO` puede operar (`puedeOperar()`).
- Un bloqueo exige `MotivoBloqueoVO` (5–255 caracteres) y solo se levanta con `desbloquear()`: una cuenta
  bloqueada no se puede reactivar ni desactivar.
- Invariante (también como `CHECK` en BD): hay motivo **si y solo si** el estado es `BLOQUEADO`.
- Cada transición emite `EstadoDeUsuarioSistemaCambiado`; una transición no permitida lanza
  `TransicionDeEstadoInvalidaException`.
- **Roles**: la cuenta tiene **al menos un** `RolId` (referencia por identidad al agregado `Rol`).
  `asignarRol` emite `RolAsignadoAUsuarioSistema` si no lo tenía; `retirarRol` emite
  `RolRetiradoDeUsuarioSistema` si lo tenía, y retirar el último lanza `UsuarioSistemaSinRolesException`.
- **Excepciones de permiso**: a una cuenta puntual se le puede quitar o dar un permiso sin tocar su rol,
  que comparten todas las demás. Por ejemplo, que un conductor deje de aceptar viajes mientras se revisa
  un reclamo. Cada `ExcepcionDePermiso` guarda el permiso, el tipo (`CONCEDIDO` o `REVOCADO`) y un
  `MotivoExcepcionDePermisoVO` obligatorio (5–255 caracteres). Hay como máximo una excepción por permiso.
  - `revocarPermiso(permiso, motivo)` emite `PermisoRevocadoAUsuarioSistema`; `concederPermiso(permiso, motivo)`
    emite `PermisoConcedidoAUsuarioSistema`. Cada una reemplaza la excepción contraria del mismo permiso;
    repetir la misma excepción con el mismo motivo no cambia nada.
  - `restablecerPermiso(permiso)` quita la excepción y emite `PermisoRestablecidoEnUsuarioSistema`: la cuenta
    vuelve a tener el permiso solo si sus roles se lo dan.
  - Una excepción sigue vigente aunque cambie el rol: si se revocó un permiso a una cuenta, agregarlo al rol
    no se lo devuelve.
- **Permisos efectivos**: `permisos(rolesCargados)` son los de sus roles, **más los concedidos, menos los
  revocados** (los roles cargados que la cuenta no tiene se ignoran). Así, quitar un permiso de un rol afecta a
  todas las cuentas con ese rol, y una excepción afecta solo a una. `puede(permiso, rolesCargados)` exige además
  que la cuenta pueda operar: una cuenta desactivada o bloqueada no puede nada, aunque tenga el permiso.
- Persistencia de los roles: `autorizacion.usuario_sistema_rol`, con clave foránea a `rol` (mismo bounded
  context): no se puede asignar un rol inexistente ni borrar uno que tenga cuentas.
- Persistencia de las excepciones: `autorizacion.usuario_sistema_excepcion_permiso`, con clave primaria
  (cuenta, permiso) y `CHECK` del tipo.

Puerto: `UsuarioSistemaRepositorio`.

## `Rol` y `Permiso` (bounded context `autorizacion`)

Control de acceso por roles (RBAC): los permisos se asignan **solo a roles**, y una cuenta tiene los
permisos de sus roles.

- **`Permiso`** es un `enum` en `autorizacion.shared.domain`. El catálogo es fijo en el código porque un
  permiso solo tiene efecto si algún caso de uso o endpoint lo comprueba. Catálogo inicial (supuesto, a
  validar): `USUARIO_CONSULTAR`, `USUARIO_DESACTIVAR`, `USUARIO_BLOQUEAR`, `ROL_GESTIONAR`, `ROL_ASIGNAR`,
  `CONDUCTOR_PRESENTAR_DOCUMENTOS`, `CONDUCTOR_REVISAR_DOCUMENTOS`, `CONDUCTOR_HABILITAR`, `ENVIO_CREAR`,
  `ENVIO_CONSULTAR`, `ENVIO_ASIGNAR_CONDUCTOR`,
  `ENVIO_ACTUALIZAR_ESTADO`, `PAGO_CONSULTAR`, `PAGO_REEMBOLSAR`.
- **`Rol`** es un agregado: los roles se crean y se les agregan o quitan permisos en ejecución.

| Atributo | Value Object | Reglas |
|---|---|---|
| `id` | `RolId` (kernel de `autorizacion`) | UUID obligatorio |
| `nombre` | `NombreRolVO` | 3–50 caracteres; se normaliza como código (`conductor líder` → `CONDUCTOR_LIDER`). **Único e inmutable** |
| `descripcion` | `DescripcionRolVO` | 5–255 caracteres |
| `permisos` | `Set<Permiso>` | **Al menos uno** siempre |

Comportamiento: `crear(...)` (emite `RolCreado`), `agregarPermiso` (emite `PermisoAgregadoARol` si no lo
tenía), `quitarPermiso` (emite `PermisoQuitadoDeRol` si lo tenía; quitar el último lanza
`RolSinPermisosException`), `cambiarDescripcion`, `tienePermiso`. Puerto: `RolRepositorio`.

Persistencia: `autorizacion.rol` (`UNIQUE (nombre)`) y `autorizacion.rol_permiso`. Los permisos no llevan
`CHECK` en la base para que agregar uno al `enum` no exija una migración.

### Roles iniciales

La migración `V8` crea los roles con los que se registran las personas. **Los asigna el servidor** según la
app desde la que se registran, nunca un dato que envíe la app:

| Rol | App | Permisos |
|---|---|---|
| `CLIENTE` | app de clientes | `ENVIO_CREAR`, `ENVIO_CONSULTAR`, `PAGO_CONSULTAR` |
| `CONDUCTOR` | app de conductores | `ENVIO_CONSULTAR`, `ENVIO_ACTUALIZAR_ESTADO`, `CONDUCTOR_PRESENTAR_DOCUMENTOS` (`V15`) |
| `REVISOR` (`V17`) | ninguna: es personal de Mueve | `CONDUCTOR_REVISAR_DOCUMENTOS` |

Nadie obtiene `REVISOR` al registrarse. Hasta que exista el caso de uso para asignar roles, se le agrega en la base de
escritura a una persona ya registrada:

```sql
INSERT INTO autorizacion.usuario_sistema_rol (usuario_sistema_id, rol_id)
SELECT id, '0a7c1f5e-3b1d-4c55-9a51-6f2f0c1a0003'
FROM autorizacion.usuario_sistema
WHERE usuario_id = '<id de la persona>';
```

El acceso queda en caché, así que puede tardar un par de minutos en aplicarse.

Un conductor con el rol `CONDUCTOR` solo puede hacer envíos cuando su documentación está aprobada
(`Conductor.puedeRealizarEnviosEn`). Los permisos de cada rol se pueden cambiar en ejecución.

## `Conductor` (bounded context `conductor`)

El **rol de conductor** de una persona: referencia a `UsuarioId` (1 a 1, `UNIQUE (usuario_id)`).
`ConductorId` vive en el shared kernel porque `envios` lo referenciará. Su documentación sigue la normativa
**argentina**.

| Documento | Value Object | Reglas |
|---|---|---|
| Identidad | `IdentidadVO` | `DniVO` (7 u 8 dígitos) y `CuilVO` (prefijo 20/23/24/27, DNI y dígito verificador), que debe contener ese DNI. Únicos. No cambia una vez aprobada |
| Licencia | `LicenciaConducirVO` | Licencia Nacional de Conducir: número de 5–20 dígitos, una o más `ClaseLicencia` (A.1.1…E.1), fecha de vencimiento |
| Antecedentes | `CertificadoAntecedentesVO` | Registro Nacional de Reincidencia: número y fecha de emisión (no futura). Por política de Mueve se acepta **un año** desde su emisión |

### Revisión de cada documento

Que un documento tenga el formato correcto no prueba que sea real. Por eso cada uno se **presenta** y un
**revisor** lo aprueba o lo rechaza por separado. `HistorialDeDocumento` guarda todas las presentaciones con quién
las revisó, cuándo y por qué las rechazó.

- El primer documento es la **identidad**: al presentarla se registra el conductor. La licencia y los antecedentes se
  presentan después, en cualquier orden.
- Cada presentación lleva sus fotos o su PDF, que se guardan fuera de la base (ver [almacenamiento.md](almacenamiento.md)).
- Vale el último documento **aprobado**. Al renovarlo, el anterior sigue valiendo hasta que se apruebe el nuevo.
- Causas de rechazo (`CausaDeRechazo`): `ILEGIBLE`, `DATOS_NO_COINCIDEN`, `VENCIDO`, `NO_AUTENTICO`,
  `REGISTRA_ANTECEDENTES` (solo para el certificado) y `OTRA` (exige un detalle).
- `NO_AUTENTICO` y `REGISTRA_ANTECEDENTES` son **graves**: dejan sin efecto también al documento aprobado antes,
  hasta que se apruebe otra presentación.
- El revisor decide sobre una `PresentacionId`. Si la persona la reemplazó mientras tanto, la revisión falla
  (`DocumentoSinRevisionPendienteException`) y no se aplica al documento nuevo.
- No se presenta ni se aprueba un documento vencido (`DocumentoVencidoException`).
- El `Revisor` es una persona de Mueve o el **sistema**, cuando lo comprobó un verificador automático. Se guarda cuál de
  los dos: `revisado_por` o `verificado_por`.
- Nadie revisa sus propios documentos (`RevisionDeDocumentoPropioException`).
- Si registra antecedentes lo comprueba el revisor en el certificado: el conductor no lo declara.

### Presentar documentos

Un caso de uso por documento, todos `multipart/form-data`, con el permiso `CONDUCTOR_PRESENTAR_DOCUMENTOS`. La persona
sale del token, no de la solicitud. Responden `201` con `presentacionId` y `estado: PENDIENTE`.

| Endpoint | Datos | Archivos |
|---|---|---|
| `POST /api/conductor/documentacion/identidad` | `dni`, `cuil` | `frente`, `dorso` |
| `POST /api/conductor/documentacion/licencia` | `numero`, `clases` (`B_1,A_1_2`), `vencimiento` (`AAAA-MM-DD`) | `frente`, `dorso` |
| `POST /api/conductor/documentacion/antecedentes` | `numero`, `emision` (`AAAA-MM-DD`) | `certificado`: el PDF original, no una foto |

- Presentar otra vez un documento pendiente lo reemplaza y borra sus archivos anteriores.
- Un DNI de otro conductor responde `409 DNI_DE_CONDUCTOR_YA_REGISTRADO`; una licencia de otro, `409 LICENCIA_YA_REGISTRADA`.
- Presentar otro documento antes que la identidad responde `404 CONDUCTOR_NO_REGISTRADO`.

### Revisar documentos

Con el permiso `CONDUCTOR_REVISAR_DOCUMENTOS`, bajo
`/api/revision/conductores/{conductorId}/documentos/{tipo}/presentaciones/{presentacionId}`. `tipo` es `IDENTIDAD`,
`LICENCIA` o `ANTECEDENTES`. El revisor sale del token. Responden `204`.

| Endpoint | Cuerpo |
|---|---|
| `POST …/aprobacion` | — |
| `POST …/rechazo` | `{"causa": "ILEGIBLE", "detalle": "…"}`; `detalle` es obligatorio solo si la causa es `OTRA` |

- `404 CONDUCTOR_NO_ENCONTRADO`: no existe ese conductor.
- `409 DOCUMENTO_SIN_REVISION_PENDIENTE`: ya se revisó o la persona presentó otro.
- `422 DOCUMENTO_VENCIDO`: venció mientras esperaba la revisión.
- `422 REVISION_DE_DOCUMENTO_PROPIO`: el revisor es el mismo conductor.

### Verificación automática

Apenas se confirma una presentación, `VerificarDocumentoListener` la comprueba en segundo plano con el adaptador de
`VerificadorDeDocumentos` de ese tipo de documento:

| Resultado | Qué pasa |
|---|---|
| `VALIDO` | lo aprueba el sistema: `Revisor.sistema("RENAPER")` |
| `INVALIDO`, `NO_DETERMINADO` o la fuente no responde | sigue `PENDIENTE` y decide una persona |

**Todavía no hay ningún adaptador**, así que hoy todo lo revisa una persona. Para sumar uno alcanza con un `@Component`
que implemente el puerto. Tiene que devolver `VALIDO` solo si comprobó lo mismo que comprobaría una persona: una firma
digital correcta, por ejemplo, prueba que el certificado es auténtico, pero no que no registre antecedentes.

Si la aplicación se apaga en medio de una verificación, el documento queda pendiente para una persona.

### Estado

`motivoSuspension` (`MotivoSuspensionVO`) existe solo si está `SUSPENDIDO` (también `CHECK` en BD).

```
PENDIENTE_VERIFICACION ──habilitar()──► HABILITADO ──suspender(motivo)──► SUSPENDIDO ──rehabilitar()──► HABILITADO
```

- `habilitar(hoy)`: exige los tres documentos aprobados y vigentes (`DocumentacionNoVerificadaException`) y que no
  registre antecedentes (`ConductorConAntecedentesException`).
- `tieneDocumentacionAlDiaEn(fecha)`: los tres documentos aprobados y vigentes ese día.
- `puedeRealizarEnviosEn(fecha)`: `HABILITADO` **y** documentación al día ese día.
- `puedeConducir(tipoVehiculo)`: alguna clase de la licencia lo permite. Usa la licencia aprobada o, si todavía no
  hay, la última presentada. Las clases C y E también habilitan los vehículos de la clase B (Ley 24.449, art. 16).
- `presentarLicencia(nueva)` y `presentarCertificadoAntecedentes(nuevo)`: el nuevo debe vencer o haberse emitido
  después del aprobado (`RenovacionDeDocumentoInvalidaException`).
- La mayoría de edad del conductor depende de la fecha de nacimiento, que vive en `Usuario` (otro bounded
  context): la validará el caso de uso de registro consultando un puerto, no el modelo.

| Tipo de vehículo | Clases que lo habilitan |
|---|---|
| `MOTOCICLETA` | A.1.1, A.1.2, A.1.3, A.1.4 |
| `AUTO`, `CAMIONETA` | B.1, B.2, C.1, C.2, C.3, E.1 |
| `CAMION` | C.1, C.2, C.3, E.1 |

Puerto: `ConductorRepositorio` (incluye `existeConDni` y `existeConCuil` para el caso de uso de registro).

## `Vehiculo` (bounded context `conductor`)

Agregado propio en 1 a 1 con `Conductor` (`UNIQUE (conductor_id)` + FK, porque es el mismo bounded context).
Su documentación sigue la normativa **argentina**.

| Atributo | Value Object | Reglas |
|---|---|---|
| `patente` | `PatenteVO` | dominio argentino: `ABC123` o `AB123CD` (Mercosur) para automotores; `123ABC` o `A123BCD` (Mercosur) para motos. Única e inmutable |
| `tipo` | `TipoVehiculo` | `MOTOCICLETA`, `AUTO`, `CAMIONETA`, `CAMION`. Inmutable |
| `caracteristicas` | `CaracteristicasVehiculoVO` | marca, línea, color, año del modelo (1970 a año actual + 1), capacidad de carga 1–40 000 kg |
| documentos | `HistorialDeDocumento` | los tres documentos obligatorios de abajo, cada uno con su revisión |

| Documento | Value Object | Datos | Vence |
|---|---|---|---|
| Seguro obligatorio (Ley 24.449, art. 68) | `SeguroObligatorioVO` | aseguradora, número de póliza, vencimiento | Sí |
| Revisión técnica | `RevisionTecnicaVO` | `VTV` (provincial) o `RTO` (carga de jurisdicción nacional), vencimiento | Sí |
| Cédula de identificación del vehículo | `CedulaVehiculoVO` | número y si el conductor es titular o autorizado | No |

- `registrarPara(conductor, …)` exige que la licencia del conductor permita ese tipo
  (`VehiculoNoCompatibleConLicenciaException`) y que el formato de la patente corresponda al tipo.
- Cada documento se revisa por separado, con las mismas reglas que los del conductor (ver arriba). Su conductor no
  puede ser quien los revisa.
- `estaEnReglaEn(fecha)`: seguro, revisión técnica y cédula aprobados y vigentes ese día.
- `presentarSeguro(nuevo)` y `presentarRevisionTecnica(nueva)` exigen un vencimiento posterior al aprobado
  (`RenovacionDeDocumentoInvalidaException`). `presentarCedula(nueva)`. `puedeCargar(pesoKg)`.

Puerto: `VehiculoRepositorio`.

### Pendiente de definir

- Cambio de vehículo de un conductor (hoy la relación 1 a 1 impide registrar un segundo vehículo).
- Vehículos 0 km exentos de VTV durante sus primeros años (hoy la revisión es obligatoria).
- Si ciertos tipos (por ejemplo `CAMION`) deben tener RTO en lugar de VTV.
- Si los envíos exigen inscripción en el RUTA (transporte de carga entre provincias).

## Vehículo: por qué en `conductor`

La relación 1 a 1 con el vehículo **no debería colgar de `Usuario`**: un cliente es un usuario y no
tiene vehículo. El vehículo pertenece al **rol de conductor**.

Recomendación: **agregado `Vehiculo` dentro del bounded context `conductor`**, referenciando a
`ConductorId` (1 a 1 con `UNIQUE`), y `Conductor` referenciando a `UsuarioId`.

- Es su propio agregado (no una entidad dentro de `Conductor`) porque tiene ciclo de vida propio:
  documentos que vencen (seguro obligatorio, VTV o RTO), verificación, cambio de vehículo.
- Pasar a un bounded context aparte (`flota`) solo se justifica si aparecen necesidades como vehículos
  de empresas, un vehículo compartido por varios conductores o gestión de mantenimiento. Al ser un
  agregado independiente, moverlo después es barato.

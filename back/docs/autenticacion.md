# Autenticación y sesión

Cómo una persona prueba quién es ante la API de Mueve y cómo se mantiene su sesión.

## Resumen

| Pieza | Qué es | Dónde vive | Duración |
|---|---|---|---|
| **ID token de Google** | Lo que la app obtiene al iniciar sesión con Google. Solo sirve para identificar a la persona una vez | Lo verifica `VerificadorDeCuentaGoogleAdapter`; nunca se acepta como credencial de la API | El que fija Google |
| **Token de acceso** | JWT firmado por Mueve (RS256) que la app envía en cada request: `Authorization: Bearer <jwt>` | No se guarda en el servidor | 15 minutos |
| **Refresh token** | Valor opaco para pedir un nuevo token de acceso sin volver a iniciar sesión | Hasheado en la base de escritura, rotado en cada uso | 30 días, renovables |

## Token de acceso

Lo emite `EmisorDeTokenDeAcceso` (puerto de `autenticacion`, adaptador `EmisorDeTokenDeAccesoJwt`) y lo valida
la cadena de seguridad en cada request con el `JwtDecoder` de `ConfiguracionDeTokenDeAcceso`.

| Claim | Valor |
|---|---|
| `iss` | `mueve` (configurable) |
| `aud` | `mueve-api` |
| `sub` | `UsuarioId` de la persona |
| `iat` / `exp` | Emisión y vencimiento (15 minutos después) |
| `jti` | Identificador único del token |

La cabecera lleva `alg: RS256` y `kid` (identificador de la clave), para poder rotar claves sin cortar sesiones.

**El token no lleva permisos ni datos personales.** Los permisos se consultan en el servidor en cada request,
así un bloqueo o un permiso revocado se aplica sin esperar a que el token venza.

Un token ausente, mal firmado, vencido, de otro emisor o para otra audiencia responde `401` con el código
`NO_AUTENTICADO`.

### Claves de firma

El backend firma con una clave **privada** RSA y verifica con la **pública**. La pública se publica en
`GET /.well-known/jwks.json` (formato JWKS), para que cualquier otro servicio pueda verificar tokens sin poder
emitirlos.

| Variable de entorno | Qué es |
|---|---|
| `MUEVE_TOKEN_CLAVE_PRIVADA` | Clave privada RSA en PEM, formato PKCS#8 (`-----BEGIN PRIVATE KEY-----`) |
| `MUEVE_TOKEN_CLAVE_PUBLICA` | Clave pública RSA en PEM, formato X.509 (`-----BEGIN PUBLIC KEY-----`) |
| `MUEVE_TOKEN_ID_CLAVE` | `kid` de la clave (por defecto `mueve-1`). Cambiarlo al rotar claves |
| `MUEVE_TOKEN_EMISOR` | Claim `iss` (por defecto `mueve`) |

Las dos claves van juntas: configurar solo una impide arrancar. Los saltos de línea del PEM pueden escribirse
como `\n` en una sola línea, como suele pedir una variable de entorno.

Para generar un par:

```powershell
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out clave-privada.pem
openssl rsa -in clave-privada.pem -pubout -out clave-publica.pem
```

**En desarrollo** se pueden dejar vacías: la aplicación genera un par al arrancar y avisa en el log. Los tokens
emitidos dejan de valer al reiniciar. **En cualquier otro entorno hay que configurarlas**, y la privada nunca
se versiona.

## Sesión y refresh token

Cada inicio de sesión en un dispositivo crea una `Sesion` (agregado de `autenticacion`, tabla
`autenticacion.sesion`). La sesión guarda **solo el SHA-256 del refresh token vigente**: quien lea la base
de datos no puede usar las sesiones.

### Formato

El refresh token que recibe la app es `<sesionId>.<secreto>`:

- `sesionId`: el UUID de la sesión. Permite encontrarla sin buscar por hash.
- `secreto`: 32 bytes aleatorios (`SecureRandom`) en base64url, 43 caracteres.

El valor completo solo existe en la respuesta que lo entrega y en el almacenamiento seguro del celular
(Keychain en iOS, Keystore en Android).

### Reglas

| Situación | Qué pasa |
|---|---|
| Llega el token **vigente** de una sesión vigente | Se **rota**: se entrega uno nuevo, el anterior deja de valer y el vencimiento se extiende 30 días (`SesionRenovada`) |
| Llega un token de la sesión que **ya fue rotado** | Alguien más lo tiene (robo o copia del dispositivo): la sesión se **cierra** con `TOKEN_REUTILIZADO` (`SesionCerrada`) y ni siquiera el token vigente vuelve a servir |
| La sesión **venció** (30 días sin renovarse) o **está cerrada** | `401` con `TOKEN_DE_RENOVACION_INVALIDO`: hay que iniciar sesión de nuevo |
| La persona **cierra sesión** | La sesión se cierra con `CERRADA_POR_LA_PERSONA`. Cerrarla de nuevo no cambia nada |

El mensaje de error no distingue entre sesión vencida, cerrada o token reutilizado, para no dar pistas a quien
intente usar un token ajeno.

**La app debe renovar de a una vez.** Si manda dos renovaciones en paralelo con el mismo token, la segunda
se toma como reutilización y cierra la sesión.

## Iniciar sesión con Google

`POST /api/autenticacion/sesion/google` (público). Lo usan las dos apps.

```json
{ "tokenGoogle": "<ID token que la app obtuvo de Google>" }
```

1. Verifica el token con Google.
2. Busca a la persona por su cuenta de Google.
3. Comprueba que su cuenta pueda usar la aplicación, con el puerto `ConsultaDeAcceso` del shared kernel (lo
   implementa `autorizacion`). Así `autenticacion` no depende del modelo de cuentas y roles.
4. Abre una sesión nueva y emite los tokens. Cada inicio de sesión abre su propia sesión, así una persona puede
   tener sesión en varios dispositivos.

Respuesta `200` (nombres de OAuth 2, para usar librerías estándar en las apps):

```json
{
  "accessToken": "<jwt>",
  "tokenType": "Bearer",
  "expiresIn": 900,
  "refreshToken": "<sesionId>.<secreto>",
  "sesionVenceEn": "2027-01-21T12:00:00Z"
}
```

| Error | Código | HTTP | Qué hace la app |
|---|---|---|---|
| El token de Google no es válido | `TOKEN_GOOGLE_INVALIDO` | 401 | Vuelve a pedir la cuenta de Google |
| La cuenta de Google no está registrada | `CUENTA_GOOGLE_NO_REGISTRADA` | 404 | Lleva a la persona al registro |
| La cuenta está desactivada o bloqueada | `CUENTA_SIN_ACCESO` | 403 | Muestra que la cuenta no está habilitada |

La duración de la sesión se configura con `mueve.seguridad.sesion.duracion` (por defecto `30d`).

## Renovar y cerrar sesión

Los dos endpoints son públicos: la sesión se identifica con el refresh token, así funcionan aunque el token de
acceso ya haya vencido.

`POST /api/autenticacion/sesion/renovar` con `{ "refreshToken": "..." }` responde `200` con el mismo cuerpo
que el inicio de sesión: un token de acceso nuevo y un refresh token nuevo. La app **debe reemplazar** el
refresh token guardado por el nuevo: el anterior ya no sirve.

| Caso | Respuesta |
|---|---|
| Token vigente y cuenta activa | `200`, tokens nuevos y la sesión vale 30 días más |
| Token inventado, mal formado o de una sesión cerrada o vencida | `401 TOKEN_DE_RENOVACION_INVALIDO` |
| Token ya rotado (reutilizado) | `401 TOKEN_DE_RENOVACION_INVALIDO` y **la sesión se cierra** |
| Cuenta desactivada o bloqueada | `403 CUENTA_SIN_ACCESO`; la sesión no rota |

El cierre por reutilización tiene que quedar guardado aunque la respuesta sea un error. Por eso el caso de uso
devuelve el rechazo como resultado vacío y el controlador lanza el error después de confirmar la transacción.

`POST /api/autenticacion/sesion/cerrar` con `{ "refreshToken": "..." }` responde siempre `204`. Solo cierra la
sesión si el token es el vigente, y no revela si existía. El token de acceso que la app ya tenía vale hasta que
vence (como máximo 15 minutos), así que la app tiene que borrar los dos tokens.

## Acceso en cada request y caché en memoria

El token de acceso **no lleva permisos**, solo quién es la persona (`sub`). En cada request,
`ConvertidorDeTokenDeAcceso` consulta su acceso actual con el puerto `ConsultaDeAcceso`:

- si la cuenta puede usar la aplicación, recibe la autoridad `CUENTA_ACTIVA`;
- y cada permiso efectivo (roles + concedidos − revocados) como autoridad con su nombre, por ejemplo
  `ENVIO_CREAR`, para proteger un endpoint con `hasAuthority("ENVIO_CREAR")`.

Toda ruta protegida exige `CUENTA_ACTIVA`: una cuenta desactivada, bloqueada o inexistente recibe
`403 ACCESO_DENEGADO` aunque su token siga vigente.

Para no ir a la base en cada request, el acceso se guarda en una caché en memoria (Caffeine), la caché
`accesos`:

| Qué | Valor |
|---|---|
| Clave | `UsuarioId` |
| Valor | cuenta activa y permisos efectivos (vacío si no tiene cuenta) |
| Invalidación | al guardar la cuenta de una persona (su entrada) o un rol (todas), después de confirmar la transacción |
| Vencimiento | `expireAfterWrite=2m`, máximo 100 000 entradas (`spring.cache.caffeine.spec`) |

Invalidar recién al confirmar evita que otro request vuelva a cargar el valor viejo mientras la transacción
sigue abierta.

**Límite con varias instancias:** la caché es local a cada instancia. Un bloqueo se aplica en el acto en la
instancia que lo guardó, y en las demás cuando vence la entrada (como máximo 2 minutos). Para aplicarlo en todas
a la vez hace falta una caché compartida (Redis) o avisar la invalidación por un bus de eventos.

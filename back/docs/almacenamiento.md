# Almacenamiento de archivos

Dónde se guardan las fotos y los PDF de los documentos (DNI, licencia, certificados).

## Por qué no en PostgreSQL

| Opción | Problema |
|---|---|
| En la base de escritura (`bytea`) | Cada archivo pesa miles de veces más que su fila: crecen los backups, la replicación y el uso de memoria de la base que atiende los viajes |
| En otra base PostgreSQL | Protege a la de escritura, pero sigue siendo caro por GB y hay otra base que operar |
| **Almacenamiento de objetos (S3 o compatible)** | Está hecho para archivos: barato, cifrado, con permisos propios y reglas de retención |

El archivo va al almacén y la base de escritura guarda solo la **referencia** (`ArchivoDeDocumento`): clave, tipo,
tamaño y huella SHA-256, que permite comprobar que el archivo no cambió.

## Cómo funciona

- Puerto `AlmacenDeArchivos` (`conductor/shared/domain/archivo`), adaptador `AlmacenDeArchivosS3`. Cambiar de
  proveedor es cambiar configuración o, si no es compatible con S3, el adaptador.
- Se aceptan PDF, JPG y PNG de hasta 10 MB. El formato se reconoce por el contenido, no por la extensión.
- La clave es aleatoria (`documentos/<uuid>.pdf`): no lleva datos de la persona.
- S3 no participa de la transacción de la base, así que el adaptador la sigue: si la operación se deshace, borra lo
  que guardó; y borra lo descartado solo cuando la operación se confirma. Si un borrado falla, queda en el log con la
  clave del archivo.

## Privacidad

Son datos personales y, en el certificado de antecedentes, sensibles (Ley 25.326). El bucket debe ser **privado**,
con el acceso público bloqueado y cifrado. La API nunca devuelve la dirección de un archivo a quien no lo revisa.

## Configuración

| Variable | Por defecto (local) | En producción |
|---|---|---|
| `MUEVE_ALMACEN_ENDPOINT` | `http://localhost:9090` | Vacía para AWS S3, o la URL del servicio compatible |
| `MUEVE_ALMACEN_REGION` | `sa-east-1` | La del bucket |
| `MUEVE_ALMACEN_BUCKET` | `mueve-documentos` | El bucket privado, ya creado |
| `MUEVE_ALMACEN_CLAVE_DE_ACCESO` / `MUEVE_ALMACEN_CLAVE_SECRETA` | valores locales | Vacías para usar un rol IAM, o las del servicio |

En local lo levanta `docker compose up -d` (Adobe S3Mock, solo para desarrollo). Las pruebas de integración usan el
mismo contenedor con Testcontainers.

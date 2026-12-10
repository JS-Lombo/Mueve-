# Estrategia de pruebas

**Regla del proyecto: todo caso de uso (comando) y toda consulta (query) se entrega con sus
pruebas unitarias y de integración en el mismo cambio.**

| Tipo | Sufijo | Plugin Maven | Qué prueba | Herramientas |
|---|---|---|---|---|
| Unitaria | `*Test.java` | Surefire (`mvn test`) | Modelo de dominio, Value Objects, handlers con dobles de los puertos | JUnit 6, AssertJ, Mockito |
| Arquitectura | `ArquitecturaTest` | Surefire | Reglas de capas, CQRS y bounded contexts | ArchUnit |
| Integración | `*IT.java` | Failsafe (`mvn verify`) | Slice completo: controlador → handler → adaptador → PostgreSQL real | Spring Boot Test, Testcontainers |

## Ejecutar

```powershell
cd back; .\mvnw.cmd test
```

```powershell
cd back; .\mvnw.cmd verify
```

`verify` necesita **Docker en ejecución**: Testcontainers levanta dos PostgreSQL (escritura y lectura).

## Pruebas de integración

Extienden `com.mueve.app.soporte.PruebaIntegracion`, que:

- arranca **una sola vez** dos contenedores `postgres:17-alpine` compartidos por toda la suite;
- apunta `mueve.persistencia.escritura.*` y `mueve.persistencia.lectura.*` a esos contenedores;
- deja que Flyway cree los esquemas igual que en producción.

Usa identificadores aleatorios (`UUID.randomUUID()`) en cada prueba para que no interfieran entre sí.

## Plantilla por caso de uso

Para `command/solicitar` del agregado `envio`:

```
src/test/java/com/mueve/app/envios/envio/
├── command/shared/domain/EnvioTest.java                 # comportamiento del modelo
├── command/solicitar/SolicitarEnvioHandlerTest.java     # handler con EnvioRepositorio simulado
└── command/solicitar/SolicitarEnvioIT.java              # HTTP -> BD escritura (MockMvc + Testcontainers)
```

Nombres de prueba en español y que describan el comportamiento: `debeRechazarEnvioSinDestino()`.

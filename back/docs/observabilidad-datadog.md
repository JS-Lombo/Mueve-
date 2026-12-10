# Observabilidad con Datadog

Tres señales, cada una por el camino recomendado por Datadog para Java:

| Señal | Cómo se genera | Cómo llega a Datadog |
|---|---|---|
| **Trazas (APM)** y profiling | `dd-java-agent` (`-javaagent`) instrumenta Spring MVC, JDBC, Hibernate, HTTP clients… sin tocar el código | Datadog Agent, puerto 8126 |
| **Métricas** | Micrometer (Actuator) con `micrometer-registry-statsd`, flavor `datadog` | DogStatsD del Agent, puerto 8125/udp |
| **Logs** | Logs JSON (`logging.structured.format.console: logstash`) con `dd.trace_id`/`dd.span_id` inyectados por el agente | El Agent recoge la salida del contenedor |

Todas las métricas llevan las etiquetas de *Unified Service Tagging*: `service`, `env`, `version`
(`management.metrics.tags` en `application.yaml`, alimentadas por `DD_SERVICE`, `DD_ENV`, `DD_VERSION`).
Los pools de conexión se llaman `mueve-escritura` y `mueve-lectura`, así las métricas `hikaricp.*`
distinguen los dos lados de CQRS.

## Activación

El envío a Datadog está **apagado por defecto** (desarrollo y pruebas no necesitan el Agent).
Se activa con el perfil `datadog` (`application-datadog.yaml`).

### Local

1. Copiar `back/.env.example` a `back/.env` y completar `DD_API_KEY` (nunca se sube a git).
2. Levantar bases de datos + Agent:
   ```powershell
   cd back; docker compose --profile datadog up -d
   ```
3. Descargar el agente Java (una vez) desde https://dtdg.co/latest-java-tracer como `back/dd-java-agent.jar`
   (está en `.gitignore`).
4. En IntelliJ, en la configuración de ejecución de `MueveApplication`:
   - VM options: `-javaagent:dd-java-agent.jar -Ddd.service=mueve-back -Ddd.env=local -Ddd.logs.injection=true`
   - Active profiles: `datadog`

### Contenedor

`back/Dockerfile` ya incluye `dd-java-agent` y activa el perfil `datadog`.
Basta con pasar `DD_AGENT_HOST`, `DD_ENV` y `DD_VERSION` como variables de entorno.

## Endpoints de Actuator

`/actuator/health` (incluye ambas bases de datos y las sondas `liveness`/`readiness`),
`/actuator/info`, `/actuator/metrics`. Están detrás de Spring Security hasta que se configure la seguridad.

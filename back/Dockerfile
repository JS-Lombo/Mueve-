# Imagen del backend con dd-java-agent (APM de Datadog) integrado.
# Construcción: docker build -t mueve-back .

FROM eclipse-temurin:21-jdk AS construccion
WORKDIR /app
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN ./mvnw -B -ntp dependency:go-offline
COPY src src
RUN ./mvnw -B -ntp package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
# Agente de trazas de Datadog: instrumenta Spring MVC, JDBC, Hibernate, etc. sin tocar el código.
ADD https://dtdg.co/latest-java-tracer /app/dd-java-agent.jar
COPY --from=construccion /app/target/mueve-back-*.jar /app/mueve-back.jar
ENV DD_SERVICE=mueve-back \
    DD_LOGS_INJECTION=true \
    DD_PROFILING_ENABLED=true \
    SPRING_PROFILES_ACTIVE=datadog
EXPOSE 8080
ENTRYPOINT ["java", "-javaagent:/app/dd-java-agent.jar", "-jar", "/app/mueve-back.jar"]

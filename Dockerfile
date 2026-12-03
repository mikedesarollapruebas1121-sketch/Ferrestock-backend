# syntax=docker/dockerfile:1

# ---------- Etapa 1: compilación ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build

# Copiar el POM primero para aprovechar la caché de dependencias
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# Copiar el código fuente y generar el WAR ejecutable (sin tests)
COPY src ./src
RUN mvn -B -q clean package -DskipTests

# ---------- Etapa 2: ejecución ----------
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# Librerías necesarias para el procesamiento de imágenes (ImageIO/AWT)
RUN apt-get update \
    && apt-get install -y --no-install-recommends fontconfig libfreetype6 \
    && rm -rf /var/lib/apt/lists/*

# Ejecutar como usuario no root con home en /app
RUN groupadd --system app \
    && useradd --system --gid app --home-dir /app --shell /usr/sbin/nologin app

# Copiar el WAR ejecutable desde la etapa de compilación
COPY --from=build /build/target/tienda-0.0.1-SNAPSHOT.war /app/app.war

# Directorio persistente donde se guardan las imágenes (${user.home}/ferrestock/imagenes)
RUN mkdir -p /app/ferrestock/imagenes && chown -R app:app /app
VOLUME ["/app/ferrestock/imagenes"]

USER app

# DB_PASSWORD y SPRING_DATASOURCE_URL deben pasarse en tiempo de ejecución,
# por ejemplo:
#   -e DB_PASSWORD=secret
#   -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3306/ferresasweb"
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -Djava.awt.headless=true" \
    SERVER_PORT=8081 \
    DB_USER=root

EXPOSE 8081

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.war"]

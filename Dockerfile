# Immagine runtime minimale (il fat JAR è già prodotto da package_job in CI)
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app

# Installa la sola CLI di Docker e curl (necessari a SwarmProvider)
RUN apk add --no-cache docker-cli curl

# Copia il fat JAR prodotto dallo stage package della pipeline
COPY build/libs/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]

# Etapa 1: Compilación usando Gradle y JDK 17
FROM eclipse-temurin:17-jdk-jammy AS build
WORKDIR /app

# Copiar archivos de construcción Gradle
COPY gradlew .
COPY gradle ./gradle
COPY build.gradle.kts .
COPY settings.gradle.kts .

# Dar permisos de ejecución al wrapper y asegurar saltos de línea Unix
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew

# Descargar dependencias
RUN ./gradlew dependencies --no-daemon || true

# Copiar código fuente y compilar
COPY src ./src
RUN ./gradlew bootJar --no-daemon -x test

# Etapa 2: Imagen final ligera para ejecución
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

# Crear usuario no root por seguridad
RUN addgroup --system spring && adduser --system spring --ingroup spring
USER spring:spring

# Copiar el .jar compilado
COPY --from=build /app/build/libs/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]

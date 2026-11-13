# CineGuia: uma imagem só (React + API Spring). Contexto de build: a raiz do repositório.

# 1) frontend
FROM node:22-alpine AS front
WORKDIR /front
COPY frontend/package*.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

# 2) backend (dependências em camada própria, para aproveitar o cache)
FROM eclipse-temurin:25-jdk AS back
WORKDIR /app
COPY backend/mvnw backend/pom.xml ./
COPY backend/.mvn .mvn
RUN chmod +x mvnw && ./mvnw -q -B dependency:go-offline
COPY backend/src src
COPY --from=front /front/dist src/main/resources/static
RUN ./mvnw -q -B package -DskipTests

# 3) execução
FROM eclipse-temurin:25-jre
RUN groupadd -r app && useradd -r -g app app \
    && mkdir -p /data/uploads && chown -R app:app /data
WORKDIR /app
COPY --from=back /app/target/*.jar app.jar
USER app
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError"
EXPOSE 47080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

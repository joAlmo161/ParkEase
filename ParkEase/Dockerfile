# ParkEase production image: React frontend served by the Spring Boot backend.

# 1. Build the React frontend
FROM node:22-alpine AS frontend
WORKDIR /app/frontend
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

# 2. Build the Spring Boot backend with the frontend bundled as static files
FROM eclipse-temurin:17-jdk AS backend
WORKDIR /app/backend
COPY backend/ ./
COPY --from=frontend /app/frontend/dist/ ./src/main/resources/static/
RUN chmod +x mvnw && ./mvnw -q -DskipTests package

# 3. Run
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=backend /app/backend/target/parkease-backend-0.0.1-SNAPSHOT.jar app.jar
ENV PORT=8080
EXPOSE 8080
CMD ["sh", "-c", "java -XX:MaxRAMPercentage=75 -Dserver.port=${PORT} -jar app.jar"]

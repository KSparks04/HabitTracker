
FROM node:22-alpine AS frontend-builder
WORKDIR /app/habit_tracker_frontend
COPY habit_tracker_frontend/package*.json ./
RUN npm ci
COPY habit_tracker_frontend/ ./
RUN npm run build

RUN grep -R "localhost:8080" /app/habit_tracker_frontend/dist || true


FROM maven:3.9-eclipse-temurin-21 AS backend-builder
WORKDIR /app/HabitTracker
COPY HabitTracker/pom.xml ./
COPY HabitTracker/.mvn .mvn
COPY HabitTracker/mvnw ./
# Download dependencies first to leverage caching
RUN mvn dependency:go-offline
COPY HabitTracker/src ./src

# Copy built React files into Spring Boot's static resources folder so Spring can serve the UI
RUN rm -rf /app/HabitTracker/src/main/resources/static/*

COPY --from=frontend-builder /app/habit_tracker_frontend/dist /app/HabitTracker/src/main/resources/static

RUN mvn clean package -DskipTests


FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=backend-builder /app/HabitTracker/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

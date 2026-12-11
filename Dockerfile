# Stage 1: Build JAR menggunakan Maven Wrapper & JDK 17
FROM eclipse-temurin:17-jdk-alpine AS builder
WORKDIR /app

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B

COPY src/ src/
RUN ./mvnw clean package -DskipTests -B

# Stage 2: Runtime ringan menggunakan JRE 17
FROM eclipse-temurin:17-jre-alpine AS runner
WORKDIR /app

RUN addgroup -S edupulse && adduser -S edupulse -G edupulse
USER edupulse

COPY --from=builder /app/target/edupulse-backend-*.jar app.jar

EXPOSE 8080
ENV EDUPULSE_CORS_ALLOWED_ORIGINS="http://localhost:3000"

ENTRYPOINT ["java", "-jar", "app.jar"]

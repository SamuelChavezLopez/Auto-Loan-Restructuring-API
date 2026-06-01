FROM eclipse-temurin:17-jdk
WORKDIR /app
COPY target/auto-loan-restructuring-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
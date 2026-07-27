FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/student-portal.jar app.jar
RUN mkdir -p /app/data
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

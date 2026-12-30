FROM eclipse-temurin:17-jre

WORKDIR /app

COPY target/*.jar app.jar

ENV JAVA_TOOL_OPTIONS="-Duser.timezone=UTC"

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
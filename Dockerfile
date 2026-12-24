# erste Stufe: jar bauen
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
# erst nur die pom, dann lädt Docker nicht jedes Mal alles neu
RUN mvn -q -B dependency:go-offline
COPY src ./src
# ohne Tests, weil beim Image-Bau keine Datenbank läuft
RUN mvn -q -B package -DskipTests

# zweite Stufe: nur Java und jar, damit das Image klein bleibt
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]

# first stage: build the jar
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
# download libraries first, so Docker can cache this step
RUN mvn -q -B dependency:go-offline
COPY src ./src
# tests need a database, they run outside the image build
RUN mvn -q -B package -DskipTests

# second stage: only Java and the jar, so the image is smaller
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]

FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -B -DskipTests package

# -------- run: JRE 21 --------
FROM eclipse-temurin:21-jre
ENV TZ=${TZ:-Europe/Warsaw}
WORKDIR /app
# kopiujemy jedyny JAR z target (Snapshot/Release – bez znaczenia)
COPY --from=build /app/target/*.jar /app/app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
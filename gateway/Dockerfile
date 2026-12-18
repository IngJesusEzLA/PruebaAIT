FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY commons ./commons
COPY gateway ./gateway
RUN mvn -B -f commons/pom.xml -DskipTests install \
    && mvn -B -f gateway/pom.xml -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /workspace/gateway/target/gateway-0.0.1-SNAPSHOT.jar /app/app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
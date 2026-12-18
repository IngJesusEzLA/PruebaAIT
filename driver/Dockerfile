FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY commons ./commons
COPY driver ./driver
RUN mvn -B -f commons/pom.xml -DskipTests install \
    && mvn -B -f driver/pom.xml -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /workspace/driver/target/driver-0.0.1-SNAPSHOT.jar /app/app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
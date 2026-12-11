FROM maven:3.9.12-eclipse-temurin-21 AS build

WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 --mount=type=secret,id=local_ca \
    if [ -s /run/secrets/local_ca ]; then \
      keytool -importcert -noprompt -cacerts -storepass changeit -alias local-network-ca -file /run/secrets/local_ca; \
    fi && mvn -B package -Dmaven.test.skip=true

FROM eclipse-temurin:21-jre

WORKDIR /app
COPY --from=build /opt/java/openjdk/lib/security/cacerts /opt/java/openjdk/lib/security/cacerts
COPY --from=build /workspace/target/informaticrepair-api-0.1.0-SNAPSHOT.jar app.jar
USER 10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

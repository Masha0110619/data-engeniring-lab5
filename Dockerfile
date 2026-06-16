#FROM maven:3.9.6-eclipse-temurin-17 AS builder
#
#WORKDIR /build
#
#COPY pom.xml .
#RUN mvn dependency:go-offline -q
#
#COPY src ./src
#RUN mvn clean package -DskipTests -q
#
#FROM eclipse-temurin:17-jre-alpine
#
#WORKDIR /app
#
#COPY --from=builder /build/target/lab4-0.0.1-SNAPSHOT.jar app.jar
#
#RUN mkdir -p /app/data
#
#ENTRYPOINT ["java", "-jar", "app.jar"]


FROM maven:3.9.6-eclipse-temurin-17 AS builder
WORKDIR /build
COPY pom.xml .
RUN mvn dependency:go-offline -q
COPY src ./src
RUN mvn clean package -DskipTests -q

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=builder /build/target/lab5-0.0.1-SNAPSHOT.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
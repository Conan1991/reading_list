FROM maven:3.9-eclipse-temurin-21 AS build
ARG MODULE_NAME
WORKDIR /build

COPY pom.xml .
COPY shared/pom.xml shared/
COPY user-service/pom.xml user-service/
COPY catalog-service/pom.xml catalog-service/
COPY shelf-service/pom.xml shelf-service/
COPY library-service/pom.xml library-service/

RUN mvn dependency:go-offline -B -pl ${MODULE_NAME} -am

COPY . .

RUN mvn package -pl ${MODULE_NAME} -am -DskipTests -B

FROM eclipse-temurin:21-jre
ARG MODULE_NAME
WORKDIR /app

COPY --from=build /build/${MODULE_NAME}/target/*.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]

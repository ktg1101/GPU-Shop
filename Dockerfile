FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src src
RUN mvn -B package

FROM tomcat:11.0-jdk21-temurin
COPY --from=build /app/target/gpushop.war /usr/local/tomcat/webapps/ROOT.war
RUN useradd -r app && chown -R app /usr/local/tomcat
USER app

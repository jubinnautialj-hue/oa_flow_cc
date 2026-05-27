FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY docker/settings.xml /root/.m2/settings.xml
COPY pom.xml .
COPY oa-common/pom.xml oa-common/pom.xml
COPY oa-gateway/pom.xml oa-gateway/pom.xml
COPY oa-auth/pom.xml oa-auth/pom.xml
COPY oa-system/pom.xml oa-system/pom.xml
COPY oa-workflow/pom.xml oa-workflow/pom.xml
RUN mvn dependency:go-offline -pl oa-workflow -am -B || true
COPY oa-common/src oa-common/src
COPY oa-workflow/src oa-workflow/src
RUN mvn package -pl oa-workflow -am -DskipTests -B

FROM eclipse-temurin:17-jre
WORKDIR /app
ENV LANG=C.UTF-8
ENV LC_ALL=C.UTF-8
ENV JAVA_TOOL_OPTIONS="-Dfile.encoding=UTF-8 -Dsun.jnu.encoding=UTF-8"
COPY --from=build /app/oa-workflow/target/*.jar app.jar
EXPOSE 9300
ENTRYPOINT ["java", "-Dfile.encoding=UTF-8", "-jar", "app.jar"]

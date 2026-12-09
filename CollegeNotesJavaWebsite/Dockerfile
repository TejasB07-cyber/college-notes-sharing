FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /build/target/classes ./out
COPY --from=build /build/target/dependency ./dependency
COPY public ./public
EXPOSE 10000
CMD ["sh", "-c", "java --add-modules jdk.httpserver -cp 'out:dependency/*' CollegeNotesServer"]

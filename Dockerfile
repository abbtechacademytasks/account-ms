FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY gradlew build.gradle settings.gradle ./
COPY gradle ./gradle
COPY src ./src
RUN chmod +x gradlew && ./gradlew --no-daemon bootJar

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/build/libs/account-ms.jar app.jar
USER 10001
EXPOSE 8081
ENTRYPOINT ["sh", "-ec", "if [ -z \"$JWT_SECRET\" ]; then export JWT_SECRET=$(head -c 32 /dev/urandom | base64 -w0); fi; exec java -jar app.jar"]

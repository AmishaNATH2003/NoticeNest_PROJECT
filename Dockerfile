FROM eclipse-temurin:21-jdk AS build
WORKDIR /build
ADD https://repo.maven.apache.org/maven2/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar driver.jar
COPY src/ src/
COPY tests/ tests/
RUN javac -encoding UTF-8 -d out src/*.java tests/*.java && java -ea -cp out TaskTest

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build --chmod=0444 /build/driver.jar driver.jar
COPY --from=build /build/out/ classes/
USER 10001
ENTRYPOINT ["java", "-ea", "-cp", "classes:driver.jar"]
CMD ["main"]

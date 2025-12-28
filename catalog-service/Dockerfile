FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY target/catalog-service-1.0.0.jar app.jar

EXPOSE 8081

ENV JAVA_OPTS="-Xmx256m -Xms128m"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar --server.port=8081"]


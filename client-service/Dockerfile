FROM eclipse-temurin:25-jre
WORKDIR /app
COPY client-service/target/client-service-1.0.0.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java","-jar","/app/app.jar"]

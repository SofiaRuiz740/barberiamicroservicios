FROM eclipse-temurin:25-jre
WORKDIR /app
COPY appointment-service/target/appointment-service-1.0.0.jar app.jar
EXPOSE 8083
ENTRYPOINT ["java","-jar","/app/app.jar"]

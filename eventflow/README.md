# EventFlow - Java Spring Boot (Maven) Project

## What this is
A minimal Spring Boot app that serves a single-page HTML Event Management UI at `/`.

## Requirements
- Java 17+ (JDK 17 recommended)
- Maven

## Run
```bash
mvn clean package
mvn spring-boot:run
# then open http://localhost:8080/
```

## Notes
- The UI is static in this project (data is in the page). No REST API implemented yet.
- If you get errors about text blocks, ensure Java 17 is used (text blocks are supported).

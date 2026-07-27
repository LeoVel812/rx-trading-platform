# External Services

We will be using below jar file to demonstrate other service dependencies in our Microservices architecture.

Please
download [this jar](https://github.com/vinsguru/spring-webflux-course/raw/master/01-external-services/external-services.jar)

## Stock service

This will be used as an external service, it is required for the aggregator service
it uses 7070 port

## How To Run as a jar

```bash
java -jar external-services.jar
```

- It uses port `7070` by default.

## To change the port

```bash
java -jar external-services.jar --server.port=8080
```

## Run it as a docker compose

- docker compose up --build
- To change the port, change the Dockerfile:

```Dockerfile
CMD ["java", "-jar", "external-services.jar", "--server.port=8080"]
```
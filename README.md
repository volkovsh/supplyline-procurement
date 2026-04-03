# SupplyLine — B2B заявки на снабжение

Портфолио-проект: два Spring Boot сервиса (Maven), PostgreSQL, Redis, RabbitMQ, Kafka, JWT, Flyway + Liquibase, OpenFeign / WebClient / RestTemplate, Testcontainers.

## Быстрый старт

```bash
docker compose up --build
```

- UI: http://localhost:8080/
- API профилей: http://localhost:8080/swagger-ui.html  
- API заявок: http://localhost:8081/swagger-ui.html  

## Документация

- [Концепт продукта](CONCEPT.md)  
- [Бэкенд: эндпоинты, события, Docker](docs/BACKEND.md)  

## Сборка без Docker

Нужны локально PostgreSQL (порты 5432 и 5433), Redis, RabbitMQ, Kafka — см. `docs/BACKEND.md`.

```bash
mvn clean verify
```

## Стек

Java 17, Spring Boot 3.2, Spring Security + JWT (jjwt), Spring Data JPA, QueryDSL, JPA Specification, MapStruct, Lombok, Redis cache, Spring AMQP, Spring Kafka, Spring Cloud OpenFeign, springdoc-openapi, Testcontainers, Jenkins (опционально).

## Связанный проект

**Mentor Lab** (Gradle, Spring Cloud Gateway, OAuth2 Resource Server, Caffeine, Resilience4j) — каталог `mentor-lab` рядом с этим репозиторием или отдельный репозиторий на GitHub.

## Лицензия

MIT — используйте в резюме и как основу для своих сервисов.

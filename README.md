# City Guide Летняя Практика Зорин Д.А. 6301-020302D

## Стек

- Java 17, Spring Boot 3.3.4
- Spring Web, Spring Data JPA, Spring Validation
- H2, PostgreSQL (опционально)
- Liquibase — миграции БД 
- Maven
- JUnit 5 + Mockito + MockMvc — unit/интеграционные тесты

## Запуск

### Вариант 1 — быстрый старт

```
mvn spring-boot:run
```

При старте Liquibase сам создаст таблицы и загрузит демо-данные
(несколько достопримечательностей Самары + одна из Москвы для проверки фильтра по радиусу).
БД хранится в файле `citydb.mv.db` в корне проекта.

Приложение поднимется на `http://localhost:8080`.

### Вариант 2 — на PostgreSQL (требует Docker)

```
docker compose up -d
mvn spring-boot:run "-Dspring-boot.run.profiles=postgres"
```

Конфигурация Postgres — в `src/main/resources/application-postgres.yml`.

## Запуск тестов

```
mvn test
```
Тесты используют встроенную H2 (см. `src/test/resources/application.yml`), Postgres для этого не нужен.

## Эндпоинты

| Метод | URL | Описание |
|---|---|---|
| GET | `/api/attractions?lat=&lon=&radiusKm=&category=&minRating=&limit=&sortBy=` | Список достопримечательностей в радиусе |
| GET | `/api/attractions/{id}` | Детали + средняя оценка |
| GET | `/api/attractions/{id}/reviews` | Отзывы о достопримечательности |
| POST | `/api/attractions/{id}/reviews` | Оставить оценку/отзыв |

Параметры `GET /api/attractions`:
- `lat`, `lon` — обязательные, координаты пользователя
- `radiusKm` — радиус поиска в км (по умолчанию 5)
- `category` — фильтр по категории (опционально)
- `minRating` — фильтр по минимальной средней оценке 1-5 (опционально)
- `limit` — макс. число результатов (по умолчанию 10)
- `sortBy` — `DISTANCE` (по умолчанию) или `RATING`

Пример:
```
GET /api/attractions?lat=53.1930&lon=50.1000&radiusKm=10&category=PARK&sortBy=RATING
```

Пример POST-тела для отзыва:
```json
{
  "userId": "user1",
  "rating": 5,
  "text": "Очень понравилось!"
}
```
Поле `text` необязательно — так реализованы обе операции из задания ("выставить оценку" и "написать отзыв") одним эндпоинтом.

## H2-консоль (для отладки при локальном запуске)

Пока приложение запущено (`mvn spring-boot:run` без профиля `postgres`), доступна веб-консоль:
```
http://localhost:8080/h2-console
```
JDBC URL: `jdbc:h2:file:./citydb;MODE=PostgreSQL`, User: `sa`, пароль пустой.

## Структура проекта

```
src/main/java/ru/mediasoft/cityguide/
  entity/        — JPA-сущности (Attraction, Review)
  repository/    — Spring Data JPA репозитории + кастомный гео-поиск
  dto/           — объекты передачи данных
  service/       — бизнes-логика
  controller/    — REST-контроллеры
  exception/     — обработка ошибок
src/main/resources/
  application.yml
  db/changelog/  — миграции Liquibase
src/test/java/...  — unit и интеграционные тесты
```

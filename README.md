# Reading List — микросервисное приложение

Приложение для управления личными списками чтения. Реализовано как набор независимых микросервисов на Java 21 + Spring Boot 3.3.1. Сервисы общаются через REST и Kafka, разделяют одну БД PostgreSQL через отдельные схемы.

## Архитектура

### C4 Context — общий контекст системы

![c4-context](./docs/architecture/c4-context.png)

### C4 Containers — контейнеры и взаимодействие

![c4-containers](./docs/architecture/c4-containers.png)

## Стек технологий

| Технология | Назначение |
|---|---|
| Java 21 | Stream API, records, sealed classes, var, text blocks |
| Spring Boot 3.3.1 | Web, Data JPA, Validation, Kafka |
| PostgreSQL 16 | Одна БД, три независимые схемы |
| Liquibase | SQL-миграции, автоматическое создание схем |
| Apache Kafka (KRaft) | Асинхронные события между сервисами |
| MapStruct 1.5.5 | Маппинг Entity ↔ DTO |
| Lombok | Boilerplate: @Slf4j, @RequiredArgsConstructor и др. |
| SpringDoc OpenAPI 2.6.0 | Swagger UI в каждом сервисе |
| JMH 1.37 | Бенчмарки BookCache (выбор реализации кэша) |
| Apache JMeter 5.6 | Нагрузочное тестирование shelf-service |
| Micrometer + Prometheus | Сбор метрик JVM и HTTP |
| Grafana 10.4 | Дашборды для визуализации метрик |
| Docker / docker-compose | Сборка и запуск всего стека |

## Как собрать и запустить

### Требования

- Docker Desktop (Windows / macOS / Linux)
- Свободные порты: 8081, 8082, 8083, 5433, 9090, 9094, 3000

### Запуск через Docker Compose (рекомендуется)

```bash
docker-compose up --build
```

После старта все три сервиса поднимутся автоматически. Liquibase-миграции создадут схемы и наполнят БД начальными данными, включая admin-пользователя.

### Адреса после запуска

| Сервис | URL |
|---|---|
| user-service Swagger | http://localhost:8081/swagger-ui/index.html |
| catalog-service Swagger | http://localhost:8082/swagger-ui/index.html |
| shelf-service Swagger | http://localhost:8083/swagger-ui/index.html |
| Grafana | http://localhost:3000 (admin / admin) |
| Prometheus | http://localhost:9090 |
| shelf-service метрики | http://localhost:8083/actuator/prometheus |

## API — список эндпоинтов

![Swagger UI — shelf-service](./screens/swagger.jpg)





## Use-cases
`rest-api.http`

![Kafka — топик book.created](./screens/kafka.jpg)

---

## Мониторинг — Prometheus + Grafana

`shelf-service` экспортирует метрики через Spring Boot Actuator на эндпоинте `/actuator/prometheus`. Prometheus собирает их каждые 15 секунд, Grafana визуализирует.

### Дашборд "ShelfService — REST Metrics"

![Grafana — ShelfService REST Metrics](./screens/grafana.jpg)


Открыть: **http://localhost:3000 → Dashboards → ShelfService — REST Metrics**

Дашборд содержит четыре секции:

| Секция | Панели |
|---|---|
| **Saturation** | CPU Usage (JVM / System), JVM Heap Memory, Non-Heap (Metaspace) |
| **Errors** | Error rate 4xx/5xx по эндпоинтам, Error ratio |
| **Traffic** | RPS total, RPM total, RPS по `POST /api/shelves` и `GET /api/shelves/user/{userId}` |
| **Latency** | P50 / P95 / P99 для `POST /api/shelves` и `GET /api/shelves/user/{userId}` |

### Ключевые метрики

| Метрика Prometheus | Описание |
|---|---|
| `process_cpu_usage` | Загрузка CPU процессом JVM |
| `system_cpu_usage` | Загрузка CPU всей системы |
| `jvm_memory_used_bytes{area="heap"}` | Использование heap-памяти |
| `jvm_memory_used_bytes{area="nonheap"}` | Использование non-heap (Metaspace) |
| `http_server_requests_seconds_count` | Количество HTTP-запросов (RPS/RPM) |
| `http_server_requests_seconds_bucket` | Гистограмма латентности (P50/P95/P99) |

Все метрики тегированы `application="shelf-service"`. SLO-бакеты: 5ms, 10ms, 25ms, 50ms, 100ms, 200ms, 500ms, 1s.

---

## Нагрузочное тестирование — JMeter

Файл `shelf_creation.jmx` — готовый тест-план для JMeter 5.6.

### Параметры теста

| Параметр | Значение |
|---|---|
| Потоки (threads) | 100 |
| Ramp-up | 1 сек |
| Длительность | 20 сек |
| Целевой RPS | 60 req/s (ConstantThroughputTimer: 3600/мин) |
| Эндпоинт | `POST http://localhost:8083/api/shelves` |
| userId | `a0000000-0000-0000-0000-000000000001` (admin) |

Каждый запрос создаёт уникальную полку: имя генерируется как `Shelf {threadNum}-{timestamp}-{random}`.

Во время теста метрики в Grafana обновляются каждые 5 секунд — видны RPS, латентность и нагрузка на JVM в реальном времени.

![JMeter — результаты нагрузочного теста](./screens/jmeter.jpg)

---

## Resilience4j — Rate Limiter и Circuit Breaker

Эндпоинт `POST /api/shelves` защищён двумя паттернами отказоустойчивости из библиотеки **Resilience4j 2.2.0**.

### Конфигурация

| Параметр | Значение |
|---|---|
| **RateLimiter** — лимит запросов | 100 запросов в минуту |
| **RateLimiter** — таймаут ожидания | 0 (отклонять сразу при превышении) |
| **CircuitBreaker** — тип окна | TIME_BASED |
| **CircuitBreaker** — порог открытия | 50% неудачных вызовов |

### Порядок применения аспектов

```
Запрос → [RateLimiter] → [CircuitBreaker] → ShelfService.createShelf()
```

- **RateLimiter** — внешний слой: отсекает избыточный трафик до 100 req/min; запросы сверх лимита отклоняются сразу с `429`, не достигая CB и не влияя на его счётчик ошибок
- **CircuitBreaker** — внутренний слой: получает только допущённые RL запросы и мониторит реальные сбои downstream (≥50% ошибок за 10 сек → OPEN)

### HTTP-ответы

| Ситуация | Статус | Тело |
|---|---|---|
| Превышен лимит запросов | `429 Too Many Requests` | `"Rate limit exceeded: max 100 requests per minute"` |
| Защёлка открыта | `503 Service Unavailable` | `"Circuit breaker is open for: createShelf"` |
| user-service недоступен | `503 Service Unavailable` | `"user-service is unavailable"` |

### Rate limit — превышение лимита

101-й запрос подряд в течение одной минуты:

```bash
# Первые 100 запросов проходят нормально
curl -X POST http://localhost:8083/api/shelves \
  -H "Content-Type: application/json" \
  -d '{"userId":"a0000000-0000-0000-0000-000000000001","name":"Shelf 101"}'
```

Ответ `429 Too Many Requests`:
```json
{
  "status": 429,
  "error": "Too Many Requests",
  "message": "Rate limit exceeded: max 100 requests per minute on POST /api/shelves",
  "path": "/api/shelves",
  "timestamp": "2026-02-27T12:00:01"
}
```

### Circuit Breaker — открытие защёлки

Если shelf-service недоступен и 10 из 20 последних вызовов завершились ошибкой 503, CB переходит в OPEN:

```bash
curl -X POST http://localhost:8083/api/shelves \
  -H "Content-Type: application/json" \
  -d '{"userId":"a0000000-0000-0000-0000-000000000001","name":"Shelf"}'
```

Ответ `503 Service Unavailable`:
```json
{
  "status": 503,
  "error": "Service Unavailable",
  "message": "Circuit breaker is open for: createShelf",
  "path": "/api/shelves",
  "timestamp": "2026-02-27T12:00:05"
}
```

Через 10 секунд CB переходит в HALF_OPEN и пропускает 5 пробных запросов. Если они успешны — возвращается в CLOSED.

---

## Профилирование — VisualVM

VisualVM подключается к запущенному `shelf-service` через JMX и позволяет в реальном времени наблюдать за потоками, памятью и снимать Thread Dump.

### Подключение

`shelf-service` запускается с открытым JMX-портом `9011`. Порт пробрасывается в `docker-compose.yml`.

В VisualVM: **File → Add JMX Connection** → ввести `localhost:9011` → снять галочку "Do not require SSL credentials" → OK.

![VisualVM — мониторинг shelf-service](./screens/visualvm.jpg)

### Thread Dump — анализ

Thread Dump снимается на вкладке **Threads → Thread Dump** во время нагрузочного теста (JMeter, 100 потоков).

В дампе видны Tomcat-потоки `http-nio-8083-exec-*` в состоянии `RUNNABLE`, обрабатывающие входящие HTTP-запросы. В стек-трейсе присутствует:

```
ru.readinglist.shelf.service.ShelfService$$SpringCGLIB$$0.createShelf(<generated>)
```

![VisualVM — Thread Dump](./screens/thread.dump.jpg)

---

## JMH Бенчмарки — выбор реализации BookCache

`catalog-service` использует абстрактный `BookCache` с тремя реализациями. Выбор производился по результатам JMH (4 потока, 2 форка, 5 итераций по 3 сек). Результаты сохранены в `jmh-results/book-cache-benchmark.json`.

| Операция | ConcurrentHashMap | ConcurrentSkipListMap | SynchronizedHashMap |
|---|---|---|---|
| getHit, ns/op | **28.9 ± 4.2** | 171.4 ± 30.9 | 678.6 ± 75.5 |
| getMiss, ns/op | **2.7 ± 0.4** | 31.1 ± 12.2 | 485.2 ± 64.0 |
| evict, ns/op | **9.8 ± 1.6** | 12.9 ± 2.9 | 533.0 ± 130.1 |
| put, ns/op | 190.5 ± 20.8 | **186.7 ± 35.6** | 1241.1 ± 204.6 |

**Победитель: `ConcurrentHashMapBookCache`** (`@Primary`)

- Операции чтения (getHit, getMiss) — самые частые в кэше — быстрее по сравнению с `ConcurrentSkipListMap` и по сравнению с `SynchronizedHashMap`
- `SynchronizedHashMap` проигрывает из-за глобального мьютекса при 4+ потоках
- `ConcurrentSkipListMap` лидирует на `put`, но уступает на чтении


## NIO — экспорт полок в файл

`ShelfFileService` использует `java.nio.file` API для записи JSONL без сторонних библиотек.

Имя файла дополнительно валидируется регулярным выражением: разрешены только `[A-Za-z0-9._-]`.

Книги подгружаются одним запросом `findByShelfIdIn(shelfIds)`

---

## Тесты — ShelfFileService

Тесты написаны с JUnit 5 + Mockito + AssertJ. Репозитории мокируются, для файловой системы используется `@TempDir`.

### Запуск

```bash
mvn test -pl shelf-service -Dtest=ShelfFileServiceTest
```

---

## Структура модулей

```
reading-list/
├── shared/                     # Общие DTO, события, исключения
│   └── dto/                    # UserDto, BookDto, ErrorResponse
│   └── event/                  # BookCreatedEvent
│   └── exception/              # ServiceException, EntityNotFoundException, ...
│
├── user-service/               # Сервис пользователей :8081
│   ├── controller/             # UserController, UserProfileController
│   ├── service/                # UserService
│   ├── kafka/                  # BookCreatedEventConsumer
│   └── entity/                 # User, UserProfile, Notification
│
├── catalog-service/            # Сервис каталога книг :8082
│   ├── controller/             # BookController, EditionController
│   ├── service/                # BookService
│   ├── cache/                  # BookCache (abstract) + 3 реализации
│   ├── benchmark/              # BookCacheBenchmark (JMH)
│   ├── kafka/                  # BookEventProducer
│   └── entity/                 # Book, Edition
│
├── shelf-service/              # Сервис полок :8083
│   ├── controller/             # ShelfController
│   ├── service/                # ShelfService, ShelfFileService
│   ├── client/                 # UserServiceClient (RestClient)
│   ├── entity/                 # Shelf, ShelfBook
│   └── repository/             # ShelfRepository, ShelfBookRepository
│
├── monitoring/
│   ├── prometheus/
│   │   └── prometheus.yml      # Scrape config: shelf-service:8083
│   └── grafana/
│       └── provisioning/
│           ├── datasources/    # Prometheus datasource (auto-provision)
│           └── dashboards/     # shelf-dashboard.json
│
└── shelf_creation.jmx          # JMeter тест: 100 threads, 60 RPS, 20s
```

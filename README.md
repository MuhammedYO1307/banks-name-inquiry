# cuditest-banks-inquiry-api

Ktor-based Banks Inquiry API (com.cuditest)

Features:
- `/banks` endpoint returning bank list (with `iconUrl`)
- Local in-memory cache (12 hours) + Redis persistent cache (7 days)
- Retries on upstream API calls
- Structured logging (KotlinLogging + Logback)
- docker-compose for local Redis

## Run locally (Gradle)
Ensure you have JDK 11 installed.

```bash
./gradlew run
```

## Run Redis with Docker Compose
```bash
docker-compose up --build
```

## Notes
- Default Redis URL: redis://localhost:6379 (in docker-compose). Adjust in `application.conf` as needed.
- The service exposes `GET /banks` with optional `?refresh=true` to force refresh.
- Service available at http://localhost:8080/banks
- Make sure the redis is up before starting the app


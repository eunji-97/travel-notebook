# 여행수첩 (Travel Notebook)

Android application and Spring Boot API for the Travel Notebook MVP.

## Projects

- `travel-notebook-android/` — Android app built with Kotlin and Jetpack Compose.
- `travel-notebook-api/` — Kotlin, Spring Boot, MySQL, and Redis backend.

## Backend setup

1. Copy `travel-notebook-api/.env.example` to `travel-notebook-api/.env` and fill in the local credentials and Kakao app settings.
2. Set `AUTH_JWT_SECRET` to a randomly generated value of at least 32 bytes.
3. From `travel-notebook-api/`, run `docker compose up -d` to start MySQL 8.4 and Redis.
4. Open `travel-notebook-api/` in IntelliJ IDEA and run `TravelNotebookApplicationKt`.

The `.env` and Android `local.properties` files are intentionally excluded from Git.

# Biblioteka – REST API

Minimalne REST API biblioteki w Spring Boot: książki i ich wypożyczenia, dane w PostgreSQL, bez interfejsu graficznego.

## Uruchomienie

Wymagania: Java 25, Docker.

Cała aplikacja razem z bazą:

```bash
docker compose up --build
```

API działa pod `http://localhost:8080/api/**`.

Tylko baza w Dockerze, aplikacja z IDE albo z Mavena:

```bash
docker compose up db
./mvnw spring-boot:run
```

Schemat bazy tworzą migracje Flyway z `src/main/resources/db/migration`.

## Testy

```bash
./mvnw verify
```

Testy jednostkowe (`*Test`) uruchamia Surefire, integracyjne (`*IT`) Failsafe. Testy integracyjne korzystają z H2 w trybie PostgreSQL (profil `test`), więc nie potrzebują Dockera.

## Podział pracy

| Pakiet | Zakres | Autor |
| --- | --- | --- |
| `books` | tabela `books`, CRUD książek, `BookCatalog` dla innych modułów | exz1stus |
| `loans` | tabela `loans`, CRUD wypożyczeń, walidatory wypożyczeń | s101747-pl |
| `common` | wyjątki domenowe (exz1stus), globalna obsługa błędów (s101747-pl) | exz1stus, s101747-pl |
| CI, README | GitHub Actions, dokumentacja | s101747-pl |

Moduł `loans` korzysta z książek wyłącznie przez interfejs `books.api.BookCatalog`.

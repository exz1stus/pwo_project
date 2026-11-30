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

## Endpointy

Przykładowe żądania dla każdego endpointu są w [`requests.http`](requests.http).

| Metoda | Ścieżka | Opis | Kody |
| --- | --- | --- | --- |
| GET | `/api/books?title=` | lista książek, opcjonalny filtr po tytule | 200 |
| GET | `/api/books/{id}` | szczegóły książki | 200, 404 |
| POST | `/api/books` | dodanie książki | 201, 400, 409 (ISBN) |
| PUT | `/api/books/{id}` | edycja książki | 200, 400, 404, 409 (ISBN) |
| DELETE | `/api/books/{id}` | usunięcie książki bez wypożyczeń | 204, 404, 409 |
| GET | `/api/loans?bookId=` | lista wypożyczeń, opcjonalny filtr po książce | 200 |
| GET | `/api/loans/{id}` | szczegóły wypożyczenia | 200, 404 |
| POST | `/api/loans` | dodanie wypożyczenia | 201, 400, 404, 409 (brak wolnego egzemplarza) |
| PUT | `/api/loans/{id}` | edycja, w tym zwrot przez ustawienie `returnDate` | 200, 400, 404, 409 |
| DELETE | `/api/loans/{id}` | usunięcie wypożyczenia | 204, 404 |

Błędy mają wspólny format `ApiError`: `{"status": 400, "message": "...", "fieldErrors": {"pole": "komunikat"}}`.

## SOLID w kodzie

| Zasada | Gdzie | Co pokazuje |
| --- | --- | --- |
| S – Single Responsibility | [`BookController`](src/main/java/com/pwo/project/books/BookController.java), [`BookService`](src/main/java/com/pwo/project/books/BookService.java), [`BookMapper`](src/main/java/com/pwo/project/books/BookMapper.java) | kontroler obsługuje tylko HTTP, serwis reguły, mapper konwersję encja ↔ DTO |
| S – Single Responsibility | [`LoanService`](src/main/java/com/pwo/project/loans/LoanService.java), [`GlobalExceptionHandler`](src/main/java/com/pwo/project/common/GlobalExceptionHandler.java) | serwis nie sprawdza reguł sam, tylko deleguje do walidatorów; tłumaczenie wyjątków na kody HTTP jest w jednym miejscu |
| O – Open/Closed | [`LoanValidator`](src/main/java/com/pwo/project/loans/validation/LoanValidator.java) + implementacje | nowa reguła wypożyczenia to nowa klasa `@Component`; `LoanService` dostaje `List<LoanValidator>` i się nie zmienia |
| L – Liskov Substitution | [`DateOrderValidator`](src/main/java/com/pwo/project/loans/validation/DateOrderValidator.java), [`CopyAvailabilityValidator`](src/main/java/com/pwo/project/loans/validation/CopyAvailabilityValidator.java), [`BookCatalogAdapter`](src/main/java/com/pwo/project/books/BookCatalogAdapter.java) | każda implementacja spełnia kontrakt swojego interfejsu; `LoanService` działa z dowolną, w testach z mockiem |
| I – Interface Segregation | [`BookCatalog`](src/main/java/com/pwo/project/books/api/BookCatalog.java) | moduł wypożyczeń widzi tylko `getBook(id)`, a nie cały `BookService` |
| D – Dependency Inversion | [`LoanService`](src/main/java/com/pwo/project/loans/LoanService.java) | zależy od abstrakcji `BookCatalog` i `LoanValidator` wstrzykiwanych przez konstruktor, a nie od `BookRepository` |

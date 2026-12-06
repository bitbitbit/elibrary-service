# elibrary-service

## What this is
- A small e-library HTTP API with the functions: browse books, borrow, return and list my borrows
- Tech stack used: Java 21, Spring Boot, Gradle, Postgres, Flyway, Docker Compose

## Assumptions
- There is only one digital copy per book. The availability of the copy is indicated by `available` flag.
- There is no `users` table. Users are embedded onto the path (`/users/{userId}/...`). 
- When user borrows a book, the endpoint creates a borrow record.
- An active borrow is indicated if the borrow record has `returned_at IS NULL`
- Same book cannot be borrowed by two people at once. Attempt in doing so results in `409` response.
- Same user cannot double-borrow the same book. Attempt in doing so will also result in `409` response.
- Currently not supporting due dates, renewals, waitlists, or search/pagination.
- Demo holds a catalog of 5 books (fixed UUIDs in Flyway V2)

## API

| Method   | Path                               | What it does                                                                                                                                                     |
|----------|------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `GET`    | `/books`                           | List all books showing only `id` and `title`                                                                                                                     |
| `GET`    | `/books/{id}`                      | Shows a book detail (`id`, `title`, `author`, `available`); **404** if missing                                                                                   |
| `POST`   | `/users/{userId}/borrows`          | Borrow a book; body `{"bookId":"..."}`. **201** on success; **404** if the book does not exist; **409** if it is already on loan (or this user already holds it) |
| `GET`    | `/users/{userId}/borrows`          | Active loans for that user (includes book title/author)                                                                                                          |
| `DELETE` | `/users/{userId}/borrows/{bookId}` | Return a book; **204** on success; **404** if there is no active loan                                                                                            |
| `GET`    | `/actuator/health`                 | Liveness/readiness probes                                                                                                                                        |

## How to run

Docker will be needed. From the repo root start Postgres and the API.

```bash
docker compose up --build
```

The API listens on `http://localhost:8080`. Postgres is on `localhost:5432` with database/user/password all set to `elibrary` (Compose defaults — just for local demos).

For shutting down Postgres and the API (add `-v` if you want a clean database):

```bash
docker compose down
```

## Try it

Terminal commands to test the API after docker compose is up:

```bash
# Browse the catalog (id + title only)
curl -sS http://localhost:8080/books

# Open one book 
curl -sS http://localhost:8080/books/11111111-1111-1111-1111-111111111101

# Alice borrows it
curl -sS -X POST http://localhost:8080/users/alice/borrows \
  -H 'Content-Type: application/json' \
  -d '{"bookId":"11111111-1111-1111-1111-111111111101"}'

# See what Alice currently has
curl -sS http://localhost:8080/users/alice/borrows

# Return it
curl -sS -o /dev/null -w "%{http_code}\n" \
  -X DELETE http://localhost:8080/users/alice/borrows/11111111-1111-1111-1111-111111111101
```

Borrowing the same book again while it is out should return **409**. Returning when there is nothing to return should return **404**.

## Improvements/ Possible upgrades
- Adding authentication and users table. This would mean registering a user to the system instead of allow anybody to borrow and return. Currently the user is embedded on the path on trust bases and assumes no user has the same name.
- Adding limits to borrow per user. Adding due dates to borrows.
- Adding vault/ secrets to keep database passwords.
- List books loads full rows instead of just fetching the needed columns (fine at this size).
- Other features: pagination/search, borrow history, due dates/ overdue, show who is currently borrowing the book etc.
- Putting the endpoint on k8s. Liveness and readiness endpoints are already available, but Postgres database will need to move away from docker container (container for demo purpose only).
- Adding CI/CD pipeline for the repo.

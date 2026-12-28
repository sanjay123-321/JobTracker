# Job Application Tracker

A Spring Boot REST API for keeping track of job applications. Each user signs in and only sees their own.

[![CI](https://github.com/sanjay123-321/JobTracker/actions/workflows/ci.yml/badge.svg)](https://github.com/sanjay123-321/JobTracker/actions/workflows/ci.yml)

## Tech stack
Java 21, Spring Boot 4, Spring Data JPA, Spring Security with JWT, MySQL, Swagger/OpenAPI, JUnit 5, Mockito

## Endpoints
| Method | Path | Sign-in needed | What it does |
|---|---|---|---|
| POST | `/api/users/register` | No | Create an account |
| POST | `/api/users/login` | No | Get a token |
| GET | `/api/applications` | Yes | List your applications |
| GET | `/api/applications/{id}` | Yes | Get one |
| POST | `/api/applications` | Yes | Add one |
| PUT | `/api/applications/{id}` | Yes | Change one |
| DELETE | `/api/applications/{id}` | Yes | Delete one |

Send the token as `Authorization: Bearer <token>`. Status is one of
`APPLIED`, `INTERVIEWING`, `OFFER`, `REJECTED`, `WITHDRAWN`.

Errors come back with a clear status: 400 (bad input), 401 (not signed in), 403 (someone else's application),
404 (not found), 409 (email already registered).

## Run it
You need Java 21 and MySQL.

```
cp .env.example .env        # then fill in DB_PASSWORD and JWT_SECRET
set -a; source .env; set +a
./mvnw spring-boot:run
```

Swagger UI: http://localhost:8080/swagger-ui.html

## Tests
```
./mvnw test
```
`contextLoads` starts the whole app, so MySQL has to be running and the variables above set.

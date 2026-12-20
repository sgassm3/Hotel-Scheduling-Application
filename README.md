# The Skyler Inn Booking Demo

A full stack hotel booking demo built with Angular and Spring Boot. The application presents a hotel website where visitors can search for rooms by check-in and check-out dates, view room prices in multiple currencies, and submit a reservation. It also displays welcome messages in English and French and shows the current time in Eastern, Mountain, and UTC time zones.

![The Skyler Inn homepage with its bilingual welcome message and booking form](docs/images/skyler-inn-homepage.png)

[▶ Watch the Skyler Inn demo video on YouTube](https://youtu.be/Eiy7-FUhvAQ)

## Features

- Hotel landing page with room, dining, and amenities information
- Room availability search and reservation requests
- Room prices displayed in USD, CAD, and EUR
- English and French welcome messages served by the backend
- Current time displayed across three time zones
- Docker image support for running the packaged Spring Boot application

## Technology

- Java 17 and Spring Boot
- Spring Web, Spring Data JPA, and Bean Validation
- H2 and MySQL database dependencies
- Angular 14 and TypeScript
- Maven and Docker

## Continuous integration

The GitHub Actions workflow in `.github/workflows/ci.yml` installs the Angular dependencies, builds the frontend, and runs the Maven verification phase on pushes and pull requests.

## Run locally

### Prerequisites

- JDK 17
- Node.js and npm
- Maven (or use the included Maven wrapper)

Install the Angular dependencies and build the frontend:

```bash
cd src/main/UI
npm ci
npm run build
```

From the project root, package and run the Spring Boot application. The frontend is built separately above, so skip the Maven frontend execution when packaging:

```bash
./mvnw -Dexec.skip=true package
java -jar target/D387_sample_code-0.0.2-SNAPSHOT.jar
```

In PowerShell, run `./mvnw.cmd '-Dexec.skip=true' package` in place of the Maven wrapper command above.

Once the server is running, open [http://localhost:8080](http://localhost:8080).

## Testing

Run the backend unit, repository, and HTTP API integration tests from the project root. The integration tests use an isolated in-memory H2 database:

```bash
./mvnw -Dexec.skip=true test
```

In PowerShell, use `./mvnw.cmd '-Dexec.skip=true' test`.

## Architecture

The Angular frontend is packaged with the Spring Boot application and served from the same origin. The UI calls the REST API for booking operations and the welcome message and timezone data.

```mermaid
flowchart LR
    Browser[Browser] --> UI[Angular frontend]
    UI --> API[Spring Boot REST API]
    API --> Booking[Reservation service]
    Booking --> DB[(H2 or MySQL)]
    API --> Info[Welcome message and timezone services]
```

## Docker

After packaging the application, build and run the Docker image from the project root:

```bash
docker build -t skyler-inn .
docker run --rm -p 8080:8080 skyler-inn
```

## API overview

The backend exposes these application endpoints:

| Method | Path | Purpose |
| --- | --- | --- |
| `GET` | `/api/welcome-messageEn` | English welcome message |
| `GET` | `/api/welcome-messageFr` | French welcome message |
| `GET` | `/api/Timezone` | Current Eastern, Mountain, and UTC times |
| `GET` | `/room/reservation/v1` | Search available rooms |
| `GET` | `/room/reservation/v1/recommended-dates` | Find the nearest available date range with the same stay length |
| `POST` | `/room/reservation/v1` | Submit a reservation request |

### Example requests

Search available rooms for a two-night stay. The response is a paged object; each room in `content` includes its `id`, room number, and price.

```bash
curl "http://localhost:8080/room/reservation/v1?checkin=2027-06-10&checkout=2027-06-12&page=0&size=10"
```

If the requested dates are fully booked, request the nearest available range with the same stay length:

```bash
curl "http://localhost:8080/room/reservation/v1/recommended-dates?checkin=2027-06-10&checkout=2027-06-12"
```

Create a reservation using a room `id` returned by the availability search:

```bash
curl -X POST "http://localhost:8080/room/reservation/v1" \
  -H "Content-Type: application/json" \
  -d '{"roomId":1,"checkin":"2027-06-10","checkout":"2027-06-12"}'
```

A successful reservation returns HTTP `201 Created` with the reservation ID and dates. If that room was booked by another request in the meantime, the API returns HTTP `409 Conflict`.

## Project structure

- `src/main/UI` - Angular frontend
- `src/main/java` - Spring Boot application and REST API
- `src/main/resources` - application configuration, localized messages, and packaged frontend assets
- `src/main/Dockerfile` and `Dockerfile` - Docker build definitions

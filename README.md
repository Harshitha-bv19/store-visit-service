## Run the Application

### Prerequisites
- Java 17
- Docker Desktop
- Docker Compose

### Build the Application

From the project root directory, run:

```powershell
.\mvnw.cmd clean package -DskipTests
```

### Start the Application and Database

```powershell
docker compose up --build -d
```

### Verify Containers

```powershell
docker compose ps
```

Both `app` and `db` containers should be running.

### View Application Logs

```powershell
docker compose logs app
```

The application will be available at:

```text
http://localhost:8080
```

### Stop the Application

```powershell
docker compose down
```
## Generate Sample Data

The project includes a `generate_data.sql` script in the root directory to populate the PostgreSQL database with approximately 100,000 sample visits.

Make sure Docker containers are running:

```powershell
docker compose up -d
```

Execute the SQL script from the project root directory using PowerShell:

```powershell
Get-Content .\generate_data.sql | docker compose exec -T db psql -U visits -d visits
```

Verify the number of generated visits:

```powershell
docker compose exec db psql -U visits -d visits -c "SELECT COUNT(*) FROM visits;"
```

**Note:** Run the data generation script only once to avoid inserting duplicate sample records.

## Run Tests

Run all unit and integration tests using Maven:

```powershell
.\mvnw.cmd clean verify
```

This command:
- Cleans previously generated build files.
- Compiles the application.
- Executes the test cases.
- Verifies the build.

The test suite covers:
- Successful visit creation.
- Duplicate visit ID with different request data (conflict handling).
- Concurrent duplicate visit submissions (idempotency).
## API Authentication

The application uses API key-based authentication.

Include the following header in requests to access protected endpoints:

| Header | Value |
|---|---|
| X-API-KEY | dev-key |

Example:

```http
X-API-KEY: dev-key
```

For local development, the API key is configured in `docker-compose.yaml`.
## API Endpoints

Base URL: `http://localhost:8080`

### 1. Create a Visit

**POST** `/visits`

Creates a new store visit with photo metadata and answers.

Example request:

```json
{
  "visitId": "550e8400-e29b-41d4-a716-446655440000",
  "storeId": "STORE-101",
  "repId": "REP-101",
  "capturedAt": "2026-12-17T10:30:00+05:30",
  "photos": [
    {
      "photoId": "PHOTO-101",
      "sizeBytes": 102400,
      "sha256": "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
    }
  ],
  "answers": [
    {
      "questionId": "Q1",
      "value": "yes"
    }
  ]
}
```

### 2. Get Visit by ID

**GET** `/visits/{visitId}`

Retrieves visit details using the visit ID.

### 3. Store Daily Report

**GET** `/reports/store-daily?from=2026-12-01&to=2026-12-17&storeId=STORE-101`

Returns daily visit counts, photo counts and the share of "yes" answers for Q1.

### 4. Export Visits as CSV

**GET** `/exports/visits.csv?from=2026-12-01&to=2026-12-17`

Exports visits within the specified date range as a CSV file.
## Asynchronous Visit Analysis

The application supports background processing of accepted visits.

- When a new visit is created, an analysis record is stored with status `RECEIVED`.
- A scheduled background worker checks for pending visits every 5 seconds.
- The worker processes pending visits and updates their status to `ANALYSED`.
- The analysis status can be retrieved using the `GET /visits/{visitId}` endpoint.

The analysis is a basic demonstration of asynchronous processing. It verifies that the associated visit record is available and updates the status accordingly.

## Timezone Handling

The application uses `Asia/Kolkata` as the reporting timezone.

- Visit timestamps are stored using the provided `capturedAt` timestamp.
- Daily reports group visits according to the `Asia/Kolkata` timezone.
- The reporting date range includes the complete `from` and `to` dates.
- The Java application runs with UTC as its default timezone to avoid timezone compatibility issues.

This ensures consistent daily report calculations regardless of the server's default timezone.
### Report Pagination

The store daily report API supports pagination.

**Endpoint:**

`GET /reports/store-daily`

**Query parameters:**

| Parameter | Required | Default | Description |
|---|---|---|---|
| from | Yes | — | Start date (YYYY-MM-DD) |
| to | Yes | — | End date (YYYY-MM-DD) |
| storeId | No | — | Filter report by store ID |
| page | No | 0 | Page number (zero-based) |
| size | No | 10 | Number of records per page |

**Example request:**

```http
GET /reports/store-daily?from=2026-12-01&to=2026-12-17&storeId=STORE-101&page=0&size=10
```

The API returns a paginated response containing report records and pagination metadata.
### CSV Export

**Endpoint:**

`GET /exports/visits.csv`

Exports visit records within the specified date range as a downloadable CSV file.

**Query parameters:**

| Parameter | Required | Description |
|---|---|---|
| from | Yes | Start date (YYYY-MM-DD) |
| to | Yes | End date (YYYY-MM-DD) |

**Example request:**

```http
GET /exports/visits.csv?from=2026-12-01&to=2026-12-17
```

**Implementation details:**

- Uses Java Stream to retrieve visit records.
- Writes records incrementally to the HTTP response.
- Avoids collecting all exported visits into an in-memory list.
- Uses `Asia/Kolkata` to calculate the date range.
- Returns a downloadable file named `visits.csv`.

The export supports large datasets without loading the entire result set into application memory.
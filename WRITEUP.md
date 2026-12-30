Store Visit Service – Technical Write-up

1. Design Overview

The Store Visit Service is a REST API application developed using Java 17, Spring Boot and PostgreSQL. It allows sales representatives to submit store visit details, retrieve visit information and generate daily store reports.

Architecture

The application follows a layered architecture:

- Controller Layer: Handles HTTP requests and responses for visit creation, visit retrieval, reports and CSV exports.
- Service Layer: Contains business logic, request validation, idempotency handling and report processing.
- Repository Layer: Handles database operations using Spring Data JPA and custom SQL queries.
- Database Layer: PostgreSQL stores visits, photo metadata, answers and asynchronous analysis records.

Data Model

The application uses the following main tables:

- "visits": Stores visit ID, store ID, representative ID, captured timestamp and request hash.
- "photos": Stores photo metadata such as photo ID, file size and SHA-256 hash.
- "answers": Stores question IDs and corresponding answers for each visit.
- "visit_analysis": Tracks asynchronous processing status for each accepted visit.

Flyway is used to manage database schema migrations.

Main API Operations

1. Create a visit using "POST /visits".
2. Retrieve visit details using "GET /visits/{visitId}".
3. Generate paginated daily store reports using "GET /reports/store-daily".
4. Export visit records as CSV using "GET /exports/visits.csv".

The application also includes API key authentication and Docker Compose configuration to run the Spring Boot application and PostgreSQL database.

2. Idempotency and Concurrent Request Handling

The application uses the "visitId" as a unique identifier to prevent duplicate visit creation.

Idempotency Approach

- A SHA-256 hash is generated from the visit request data, including visit details, photo metadata and answers.
- The generated hash is stored along with the visit record.
- PostgreSQL's unique constraint on "visit_id" ensures that only one record can be inserted for a given visit ID.
- The insert query uses "ON CONFLICT (visit_id) DO NOTHING" to handle duplicate submissions.

Duplicate Request Scenarios

Same visit ID with identical data:

The application compares the incoming request hash with the hash already stored in the database. If they match, the request is treated as a duplicate and no additional records are created. The API returns "DUPLICATE".

Same visit ID with different data:

If the hashes do not match, the application throws a "VisitConflictException", indicating that the visit ID already exists with different data. The API returns HTTP 409 Conflict.

Concurrent Requests

When multiple identical requests arrive simultaneously, PostgreSQL's unique constraint ensures that only one request inserts the visit record. Other requests detect the existing record and compare its request hash.

This database-level approach prevents duplicate visit creation even when requests arrive concurrently.

3. Timezone Handling

The application uses "Asia/Kolkata" as the reporting timezone.

- The "capturedAt" timestamp is received from the client with its timezone offset.
- The timestamp is stored and processed as an absolute point in time.
- For daily reports, timestamps are converted to "Asia/Kolkata" before grouping visits by date.
- The report date range includes both the start date and the end date.
- The Java application uses UTC as its default JVM timezone to avoid timezone compatibility issues.

This ensures that visits are grouped under the correct local calendar date, regardless of the server's default timezone.
4. Performance and Database Optimization

The application was tested using approximately 100,000 visit records generated using the SQL data generation script.

Performance Measurements

The store daily report query was analyzed using PostgreSQL "EXPLAIN ANALYZE".

Metric| Measured result
Records processed| 99,996
Execution time| 122.346 ms
Planning time| 0.966 ms
Report API response time (Postman)| Approximately 564 ms

Query Execution Analysis

The query execution plan showed:

- PostgreSQL used a sequential scan on the visits table.
- The scan processed approximately 99,996 records.
- The sorting operation used an external merge and approximately 2.5 MB of temporary disk space.
- The report used grouping and aggregation to calculate daily visit counts, photo counts and the share of yes answers for Q1.

A sequential scan was reasonable for this test because almost the entire dataset matched the query conditions.

Optimization Approach

- Used database-level filtering and aggregation instead of fetching all records and processing them in Java.
- Implemented pagination for daily reports.
- Used database indexes to support query filtering and improve data retrieval.
- Used streaming-oriented CSV export to avoid collecting all exported visits into an in-memory list.

The measurements were collected in a local development environment and may vary depending on hardware, database configuration and dataset size.

Database Indexing

The following indexes were created to support data retrieval and maintain data integrity:

- "visits_pkey" on "visit_id" for unique visit identification.
- "idx_visits_captured" on "captured_at" for date-range filtering.
- "idx_visits_store_captured" on "(store_id, captured_at)" for store-specific date-range queries.
- "uq_visit_photo" on "(visit_id, photo_id)" to prevent duplicate photo entries within a visit.
- A unique index on "visit_analysis.visit_id" to maintain one analysis record per visit.

PostgreSQL used a sequential scan during the 100K report benchmark because most records matched the query conditions. Although indexes were available, a sequential scan was reasonable for this workload.

5. Challenges and Issues Faced

During development, I encountered a few implementation and configuration challenges:

- Timezone Compatibility: PostgreSQL rejected the JVM's default timezone ("Asia/Calcutta"). I resolved this by setting the JVM timezone to UTC while keeping report date grouping in "Asia/Kolkata".

- Duplicate Request Handling: I needed to ensure that repeated submissions did not create duplicate visits. I implemented a unique constraint on "visit_id" and used PostgreSQL's "ON CONFLICT DO NOTHING" to handle duplicate submissions.

- Concurrent Requests: Multiple requests with the same visit ID could arrive simultaneously. I relied on the database unique constraint to ensure only one visit was created.

- Performance Testing: I generated approximately 100K records and used "EXPLAIN ANALYZE" to inspect the report query execution plan and evaluate database performance.
6. AI Assistance

I used AI tools as a development aid during the assignment for:

- Understanding implementation approaches and exploring possible solutions.
- Reviewing SQL queries, database indexing, and performance optimization.
- Identifying potential edge cases in idempotency and concurrent request handling.
- Improving code readability and preparing project documentation.

I reviewed and tested the suggested solutions before incorporating them into the project. I also used application testing and database queries to verify the implementation.

7. Scalability and Future Improvements

If the application needs to support more users and larger datasets, I would consider the following improvements:

- Background Processing: Add retry handling and proper job status management so failed analysis jobs can be processed again.
- Database Performance: Monitor frequently executed queries and review indexes as the number of visits increases.
- CSV Export: Configure database-level streaming and fetch size to handle larger exports efficiently without loading all records into memory.
- API Performance: Introduce caching for frequently accessed report data where appropriate.
- Testing: Add load testing to understand how the application behaves with multiple concurrent requests and larger datasets.
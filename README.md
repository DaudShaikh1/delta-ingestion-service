# Delta Ingestion Service

## Overview

This project implements a scalable backend ingestion service that performs delta-based customer ingestion with lookup resolution and idempotent processing.

The service:

* Detects only new customer records
* Avoids duplicate inserts
* Resolves lookup references
* Maintains referential integrity
* Supports bulk ingestion efficiently

---

## Tech Stack

* Java 17
* Spring Boot
* Spring Data JPA
* PostgreSQL
* Maven

---

## Features

* Delta detection
* Insert-only ingestion
* Lookup caching
* Bulk insert operations
* Idempotent processing
* Referential integrity validation
* Duplicate input handling
* Case-insensitive lookup resolution
* Transaction management

---

## API Endpoint

POST /customers/ingest

---

## Sample Request

```json
[
  {
    "externalId": "cust_001",
    "name": "Alice",
    "email": "alice@example.com",
    "countryCode": "US",
    "statusCode": "ACTIVE"
  }
]
```

---

## Sample Response

```json
{
  "received": 1000,
  "inserted": 120,
  "skippedExisting": 870,
  "failed": 10
}
```

---

## How to Run

### Clone Repository

```bash
git clone <repo-url>
```

### Start PostgreSQL

```bash
docker-compose up
```

### Run Application

```bash
mvn spring-boot:run
```

---

## Design Decisions

### Why Insert-Only?

Requirement specifies that existing records should not be updated. Therefore insert-only delta ingestion was chosen instead of upsert logic.

### How N+1 Queries Were Avoided

Lookup tables are loaded into memory using HashMaps to avoid repeated database calls.

### Idempotency Strategy

* Existence checks using external_id
* UNIQUE constraint on external_id

### Bulk Processing

Uses saveAll() for batch inserts.

---

## Edge Cases Handled

* Duplicate records in input
* Missing lookup values
* Case sensitivity
* Concurrent ingestion attempts
* Partial failures

---

## Future Improvements

* Chunk-based ingestion
* Async processing
* PostgreSQL COPY optimization
* Retry queue / dead-letter handling
* Dry-run mode
* Metrics dashboard

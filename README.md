# Rent Ledger API

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

A **Spring Boot 3 / Java 21** REST API for property managers who collect rent on behalf of owners. It keeps a
ledger of properties, leases and rent payments, and produces a **monthly owner statement**: rent due,
rent collected, the management fee, the net payout to the owner, and arrears per tenant.

## Features

- **Owners, properties and leases.** A property cannot have two leases that overlap in time.
- **Rent payments per month.** Partial payments are allowed. A month cannot be overpaid, and rent cannot be
  recorded for a month outside the lease.
- **Monthly owner statement.** For `GET /api/owners/{id}/statements/2026-11`, each active lease gets a line
  (due, collected, outstanding) and the statement totals the collected rent, fee and payout.
- **Configurable management fee:** a percentage of rent collected with a minimum per statement, never more than
  what was collected (defaults: 8%, minimum 5,000).
- **Money handled with `BigDecimal`** and rounded to two decimals, half-up.
- **Clean API surface:** request/response records instead of exposed entities, Bean Validation, and
  RFC 7807 problem responses (`400` invalid input, `404` unknown id, `409` broken ledger rule).
- **OpenAPI docs and Swagger UI** at `/swagger-ui.html`.

## Tech stack

Java 21 · Spring Boot 3.3 (Web, Data JPA, Validation) · Hibernate · H2 · springdoc-openapi ·
JUnit 5 (parameterised tests), AssertJ, MockMvc · Maven · GitHub Actions

## Design

```
web/          LedgerController, request/response records (Dtos), ApiExceptionHandler
service/      LedgerService (transactions and rules), StatementCalculator (pure statement maths),
              FeePolicy (fee configuration and calculation)
domain/       Owner, Property, Lease, Payment (+ YearMonth converter)
repository/   Spring Data JPA repositories
```

The statement maths lives in `StatementCalculator`, which has no Spring or database dependencies, so the
financial rules are unit-tested directly; the HTTP flows are covered separately by MockMvc integration tests.

## Getting started

Requires Java 21.

```bash
git clone https://github.com/Rizi920/rent-ledger-api.git
cd rent-ledger-api
./mvnw spring-boot:run
```

Open <http://localhost:8080/swagger-ui.html> to try the API. Data is stored in a local H2 file under `./data/`.

| Variable | Default | Purpose |
|---|---|---|
| `DB_URL` | `jdbc:h2:file:./data/rent-ledger` | JDBC URL |
| `DB_USERNAME` / `DB_PASSWORD` | `sa` / *(empty)* | Database credentials |
| `LEDGER_FEE_RATE` | `0.08` | Fee as a fraction of rent collected |
| `LEDGER_FEE_MINIMUM` | `5000` | Minimum fee per owner per month |

### Run the tests

```bash
./mvnw verify
```

## Example

```bash
curl -X POST localhost:8080/api/owners -H 'Content-Type: application/json' -d '{"name":"S. Ahmed"}'
curl -X POST localhost:8080/api/properties -H 'Content-Type: application/json' \
  -d '{"ownerId":1,"label":"Flat 2A","city":"Islamabad"}'
curl -X POST localhost:8080/api/leases -H 'Content-Type: application/json' \
  -d '{"propertyId":1,"tenantName":"Tenant A","monthlyRent":100000,"startDate":"2026-01-01"}'
curl -X POST localhost:8080/api/leases/1/payments -H 'Content-Type: application/json' \
  -d '{"period":"2026-02","amount":70000,"paidOn":"2026-02-03"}'
curl localhost:8080/api/owners/1/statements/2026-02
```

```json
{
  "ownerId": 1,
  "ownerName": "S. Ahmed",
  "period": "2026-02",
  "lines": [
    { "leaseId": 1, "property": "Flat 2A", "tenant": "Tenant A",
      "rentDue": 100000.00, "collected": 70000.00, "outstanding": 30000.00 }
  ],
  "totalDue": 100000.00,
  "totalCollected": 70000.00,
  "managementFee": 5600.00,
  "netPayout": 64400.00,
  "totalOutstanding": 30000.00
}
```

## API

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/owners` | Create an owner |
| GET | `/api/owners/{id}` | Get an owner |
| GET | `/api/owners/{id}/properties` | List an owner's properties |
| GET | `/api/owners/{id}/statements/{yyyy-MM}` | Monthly statement |
| POST | `/api/properties` | Add a property to an owner |
| POST | `/api/leases` | Start a lease (`endDate` optional) |
| GET | `/api/leases/{id}` | Get a lease |
| POST | `/api/leases/{id}/payments` | Record rent for a month |
| GET | `/api/leases/{id}/payments` | Payment history of a lease |

## Roadmap

- Authentication and per-manager data separation
- PostgreSQL profile with Flyway migrations
- PDF export of owner statements

## License

[MIT](LICENSE)

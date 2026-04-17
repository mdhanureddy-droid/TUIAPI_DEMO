# TUI API Test Automation Framework

A Java-based API test automation framework built with REST Assured, TestNG, and Allure for testing TUI's Holiday Offers, Offer API, Unified Cart (GraphQL), and User Management APIs.

---

## Tech Stack

| Technology       | Version | Purpose                          |
|------------------|---------|----------------------------------|
| Java             | 17      | Language                         |
| Maven            | 3.x     | Build & dependency management    |
| REST Assured     | 5.4.0   | HTTP client for API testing      |
| TestNG           | 7.9.0   | Test runner & assertions         |
| Allure           | 2.25.0  | Test reporting                   |
| Lombok           | 1.18.30 | Boilerplate reduction            |
| Jackson          | 2.16.1  | JSON serialization/deserialization |
| Log4j2           | 2.22.1  | Logging                          |

---

## Project Structure

```
TUIAPI_DEMO/
├── src/
│   ├── main/java/com/api/
│   │   ├── annotations/          # Custom annotations (@Order, @RetryOnStatusCode)
│   │   ├── base/                 # BaseTest, RestClient, SpecFactory
│   │   ├── constants/            # HttpStatus codes, TestConstants
│   │   ├── endpoints/            # API endpoint paths
│   │   ├── exceptions/           # ApiStatusCodeException
│   │   ├── listeners/            # TestNG listeners (retry, ordering, lifecycle)
│   │   ├── models/               # POJOs for request/response
│   │   │   ├── holidayoffers/    # Holiday Offers API models
│   │   │   └── offer/            # Offer API models
│   │   └── utils/                # AuthManager, ConfigManager, JsonUtils, etc.
│   ├── main/resources/
│   │   ├── config.properties     # Environment-specific configuration
│   │   └── log4j2.xml            # Logging configuration
│   └── test/
│       ├── java/com/api/
│       │   ├── testdata/         # Data builders & GraphQL payload builders
│       │   └── tests/            # Test classes
│       └── resources/
│           ├── allure/           # Allure categories & environment metadata
│           ├── graphql/          # GraphQL query files (.graphql)
│           ├── schemas/          # JSON schema files for validation
│           └── testdata/         # JSON test data files
├── .env.template                 # Template for secrets (copy to .env)
├── pom.xml                       # Maven configuration
└── testng.xml                    # TestNG suite definition
```

---

## Prerequisites

- Java 17+
- Maven 3.6+
- Allure CLI (optional, for local report viewing)

---

## Setup

### 1. Clone the repository

```bash
git clone <repository-url>
cd TUIAPI_DEMO
```

### 2. Configure secrets

Copy the template and fill in actual values:

```bash
cp .env.template .env
```

Required variables in `.env`:

```properties
OAUTH2_TOKEN_URL=<your-oauth2-token-url>
OAUTH2_CLIENT_ID=<your-client-id>
OAUTH2_CLIENT_SECRET=<your-client-secret>
REQRES_API_KEY=<your-reqres-api-key>
```

The framework resolves secrets in this priority order:
1. System environment variables
2. `.env` file values
3. `-D` system properties
4. Inline values in `config.properties` (if not a placeholder)

### 3. Select environment

The active environment is set in `config.properties`:

```properties
active.env=qa
```

Override at runtime with:

```bash
mvn test -Denv=dev
```

Supported environments: `dev`, `qa`, `prod`

---

## Running Tests

### Run all tests

```bash
mvn clean test
```

### Run a specific test suite (via testng.xml)

```bash
mvn clean test -DsuiteXmlFile=testng.xml
```

### Run a specific test class

```bash
mvn clean test -Dtest=HolidayOffersTests
mvn clean test -Dtest=OfferApiTests
mvn clean test -Dtest=GetCartTests
mvn clean test -Dtest=E2EFlowTests
mvn clean test -Dtest=UserTests
```

### Run a specific test method

```bash
mvn clean test -Dtest=GetCartTests#testGetCartTransports
```

---

## Test Suites & Scenarios

### 1. Holiday Offers API (`HolidayOffersTests`)

Tests the package search endpoint for holiday offers.

| # | Test | Severity | Description |
|---|------|----------|-------------|
| 1 | Search from test data | BLOCKER | POST search returns 200 with offers containing prices |
| 2 | Search with builder | BLOCKER | POST search using programmatic builder returns valid response |
| 3 | Pagination (page 2) | CRITICAL | Paginated search returns 200 or 204 |
| 4 | Filters returned | CRITICAL | Response includes filter codes and options |
| 5 | Price structure | CRITICAL | Offer prices contain category, amount, and currency |
| 6 | Empty body | NORMAL | Empty body returns 400/422 |
| 7 | Missing headers | NORMAL | Missing required headers returns client error (4xx) |
| 8 | Response time | CRITICAL | Response completes within 30 seconds |
| 9 | Sort by price desc | NORMAL | Sorting by TOTALPRICEDESC returns offers |

### 2. Offer API (`OfferApiTests`)

Tests the V5 Offer endpoint for package pricing and cart creation.

| # | Test | Severity | Description |
|---|------|----------|-------------|
| 1 | Create offer from test data | BLOCKER | POST returns 200 with valid UUID cartId |
| 2 | Create offer with builder | BLOCKER | Builder-based request returns cartId and messages |
| 3 | CartId uniqueness | CRITICAL | Two consecutive calls produce different cartIds |
| 4 | Messages empty | NORMAL | Valid request returns empty messages array |
| 5 | Empty body | NORMAL | Empty body returns 400/422/500 |
| 6 | Missing environment header | NORMAL | Request without X-Environment header |
| 7 | Response time | CRITICAL | Response completes within 30 seconds |

### 3. Unified Cart GraphQL API (`GetCartTests`)

Tests the GraphQL getCart query against a freshly created cart.

| # | Test | Severity | Description |
|---|------|----------|-------------|
| 1 | Get cart success | BLOCKER | Returns cart with matching ID and lastUpdatedTime |
| 2 | No GraphQL errors | BLOCKER | Response has no errors and data is present |
| 3 | Holiday structure | CRITICAL | Cart contains transports, stays, travellers, packages, deposits |
| 4 | Transports | CRITICAL | At least 2 transports with OUTBOUND and INBOUND types |
| 5 | Flight segments | CRITICAL | Segments contain flightNo, departure/arrival points, dates, cabinClass |
| 6 | Stays | CRITICAL | Stay has accommodation code, room type, board code, price, check-in date |
| 7 | Travellers | CRITICAL | At least 1 traveller with valid type (ADULT/CHILD/INFANT) |
| 8 | Price summary | CRITICAL | Holiday total price > 0 with currency code |
| 9 | Meta information | NORMAL | Market, brand, medium, locale, currency, productType present |
| 10 | Packages | CRITICAL | Packages with start/end dates and elements |
| 11 | Invalid cart ID | NORMAL | Non-existent cart ID handled gracefully |
| 12 | Empty cart ID | NORMAL | Empty cart ID returns GraphQL errors |
| 13 | Response time | CRITICAL | Response completes within 15 seconds |

### 4. E2E Flow (`E2EFlowTests`)

End-to-end test chaining Holiday Offers → Offer API → GetCart.

| Step | Test | Severity | Description |
|------|------|----------|-------------|
| 1 | Search holiday offers | BLOCKER | Search offers and extract first offerId |
| 2 | Create offer | BLOCKER | Create offer and extract cartId (UUID validated) |
| 3 | Get cart details | BLOCKER | Full cart validation: transports, stays, travellers, packages, deposits, price, meta |

Tests are ordered via `@Order` and chained with `dependsOnMethods`.

### 5. User Management API (`UserTests`)

Tests CRUD operations against the ReqRes API.

| # | Test | Severity | Description |
|---|------|----------|-------------|
| 1 | Get users | CRITICAL | GET paginated users with email regex validation |
| 2 | Create user | BLOCKER | POST creates user with name, job, id, createdAt |
| 3 | Update user | NORMAL | PUT updates user job, returns updatedAt |
| 4 | Delete user | CRITICAL | DELETE returns 204 with empty body |
| 5 | Create from JSON | NORMAL | POST from JSON test data file |
| 6 | Non-existent user | NORMAL | GET user/999 returns 404 |

---

## Key Framework Features

### RestClient

Centralized HTTP client wrapping REST Assured with methods for `GET`, `POST`, `PUT`, `PATCH`, `DELETE`, and `postWithHeaders`. All calls are annotated with `@Step` for Allure traceability.

### SpecFactory

Factory for building reusable `RequestSpecification` and `ResponseSpecification` objects per API:
- `holidayOffersSpec()` — Holiday Offers API
- `offerApiSpec()` — Offer API
- `cartGraphqlSpec()` — Cart GraphQL API
- `userApiSpec()` — User API (with API key header)
- `bearerToken()` — OAuth2 bearer token helper

### ConfigManager

Environment-aware configuration loader with secret resolution:
- Reads `config.properties` with environment prefix (`qa.`, `dev.`, `prod.`)
- Resolves secrets from `.env` file, system env vars, or `-D` properties
- Supports runtime environment override via `-Denv=<env>`

### AuthManager

OAuth2 client credentials flow with token caching:
- Fetches token from configured OAuth2 endpoint
- Caches token until expiry (with 60-second buffer)
- Thread-safe synchronized access

### Custom Annotations

- `@Order(value)` — Controls test execution order within a class
- `@RetryOnStatusCode(maxRetries, delayMs, retryableStatusCodes)` — Retries tests on transient HTTP errors (500, 502, 503, 504, 408, 429)

### Retry Mechanism

Two retry analyzers work together:
- **ApiRetryAnalyzer** — Activated by `@RetryOnStatusCode`, retries on specific HTTP status codes with configurable delay
- **RetryAnalyzer** — Default fallback, retries on any `ApiStatusCodeException` using config-based retry count
- **RetryTransformer** — TestNG `IAnnotationTransformer` that auto-assigns the appropriate retry analyzer

### Test Ordering

`TestOrderListener` implements `IMethodInterceptor` to sort test methods by `@Order` value, ensuring deterministic execution order.

### Test Lifecycle Logging

`TestLifecycleListener` provides:
- Suite start/finish logging with pass/fail/skip counts
- Per-test start/pass/fail/skip logging
- API status code vs assertion failure categorization
- Allure attachment of failure details and skip reasons
- Auto-copy of Allure environment.properties and categories.json

### ApiStatusCodeException

Custom exception that captures expected vs actual HTTP status codes with helper methods:
- `isServerError()` — 5xx errors
- `isTimeout()` — 408/504
- `isRateLimited()` — 429
- `isRetryable()` — Any of the above

### ResponseValidator

Comprehensive validation utility with 20+ methods:
- Status code validation (exact match, one-of)
- JSON field validation (equals, not null, null, contains, regex)
- List validation (not empty, min size, contains item/all)
- Numeric validation (greater than)
- Content type and response time validation
- JSON schema validation (from classpath)
- GraphQL error validation
- Response body empty check

### Test Data Management

Two approaches for test data:
1. **JSON files** — Static test data in `src/test/resources/testdata/` loaded via `JsonUtils.readTestData()`
2. **Builder classes** — Programmatic data construction via `HolidayOffersDataBuilder`, `OfferDataBuilder`, `UserDataBuilder`

### GraphQL Support

- Query files stored in `src/test/resources/graphql/`
- `GraphQLUtils` loads `.graphql` files and builds payloads with variables
- `GraphQLPayloadBuilder` provides typed payload builders (e.g., `getCartPayload(cartId)`)

---

## Allure Reporting

### Generate and view report

```bash
mvn allure:serve
```

Or generate without opening:

```bash
mvn allure:report
```

Report output: `target/allure-report/`

### Report features

- **Epics/Features/Stories** — Tests organized by `@Epic`, `@Feature`, `@Story`
- **Severity levels** — BLOCKER, CRITICAL, NORMAL
- **Step-level tracing** — Every API call and validation logged as Allure steps
- **Request/Response logging** — Full HTTP details via `AllureRestAssured` filter
- **Custom categories** — API status mismatch, timeout, schema failure, GraphQL errors, assertion failures
- **Environment metadata** — API URLs, Java version, framework info

---

## Logging

Configured via `log4j2.xml`:
- Console output + rolling file (`logs/api-tests.log`)
- File rotation: 10MB size / daily, max 10 files
- `com.api` package at DEBUG level

---

## Configuration Reference

### config.properties

| Property | Description |
|----------|-------------|
| `active.env` | Active environment (`dev`, `qa`, `prod`) |
| `{env}.base.url` | Holiday Offers API base URL |
| `{env}.offer.api.base.url` | Offer API base URL |
| `{env}.cart.graphql.base.url` | Cart GraphQL API base URL |
| `{env}.user.api.base.url` | User API base URL |
| `{env}.oauth2.token.url` | OAuth2 token endpoint |
| `{env}.oauth2.client.id` | OAuth2 client ID |
| `{env}.oauth2.client.secret` | OAuth2 client secret |
| `connection.timeout` | Connection timeout in seconds (default: 10) |
| `response.timeout` | Response timeout in seconds (default: 30) |
| `retry.count` | Default retry count (default: 2) |
| `retry.delay` | Default retry delay in ms (default: 1000) |

---

## Adding New Tests

1. **Create a model** — Add POJOs in `src/main/java/com/api/models/`
2. **Add endpoint** — Define the path in `Endpoints.java`
3. **Add test data** — JSON file in `src/test/resources/testdata/` and/or a builder in `src/test/java/com/api/testdata/`
4. **Write the test** — Create a test class in `src/test/java/com/api/tests/` extending `BaseTest` (or using `SpecFactory` directly)
5. **Register in testng.xml** — Add the test class to the suite
6. **Annotate** — Use `@Order`, `@RetryOnStatusCode`, `@Epic`, `@Feature`, `@Story`, `@Severity`

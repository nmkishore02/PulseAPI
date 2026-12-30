# PulseAPI

A product inventory REST API built with Spring Boot and MySQL, together with the full set of QA work done on it: a Postman test suite of 142 test cases, a test plan, test cases, bug reports and an execution report.

The project has two halves:

- **Development:** a layered REST API with CRUD, validation, a uniform error format, pagination, filtering and Swagger documentation.
- **Testing:** positive, negative and boundary testing of every endpoint, automated in Postman and executed with Newman.

## Test results at a glance

| Measure | Result |
|---|---|
| Endpoints tested | 12 of 12 |
| Test cases executed / passed | 142 / 142 |
| Assertions executed / passed | 669 / 669 |
| Defects found | 13 |
| Defects fixed and retested | 9 |
| Defects open | 4 (all low severity) |

Results are from the recorded run of 2026-12-30. See the [test execution report](docs/qa/test-execution-report.md) and the [Newman HTML report](docs/qa/reports/newman-report.html).

**View online:**

- [QA results dashboard](https://nmkishore02.github.io/PulseAPI/qa/dashboard.html) - the same figures as charts
- [Newman HTML report](https://nmkishore02.github.io/PulseAPI/qa/reports/newman-report.html) - every request, response and assertion
- [All QA documentation](https://nmkishore02.github.io/PulseAPI/)

## Technology

| Purpose | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.2.1 (Web MVC, Data JPA, Validation) |
| Database | MySQL 8 |
| Build | Maven (wrapper included; no Maven install needed) |
| API documentation | springdoc-openapi 3.3.1 (Swagger UI) |
| API testing | Postman collection v2.1, Newman 6 |

## Architecture

```
Postman / Swagger UI
        |  HTTP + JSON
        v
Controller    URL and HTTP method mapping, status codes
        v
Service       business rules: duplicates, missing records, partial updates
        v
Repository    Spring Data JPA
        v
MySQL

Cross-cutting: request/response DTOs with Bean Validation,
               one global exception handler, OpenAPI configuration
```

```
src/main/java/com/pulseapi/
├── controller/    CategoryController, ProductController
├── service/       CategoryService, ProductService
├── repository/    CategoryRepository, ProductRepository
├── entity/        Category, Product
├── dto/           request, response, page and error shapes
├── exception/     custom exceptions and GlobalExceptionHandler
└── config/        OpenApiConfig
postman/           collection and environment
docs/qa/           test plan, scenarios, cases, bug reports, reports
db/                database setup script template
```

## API

Base URL: `http://localhost:8081/api/v1`

### Categories

| Method | Path | Description | Success |
|---|---|---|---|
| GET | `/categories` | List all categories | 200 |
| GET | `/categories/{id}` | Get one category | 200 |
| POST | `/categories` | Create a category | 201 |
| PUT | `/categories/{id}` | Replace a category | 200 |
| PATCH | `/categories/{id}` | Update part of a category | 200 |
| DELETE | `/categories/{id}` | Delete a category (refused while it has products) | 204 |

### Products

| Method | Path | Description | Success |
|---|---|---|---|
| GET | `/products` | List products with paging, sorting and filtering | 200 |
| GET | `/products/{id}` | Get one product | 200 |
| POST | `/products` | Create a product | 201 |
| PUT | `/products/{id}` | Replace a product | 200 |
| PATCH | `/products/{id}` | Update part of a product | 200 |
| DELETE | `/products/{id}` | Delete a product | 204 |

Query parameters for `GET /products`, all optional:

| Parameter | Meaning | Default |
|---|---|---|
| `page` | Zero-based page number, 0 to 100000 | 0 |
| `size` | Items per page, 1 to 100 | 20 |
| `sort` | `id`, `sku`, `name`, `price`, `stockQuantity` or `createdAt`, optionally with `,asc` or `,desc` | `id,asc` |
| `categoryId` | Only products in this category | - |
| `search` | Only products whose name contains this text (case-insensitive) | - |
| `minPrice`, `maxPrice` | Inclusive price range | - |

### Example

Request:

```http
POST /api/v1/products
Content-Type: application/json

{
  "sku": "ELEC-001",
  "name": "Smartphone X",
  "description": "6.1 inch display, 128 GB",
  "price": 499.99,
  "stockQuantity": 25,
  "categoryId": 1
}
```

Response `201 Created`, with header `Location: http://localhost:8081/api/v1/products/1`:

```json
{
  "id": 1,
  "sku": "ELEC-001",
  "name": "Smartphone X",
  "description": "6.1 inch display, 128 GB",
  "price": 499.99,
  "stockQuantity": 25,
  "category": { "id": 1, "name": "Electronics" },
  "createdAt": "2026-12-30T10:15:30.123456Z",
  "updatedAt": "2026-12-30T10:15:30.123456Z"
}
```

### Validation rules

| Resource | Field | Rule |
|---|---|---|
| Category | `name` | Required, unique (case-insensitive), 2 to 50 characters |
| Category | `description` | Optional, at most 255 characters |
| Product | `sku` | Required, unique, 3 to 20 characters, letters, digits and single hyphens; stored in upper case |
| Product | `name` | Required, 2 to 100 characters |
| Product | `description` | Optional, at most 500 characters |
| Product | `price` | Required, 0.01 to 9999999.99, at most 2 decimal places |
| Product | `stockQuantity` | Required, whole number from 0 to 1000000 |
| Product | `categoryId` | Required, must be an existing category |

### Errors

Every error has the same body:

```json
{
  "timestamp": "2026-12-30T10:15:30.123Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/v1/products",
  "fieldErrors": [
    { "field": "price", "message": "price must be at least 0.01" }
  ]
}
```

| Status | When |
|---|---|
| 400 | Validation failure, malformed JSON, wrong type, invalid query parameter, unknown `categoryId` in a body |
| 404 | No record with that id, or no such URL |
| 405 | HTTP method not supported by the URL |
| 409 | Duplicate category name or SKU; deleting a category that still has products |
| 415 | Request body is not JSON |

## Running the application

### Prerequisites

- Java 21
- MySQL 8 running on `localhost:3306`

### 1. Create the database and a database user

Copy `db/setup.example.sql`, replace both occurrences of `CHANGE_ME` with a password of your choice, and run it as a MySQL administrator:

```
mysql -u root -p < db/setup.example.sql
```

This creates the `pulseapi` database and a `pulseapi` user that has rights on that database only.

### 2. Give the application the password

Copy `application-local.example.properties` to `application-local.properties` in the project root and set the same password:

```
DB_USERNAME=pulseapi
DB_PASSWORD=your-password
```

This file is ignored by Git. Environment variables with the same names also work.

### 3. Start

Windows:

```
mvnw.cmd spring-boot:run
```

macOS / Linux:

```
./mvnw spring-boot:run
```

The tables are created automatically on first start. The application listens on port **8081**.

### 4. Open the documentation

- Swagger UI: http://localhost:8081/swagger-ui.html
- OpenAPI document: http://localhost:8081/v3/api-docs

Every endpoint is documented with a description, sample request body, and example responses for each status code. "Try it out" sends real requests.

## Running the tests

The application must be running.

### With Newman (command line)

Requires Node.js. Nothing needs to be installed globally:

```
npx newman run postman/PulseAPI.postman_collection.json -e postman/PulseAPI.local.postman_environment.json
```

With an HTML report:

```
npx -p newman -p newman-reporter-htmlextra newman run postman/PulseAPI.postman_collection.json -e postman/PulseAPI.local.postman_environment.json -r cli,htmlextra --reporter-htmlextra-export report.html
```

### With Postman

1. Import both files from the `postman/` folder.
2. Select the **PulseAPI Local** environment.
3. Run the whole collection in order (folders 00 to 07).

### How the collection is built

| Folder | Test cases | Content |
|---|---|---|
| 00 Setup | 1 | Checks the API is up; generates unique test data names |
| 01 Categories - Positive | 10 | Valid requests for every method |
| 02 Categories - Negative | 25 | Invalid input, duplicates, missing records, wrong method and content type |
| 03 Categories - Boundary | 10 | Values on and just beyond each limit |
| 04 Products - Positive | 26 | CRUD, paging, sorting, filtering, search |
| 05 Products - Negative | 38 | Invalid bodies and query parameters, duplicates, missing records |
| 06 Products - Boundary | 22 | Price, stock, SKU, name, description and page limits |
| 07 Relationship and Cleanup | 10 | Category/product rule; deletes all test data and verifies it is gone |

- **Environment variables:** `baseUrl` is configured; ids such as `categoryId` and `productId` are saved from responses and reused by later requests.
- **Reusable script:** a collection-level test script runs after every request and checks response time, content type and the error contract.
- **Reusable schemas:** JSON schemas for Category, Product, Page and Error are stored once as collection variables.
- **Repeatable:** each run uses a fresh run id in all names and SKUs, and cleans up after itself.

## QA documentation

| Document | Description |
|---|---|
| [Test plan](docs/qa/test-plan.md) | Scope, approach, techniques, environment, entry and exit criteria |
| [Test scenarios](docs/qa/test-scenarios.md) | Positive and negative scenarios linked to test cases |
| [Test cases](docs/qa/test-cases.md) | All 142 test cases with expected and actual results |
| [Bug reports](docs/qa/bug-reports.md) | 13 defects with steps, expected, actual, fix and retest |
| [Test execution report](docs/qa/test-execution-report.md) | Results of the recorded run |
| [API testing summary](docs/qa/api-testing-summary.md) | Outcome, coverage, defect statistics, limits |
| [QA results dashboard](docs/qa/dashboard.html) | One page with pass rate, coverage by type, status codes and defects by severity |
| [Newman HTML report](docs/qa/reports/newman-report.html) | Every request, response and assertion of the run |

### Notable defects found

| ID | Defect | Status |
|---|---|---|
| BUG-005 | A stock quantity of `1.5` was accepted and silently stored as `1` | Fixed |
| BUG-001 | A duplicate category name returned 500 instead of 409 | Fixed |
| BUG-009 | `page=2147483647` returned 500 | Fixed |
| BUG-008 | Searching for `%` returned every product | Fixed |

## Known limitations

- No authentication or authorisation.
- No Java unit or integration tests; all testing is at the API level through Postman.
- Performance, load and concurrency are not tested.
- Four low-severity defects are open (BUG-010 to BUG-013 in the bug reports).
- Tested on one environment only: Windows 11 with MySQL 8.0.

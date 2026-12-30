# PulseAPI - API Test Plan

| | |
|---|---|
| Project | PulseAPI - product inventory REST API |
| Version under test | 0.0.1-SNAPSHOT |
| Document date | 2026-12-30 |
| Test level | API (system) testing through HTTP |

## 1. Objective

Confirm that the PulseAPI endpoints behave as documented in Swagger: correct status codes, correct response bodies, correct data in the database after each call, and meaningful errors for every kind of invalid request.

## 2. Application under test

A Spring Boot REST API backed by MySQL with two resources.

| Resource | Base path | Operations |
|---|---|---|
| Category | `/api/v1/categories` | List, get, create, replace, partial update, delete |
| Product | `/api/v1/products` | List with paging, sorting and filtering; get, create, replace, partial update, delete |

A product belongs to exactly one category. Documentation: `http://localhost:8081/swagger-ui.html`.

## 3. Scope

### In scope

| Area | What is tested |
|---|---|
| Functional | Every endpoint with GET, POST, PUT, PATCH and DELETE |
| Status codes | 200, 201, 204, 400, 404, 405, 409, 415 |
| Response bodies | Field values, JSON schema, headers (`Location`, `Content-Type`) |
| Validation | Required fields, types, formats, lengths, numeric ranges |
| Negative | Missing fields, wrong types, malformed JSON, missing records, duplicates, wrong method, wrong content type |
| Boundary | Each limit at minimum - 1, minimum, maximum, maximum + 1 |
| Query parameters | Paging, sorting, filtering, search, and invalid values for each |
| Business rules | Unique category name, unique SKU, a category with products cannot be deleted |
| Data integrity | A rejected request changes nothing; a successful change is visible on the next GET |
| Error contract | One error format on every failure |

### Out of scope

| Area | Reason |
|---|---|
| Performance, load and stress | Not a goal of this project; only a 2000 ms per-response limit is checked |
| Security testing | The API has no authentication or authorisation |
| Concurrency | Needs parallel clients; not attempted |
| User interface | There is none |
| Java unit tests | Testing is done at the API level only |

## 4. Test approach

1. **Exploratory testing with curl** while each endpoint was built, to find defects early.
2. **Automated regression with Postman**: every case that matters is scripted in one collection.
3. **Execution with Newman** from the command line, producing HTML and JUnit reports.
4. **Defect cycle**: log the defect, fix it, retest it, add a regression test to the collection.

### Test design techniques

| Technique | How it is applied |
|---|---|
| Equivalence partitioning | One representative per class of input: valid, missing, null, blank, wrong type |
| Boundary value analysis | Name 1/2/50/51 characters; price 0/0.01/9999999.99/10000000.00; stock -1/0/1000000/1000001; page size 0/1/100/101 |
| Error guessing | Malformed JSON, SQL wildcard characters in search, values beyond integer range, decimals for whole numbers |
| State-based testing | Create, read, update, delete, read again; delete twice |
| CRUD coverage | Each resource is exercised with all five HTTP methods |

## 5. Test environment

| Item | Value |
|---|---|
| Operating system | Windows 11 |
| Java | 21 |
| Framework | Spring Boot 4.2.1 |
| Database | MySQL 8.0, schema `pulseapi`, dedicated user `pulseapi` |
| Base URL | `http://localhost:8081` |
| Test tools | Postman collection format v2.1, Newman 6.2.3, newman-reporter-htmlextra, curl |

## 6. Test data

- Each run generates a unique run id and builds all names and SKUs from it, so runs do not interfere with each other or with existing rows.
- Ids returned by create requests are stored in environment variables and reused by later requests.
- The last folder of the collection deletes everything the run created and verifies it is gone.
- Rejected boundary values are sent with POST, which creates nothing. Accepted boundary values are applied with PATCH to the run's own records.

## 7. Entry and exit criteria

### Entry

- The application starts and connects to MySQL.
- `GET /v3/api-docs` returns 200.
- The Postman environment has the correct `baseUrl`.

### Exit

- Every test case in the collection has been executed.
- 100% of assertions pass.
- No open defect of high or medium severity.
- Open low-severity defects are documented with a decision.
- The database holds no test data after the run.

## 8. Defect management

Defects are recorded in [bug-reports.md](bug-reports.md) with steps, expected result, actual result, severity, priority and status.

| Severity | Meaning |
|---|---|
| High | Wrong or lost data, a server error (500), or a broken core function |
| Medium | Wrong result or missing information, with a workaround |
| Low | Cosmetic, or behaviour that is lenient rather than wrong |

## 9. Deliverables

| Deliverable | File |
|---|---|
| Test plan | `docs/qa/test-plan.md` |
| Test scenarios | `docs/qa/test-scenarios.md` |
| Test cases | `docs/qa/test-cases.md` |
| Postman collection and environment | `postman/` |
| Bug reports | `docs/qa/bug-reports.md` |
| Test execution report | `docs/qa/test-execution-report.md` |
| Newman reports | `docs/qa/reports/` |
| API testing summary | `docs/qa/api-testing-summary.md` |

## 10. Risks

| Risk | Mitigation |
|---|---|
| Test data left behind makes later runs fail | Unique run id per run; cleanup folder; final check that nothing remains |
| Tests depend on execution order | Folders are numbered and must be run in order; stated in the collection description |
| A test passes without checking anything | A deliberately broken copy of the collection was run to confirm failures are reported |
| Only one environment (local) | `baseUrl` is an environment variable, so a second environment file is all another server needs |

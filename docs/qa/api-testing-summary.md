# PulseAPI - API Testing Summary

| | |
|---|---|
| Application | PulseAPI 0.0.1-SNAPSHOT - product inventory REST API |
| Testing period | 2026-12-30 |
| Final run | 2026-12-30, Newman 6.2.3, local environment |

## Outcome

The API meets the exit criteria in the [test plan](test-plan.md): every test case was executed, every assertion passed, no high or medium defect is open, and the four open low-severity defects are documented.

| Measure | Value |
|---|---|
| Endpoints tested | 12 of 12 |
| Test cases executed | 142 |
| Test cases passed | 142 |
| Assertions executed / passed | 669 / 669 |
| Defects found | 13 |
| Defects fixed and retested | 9 |
| Defects open | 4 (all low severity) |

## What was tested

| Resource | Endpoint | Positive | Negative | Boundary |
|---|---|---|---|---|
| Category | `GET /categories` | Yes | Yes (405 on wrong method) | - |
| Category | `GET /categories/{id}` | Yes | Yes | Yes |
| Category | `POST /categories` | Yes | Yes | Yes |
| Category | `PUT /categories/{id}` | Yes | Yes | - |
| Category | `PATCH /categories/{id}` | Yes | Yes | Yes |
| Category | `DELETE /categories/{id}` | Yes | Yes | - |
| Product | `GET /products` | Yes | Yes | Yes |
| Product | `GET /products/{id}` | Yes | Yes | - |
| Product | `POST /products` | Yes | Yes | Yes |
| Product | `PUT /products/{id}` | Yes | Yes | - |
| Product | `PATCH /products/{id}` | Yes | Yes | Yes |
| Product | `DELETE /products/{id}` | Yes | Yes | - |

### Test cases by type

| Type | Test cases | Share |
|---|---|---|
| Setup | 1 | 1% |
| Positive (folders 01 and 04) | 36 | 25% |
| Negative (folders 02 and 05) | 63 | 44% |
| Boundary (folders 03 and 06) | 32 | 23% |
| Relationship and cleanup (folder 07) | 10 | 7% |
| **Total** | **142** | |

### Status codes verified

200, 201, 204, 400, 404, 405, 409 and 415. A 500 response is treated as a defect wherever it appears.

## Defects

| Severity | Found | Closed | Open |
|---|---|---|---|
| High | 5 | 5 | 0 |
| Medium | 2 | 2 | 0 |
| Low | 6 | 2 | 4 |
| **Total** | **13** | **9** | **4** |

### Where the defects were found

| Activity | Defects |
|---|---|
| Exploratory testing while building CRUD | BUG-001 to BUG-004 |
| Negative and positive testing of the Product resource | BUG-005 to BUG-007 |
| Exploratory testing after the automated suite was already green | BUG-008, BUG-009 |
| Observed during testing, low impact, left open | BUG-010 to BUG-013 |

### Most significant findings

- **BUG-005, silent data change.** A stock quantity of `1.5` was accepted and stored as `1` with a 201 response. The client had no way to know.
- **BUG-001 and BUG-002, server errors on bad input.** A duplicate name or a missing name returned 500 instead of 409 and 400.
- **BUG-009, server error from one query parameter.** `page=2147483647` returned 500.
- **BUG-008, wrong search results.** Searching for `%` returned every product.

BUG-008 and BUG-009 were found by hand *after* the automated run reported 100%. A green suite shows that the cases someone thought of pass; it does not show that there are no defects.

## Open defects and recommendation

| ID | Summary | Recommendation |
|---|---|---|
| BUG-010 | Numbers sent as quoted strings are accepted | Accept; stored values are correct. Tighten only if strict typing is required |
| BUG-011 | Blank name gives two messages for one field | Fix when convenient; return one message per field |
| BUG-012 | Out-of-range integer gives a generic message | Fix when convenient; the status code is already correct |
| BUG-013 | PATCH cannot clear an optional field | Document (done in Swagger); PUT is the workaround |

None of these blocks release of the current scope.

## Limits of this testing

| Not tested | Consequence |
|---|---|
| Load and performance | Behaviour under many simultaneous users is unknown |
| Concurrency | Two clients creating the same name at the same moment were not tried |
| Security | The API has no authentication; anyone who can reach it can change data |
| Other environments | Only a local Windows machine with MySQL 8.0 |
| Postman desktop app | The collection was executed with Newman only |
| Java unit and integration tests | None exist; a code change is only caught by re-running the collection |

## Suggested next steps

1. Run the collection automatically on every code change (for example with GitHub Actions and the JUnit report).
2. Add Java integration tests for the service layer.
3. Add authentication, then negative tests for missing and invalid credentials.
4. Add a concurrency test for duplicate creation.

## Documents

| Document | File |
|---|---|
| Test plan | [test-plan.md](test-plan.md) |
| Test scenarios | [test-scenarios.md](test-scenarios.md) |
| Test cases with results | [test-cases.md](test-cases.md) |
| Bug reports | [bug-reports.md](bug-reports.md) |
| Test execution report | [test-execution-report.md](test-execution-report.md) |
| Newman HTML report | [reports/newman-report.html](reports/newman-report.html) |
| QA results dashboard | [dashboard.html](dashboard.html) |

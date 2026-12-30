# PulseAPI - Test Execution Report

## Run details

| | |
|---|---|
| Date | 2026-12-30 |
| Build | PulseAPI 0.0.1-SNAPSHOT, after the fixes for BUG-001 to BUG-009 |
| Environment | Local, `http://localhost:8081`, Windows 11 |
| Stack | Java 21.0.12, Spring Boot 4.2.1, MySQL 8.0.46 |
| Test suite | `postman/PulseAPI.postman_collection.json` |
| Environment file | `postman/PulseAPI.local.postman_environment.json` |
| Runner | Newman 6.2.3 |
| Iterations | 1 |

**Command**

```
npx -p newman -p newman-reporter-htmlextra newman run postman/PulseAPI.postman_collection.json -e postman/PulseAPI.local.postman_environment.json -r cli,htmlextra,junit --reporter-htmlextra-export docs/qa/reports/newman-report.html --reporter-junit-export docs/qa/reports/newman-junit.xml
```

## Result

| Measure | Executed | Passed | Failed |
|---|---|---|---|
| Requests | 142 | 142 | 0 |
| Test scripts | 284 | 284 | 0 |
| Assertions | 669 | 669 | 0 |

- **Pass rate:** 100% of assertions.
- **Duration:** 12 seconds.
- **Response time:** average 12 ms, minimum 3 ms, maximum 79 ms. Every response was under the 2000 ms limit checked by the suite.
- **Exit code:** 0.

## Result by folder

| Folder | Requests | Assertions | Failed |
|---|---|---|---|
| 00 Setup | 1 | 5 | 0 |
| 01 Categories - Positive | 10 | 54 | 0 |
| 02 Categories - Negative | 25 | 121 | 0 |
| 03 Categories - Boundary | 10 | 44 | 0 |
| 04 Products - Positive | 26 | 125 | 0 |
| 05 Products - Negative | 38 | 184 | 0 |
| 06 Products - Boundary | 22 | 99 | 0 |
| 07 Relationship and Cleanup | 10 | 37 | 0 |
| **Total** | **142** | **669** | **0** |

## Coverage of the run

**By HTTP method**

| GET | POST | PUT | PATCH | DELETE |
|---|---|---|---|---|
| 49 | 48 | 10 | 25 | 10 |

**By response status code**

| Code | Meaning | Responses |
|---|---|---|
| 200 | OK | 50 |
| 201 | Created | 5 |
| 204 | No Content | 5 |
| 400 | Bad Request | 56 |
| 404 | Not Found | 14 |
| 405 | Method Not Allowed | 1 |
| 409 | Conflict | 9 |
| 415 | Unsupported Media Type | 2 |

82 of the 142 requests (58%) expect an error response, so negative and boundary testing make up more than half of the suite.

## Checks applied to every response

The collection-level script adds these to each request, on top of the request's own tests:

| Check | Applied when |
|---|---|
| Response time is below 2000 ms | Always |
| Content-Type is `application/json` | The response has a body |
| Body is empty | Status is 204 |
| Body follows the error contract, and its `status` and `path` match the request | Status is 400 or above |

## Test data

- The first request generates a run id from the clock; every name and SKU used in the run contains it, so the suite can be re-run without collisions.
- The last folder deletes everything the run created and then confirms that a search for the run id returns nothing.
- After the run the database held exactly the rows it held before: 2 categories and 3 products.

## Defects

| | Count |
|---|---|
| Found during the project | 13 |
| Fixed and retested (closed) | 9 |
| Open | 4, all low severity |

Details are in [bug-reports.md](bug-reports.md). The nine closed defects each have at least one regression test in the collection. The four open defects are not asserted by the collection, which is why the run is 100% green while defects remain open.

## Evidence

| File | Content |
|---|---|
| [reports/newman-report.html](reports/newman-report.html) | Full HTML report: every request, response and assertion |
| [reports/newman-junit.xml](reports/newman-junit.xml) | JUnit XML, the format CI tools read |
| [reports/newman-cli.txt](reports/newman-cli.txt) | Console output of the run |

## Check that the suite can fail

A suite that cannot fail proves nothing. A modified copy of the collection with three wrong expectations (a wrong price, a wrong error message and a tighter schema) was run against the same build; Newman reported 7 failed assertions. The copy was discarded.

## Not covered by this run

| Area | Reason |
|---|---|
| Postman desktop app | The collection was run with Newman only; import into the app was not checked |
| Performance and load | Out of scope; only a per-response time limit is checked |
| Security (authentication, authorisation) | The API has none |
| Concurrency (two clients creating the same name at once) | Not tested; the code has a database-level fallback for it |
| Automated unit or integration tests in Java | None written; all testing is at the API level |

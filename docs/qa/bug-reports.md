# PulseAPI - Bug Reports

Every defect below was found by actually sending the request shown and reading the response.
"Actual result" is the response the API returned at the time; "Retest" is the response after the fix.

- **Application:** PulseAPI 0.0.1-SNAPSHOT (Spring Boot 4.2.1, Java 21, MySQL 8.0.46)
- **Environment:** local, `http://localhost:8081`, Windows 11
- **Test dates:** 2026-12-30
- **Tools:** curl for exploratory testing, Postman collection run with Newman 6.2.3 for regression

## Summary

| ID | Title | Severity | Priority | Status |
|---|---|---|---|---|
| BUG-001 | Duplicate category name returns 500 instead of 409 | High | High | Closed |
| BUG-002 | Missing category name returns 500 instead of 400 | High | High | Closed |
| BUG-003 | Category can be created with an empty name | High | High | Closed |
| BUG-004 | Error responses contain no message | Medium | Medium | Closed |
| BUG-005 | Decimal stock quantity is silently truncated | High | High | Closed |
| BUG-006 | Price format differs between create and read responses | Low | Medium | Closed |
| BUG-007 | Wrong-type field is reported as invalid JSON | Low | Low | Closed |
| BUG-008 | Search treats % and _ as wildcards | Medium | Medium | Closed |
| BUG-009 | Very large page number returns 500 | High | Medium | Closed |
| BUG-010 | Numbers sent as quoted strings are accepted | Low | Low | Open |
| BUG-011 | Blank name produces two error messages for one field | Low | Low | Open |
| BUG-012 | Out-of-range integer is reported as invalid JSON | Low | Low | Open |
| BUG-013 | PATCH cannot clear an optional field | Low | Low | Open |

**Severity** is the impact on the system. **Priority** is how soon it should be fixed.
9 closed, 4 open. All open defects are low severity.

---

## BUG-001 - Duplicate category name returns 500 instead of 409

| | |
|---|---|
| Severity / Priority | High / High |
| Status | Closed |
| Found in | Phase 2 build (CRUD without validation), exploratory testing |
| Endpoint | `POST /api/v1/categories` |

**Precondition:** a category named `Consumer Electronics` exists.

**Steps**
1. Send `POST /api/v1/categories` with header `Content-Type: application/json` and body `{"name":"Consumer Electronics"}`.

**Expected:** `409 Conflict` with a message saying the name is already used.

**Actual:** `500 Internal Server Error`
```json
{"timestamp":"2026-12-30T09:55:41.770Z","status":500,"error":"Internal Server Error","path":"/api/v1/categories"}
```

**Cause:** nothing checked for duplicates, so the request reached MySQL and the unique index rejected it.

**Fix:** the service checks for an existing name (ignoring case) and throws an exception mapped to 409.

**Retest:** `409`, `"message":"Category with name 'Consumer Electronics' already exists"`.
Regression tests: *Create duplicate name*, *Create duplicate name in different case*.

---

## BUG-002 - Missing category name returns 500 instead of 400

| | |
|---|---|
| Severity / Priority | High / High |
| Status | Closed |
| Found in | Phase 2 build, exploratory testing |
| Endpoint | `POST /api/v1/categories` |

**Steps**
1. Send `POST /api/v1/categories` with body `{"description":"no name"}`.

**Expected:** `400 Bad Request` naming the missing field.

**Actual:** `500 Internal Server Error`
```json
{"timestamp":"2026-12-30T09:55:41.866Z","status":500,"error":"Internal Server Error","path":"/api/v1/categories"}
```

**Cause:** no validation; the NOT NULL column rejected the insert.

**Fix:** `@NotBlank` on the request field and `@Valid` on the controller parameter.

**Retest:** `400`, `"fieldErrors":[{"field":"name","message":"name is required"}]`.
Regression tests: *Create without name*, *Create with null name*, *Create with empty object*.

---

## BUG-003 - Category can be created with an empty name

| | |
|---|---|
| Severity / Priority | High / High |
| Status | Closed |
| Found in | Phase 2 build, exploratory testing |
| Endpoint | `POST /api/v1/categories` |

**Steps**
1. Send `POST /api/v1/categories` with body `{"name":""}`.

**Expected:** `400 Bad Request`.

**Actual:** `201 Created`; a category with an empty name was stored.
```json
{"id":4,"name":"","description":null,"createdAt":"2026-12-30T09:55:41.932001Z","updatedAt":"2026-12-30T09:55:41.932001Z"}
```

**Impact:** invalid data in the database. Only one such row could ever exist, because the next attempt would hit BUG-001.

**Fix:** `@NotBlank` and `@Size(min = 2, max = 50)`; the name is trimmed before the rules apply.

**Retest:** `400` for `""`, for `"   "` and for `" A "`.
Regression tests: *Create with empty name*, *Create with whitespace-only name*, *Name of 1 character after trimming is rejected*.

---

## BUG-004 - Error responses contain no message

| | |
|---|---|
| Severity / Priority | Medium / Medium |
| Status | Closed |
| Found in | Phase 2 build, exploratory testing |
| Endpoint | All |

**Steps**
1. Send `GET /api/v1/categories/9999`.

**Expected:** a body that says what went wrong.

**Actual:** `404` with no explanation.
```json
{"timestamp":"2026-12-30T09:55:41.492Z","status":404,"error":"Not Found","path":"/api/v1/categories/9999"}
```

**Fix:** a global exception handler returns one error format for every failure, with `message` and `fieldErrors`.

**Retest:** `404`, `"message":"Category with id 9999 was not found"`.
Regression test: the collection-level script *Error body follows the error contract* runs after every request.

---

## BUG-005 - Decimal stock quantity is silently truncated

| | |
|---|---|
| Severity / Priority | High / High |
| Status | Closed |
| Found in | Phase 4 build, negative testing |
| Endpoint | `POST /api/v1/products` |

**Steps**
1. Send `POST /api/v1/products` with body
   `{"sku":"NEG-002","name":"Dec","price":1,"stockQuantity":1.5,"categoryId":1}`.

**Expected:** `400 Bad Request`; stock must be a whole number.

**Actual:** `201 Created`; the product was stored with `"stockQuantity":1`.

**Impact:** the stored value differs from the value sent and the client is not told. For an inventory system this is silent data corruption.

**Cause:** the JSON library converts a decimal to an integer by default.

**Fix:** `spring.jackson.deserialization.accept-float-as-int=false`.

**Retest:** `400`, `"fieldErrors":[{"field":"stockQuantity","message":"stockQuantity has a value of the wrong type"}]`.
Regression test: *Create with decimal stock*.

---

## BUG-006 - Price format differs between create and read responses

| | |
|---|---|
| Severity / Priority | Low / Medium |
| Status | Closed |
| Found in | Phase 4 build, positive testing |
| Endpoint | `POST`, `PUT`, `PATCH /api/v1/products` |

**Steps**
1. Create a product with `"price":29.5`. Note the price in the response.
2. Send `GET /api/v1/products/{id}` for the same product.

**Expected:** the same representation in both responses.

**Actual:** the create response returned `"price":29.5`; the GET returned `"price":29.50`.

**Fix:** the price is normalised to two decimal places when it is set on the entity.

**Retest:** create with `29.5` returns `29.50`; create with `15` returns `15.00`; PATCH with `7.1` returns `7.10`.
Regression tests: *Price is returned with two decimal places* (two requests).

---

## BUG-007 - Wrong-type field is reported as invalid JSON

| | |
|---|---|
| Severity / Priority | Low / Low |
| Status | Closed |
| Found in | Phase 4 build, negative testing |
| Endpoint | `POST /api/v1/products` |

**Steps**
1. Send `POST /api/v1/products` with a valid body except `"price":"abc"`.

**Expected:** `400` identifying `price` as the problem.

**Actual:** `400` with `"message":"Request body is missing or is not valid JSON"`. The JSON was valid, so the message is misleading.

**Fix:** the handler reads the failing field from the parser error.

**Retest:** `400`, `"fieldErrors":[{"field":"price","message":"price has a value of the wrong type"}]`.
Regression tests: *Create with text as price*, *Create with text as stock*, *Create with name of the wrong type*.

---

## BUG-008 - Search treats % and _ as wildcards

| | |
|---|---|
| Severity / Priority | Medium / Medium |
| Status | Closed |
| Found in | Phase 7 build, exploratory testing after the first automated run passed |
| Endpoint | `GET /api/v1/products?search=` |

**Precondition:** 4 products exist; none has `%` or `_` in its name.

**Steps**
1. Send `GET /api/v1/products?search=%25` (`%25` is the URL encoding of `%`).
2. Send `GET /api/v1/products?search=_`.

**Expected:** `"totalElements":0` for both, since no name contains those characters.

**Actual:** `"totalElements":4` for both. Every product matched.

**Cause:** the search text was placed into a SQL `LIKE` pattern unescaped, where `%` and `_` are wildcards. This is not SQL injection (the value is a bound parameter), but the results are wrong.

**Fix:** `%`, `_` and the escape character are escaped before the query runs.

**Retest:** `"totalElements":0` for both; a normal search (`search=pro`) still returns 1.
Regression tests: *Search treats % as ordinary text*, *Search treats _ as ordinary text*.

---

## BUG-009 - Very large page number returns 500

| | |
|---|---|
| Severity / Priority | High / Medium |
| Status | Closed |
| Found in | Phase 7 build, exploratory boundary testing |
| Endpoint | `GET /api/v1/products?page=` |

**Steps**
1. Send `GET /api/v1/products?page=2147483647&size=100`.

**Expected:** `200` with an empty page, or `400` if the value is out of range.

**Actual:** `500 Internal Server Error`
```json
{"status":500,"error":"Internal Server Error","message":"An unexpected error occurred","path":"/api/v1/products","fieldErrors":[]}
```

**Cause:** page number multiplied by page size exceeds what the database offset can hold.

**Fix:** `page` is limited to 0 to 100000.

**Retest:** `400`, `"fieldErrors":[{"field":"page","message":"page must be between 0 and 100000"}]`. `page=100000` returns `200`.
Regression tests: *List with page at the 32-bit maximum*, *List with page above the limit*, *Page 100000 is accepted*.

---

## BUG-010 - Numbers sent as quoted strings are accepted

| | |
|---|---|
| Severity / Priority | Low / Low |
| Status | Open |
| Endpoint | `POST`, `PUT`, `PATCH /api/v1/products` |

**Steps**
1. Send `POST /api/v1/products` with body
   `{"sku":"OBS-001","name":"String price","price":"12.50","stockQuantity":"3","categoryId":"1"}`.

**Expected:** `400`; the documented type of these fields is number.

**Actual:** `201 Created` with `"price":12.50,"stockQuantity":3`.

**Note:** the stored values are correct, so no data is damaged. The API is more lenient than its documentation. Reproduced on the final build.

---

## BUG-011 - Blank name produces two error messages for one field

| | |
|---|---|
| Severity / Priority | Low / Low |
| Status | Open |
| Endpoint | `POST /api/v1/categories`, `POST /api/v1/products` |

**Steps**
1. Send `POST /api/v1/categories` with body `{"name":""}`.

**Expected:** one message for the field.

**Actual:** `400` with two entries for `name`:
```json
"fieldErrors":[{"field":"name","message":"name is required"},{"field":"name","message":"name must be between 2 and 50 characters"}]
```

**Note:** both statements are true, but a client that shows one message per field has to pick. Reproduced on the final build.

---

## BUG-012 - Out-of-range integer is reported as invalid JSON

| | |
|---|---|
| Severity / Priority | Low / Low |
| Status | Open |
| Endpoint | `POST /api/v1/products` |

**Steps**
1. Send `POST /api/v1/products` with a valid body except `"stockQuantity":99999999999`.

**Expected:** `400` naming `stockQuantity`, as other type errors do since BUG-007.

**Actual:** `400` with `"message":"Request body is missing or is not valid JSON"` and empty `fieldErrors`.

**Note:** the status code is right; only the message is unhelpful. Reproduced on the final build.

---

## BUG-013 - PATCH cannot clear an optional field

| | |
|---|---|
| Severity / Priority | Low / Low |
| Status | Open |
| Endpoint | `PATCH /api/v1/categories/{id}`, `PATCH /api/v1/products/{id}` |

**Precondition:** a product with a description.

**Steps**
1. Send `PATCH /api/v1/products/{id}` with body `{"description":null}`.

**Expected:** the description is removed.

**Actual:** `200`; the description is unchanged.

**Note:** the API cannot tell "field sent as null" from "field not sent". Workaround: use PUT, which replaces every field. This is documented in Swagger. Reproduced on the final build.

---

## Observations that are not defects

| Observation | Why it is not logged as a defect |
|---|---|
| Unknown fields in a body (`"colour":"red"`, `"id":777`) are ignored | Common, tolerant behaviour; the id in the URL is always the one used |
| `GET /api/v1/categories/` (trailing slash) returns 404 | Consistent; the documented URL has no trailing slash |
| A name such as `<script>alert(1)</script>` is stored and returned as text | The API returns JSON, not HTML; escaping is the job of whatever displays it |
| A body with a repeated key uses the last value | Standard JSON parser behaviour |
| `"price":1e2` is accepted as 100.00 | Valid JSON number notation |
| Names with accents and emoji are stored and returned correctly | Verified with `Toys 🚀 café` |

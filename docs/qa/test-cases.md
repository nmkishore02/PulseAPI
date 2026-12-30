# PulseAPI - Test Cases

These are the test cases automated in `postman/PulseAPI.postman_collection.json`. One row is one request.
The **Actual** and **Result** columns come from the recorded Newman run of 2026-12-30 (see [test-execution-report.md](test-execution-report.md)); they were filled in from the run output, not by hand.

- **Base URL:** `{{baseUrl}}` = `http://localhost:8081`. Paths below are relative to `/api/v1`.
- **`{{...}}`** is a Postman variable. `{{runId}}` is unique per run; `{{categoryId}}`, `{{productId}}` and similar are saved from earlier responses.
- **Common checks** apply to every case and are not repeated in the tables: response time below 2000 ms; JSON content type when there is a body; empty body on 204; error contract on any status of 400 or above.
- **Result** is Pass only if every assertion of the request passed, including the common checks.

## Detailed examples

Three cases written out in full to show the format. The tables that follow hold the same information in compact form.

### TC-CAT-POS-01 - Create category

| | |
|---|---|
| Type | Positive |
| Precondition | API is running; no category named `QA Electronics {{runId}}` exists |
| Request | `POST /api/v1/categories` with `Content-Type: application/json` |
| Test data | `{"name": "QA Electronics {{runId}}", "description": "Created by the Postman collection"}` |
| Steps | 1. Send the request. 2. Read the status code, headers and body. |
| Expected | Status 201. Body matches the Category schema and echoes the name and description. `Location` header ends with `/api/v1/categories/{id}`. `createdAt` equals `updatedAt`. |
| Postcondition | `categoryId` is saved to the environment for later cases |

### TC-PRD-NEG-07 - Create with decimal stock

| | |
|---|---|
| Type | Negative (regression for BUG-005) |
| Precondition | Category `{{categoryId}}` exists |
| Request | `POST /api/v1/products` |
| Test data | Valid product body except `"stockQuantity": 1.5` |
| Steps | 1. Send the request. 2. Read the status code and body. |
| Expected | Status 400. `message` is `Validation failed`. `fieldErrors` names `stockQuantity`. No product is created. |

### TC-REL-01 - Category with products cannot be deleted

| | |
|---|---|
| Type | Negative (business rule) |
| Precondition | Category `{{categoryId}}` has two products |
| Request | `DELETE /api/v1/categories/{{categoryId}}` |
| Test data | None |
| Steps | 1. Send the request. 2. Send `GET /api/v1/categories/{{categoryId}}`. |
| Expected | Step 1 returns 409 with message `Category with id {id} still has products and cannot be deleted`. Step 2 returns 200: the category still exists. |

## 00 Setup

Checks the API is reachable and creates unique test data names for this run.

| ID | Test case | Request | Test data | Expected status | Expected result | Actual | Result |
|---|---|---|---|---|---|---|---|
| TC-SET-01 | API is up | `GET /v3/api-docs` | - | 200 | OpenAPI document describes PulseAPI; Run id was generated | 200 | Pass |

## 01 Categories - Positive

Valid requests for every HTTP method.

| ID | Test case | Request | Test data | Expected status | Expected result | Actual | Result |
|---|---|---|---|---|---|---|---|
| TC-CAT-POS-01 | Create category | `POST /categories` | `{ "name": "{{categoryName}}", "description": "Created by the Postman collection" }` | 201 | Body matches the Category schema; Body echoes the values sent; Location header points at the new category; createdAt equals updatedAt on a new record | 201 | Pass |
| TC-CAT-POS-02 | Create category without description | `POST /categories` | `{ "name": "{{categoryName2}}" }` | 201 | Body matches the Category schema; Description defaults to null | 201 | Pass |
| TC-CAT-POS-03 | Get category by id | `GET /categories/{{categoryId}}` | - | 200 | Body matches the Category schema; Returns the category that was created | 200 | Pass |
| TC-CAT-POS-04 | List categories | `GET /categories` | - | 200 | Body is an array of categories; List contains both categories created in this run | 200 | Pass |
| TC-CAT-POS-05 | Replace category (PUT) | `PUT /categories/{{categoryId}}` | `{ "name": "{{categoryNameRenamed}}" }` | 200 | Body matches the Category schema; Name is replaced; Description left out of a PUT becomes null; id and createdAt do not change | 200 | Pass |
| TC-CAT-POS-06 | Replace category keeping its own name | `PUT /categories/{{categoryId}}` | `{ "name": "{{categoryNameRenamed}}", "description": "Same name, new description" }` | 200 | A category may keep its own name (no false duplicate) | 200 | Pass |
| TC-CAT-POS-07 | Update description only (PATCH) | `PATCH /categories/{{categoryId}}` | `{ "description": "Patched description" }` | 200 | Body matches the Category schema; Description is changed; Name is left untouched | 200 | Pass |
| TC-CAT-POS-08 | PATCH with empty object changes nothing | `PATCH /categories/{{categoryId}}` | `{}` | 200 | Record is unchanged | 200 | Pass |
| TC-CAT-POS-09 | Name is trimmed on create | `POST /categories` | `{ "name": " QA Trim {{runId}} " }` | 201 | Surrounding spaces are removed | 201 | Pass |
| TC-CAT-POS-10 | Delete the trimmed category | `DELETE /categories/{{categoryIdTrim}}` | - | 204 | Status code only | 204 | Pass |

## 02 Categories - Negative

Invalid input, missing records, duplicates and wrong HTTP usage.

| ID | Test case | Request | Test data | Expected status | Expected result | Actual | Result |
|---|---|---|---|---|---|---|---|
| TC-CAT-NEG-01 | Create without name | `POST /categories` | `{ "description": "No name supplied" }` | 400 | fieldErrors reports: name | 400 | Pass |
| TC-CAT-NEG-02 | Create with empty name | `POST /categories` | `{ "name": "" }` | 400 | fieldErrors reports: name | 400 | Pass |
| TC-CAT-NEG-03 | Create with whitespace-only name | `POST /categories` | `{ "name": " " }` | 400 | fieldErrors reports: name | 400 | Pass |
| TC-CAT-NEG-04 | Create with null name | `POST /categories` | `{ "name": null }` | 400 | fieldErrors reports: name | 400 | Pass |
| TC-CAT-NEG-05 | Create with name of the wrong type | `POST /categories` | `{ "name": { "nested": true } }` | 400 | fieldErrors reports: name | 400 | Pass |
| TC-CAT-NEG-06 | Create with empty object | `POST /categories` | `{}` | 400 | fieldErrors reports: name | 400 | Pass |
| TC-CAT-NEG-07 | Create with malformed JSON | `POST /categories` | `{"name": "Broken"` | 400 | Error message is: Request body is missing or is not valid JSON; fieldErrors is empty | 400 | Pass |
| TC-CAT-NEG-08 | Create with no body | `POST /categories` | (empty body) | 400 | Error message is: Request body is missing or is not valid JSON | 400 | Pass |
| TC-CAT-NEG-09 | Create with text/plain content type | `POST /categories` | `hello` as `text/plain` | 415 | Message names the unsupported type | 415 | Pass |
| TC-CAT-NEG-10 | Create duplicate name | `POST /categories` | `{ "name": "{{categoryName2}}" }` | 409 | Error message is: Category with name '{{categoryName2}}' already exists; fieldErrors is empty | 409 | Pass |
| TC-CAT-NEG-11 | Create duplicate name in different case | `POST /categories` | `{ "name": " qa books {{runIdLower}} " }` | 409 | Duplicate check ignores case and spaces | 409 | Pass |
| TC-CAT-NEG-12 | Replace with another category's name | `PUT /categories/{{categoryId}}` | `{ "name": "{{categoryName2}}" }` | 409 | Error message is: Category with name '{{categoryName2}}' already exists | 409 | Pass |
| TC-CAT-NEG-13 | Patch to another category's name | `PATCH /categories/{{categoryId}}` | `{ "name": "{{categoryName2}}" }` | 409 | Status code only | 409 | Pass |
| TC-CAT-NEG-14 | Replace without name | `PUT /categories/{{categoryId}}` | `{ "description": "PUT needs a name" }` | 400 | fieldErrors reports: name | 400 | Pass |
| TC-CAT-NEG-15 | Patch with blank name | `PATCH /categories/{{categoryId}}` | `{ "name": " " }` | 400 | fieldErrors reports: name | 400 | Pass |
| TC-CAT-NEG-16 | Get missing category | `GET /categories/999999999` | - | 404 | Error message is: Category with id 999999999 was not found | 404 | Pass |
| TC-CAT-NEG-17 | Replace missing category | `PUT /categories/999999999` | `{ "name": "Valid Name" }` | 404 | Error message is: Category with id 999999999 was not found | 404 | Pass |
| TC-CAT-NEG-18 | Patch missing category | `PATCH /categories/999999999` | `{ "name": "Valid Name" }` | 404 | Status code only | 404 | Pass |
| TC-CAT-NEG-19 | Delete missing category | `DELETE /categories/999999999` | - | 404 | Status code only | 404 | Pass |
| TC-CAT-NEG-20 | Get with non-numeric id | `GET /categories/abc` | - | 400 | Error message is: Parameter 'id' has an invalid value: 'abc' | 400 | Pass |
| TC-CAT-NEG-21 | Get with id 0 | `GET /categories/0` | - | 404 | Status code only | 404 | Pass |
| TC-CAT-NEG-22 | Get with negative id | `GET /categories/-1` | - | 404 | Status code only | 404 | Pass |
| TC-CAT-NEG-23 | DELETE on the collection URL | `DELETE /categories` | - | 405 | Message names the method | 405 | Pass |
| TC-CAT-NEG-24 | Unknown URL | `GET /unknown` | - | 404 | Error message is: No endpoint GET /api/v1/unknown | 404 | Pass |
| TC-CAT-NEG-25 | Invalid data did not change the category | `GET /categories/{{categoryId}}` | - | 200 | Record is exactly as the positive tests left it | 200 | Pass |

## 03 Categories - Boundary

Values just inside and just outside each limit. Rejected values are sent with POST (nothing is created); accepted values are applied with PATCH to the run's own category, so no extra rows are left behind.

| ID | Test case | Request | Test data | Expected status | Expected result | Actual | Result |
|---|---|---|---|---|---|---|---|
| TC-CAT-BND-01 | Name of 1 character is rejected | `POST /categories` | `{ "name": "A" }` | 400 | fieldErrors reports: name | 400 | Pass |
| TC-CAT-BND-02 | Name of 1 character after trimming is rejected | `POST /categories` | `{ "name": " A " }` | 400 | fieldErrors reports: name | 400 | Pass |
| TC-CAT-BND-03 | Name of 2 characters is accepted | `PATCH /categories/{{categoryId2}}` | `{ "name": "{{name2}}" }` | 200 | Name has length 2 | 200 | Pass |
| TC-CAT-BND-04 | Name of 50 characters is accepted | `PATCH /categories/{{categoryId2}}` | `{ "name": "{{name50}}" }` | 200 | Name has length 50 | 200 | Pass |
| TC-CAT-BND-05 | Name of 51 characters is rejected | `POST /categories` | `{ "name": "{{name51}}" }` | 400 | fieldErrors reports: name | 400 | Pass |
| TC-CAT-BND-06 | Description of 255 characters is accepted | `PATCH /categories/{{categoryId2}}` | `{ "description": "{{text255}}" }` | 200 | Description has length 255 | 200 | Pass |
| TC-CAT-BND-07 | Description of 256 characters is rejected | `POST /categories` | `{ "name": "QA Long {{runId}}", "description": "{{text256}}" }` | 400 | fieldErrors reports: description | 400 | Pass |
| TC-CAT-BND-08 | Two invalid fields are both reported | `POST /categories` | `{ "name": "A", "description": "{{text256}}" }` | 400 | fieldErrors reports: name, description | 400 | Pass |
| TC-CAT-BND-09 | Id beyond 64-bit range is rejected | `GET /categories/99999999999999999999` | - | 400 | Status code only | 400 | Pass |
| TC-CAT-BND-10 | Restore second category name | `PUT /categories/{{categoryId2}}` | `{ "name": "{{categoryName2}}" }` | 200 | Status code only | 200 | Pass |

## 04 Products - Positive

Valid requests for every HTTP method, plus paging, sorting and filtering.

| ID | Test case | Request | Test data | Expected status | Expected result | Actual | Result |
|---|---|---|---|---|---|---|---|
| TC-PRD-POS-01 | Create product | `POST /products` | `{ "sku": "{{sku1}}", "name": "QA Phone {{runId}}", "description": "Created by the Postman collection", "pri...` | 201 | Body matches the Product schema; Body echoes the values sent; Category summary matches the category used; Location header points at the new product | 201 | Pass |
| TC-PRD-POS-02 | Create product with lower-case SKU and zero stock | `POST /products` | `{ "sku": " qa-{{runIdLower}}-2 ", "name": "QA Book {{runId}}", "price": 29.5, "stockQuantity": 0, "category...` | 201 | Body matches the Product schema; SKU is trimmed and stored in upper case; Zero stock is allowed; Price is returned with two decimal places | 201 | Pass |
| TC-PRD-POS-03 | Get product by id | `GET /products/{{productId}}` | - | 200 | Body matches the Product schema; Returns the product that was created | 200 | Pass |
| TC-PRD-POS-04 | List products with defaults | `GET /products` | - | 200 | Body matches the Page schema; Defaults are page 0 and size 20; Content is never longer than the page size | 200 | Pass |
| TC-PRD-POS-05 | Filter by category | `GET /products?categoryId={{categoryId}}` | - | 200 | Body matches the Page schema; Only this run's two products are returned | 200 | Pass |
| TC-PRD-POS-06 | First page of size 1 | `GET /products?categoryId={{categoryId}}&size=1&page=0` | - | 200 | Body matches the Page schema; Paging numbers are correct | 200 | Pass |
| TC-PRD-POS-07 | Second page of size 1 | `GET /products?categoryId={{categoryId}}&size=1&page=1` | - | 200 | It is the last page; It holds a different product than page 0 | 200 | Pass |
| TC-PRD-POS-08 | Page beyond the end is empty | `GET /products?categoryId={{categoryId}}&size=1&page=50` | - | 200 | Content is empty but totals are still reported | 200 | Pass |
| TC-PRD-POS-09 | Largest page size 100 | `GET /products?size=100` | - | 200 | Size is accepted | 200 | Pass |
| TC-PRD-POS-10 | Sort by price descending | `GET /products?categoryId={{categoryId}}&sort=price,desc` | - | 200 | Prices are in descending order | 200 | Pass |
| TC-PRD-POS-11 | Sort by price ascending | `GET /products?categoryId={{categoryId}}&sort=price,asc` | - | 200 | Prices are in ascending order | 200 | Pass |
| TC-PRD-POS-12 | Sort by name without direction | `GET /products?categoryId={{categoryId}}&sort=name` | - | 200 | Direction defaults to ascending | 200 | Pass |
| TC-PRD-POS-13 | Search by name, ignoring case | `GET /products?search={{runIdLower}}` | - | 200 | Both products of this run match | 200 | Pass |
| TC-PRD-POS-14 | Search with no match | `GET /products?search=no-such-product-{{runId}}` | - | 200 | Empty page, not an error | 200 | Pass |
| TC-PRD-POS-15 | Search treats % as ordinary text | `GET /products?categoryId={{categoryId}}&search=%25` | - | 200 | No product name contains a percent sign, so nothing matches | 200 | Pass |
| TC-PRD-POS-16 | Search treats _ as ordinary text | `GET /products?categoryId={{categoryId}}&search=_` | - | 200 | No product name contains an underscore, so nothing matches | 200 | Pass |
| TC-PRD-POS-17 | Filter by price range | `GET /products?categoryId={{categoryId}}&minPrice=100&maxPrice=1000` | - | 200 | Only the product inside the range is returned | 200 | Pass |
| TC-PRD-POS-18 | Price range is inclusive at both ends | `GET /products?categoryId={{categoryId}}&minPrice=29.50&maxPrice=29.5` | - | 200 | The product priced exactly 29.50 is returned | 200 | Pass |
| TC-PRD-POS-19 | Filter by unknown category | `GET /products?categoryId=999999999` | - | 200 | Empty page, not an error | 200 | Pass |
| TC-PRD-POS-20 | All filters combined | `GET /products?categoryId={{categoryId}}&search=book&minPrice=1&maxPrice=100&sort=price,desc&size=5` | - | 200 | Exactly the book matches | 200 | Pass |
| TC-PRD-POS-21 | Replace product (PUT) | `PUT /products/{{productId}}` | `{ "sku": "{{sku1}}", "name": "QA Phone Pro {{runId}}", "price": 549.99, "stockQuantity": 20, "categoryId": ...` | 200 | Body matches the Product schema; Every field is replaced; Description left out of a PUT becomes null; A product may keep its own SKU | 200 | Pass |
| TC-PRD-POS-22 | Update stock only (PATCH) | `PATCH /products/{{productId}}` | `{ "stockQuantity": 18 }` | 200 | Body matches the Product schema; Stock is changed; Other fields are left untouched | 200 | Pass |
| TC-PRD-POS-23 | Update price only (PATCH) | `PATCH /products/{{productId}}` | `{ "price": 7.1 }` | 200 | Price is changed and stock is untouched; Price is returned with two decimal places | 200 | Pass |
| TC-PRD-POS-24 | Move product to another category (PATCH) | `PATCH /products/{{productId2}}` | `{ "categoryId": {{categoryId2}} }` | 200 | Category summary shows the new category | 200 | Pass |
| TC-PRD-POS-25 | Move product back (PATCH) | `PATCH /products/{{productId2}}` | `{ "categoryId": {{categoryId}} }` | 200 | Category is restored | 200 | Pass |
| TC-PRD-POS-26 | Changes are persisted | `GET /products/{{productId}}` | - | 200 | A fresh GET shows the patched values | 200 | Pass |

## 05 Products - Negative

Invalid bodies, invalid query parameters, duplicates and missing records.

| ID | Test case | Request | Test data | Expected status | Expected result | Actual | Result |
|---|---|---|---|---|---|---|---|
| TC-PRD-NEG-01 | Create with empty object | `POST /products` | `{}` | 400 | fieldErrors reports: sku, name, price, stockQuantity, categoryId; Exactly one error per missing field | 400 | Pass |
| TC-PRD-NEG-02 | Create without price | `POST /products` | `{ "sku": "QA-NEG-{{runId}}", "name": "No price", "stockQuantity": 1, "categoryId": {{categoryId}} }` | 400 | fieldErrors reports: price | 400 | Pass |
| TC-PRD-NEG-03 | Create without categoryId | `POST /products` | `{ "sku": "QA-NEG-{{runId}}", "name": "No category", "price": 1, "stockQuantity": 1 }` | 400 | fieldErrors reports: categoryId | 400 | Pass |
| TC-PRD-NEG-04 | Create with unknown categoryId | `POST /products` | `{ "sku": "QA-NEG-{{runId}}", "name": "Ghost category", "price": 1, "stockQuantity": 1, "categoryId": 999999...` | 400 | Error message is: Category with id 999999999 does not exist | 400 | Pass |
| TC-PRD-NEG-05 | Create with text as price | `POST /products` | `{ "sku": "QA-NEG-{{runId}}", "name": "Text price", "price": "abc", "stockQuantity": 1, "categoryId": {{cate...` | 400 | fieldErrors reports: price | 400 | Pass |
| TC-PRD-NEG-06 | Create with text as stock | `POST /products` | `{ "sku": "QA-NEG-{{runId}}", "name": "Text stock", "price": 1, "stockQuantity": "ten", "categoryId": {{cate...` | 400 | fieldErrors reports: stockQuantity | 400 | Pass |
| TC-PRD-NEG-07 | Create with decimal stock | `POST /products` | `{ "sku": "QA-NEG-{{runId}}", "name": "Decimal stock", "price": 1, "stockQuantity": 1.5, "categoryId": {{cat...` | 400 | fieldErrors reports: stockQuantity | 400 | Pass |
| TC-PRD-NEG-08 | Create with space in SKU | `POST /products` | `{ "sku": "QA NEG 1", "name": "Bad sku", "price": 1, "stockQuantity": 1, "categoryId": {{categoryId}} }` | 400 | fieldErrors reports: sku | 400 | Pass |
| TC-PRD-NEG-09 | Create with symbol in SKU | `POST /products` | `{ "sku": "QA_NEG!", "name": "Bad sku", "price": 1, "stockQuantity": 1, "categoryId": {{categoryId}} }` | 400 | fieldErrors reports: sku | 400 | Pass |
| TC-PRD-NEG-10 | Create with double hyphen in SKU | `POST /products` | `{ "sku": "QA--NEG", "name": "Bad sku", "price": 1, "stockQuantity": 1, "categoryId": {{categoryId}} }` | 400 | fieldErrors reports: sku | 400 | Pass |
| TC-PRD-NEG-11 | Create with blank name | `POST /products` | `{ "sku": "QA-NEG-{{runId}}", "name": " ", "price": 1, "stockQuantity": 1, "categoryId": {{categoryId}} }` | 400 | fieldErrors reports: name | 400 | Pass |
| TC-PRD-NEG-12 | Create with malformed JSON | `POST /products` | `{"sku":` | 400 | Error message is: Request body is missing or is not valid JSON | 400 | Pass |
| TC-PRD-NEG-13 | Create with XML content type | `POST /products` | `<product/>` as `application/xml` | 415 | Status code only | 415 | Pass |
| TC-PRD-NEG-14 | Create duplicate SKU | `POST /products` | `{ "sku": "{{sku1}}", "name": "Duplicate", "price": 1, "stockQuantity": 1, "categoryId": {{categoryId}} }` | 409 | Error message is: Product with sku '{{sku1}}' already exists; fieldErrors is empty | 409 | Pass |
| TC-PRD-NEG-15 | Create duplicate SKU in lower case | `POST /products` | `{ "sku": "qa-{{runIdLower}}-1", "name": "Duplicate", "price": 1, "stockQuantity": 1, "categoryId": {{catego...` | 409 | Error message is: Product with sku '{{sku1}}' already exists | 409 | Pass |
| TC-PRD-NEG-16 | Replace with another product's SKU | `PUT /products/{{productId}}` | `{ "sku": "{{sku2}}", "name": "Steal sku", "price": 1, "stockQuantity": 1, "categoryId": {{categoryId}} }` | 409 | Error message is: Product with sku '{{sku2}}' already exists | 409 | Pass |
| TC-PRD-NEG-17 | Patch to another product's SKU | `PATCH /products/{{productId}}` | `{ "sku": "{{sku2}}" }` | 409 | Status code only | 409 | Pass |
| TC-PRD-NEG-18 | Replace with missing fields | `PUT /products/{{productId}}` | `{ "name": "Only a name" }` | 400 | fieldErrors reports: sku, price, stockQuantity, categoryId | 400 | Pass |
| TC-PRD-NEG-19 | Patch with negative stock | `PATCH /products/{{productId}}` | `{ "stockQuantity": -1 }` | 400 | fieldErrors reports: stockQuantity | 400 | Pass |
| TC-PRD-NEG-20 | Patch with unknown category | `PATCH /products/{{productId}}` | `{ "categoryId": 999999999 }` | 400 | Error message is: Category with id 999999999 does not exist | 400 | Pass |
| TC-PRD-NEG-21 | Get missing product | `GET /products/999999999` | - | 404 | Error message is: Product with id 999999999 was not found | 404 | Pass |
| TC-PRD-NEG-22 | Replace missing product | `PUT /products/999999999` | `{ "sku": "QA-NEG-{{runId}}", "name": "Valid", "price": 1, "stockQuantity": 1, "categoryId": {{categoryId}} }` | 404 | Status code only | 404 | Pass |
| TC-PRD-NEG-23 | Patch missing product | `PATCH /products/999999999` | `{ "price": 5 }` | 404 | Status code only | 404 | Pass |
| TC-PRD-NEG-24 | Delete missing product | `DELETE /products/999999999` | - | 404 | Status code only | 404 | Pass |
| TC-PRD-NEG-25 | Get with non-numeric id | `GET /products/abc` | - | 400 | Error message is: Parameter 'id' has an invalid value: 'abc' | 400 | Pass |
| TC-PRD-NEG-26 | List with negative page | `GET /products?page=-1` | - | 400 | fieldErrors reports: page | 400 | Pass |
| TC-PRD-NEG-27 | List with page above the limit | `GET /products?page=100001` | - | 400 | fieldErrors reports: page | 400 | Pass |
| TC-PRD-NEG-28 | List with page at the 32-bit maximum | `GET /products?page=2147483647&size=100` | - | 400 | fieldErrors reports: page | 400 | Pass |
| TC-PRD-NEG-29 | List with size 0 | `GET /products?size=0` | - | 400 | fieldErrors reports: size | 400 | Pass |
| TC-PRD-NEG-30 | List with size 101 | `GET /products?size=101` | - | 400 | fieldErrors reports: size | 400 | Pass |
| TC-PRD-NEG-31 | List with non-numeric size | `GET /products?size=abc` | - | 400 | Error message is: Parameter 'size' has an invalid value: 'abc' | 400 | Pass |
| TC-PRD-NEG-32 | List with unknown sort field | `GET /products?sort=password` | - | 400 | Message lists the allowed fields | 400 | Pass |
| TC-PRD-NEG-33 | List with invalid sort direction | `GET /products?sort=price,up` | - | 400 | Error message is: sort direction must be asc or desc | 400 | Pass |
| TC-PRD-NEG-34 | List with minPrice above maxPrice | `GET /products?minPrice=50&maxPrice=10` | - | 400 | Error message is: minPrice must not be greater than maxPrice | 400 | Pass |
| TC-PRD-NEG-35 | List with negative minPrice | `GET /products?minPrice=-1` | - | 400 | fieldErrors reports: minPrice | 400 | Pass |
| TC-PRD-NEG-36 | List with non-numeric categoryId | `GET /products?categoryId=abc` | - | 400 | Status code only | 400 | Pass |
| TC-PRD-NEG-37 | Invalid data did not change the product | `GET /products/{{productId}}` | - | 200 | Record is exactly as the positive tests left it | 200 | Pass |
| TC-PRD-NEG-38 | No product was created by the invalid requests | `GET /products?search=QA-NEG&size=1` | - | 200 | Search by the negative-test names finds nothing | 200 | Pass |

## 06 Products - Boundary

Values just inside and just outside each limit. Rejected values are sent with POST (nothing is created); accepted values are applied with PATCH to the run's own product.

| ID | Test case | Request | Test data | Expected status | Expected result | Actual | Result |
|---|---|---|---|---|---|---|---|
| TC-PRD-BND-01 | Page 100000 is accepted | `GET /products?page=100000&size=100` | - | 200 | Highest page number returns an empty page | 200 | Pass |
| TC-PRD-BND-02 | Price 0 is rejected | `POST /products` | `{ "sku": "QA-BND-{{runId}}", "name": "Boundary", "price": 0, "stockQuantity": 1, "categoryId": {{categoryId...` | 400 | fieldErrors reports: price | 400 | Pass |
| TC-PRD-BND-03 | Price -0.01 is rejected | `POST /products` | `{ "sku": "QA-BND-{{runId}}", "name": "Boundary", "price": -0.01, "stockQuantity": 1, "categoryId": {{catego...` | 400 | fieldErrors reports: price | 400 | Pass |
| TC-PRD-BND-04 | Price 0.01 is accepted | `PATCH /products/{{productId}}` | `{ "price": 0.01 }` | 200 | Lowest price is stored | 200 | Pass |
| TC-PRD-BND-05 | Price 9999999.99 is accepted | `PATCH /products/{{productId}}` | `{ "price": 9999999.99 }` | 200 | Highest price is stored | 200 | Pass |
| TC-PRD-BND-06 | Price 10000000.00 is rejected | `POST /products` | `{ "sku": "QA-BND-{{runId}}", "name": "Boundary", "price": 10000000.00, "stockQuantity": 1, "categoryId": {{...` | 400 | fieldErrors reports: price | 400 | Pass |
| TC-PRD-BND-07 | Price with 3 decimals is rejected | `POST /products` | `{ "sku": "QA-BND-{{runId}}", "name": "Boundary", "price": 1.999, "stockQuantity": 1, "categoryId": {{catego...` | 400 | fieldErrors reports: price | 400 | Pass |
| TC-PRD-BND-08 | Stock -1 is rejected | `POST /products` | `{ "sku": "QA-BND-{{runId}}", "name": "Boundary", "price": 1, "stockQuantity": -1, "categoryId": {{categoryI...` | 400 | fieldErrors reports: stockQuantity | 400 | Pass |
| TC-PRD-BND-09 | Stock 0 is accepted | `PATCH /products/{{productId}}` | `{ "stockQuantity": 0 }` | 200 | Lowest stock is stored | 200 | Pass |
| TC-PRD-BND-10 | Stock 1000000 is accepted | `PATCH /products/{{productId}}` | `{ "stockQuantity": 1000000 }` | 200 | Highest stock is stored | 200 | Pass |
| TC-PRD-BND-11 | Stock 1000001 is rejected | `POST /products` | `{ "sku": "QA-BND-{{runId}}", "name": "Boundary", "price": 1, "stockQuantity": 1000001, "categoryId": {{cate...` | 400 | fieldErrors reports: stockQuantity | 400 | Pass |
| TC-PRD-BND-12 | Stock beyond 32-bit range is rejected | `POST /products` | `{ "sku": "QA-BND-{{runId}}", "name": "Boundary", "price": 1, "stockQuantity": 99999999999, "categoryId": {{...` | 400 | Status code only | 400 | Pass |
| TC-PRD-BND-13 | SKU of 2 characters is rejected | `POST /products` | `{ "sku": "AB", "name": "Boundary", "price": 1, "stockQuantity": 1, "categoryId": {{categoryId}} }` | 400 | fieldErrors reports: sku | 400 | Pass |
| TC-PRD-BND-14 | SKU of 3 characters is accepted | `PATCH /products/{{productId}}` | `{ "sku": "{{sku3}}" }` | 200 | SKU has length 3 | 200 | Pass |
| TC-PRD-BND-15 | SKU of 20 characters is accepted | `PATCH /products/{{productId}}` | `{ "sku": "{{sku20}}" }` | 200 | SKU has length 20 | 200 | Pass |
| TC-PRD-BND-16 | SKU of 21 characters is rejected | `POST /products` | `{ "sku": "{{sku21}}", "name": "Boundary", "price": 1, "stockQuantity": 1, "categoryId": {{categoryId}} }` | 400 | fieldErrors reports: sku | 400 | Pass |
| TC-PRD-BND-17 | Name of 1 character is rejected | `POST /products` | `{ "sku": "QA-BND-{{runId}}", "name": "B", "price": 1, "stockQuantity": 1, "categoryId": {{categoryId}} }` | 400 | fieldErrors reports: name | 400 | Pass |
| TC-PRD-BND-18 | Name of 2 characters is accepted | `PATCH /products/{{productId}}` | `{ "name": "TV" }` | 200 | Name has length 2 | 200 | Pass |
| TC-PRD-BND-19 | Name of 100 characters is accepted | `PATCH /products/{{productId}}` | `{ "name": "{{productName100}}" }` | 200 | Name has length 100 | 200 | Pass |
| TC-PRD-BND-20 | Name of 101 characters is rejected | `POST /products` | `{ "sku": "QA-BND-{{runId}}", "name": "{{productName101}}", "price": 1, "stockQuantity": 1, "categoryId": {{...` | 400 | fieldErrors reports: name | 400 | Pass |
| TC-PRD-BND-21 | Description of 501 characters is rejected | `POST /products` | `{ "sku": "QA-BND-{{runId}}", "name": "Boundary", "description": "{{text501}}", "price": 1, "stockQuantity":...` | 400 | fieldErrors reports: description | 400 | Pass |
| TC-PRD-BND-22 | Description of 500 characters is accepted | `PATCH /products/{{productId}}` | `{ "description": "{{text500}}" }` | 200 | Description has length 500 | 200 | Pass |

## 07 Relationship and Cleanup

Checks the rule between categories and products, then deletes everything this run created and proves it is gone.

| ID | Test case | Request | Test data | Expected status | Expected result | Actual | Result |
|---|---|---|---|---|---|---|---|
| TC-REL-01 | Category with products cannot be deleted | `DELETE /categories/{{categoryId}}` | - | 409 | Error message is: Category with id {{categoryId}} still has products and cannot be deleted | 409 | Pass |
| TC-REL-02 | Category still exists after refused delete | `GET /categories/{{categoryId}}` | - | 200 | Status code only | 200 | Pass |
| TC-REL-03 | Delete first product | `DELETE /products/{{productId}}` | - | 204 | Status code only | 204 | Pass |
| TC-REL-04 | Deleted product is gone | `GET /products/{{productId}}` | - | 404 | Error message is: Product with id {{productId}} was not found | 404 | Pass |
| TC-REL-05 | Deleting the same product again returns 404 | `DELETE /products/{{productId}}` | - | 404 | Status code only | 404 | Pass |
| TC-REL-06 | Delete second product | `DELETE /products/{{productId2}}` | - | 204 | Status code only | 204 | Pass |
| TC-REL-07 | Empty category can now be deleted | `DELETE /categories/{{categoryId}}` | - | 204 | Status code only | 204 | Pass |
| TC-REL-08 | Deleted category is gone | `GET /categories/{{categoryId}}` | - | 404 | Status code only | 404 | Pass |
| TC-REL-09 | Delete second category | `DELETE /categories/{{categoryId2}}` | - | 204 | Status code only | 204 | Pass |
| TC-REL-10 | Nothing from this run is left | `GET /products?search={{runId}}` | - | 200 | No product of this run remains | 200 | Pass |

## Totals

| Folder | Test cases | Passed | Failed |
|---|---|---|---|
| 00 Setup | 1 | 1 | 0 |
| 01 Categories - Positive | 10 | 10 | 0 |
| 02 Categories - Negative | 25 | 25 | 0 |
| 03 Categories - Boundary | 10 | 10 | 0 |
| 04 Products - Positive | 26 | 26 | 0 |
| 05 Products - Negative | 38 | 38 | 0 |
| 06 Products - Boundary | 22 | 22 | 0 |
| 07 Relationship and Cleanup | 10 | 10 | 0 |
| **Total** | **142** | **142** | **0** |

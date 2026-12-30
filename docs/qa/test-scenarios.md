# PulseAPI - Test Scenarios

A scenario says *what* is tested. The individual test cases that implement each scenario, with their data and results, are in [test-cases.md](test-cases.md); the **Cases** column gives the id range.

All scenarios below were executed on 2026-12-30 and passed.

## Positive scenarios

Valid requests that the API must accept.

### Categories

| ID | Scenario | Expected | Cases |
|---|---|---|---|
| PS-01 | Create a category with name and description | 201, body echoes the data, `Location` header set | TC-CAT-POS-01 |
| PS-02 | Create a category with only the required field | 201, description is null | TC-CAT-POS-02 |
| PS-03 | Read one category and the list of categories | 200, created records are present | TC-CAT-POS-03, 04 |
| PS-04 | Replace a category with PUT | 200, all fields replaced, id and creation time unchanged | TC-CAT-POS-05, 06 |
| PS-05 | Change one field with PATCH | 200, other fields untouched | TC-CAT-POS-07, 08 |
| PS-06 | Surrounding spaces in a name are trimmed | 201, stored name has no extra spaces | TC-CAT-POS-09 |
| PS-07 | Delete a category that has no products | 204, then 404 on read | TC-CAT-POS-10, TC-REL-07, 08 |
| PS-08 | Values exactly on a limit are accepted | 200 for name of 2 and 50 characters, description of 255 | TC-CAT-BND-03, 04, 06 |

### Products

| ID | Scenario | Expected | Cases |
|---|---|---|---|
| PS-09 | Create a product in an existing category | 201, body includes the category summary | TC-PRD-POS-01 |
| PS-10 | SKU is normalised to upper case; zero stock is allowed | 201 | TC-PRD-POS-02 |
| PS-11 | Read one product and the default list | 200, page 0 and size 20 by default | TC-PRD-POS-03, 04 |
| PS-12 | Page through results | Correct content and totals on first, last and beyond-last page | TC-PRD-POS-06 to 09 |
| PS-13 | Sort results | Ascending, descending and default direction are correct | TC-PRD-POS-10 to 12 |
| PS-14 | Filter by category, by name search and by price range | Only matching products are returned; range is inclusive | TC-PRD-POS-05, 13 to 19 |
| PS-15 | Combine all filters with sorting and paging | Exactly the matching product | TC-PRD-POS-20 |
| PS-16 | Replace a product with PUT | 200, all fields replaced, own SKU can be kept | TC-PRD-POS-21 |
| PS-17 | Change stock only, price only, or category only with PATCH | 200, other fields untouched; price shown with two decimals | TC-PRD-POS-22 to 25 |
| PS-18 | Changes are persisted | A fresh GET shows the updated values | TC-PRD-POS-26 |
| PS-19 | Values exactly on a limit are accepted | Price 0.01 and 9999999.99; stock 0 and 1000000; SKU 3 and 20 characters; name 2 and 100; description 500; page 100000 | TC-PRD-BND-01, 04, 05, 09, 10, 14, 15, 18, 19, 22 |
| PS-20 | Delete a product | 204, then 404 on read | TC-REL-03, 04, 06 |

## Negative scenarios

Invalid requests that the API must reject with the right status code and a useful message, without changing any data.

### Invalid input (expect 400)

| ID | Scenario | Cases |
|---|---|---|
| NS-01 | Required field missing, null, empty or only spaces | TC-CAT-NEG-01 to 04, 06, 14, 15; TC-PRD-NEG-01 to 03, 11, 18 |
| NS-02 | Field of the wrong type (text for a number, object for text, decimal for a whole number) | TC-CAT-NEG-05; TC-PRD-NEG-05 to 07 |
| NS-03 | Field in the wrong format (SKU with spaces, symbols or double hyphen) | TC-PRD-NEG-08 to 10 |
| NS-04 | Body is malformed JSON or missing | TC-CAT-NEG-07, 08; TC-PRD-NEG-12 |
| NS-05 | Body refers to a category that does not exist | TC-PRD-NEG-04, 20 |
| NS-06 | Value just outside a limit | TC-CAT-BND-01, 02, 05, 07, 08; TC-PRD-BND-02, 03, 06 to 08, 11 to 13, 16, 17, 20, 21 |
| NS-07 | Path id is not a number, or is beyond the numeric range | TC-CAT-NEG-20; TC-CAT-BND-09; TC-PRD-NEG-25 |
| NS-08 | Invalid paging values (negative page, size 0 or 101, page too large, non-numeric) | TC-PRD-NEG-26 to 31 |
| NS-09 | Invalid sorting (unknown field, invalid direction) | TC-PRD-NEG-32, 33 |
| NS-10 | Invalid filters (minimum above maximum, negative price, non-numeric id) | TC-PRD-NEG-34 to 36 |

### Missing records (expect 404)

| ID | Scenario | Cases |
|---|---|---|
| NS-11 | GET, PUT, PATCH or DELETE with an id that does not exist | TC-CAT-NEG-16 to 19, 21, 22; TC-PRD-NEG-21 to 24 |
| NS-12 | Request to a URL that has no endpoint | TC-CAT-NEG-24 |
| NS-13 | Read or delete a record that was just deleted | TC-REL-04, 05, 08 |

### Conflicts (expect 409)

| ID | Scenario | Cases |
|---|---|---|
| NS-14 | Create a category whose name already exists, including different case and extra spaces | TC-CAT-NEG-10, 11 |
| NS-15 | Rename a category to another category's name with PUT or PATCH | TC-CAT-NEG-12, 13 |
| NS-16 | Create a product whose SKU already exists, including lower case | TC-PRD-NEG-14, 15 |
| NS-17 | Change a product's SKU to another product's SKU with PUT or PATCH | TC-PRD-NEG-16, 17 |
| NS-18 | Delete a category that still has products | TC-REL-01, 02 |

### Wrong use of HTTP

| ID | Scenario | Expected | Cases |
|---|---|---|---|
| NS-19 | Method not supported by the URL | 405 | TC-CAT-NEG-23 |
| NS-20 | Body sent as text or XML instead of JSON | 415 | TC-CAT-NEG-09; TC-PRD-NEG-13 |

### No side effects

| ID | Scenario | Cases |
|---|---|---|
| NS-21 | After all the rejected requests, the existing records are unchanged and no new record exists | TC-CAT-NEG-25; TC-PRD-NEG-37, 38 |
| NS-22 | After the run, nothing created by the run remains | TC-REL-10 |

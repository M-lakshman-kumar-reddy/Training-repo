# Day 04 · Customer REST API

Day 04 extends the Day 03 application with request validation, predictable errors and searchable, ordered pages. You can still create, read, replace and delete customers at the same URLs. The model still has just `id`, `name` and `email`.

**If you have a Day 03 client**, read one customer from `data` and the list from `data.items`. The first page contains up to 10 customers by default. A successful DELETE has no JSON body.

[Verification report](REPORT.md) · [Postman collection](Day04-Customer-API.postman_collection.json) · [MockMvc tests](customer-api/src/test/java/com/training/customer/CustomerApplicationTests.java)

## Run locally

Use JDK 21 and Maven. The verified versions were Temurin 21.0.13.1 and Maven 3.10.2. Make sure `mvn -version` reports Java 21. The first build needs Maven Central or a populated Maven cache.

### IntelliJ IDEA

1. Extract the ZIP. Open [customer-api/pom.xml](customer-api/pom.xml) as a Maven project and let IntelliJ import its dependencies.
2. Set Project SDK and the Maven runner JRE to JDK 21. Use the bundled Maven if `mvn` is unavailable in your terminal.
3. Run `CustomerApplication.main`. For local-only access, set the program argument `--server.address=127.0.0.1`. Keep port 8080 free.
4. Open [Swagger UI](http://localhost:8080/swagger-ui/index.html). Choose **POST /api/customers**, then **Try it out**. Enter the sample below and select **Execute**. Copy the returned `data.id`.
5. Run **Lifecycle → verify** in the Maven tool window to run the tests and package the app. Stop the server with IntelliJ's Stop button.

### Terminal

From the extracted `Day04` folder, run the following commands. Start only one instance at a time.

```sh
cd customer-api
mvn clean verify
java -jar target/customer-api-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```

If you downloaded the separate executable JAR, run `java -jar Day04-Customer-API.jar --server.address=127.0.0.1` from its folder. Use Ctrl+C to stop. All data disappears when the process stops.

## HTTP contract

Use `http://localhost:8080` and send `Content-Type: application/json` on POST and PUT. The [OpenAPI JSON](http://localhost:8080/v3/api-docs) describes the routes and success models.

| Method | Path | Success | Client errors |
| --- | --- | --- | --- |
| POST | `/api/customers` | 201 with generated ID | 400 invalid body |
| GET | `/api/customers` | 200 with a page, including empty results | 400 invalid page or sort |
| GET | `/api/customers/{id}` | 200 with customer | 400 invalid ID, 404 missing |
| PUT | `/api/customers/{id}` | 200 with replacement | 400 invalid ID or body, 404 missing with valid input |
| DELETE | `/api/customers/{id}` | 204 with zero body bytes | 400 invalid ID, 404 missing |

### Create and replace

Send this body to `POST /api/customers`. PUT accepts the same two required fields and preserves the ID in the URL.

```json
{"name":"  Lakshman  ","email":" lakshman@example.com "}
```

Example 201 response on an empty server

```json
{
  "success": true,
  "status": 201,
  "message": "Customer created successfully",
  "data": {"id": 1, "name": "Lakshman", "email": "lakshman@example.com"},
  "errors": {}
}
```

### Search, filter and page

| Parameter | Default | Rule |
| --- | --- | --- |
| `search` | empty | Case-insensitive substring of name **or** email |
| `domain` | empty | Case-insensitive exact domain after `@`, without the `@` |
| `page` | 0 | Zero-based integer, 0 through 2147483647 |
| `size` | 10 | Integer from 1 through 100 |
| `sortBy` | `id` | `id`, `name` or `email` |
| `direction` | `asc` | `asc` or `desc` |

```http
GET /api/customers?search=lakshman
GET /api/customers?domain=gmail.com
GET /api/customers?search=lakshman&domain=gmail.com
GET /api/customers?page=1&size=5
GET /api/customers?sortBy=name&direction=desc
GET /api/customers?search=lakshman&domain=example.com&page=0&size=5
```

The final query would return this page after the example POST.

```json
{
  "success": true,
  "status": 200,
  "message": "Customers retrieved successfully",
  "data": {
    "items": [{"id": 1, "name": "Lakshman", "email": "lakshman@example.com"}],
    "page": 0,
    "size": 5,
    "totalElements": 1,
    "totalPages": 1
  },
  "errors": {}
}
```

Blank search or domain values disable that filter. For `domain=gmail.com` the suffix must be `@gmail.com`, so `sub.gmail.com` and `notgmail.com` do not match. Both filters must pass when combined. The API trims outer whitespace. Omit a page or sorting parameter to use its default. An explicitly empty page, size, sort field or direction returns 400.

The repository copies immutable customers while holding its lock. The service searches that copy, filters it, sorts it, counts the matches, takes the requested slice and maps only that slice to response DTOs. Text sorting ignores case. Equal names or emails use ascending ID even with a descending primary sort. This keeps customers with equal keys in a repeatable order across page boundaries.

`Math.ceilDiv(total, size)` counts a partial last page. Casting `page` to `long` **before** multiplying by `size` prevents integer overflow. No matches means zero total pages. Beyond the last page, `items` is empty and totals still describe the matches. Both cases return 200.

## Validation and errors

- Send a single JSON object. Both fields must be strings. Leading and trailing whitespace is stripped before Bean Validation. Nulls, empty strings and whitespace-only values fail.
- `@NotBlank` requires content. `@Email` checks email syntax and its additional pattern keeps the Day 03 dotted-domain rule. For example, `user@localhost` fails.
- IDs must be positive decimal values within Java's `long` range. A valid ID with no record produces 404. An invalid update never reaches the repository.
- `@Valid` asks Spring to check the request after Jackson has read it. `@RestControllerAdvice` centralizes errors. Each `@ExceptionHandler` selects the response for a particular exception. Clients receive safe messages, never parser traces from these handlers.

Sending `{"name":" ","email":"a@localhost"}` produces HTTP 400.

```json
{"success":false,"status":400,"message":"Validation failed","data":null,"errors":{"name":"Name is required","email":"Enter a valid email"}}
```

A missing customer produces HTTP 404.

```json
{"success":false,"status":404,"message":"Customer with ID 999 not found","data":null,"errors":{}}
```

See [captured HTTP bodies](evidence/responses.txt) for malformed JSON, missing bodies, parameter errors and successful deletions.

## Project map

The original Maven module uses Spring Boot 4.2.0, Spring Web MVC, Springdoc OpenAPI 3.3.0, Swagger UI, Jakarta Validation, Hibernate Validator, Jackson, JUnit and MockMvc. The only added application dependency is `spring-boot-starter-validation`. Removing the Springdoc exclusion restores Hibernate Validator. Surefire loads the existing test dependency Mockito at startup to avoid Windows dynamic attachment failures.

| Source under [com.training.customer](customer-api/src/main/java/com/training/customer) | Responsibility |
| --- | --- |
| `CustomerApplication` | Starts Spring and configures strict JSON text handling |
| `controller/CustomerController` | Reads inputs, checks IDs, applies query defaults and sets HTTP statuses |
| `dto/CustomerRequest` | Trims values and declares input rules |
| `service/CustomerService` | Checks list options, queries the snapshot and converts results |
| `repository/CustomerRepository` | Protects the in-memory HashMap and generated ID counter with synchronized methods |
| `model/Customer` | Immutable stored customer |
| `dto/CustomerResponse`, `CustomerPage`, `ApiResponse<T>` | Represent a customer, a page and the outer envelope |
| `exception` | Maps invalid parameters, missing customers, bad JSON and field errors to HTTP responses |

## Repeat the verification

Run `mvn test` for the JUnit suite or `mvn clean verify` for a clean build with tests. MockMvc uses Spring's request pipeline in the test process. It works with the server stopped.

For live checks, start the application. In Postman, select **Import**, choose [the v2.1 collection](Day04-Customer-API.postman_collection.json), and run all eight folders in order for one iteration. Keep `baseUrl` at `http://localhost:8080` or point it at your own test instance. No environment is required. The first request assigns a unique test domain. Later requests use IDs captured from successful POSTs. Cleanup runs at the end of **Negative Test Cases**. An interrupted run can leave test records behind.

If Newman is installed, run this command from `Day04` while the app is running.

```sh
newman run Day04-Customer-API.postman_collection.json
```

The [clean build](evidence/verify.txt) passed 54/54 tests. [Newman](evidence/newman.txt) passed 190/190 assertions over 59 requests and [repeated the result with 20 unrelated customers](evidence/isolation.txt). [HTTP checks](evidence/http.txt) confirmed Swagger UI, its assets and all five OpenAPI operations.

## Limits and next steps

There are no open Day 04 blockers. This is an unauthenticated training API. Keep it local. Every list request copies and sorts in memory. Results are repeatable while data stays unchanged, but separate requests can see different snapshots after writes. Duplicate names and emails are allowed. If a client still expects Day 03 JSON, migrate its field paths and iterate pages. For practice, create three identical names, request two per page and compare the IDs on both pages.

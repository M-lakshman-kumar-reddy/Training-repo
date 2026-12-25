# Customer API | Day 5 search and testing

This branch extends the existing Day04 module. Search now runs in an embedded H2 database. All data is temporary and disappears on restart.

Run `mvn clean verify` in `Day04/customer-api` with Java 21. Start `CustomerApplication` and open [Swagger UI](http://localhost:8080/swagger-ui/index.html).

### Search by name or email

`GET /api/customers/search?keyword=laksh&page=0&size=5&sort=name,asc`

Search ignores case and accepts partial matches. A blank or missing keyword returns 400. Pages start at 0. Size is 1 to 100. Sort by `id`, `name` or `email` in `asc` or `desc` order. Defaults are page 0, size 10 and `id,asc`.

[Search requests](Day05-Search.postman_collection.json) | [Original CRUD collection](Day04-Customer-API.postman_collection.json)

## HTTP contract

Use `http://localhost:8080` and send `Content-Type: application/json` on POST and PUT. The [OpenAPI JSON](http://localhost:8080/v3/api-docs) describes the routes and success models.

| Method | Path | Success | Client errors |
| --- | --- | --- | --- |
| POST | `/api/customers` | 201 with generated ID | 400 invalid body |
| GET | `/api/customers` | 200 with a page, including empty results | 400 invalid page or sort |
| GET | `/api/customers/search?keyword=laksh` | 200 with a page | 400 missing or blank keyword, invalid page or sort |
| GET | `/api/customers/{id}` | 200 with customer | 400 invalid ID, 404 missing |
| PUT | `/api/customers/{id}` | 200 with replacement | 400 invalid ID or body, 404 missing with valid input |
| DELETE | `/api/customers/{id}` | 204 with zero body bytes | 400 invalid ID, 404 missing |

### Sample POST or PUT body

```json
{"name":"Lakshman","email":"lakshman@example.com"}
```

POST creates a customer. Use the returned `data.id` for GET, PUT or DELETE. PUT replaces an existing customer. To list customers without a keyword, use `GET /api/customers`.

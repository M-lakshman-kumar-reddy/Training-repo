# Day 04 implementation and verification report

**Result** — The Java 21 Maven build succeeded. All 54 Day 04 JUnit cases passed. Newman completed 59 requests and 190 assertions twice, including one run with existing customers. The test server was stopped after verification. See the [build log](evidence/verify.txt), [Newman run](evidence/newman.txt), [isolation run](evidence/isolation.txt) and [HTTP checks](evidence/http.txt).

## Baseline and plan

The input ZIP contained one Maven project, its README and a compiled Day 03 JAR. It had no Git metadata. I inspected the source, POM, configuration and tests, then ran the six original tests on an extracted copy. All six passed. The [Day 03 log](evidence/day03.txt) shows that Spring could not find a Bean Validation provider. Day 03 enforced the body rules in the service.

The existing plural resource path, HTTP methods, constructor injection, immutable records and synchronized repository already fit the brief. The plan was to add validation at the HTTP boundary, introduce typed errors and an envelope, extend the list service, then exercise it through MockMvc and a running JAR. The Springdoc exclusion prevented provider discovery. The main compatibility change for API clients is the new JSON layout. The [input comparison and library inventory](evidence/inventory.txt) records the original ZIP checksum, unchanged files and packaged dependencies.

| Area | Day 03 | Day 04 |
| --- | --- | --- |
| Routes | Five CRUD operations | Same methods and URLs |
| Input | Manual checks, trimming and dotted email rule | Trimmed request record, Jakarta constraints and strict JSON types |
| Failures | Service throws HTTP exceptions, framework error formats | Two application exceptions and a shared advice layer |
| Success | Customer or array at the root | `data` for one customer, `data.items` with totals for a page |
| Listing | Unordered snapshot | Search, exact domain, stable ordering, bounded pages |
| Storage | Synchronized HashMap and monotonic IDs | Same repository and model |
| Verification | Six JUnit tests | 54 JUnit cases, eight Postman folders, live HTTP and isolation checks |

## Files and architecture

Paths below are relative to `Day04`. Java package names are relative to `customer-api/src/main/java/com/training/customer`.

| Change | Files | Purpose |
| --- | --- | --- |
| Modified | `customer-api/pom.xml` | Add validation, remove the Hibernate Validator exclusion and configure the test JVM |
| Modified | `CustomerApplication.java` | Reject extra JSON documents and scalar-to-string conversions |
| Modified | `controller/CustomerController.java` | Bind six list parameters, parse decimal IDs, validate bodies and wrap results |
| Modified | `dto/CustomerRequest.java` | Strip whitespace and declare field constraints |
| Modified | `service/CustomerService.java` | Check page bounds, search, filter, sort and paginate |
| Modified | [CustomerApplicationTests.java](customer-api/src/test/java/com/training/customer/CustomerApplicationTests.java), [README.md](README.md) | Preserve the six original behaviors, expand coverage and document the API |
| Created | `dto/ApiResponse.java`, `dto/CustomerPage.java` | Reusable envelope and page metadata |
| Created | `exception/CustomerNotFoundException.java`, `exception/InvalidParameterException.java`, `exception/GlobalExceptionHandler.java` | Describe failures and translate them to HTTP |
| Created | [Postman collection](Day04-Customer-API.postman_collection.json), `REPORT.md` and `evidence/` | Repeatable live checks, findings and supporting output |
| Unchanged | `model/Customer.java`, `dto/CustomerResponse.java`, `repository/CustomerRepository.java` and `src/main/resources/application.properties` under the module | Keep the original fields, storage, locking, port and application name |

The controller owns the HTTP contract. Spring provides the service and repository through their constructors. The service asks the repository for records, applies business rules and maps the stored model to output records. The advice layer handles failures from request parsing, validation and service calls. No persistence, security, frontend or test-only endpoint was introduced.

### Annotations and design choices

| Mechanism | What it does here |
| --- | --- |
| `@Bean` | Registers a Jackson configuration callback. Live checks showed a boolean or number could otherwise become a customer name. Strict parsing also rejects a second JSON document. |
| `@RequestBody` and `@Valid` | Read JSON into the record and validate it before invoking POST or PUT. The record constructor strips non-null values first. |
| `@NotBlank` and `@Email` | The record turns blank input into null so only the required-field rule fires. For supplied emails, the format rule also requires a dotted domain. |
| `@PathVariable` and `@RequestParam` | Read the ID from the URL and options from the query. One controller method parses and checks positive IDs for GET, PUT and DELETE. Defaults apply only when page and sort options are absent. |
| `@Parameter` and `@Schema` | Show numeric bounds, defaults and allowed sort values in Swagger. The service enforces those rules at runtime. |
| `@ResponseStatus` | Sets 201 for creation, 204 for deletion and 400 or 404 on the error handlers. Reads and updates default to 200. |
| `@RestControllerAdvice` and `@ExceptionHandler` | Spring selects the handler by its exception argument. Each handler returns an error envelope directly. Tests check the body status against the HTTP status. |
| `@SpringBootTest` and `@AutoConfigureMockMvc` | Start the application context and test the real MVC pipeline without opening a network port. |
| `@ParameterizedTest`, `@ValueSource` and `@CsvSource` | Exercise the same rule with different inputs. Each invocation contributes one case to the Maven count. |
| `@AfterEach` | Clear the test repository between cases while allowing the ID counter to advance. Tests capture generated IDs. |

### API and exception flow

| Endpoint | Success | Invalid input | Missing customer |
| --- | --- | --- | --- |
| POST `/api/customers` | 201 | 400 | — |
| GET `/api/customers` | 200, including no matches | 400 | — |
| GET `/api/customers/{id}` | 200 | 400 | 404 |
| PUT `/api/customers/{id}` | 200 | 400 | 404 with a valid body |
| DELETE `/api/customers/{id}` | 204, zero bytes | 400 | 404 |

1. A missing, malformed or unreadable body causes `HttpMessageNotReadableException`. The handler returns a short 400 message without parser details.
2. A readable body that violates constraints causes `MethodArgumentNotValidException`. The handler returns 400 with `errors.name` and/or `errors.email`. Since validation runs before the service, a bad PUT leaves the customer intact.
3. Invalid IDs, page numbers, sizes or sort options cause `InvalidParameterException`. The offending parameter is the key in `errors`. IDs must be positive. Page starts at zero, size is 1–100, sort fields are `id`, `name` and `email`, and directions are `asc` and `desc`.
4. For a valid ID, a missing lookup, unsuccessful replace or unsuccessful removal causes `CustomerNotFoundException`. The response is 404 with the ID in the message. Error envelopes contain `success=false` and `data=null`.

See [live responses](evidence/responses.txt) for all 59 bodies and the [README examples](README.md#http-contract) for the request format.

### Why the pages are stable

The repository returns one immutable snapshot while holding its lock. The service performs case-insensitive name/email substring matching and exact domain filtering before sorting. The @ sign in the suffix prevents accidental subdomain matches. Text comparison ignores case. Equal keys use ascending IDs, including for descending text sorts. The service counts matches, skips `(long) page * size` rows, limits the result and maps it to response records. A long offset avoids overflow. `Math.ceilDiv` handles partial and empty pages.

The first [Newman execution](evidence/responses.txt) produced these observed IDs for five matches sorted by name at size two.

| Request | Returned IDs | Total pages |
| --- | --- | --- |
| Page 0 | 2, 3 | 3 |
| Repeat page 0 | 2, 3 | 3 |
| Page 1 | 4, 5 | 3 |
| Page 2 | 6 | 3 |
| Page 3 | Empty | 3 |

The first three records shared a name. MockMvc separately verifies both identical names and identical emails, repeated requests, direction, an out-of-range page and the maximum integer page at size 100.

## Verification record

| Check | Executed | Passed | Failed | Evidence |
| --- | ---: | ---: | ---: | --- |
| Original Day 03 JUnit cases | 6 | 6 | 0 | [Baseline](evidence/day03.txt) |
| Final Day 04 JUnit cases | 54 | 54 | 0 | [Clean verify](evidence/verify.txt) and [case names](evidence/junit.txt) |
| Newman 6.2.3 assertions, empty start | 190 | 190 | 0 | [59 requests](evidence/newman.txt) |
| Newman assertions, 20 existing customers | 190 | 190 | 0 | [59 requests and record comparison](evidence/isolation.txt) |

Both final Maven suites recorded zero skips and zero errors. The Day 04 acceptance count is 54 JUnit cases. The two Newman runs total 118 requests and 380 assertions. Counts exclude development reruns. The live server used the [packaged application](evidence/server.txt). The collection passed structural validation against the Postman v2.1 schema. The [HTTP transcript](evidence/http.txt) confirms 200 for Swagger UI, CSS, scripts, configuration and `/v3/api-docs`. The [saved OpenAPI document](evidence/openapi.json) lists all five operations and six query parameters. These were HTTP checks, without a visual browser review.

**Resolved issues.** The first Windows baseline attempt stalled during Mockito dynamic attachment. The unchanged baseline succeeded with the existing Mockito JAR supplied as a startup agent via Maven's `argLine`. The Day 04 POM configures Surefire to load the Boot-managed Mockito version automatically. The [validator probe](evidence/probe.txt) checked the trimming and rejection rules before the manual checks were removed. Live probes then revealed permissive ID and JSON conversions. Six additional regression cases raised the suite from 48 to 54. The final [HTTP probes](evidence/http.txt) confirm 400 for those inputs.

**Source review.** The archive had no Git history. A temporary index and tree of the Day 03 non-build files provided the comparison for [Git status, diff statistics and whitespace checks](evidence/git.txt). There is no commit or CI run. The original download was unchanged. The executable JAR is supplied separately so the source ZIP has no build directory.

## Acceptance checklist

- [x] Invalid fields, malformed bodies, IDs and list options return 400. [JUnit](evidence/junit.txt) · [HTTP](evidence/http.txt)
- [x] Missing customers return 404 on GET, PUT and DELETE. [Responses](evidence/responses.txt)
- [x] Successful CRUD uses 201, 200 and empty 204 responses. [Newman](evidence/newman.txt)
- [x] JSON envelopes match the HTTP status. Field messages, preserved updates and safe errors were checked. [Responses](evidence/responses.txt)
- [x] Search, exact domains, combined filtering and sorting work. [MockMvc suite](customer-api/src/test/java/com/training/customer/CustomerApplicationTests.java) · [Newman](evidence/newman.txt)
- [x] Repeated pages match, adjacent pages are disjoint and the last page can be partial. [Page captures](evidence/responses.txt)
- [x] The build passed and cleanup preserved all other customers. [Build](evidence/verify.txt) · [Isolation](evidence/isolation.txt)

## Limits and next steps

No remaining Day 04 blocker. Data is process-local. Each request copies records and sorts matches in memory. Concurrent changes between requests can shift later pages. The server has no access control and is intended for local practice. Generic framework errors for unrelated routes or unsupported methods are outside the five tested operations. Update existing clients for the envelope and page defaults. If the project moves into a Git repository, run Maven and Newman there as repeatable checks.

**Suggested commit message** — `feat(customers): validate requests and add deterministic search, filtering and pagination`

## Self-quiz

1. Why does trimming happen in the request constructor before `@Valid` runs?
2. What distinguishes an invalid customer ID from an absent customer?
3. Why can two pages overlap if a comparator compares only customer names?
4. What changes if you cast to `long` after multiplying page and size?
5. How would paging before filtering affect both returned items and total pages?

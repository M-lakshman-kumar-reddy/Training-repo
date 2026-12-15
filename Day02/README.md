# Customer Transaction Management System

**Lakshman Kumar Reddy** · Backend Engineering · Day 02 · 15-12-2026 · Branch `day-2`

Register customers, record credits and debits, search a session's history and calculate summaries in a Java 21 terminal application. All records live in memory. Exiting clears the session. No payments are processed. Use fictional data for training.

[Run the app](#run-the-app) · [Sample session](#sample-session) · [Tests](#local-verification) · [File-by-file guide and quiz](LEARNING.md) · [Training evidence](#training-evidence)

## Run the app

From the repository root in Windows PowerShell, run the launcher. It builds the project, runs the tests and starts the executable JAR. Choose `0` to quit.

```powershell
.\Day02\run.cmd
```

### Prerequisites and installation

- Use a JDK 21 distribution such as [Temurin](https://adoptium.net/temurin/releases/?version=21), [Apache Maven](https://maven.apache.org/download.cgi) and Git. For debugging, use VS Code with the Extension Pack for Java. A first build needs access to Maven Central.
- In a fresh installation, point `JAVA_HOME` at the JDK directory and include both the JDK and Maven `bin` directories on PATH. Verify `mvn -version` reports Java 21. There are no application libraries to install separately.
- The local launcher also recognizes a JDK under `$HOME\.jdks\day02` and the cached Maven 3.10.2 wrapper distribution. It changes the environment only for the duration of the run.
- For a new checkout, use `git clone --branch day-2 https://github.com/M-lakshman-kumar-reddy/Training-repo.git` and `Set-Location Training-repo`. Skip cloning in the existing Day02 workspace.

To use the tools already present on the training machine for manual commands, run this once per PowerShell session from the repository root. On a computer with JDK 21 and Maven on PATH, skip the first three lines.

```powershell
$env:JAVA_HOME = (Get-ChildItem "$HOME\.jdks\day02\jdk-21*" -Directory | Select-Object -First 1).FullName
$mavenBin = (Get-Item "$HOME\.m2\wrapper\dists\apache-maven-3.10.2-bin\*\apache-maven-3.10.2\bin").FullName
$env:Path = "$env:JAVA_HOME\bin;$mavenBin;$env:Path"
java -version
javac -version
mvn -version
Set-Location .\Day02\customer-transaction-app
mvn clean verify
java -jar target/customer-transaction-app-1.0.0-SNAPSHOT.jar
```

### Menu and business rules

| Choice | Operation | Rules |
|---|---|---|
| 1–3 | Register, list, look up by ID | A unique positive integer, nonblank name, basic email address and exactly ten phone digits are required. A phone is text, preserving leading zeros. |
| 4–7 | Record, list, show by customer, look up by transaction ID | Each transaction ID is positive and unique across customers. The customer must exist. Use a valid ISO date no later than today. Description may be blank. |
| 8–9 | Filter by direction or amount | Enter CREDIT or DEBIT in any case. Amount comparison is strictly greater than the threshold. Zero is allowed as a threshold. |
| 10–11 | Overall and customer reports | Reports include count, credit, debit, net, volume, highest and average. Empty histories produce zero. Unknown customers produce an error. |
| 12–13 | Search by name and update contact details | Case-insensitive substring search. Update replaces all contact details under the same ID, preserving linked transactions. |
| 14–16 | Filter by date or sort | Date range includes both endpoints. Sort by amount or date in ascending order without changing storage. |
| 0 | Exit | End of input also closes the session gracefully. |

Amounts are positive `BigDecimal` values with up to two decimal places. Enter `1250.50` without currency symbols, grouping separators or exponents. The console displays INR to two places. Invalid entries return to the menu without saving partial data. Retry by selecting the operation again.

**Net** equals credit minus debit and may be negative. **Volume** equals credit plus debit. **Average** divides volume by the transaction count and uses half-up rounding to two decimals. Highest compares positive amounts across both directions.

## Sample session

Use the following input in an empty session. Each line represents one answer. The first entry registers Ana. The next four record transactions. The last two choices print the report and exit.

```text
1
101
Ana Rao
ana@example.com
0123456789
4
1
101
5000
CREDIT
2025-01-01
Deposit
4
2
101
1200
DEBIT
2025-01-02
Rent
4
3
101
3000
credit
2025-01-03
Bonus
4
4
101
800
debit
2025-01-04
Food
10
0
```

Summary output from the local example, with repeated menus omitted

```text
OVERALL SUMMARY
Customers          1
Transactions       4
Total credit       INR 8000.00
Total debit        INR 2000.00
Net amount         INR 6000.00
Total volume       INR 10000.00
Highest amount     INR 5000.00
Average amount     INR 2500.00
```

## Objectives and architecture

Practise object-oriented Java, interfaces, generic collections, streams, lambdas, Optional, exception handling, debugging, automated testing and collaboration. The stack uses Java 21, Maven, JUnit Jupiter 5.12.2, Git, GitHub Actions, VS Code and Windows PowerShell.

```text
Training-repo/
├── .github/workflows/day02-maven-ci.yml
├── Day01/                              unchanged
└── Day02/
    ├── README.md
    ├── LEARNING.md
    ├── run.cmd
    └── customer-transaction-app/
        ├── .gitignore
        ├── pom.xml
        └── src/
            ├── main/java/com/training/
            │   ├── Main.java
            │   ├── console/      ConsoleApp, ConsoleInput
            │   ├── model/        Customer, Transaction, TransactionType
            │   ├── repository/   Repository, CustomerRepository, TransactionRepository
            │   ├── service/      CustomerService, TransactionService, ReportService
            │   ├── util/         InputValidator
            │   └── exception/    CustomerNotFoundException, DuplicateCustomerException,
            │                     DuplicateTransactionException, InvalidTransactionException
            └── test/java/com/training/
                ├── CustomerServiceTest.java
                ├── TransactionServiceTest.java
                ├── ReportServiceTest.java
                └── ConsoleAppTest.java
```

`Main` wires dependencies through constructors. The console converts Scanner lines into values. Services validate the request and query or change the repositories. A `HashMap<Integer, Customer>` stores encapsulated customers, and an `ArrayList<Transaction>` stores immutable records with enum directions and LocalDate dates. Both implement a generic repository contract and return unmodifiable snapshots. Exceptions inherit from RuntimeException. Reports use stream filters, mapping and reduction over a snapshot.

See [the learning guide](LEARNING.md) for the purpose and collaborators of every Java file, the five training phases, a starter program, an independent exercise, a debugger walkthrough and five unanswered retrieval questions.

## Maven lifecycles

Run the following commands **inside** `Day02/customer-transaction-app`. Each default lifecycle phase includes the earlier phases in order. For example, `verify` already compiles, tests and packages the application.

| Command | Purpose |
|---|---|
| `mvn validate` | Check the project model before compilation. |
| `mvn compile` | Compile main sources for Java 21 into `target/classes`. |
| `mvn test` | Compile tests and run JUnit with Surefire. |
| `mvn package` | Produce the JAR with `com.training.Main` in its manifest. |
| `mvn verify` | Finish checks bound through verification, including the preceding tests. |
| `mvn clean install` | Clear previous output, build, verify and install the JAR and POM into the local Maven repository. |
| `mvn clean verify` | Rebuild from an empty target directory through verification. This is the CI command. |
| `mvn deploy` | Publish artifacts to a configured remote Maven repository. No deployment destination is configured or required for this exercise. |

**Clean** removes build output. **Default** takes a project from validation through build, testing and optional publishing. **Site** generates project documentation and can publish it with separate configuration. Two lifecycle names in one invocation, such as `clean verify`, run in the order given.

## Local verification

On 15-12-2026, Temurin 21.0.13.1 and Maven 3.10.2 on Windows passed `validate`, `compile`, `test`, `package`, `verify`, `clean install` and `clean verify`. The final local Surefire reports recorded **68 passed, 0 failures, 0 errors, 0 skipped**.

| Suite | Passed | Main scenarios |
|---|---:|---|
| CustomerServiceTest | 27 | Validation, duplicate protection, lookup, name search, updates and snapshots |
| TransactionServiceTest | 21 | Both directions, amount scale, dates, missing customers, duplicate IDs, filters, sorting and failed writes |
| ReportServiceTest | 5 | Four-entry example, isolated reports, empty data, exact decimals, rounding and negative net |
| ConsoleAppTest | 15 | Malformed choices, amounts, type and date, missing records, recovery, blank description and end of input |

Inspect `target/surefire-reports` after running the tests. The packaged JAR also ran through all menu choices using the Windows launcher. The four-entry example matched the summary above. A separate execution of the starter printed `Ana 19.75`.

### Debugging observations, challenges and lessons

- The environment had a default Java 22 installation and Maven available from a wrapper cache. A separate JDK 21 and a process-local PATH made the runtime reproducible without replacing system Java.
- The initial clean with Maven Clean Plugin 3.5.0 failed on a read-only generated directory under OneDrive. Pinning 3.4.0 allowed repeated clean builds in this checkout with errors still enabled.
- The duplicate and failed-update tests show that a failed write preserves the original data. A missing customer must be distinguished from an existing customer with no entries. Test both cases before adding new report types.
- Numeric comparison treats `10` and `10.00` equally at a filter boundary. Input validation still rejects `10.000`. Keeping precision validation separate from numeric comparison avoids silent rounding.
- For the four debugging scenarios and stack-trace instructions, use the [VS Code walkthrough](LEARNING.md#vs-code-walkthrough).

## Git and GitHub

### Recreate the branch in a fresh training checkout

The current workspace already has `day-2`. Skip this setup here. In a separate checkout, stop if you see pending work. Commit it on its own branch or return after preserving it. Do not force a checkout.

```powershell
git status --short --branch
if (git status --porcelain) { throw 'Preserve the existing changes first.' }
git switch main
if ($LASTEXITCODE -ne 0) { throw 'Check your main branch.' }
git pull --ff-only origin main
if ($LASTEXITCODE -ne 0) { throw 'Inspect the branch history before continuing.' }
git switch -c day-2
if ($LASTEXITCODE -ne 0) { throw 'Check whether day-2 already exists.' }
New-Item -ItemType Directory -Path .\Day02\customer-transaction-app
```

### Stage and review

Run from the repository root. For replication, create only the files for the current milestone, inspect the staged changes and commit. The existing checkout already contains local commits.

```powershell
git status --short --branch
git diff
git add -- Day02/customer-transaction-app/pom.xml Day02/customer-transaction-app/.gitignore
git diff --cached
git diff --cached --check
git commit -m "chore: initialize Day02 Java 21 Maven project"
# After implementing the next milestone, select its files.
git add -- Day02/customer-transaction-app/src/main/java/com/training/model
git diff --cached
git commit -m "feat: implement customer and transaction models"
# For the remaining Day02 files, review before committing.
git add -- Day02 .github/workflows/day02-maven-ci.yml
git diff --cached --stat
git diff --cached
git diff --cached --check
```

Suggested subsequent commits include `feat: implement generic repositories`, `feat: validate and manage customers and transactions`, `feat: calculate transaction summaries`, `feat: add console menu`, `test: cover services and console input`, `ci: verify Day02 with Maven` and `docs: complete Day02 training guide`. Stage each relevant group separately. Exclude generated output, local settings and credentials.

### Publish and request review

Use these commands from the current checkout when ready to publish. The final command requires an authenticated GitHub CLI. Alternatively, use **Compare & pull request** on GitHub, select `main` as base and `day-2` as compare, then create a draft.

```powershell
git status --short --branch
git log --oneline origin/main..HEAD
git diff --check origin/main...HEAD
git diff origin/main...HEAD
git rev-parse HEAD
git push -u origin day-2
gh pr create --draft --base main --head day-2 --title "Day 02 - Customer Transaction Management System" --body "Java 21 console app. Local clean verify passed 68 tests. Please review validation, report totals and customer isolation."
```

[Day02 Maven CI](../.github/workflows/day02-maven-ci.yml) runs on pushes and pull requests touching Day02 or this workflow. It uses [checkout](https://github.com/actions/checkout) and [setup-java](https://github.com/actions/setup-java), enables the Maven cache, selects Temurin 21 and runs `clean verify` from the module. Compilation or test failure fails the job.

After pushing, open [repository Actions](https://github.com/M-lakshman-kumar-reddy/Training-repo/actions), select **Day02 Maven CI**, then select the run matching your branch and commit. Inspect **verify**, copy the specific run URL from the address bar and record its actual conclusion. Copy the pull request URL separately from its own page.

## Training evidence

| Item | Evidence or next action |
|---|---|
| Branch | [day-2 on GitHub](https://github.com/M-lakshman-kumar-reddy/Training-repo/tree/day-2/Day02) |
| Implementation, tests and CI workflow | [9e49862](https://github.com/M-lakshman-kumar-reddy/Training-repo/commit/9e4986277fce46e559108751cd877f8e790f7469) before the documentation commit |
| Local build | Passed 68 of 68 tests and the executable JAR scenario |
| Pull request link | Pending review request |
| Remote CI run link and result | [Day02 Maven CI runs for this branch](https://github.com/M-lakshman-kumar-reddy/Training-repo/actions/workflows/day02-maven-ci.yml?query=branch%3Aday-2) · Record the specific run URL and result here. |
| Peer review | Pending reviewer feedback |
| Self-quiz | ___ / 5, complete independently |
| Open blockers | No local build blocker. Record any training issues here. |
| Next step | Reproduce the exercise, answer the quiz independently and request peer review when ready. |

### Project completion checklist

- [x] Configure Java 21, Maven, JUnit 5 and the executable JAR.
- [x] Implement customer and transaction operations, validation, filters and reports.
- [x] Verify edge cases, the example totals, graceful exit and the complete Maven command list.
- [x] Review local changes and keep Day01, build output and IDE settings out of the change set.
- [x] Configure the workflow and document the replication and debugging exercises.
- [ ] Record independent quiz and debugger practice.
- [ ] Attach the PR and CI run links and record peer review.

# Day 02 - Customer Transaction Management System

Lakshman Kumar Reddy | Backend Engineering | 15-12-2026

For Day 2, I worked on a Java 21 console app to register customers and record credits and debits. You can search transactions and check the totals for each customer. The app keeps everything in memory, so the records clear when you exit.

<a id="maven-lifecycles"></a>
## How to run

Open [pom.xml](customer-transaction-app/pom.xml) in IntelliJ IDEA, select JDK 21 and run [Main.java](customer-transaction-app/src/main/java/com/training/Main.java).

Or run these commands from the repository root with Maven installed.

```powershell
cd Day02\customer-transaction-app
mvn clean verify
java -jar target/customer-transaction-app-1.0.0-SNAPSHOT.jar
```

<a id="training-evidence"></a>
## Tests

All 68 JUnit tests passed locally. [View the successful GitHub Actions run](https://github.com/M-lakshman-kumar-reddy/Training-repo/actions/runs/49522452073).

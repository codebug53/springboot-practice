# Spring Boot Practice

Two Spring Boot applications built for debugging and backend architecture practice:

1. **`banking-flow`** (`./banking-flow`, default port `8081`) — Account management, peer-to-peer transfers, ledger history, and batch transfers.
2. **`library-management`** (`./library-management`, default port `8082`) — Book catalog, member management, borrowing/returns with overdue fines, and waitlist notifications.

## Running Locally

Each service is a standalone Spring Boot 3 Maven project using Java 17 and an in-memory H2 database (with H2 Console enabled at `/h2-console`).

### Banking Flow
```bash
cd banking-flow
mvn spring-boot:run
```

### Library Management
```bash
cd library-management
mvn spring-boot:run
```

## Fake Seed Data

Both applications automatically populate realistic sample records on startup via `DataSeeder`:

- **`banking-flow`**: Pre-populates 4 accounts (`ACC-1001` through `ACC-1004`) and sample deposit/transfer/withdrawal records.
- **`library-management`**: Pre-populates 4 books, 3 members, active on-time & past-due borrow records, a returned borrow record, and a `WAITING` waitlist entry.

## Automated Tests

Each project includes two sets of automated tests:

- **Baseline Flow Tests** (`AccountAndTransferFlowTests`, `LibraryFlowTests`, plus application smoke tests): Verify core endpoints, seed data, and happy-path behavior.
- **Practice Issue Tests** (`PracticeIssueTests`, tagged `@Tag("practice-issue")`): Automated verification tests matching GitHub Issues `#1`–`#6`. These fail until the corresponding bugs are fixed.

```bash
# Run only baseline tests (exclude practice-issue tests)
mvn test -DexcludedGroups=practice-issue

# Run only the practice issue verification tests
mvn test -Dgroups=practice-issue

# Run the entire test suite (all green once all 6 issues are fixed)
mvn test
```

## Practice Workflow

Check the repository's **GitHub Issues** for bug reports across Entry, Mediocre, and Hard difficulty levels. Each issue describes the symptom and general area without giving away the root cause.

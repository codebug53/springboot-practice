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

## Practice Workflow

Check the repository's **GitHub Issues** for bug reports across Entry, Mediocre, and Hard difficulty levels. Each issue describes the symptom and general area without giving away the root cause.

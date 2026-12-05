# How to initialize database
- ensure Docker is up and running
- Run following commands

```
docker compose -d up mysql
```

# How to Run

- Run following commands 

```
mvn compile
mvn install
mvn compile exec:java
```

- go to localhost:8080 on your browser

## Loans

- Customers cannot create loans. Loans are granted from the **employee portal** (Log in → "Employee log in").
- Only employees whose `position` is `LOAN_OFFICER` or `MANAGER` can grant loans. Other employees see their profile only. The server enforces this (`POST /api/loans` returns 403 otherwise).
- The granting employee is stored in `Loan.processor_id` (FK → `Employee.employee_id`).
- Loan funds are moved from the bank's master account (`MASTER_ACCOUNT_ID` in `.env`) into the borrower's account in one transaction. Loan payments flow back into the master account.

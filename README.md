# How to initialize database
- ensure Docker is up and running
- Run following commands

```
docker compose -d up mysql
```

# How to Run

need java 25 + maven

1. `cd ParadigmFinancialBanking`
2. copy `.env.example` to `.env`, keep in the same directory level and fill in the db password + `MASTER_ACCOUNT_ID=`. 
3. run it with this command:

```
mvn compile exec:java
```

4. go to localhost:8080 and create an account

- db schema is in `db/create_schema.sql`, its already on the cloud server so you dont need to run it, all you need to do is connect.
- if pages look old do `mvn clean compile exec:java`, or if code changes are made you may need to rerun the server.

## Running the tests

From `ParadigmFinancialBanking/`, run `mvn test` (requires the `.env` above). The JUnit tests in `src/test/java/com/pfb/` connect to the database over JDBC. Each test creates its own rows and deletes them afterwards, so the seed data is not changed. 

## Loans

- Customers cannot create loans. Loans are granted from the **employee portal** (Log in with "Employee log in").
- Only employees whose `position` attribute is `LOAN_OFFICER` or `MANAGER` can grant loans. Other employees see their profile only. The server enforces this (`POST /api/loans` returns 403 forbidden if not allowed).
- The granting employee is stored in `Loan.processor_id` (FK -> `Employee.employee_id`).
- Loan funds are moved from the bank's master account (`MASTER_ACCOUNT_ID` in `.env`) into the borrower's account in one transaction (The master account represents all the money that the bank has available). Loan payments go back into the master account as they are paid.

## Notes on the DB setup

- The database is run via a docker container with a phpmyadmin `pma.andrewdover.com` webui for an extra view of what is going on. 
- The compose is run on an oracle server and is made public via a traefik ingress controller routing traffic from a cloudflare domain `db.andrewdover.com`
- The purpose of this is so that all group members can work on the project and view the same data and how our changes react to it.

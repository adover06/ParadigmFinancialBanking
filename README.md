# Paradigm Financial Banking 
By Jan David Ella, Andrew Dover, Fellip Offlas

Paradigm Financial Banking is a web banking application built with Java, Javalin and MySQL. Customers can open checking and savings accounts, add and withdraw money, transfer money to and from other accounts, and request loans, while employees log in to a separate portal where loan officers and managers approve or reject those requests. Every action runs against a shared database that uses foreign keys, views and triggers to keep balances and loan records consistent.

# Tools and Requirements
- Backend Runtime and Language: Java 25 managed via Apache Maven
- Web Framework: Javalin (io.javalin.Javalin) handling REST API routing and static frontend serving ParadigmFinancialBanking/src/main/java/com/pfb/App.java
- Database and Connectivity: MySQL accessed purely via raw JDBC without full ORM frameworks.
- Frontend: Vanilla JavaScript, HTML, adn CSS.


# Project structure

```
.
├── README.md
├── docker-compose.yml                  # MySQL + phpMyAdmin containers
├── todo.md
├── db/
│   ├── create_schema.sql               # tables, views (LoanStatus, CustomerSummary), transfer triggers
│   └── initialize_data.sql             # seed data (customer #1 is the bank / master account owner)
├── other/
│   ├── ER_Diagram.png
│   ├── proposal.md
│   └── final_project_rubric_45_points.pdf
└── ParadigmFinancialBanking/           # the Java web app (Maven project)
    ├── pom.xml
    ├── .env.example                    # copy to .env: DB credentials + MASTER_ACCOUNT_ID
    └── src/
        ├── main/
        │   ├── java/com/pfb/
        │   │   ├── App.java            # Javalin server: every /api/... route lives here
        │   │   ├── db/Db.java          # opens JDBC connections using .env
        │   │   ├── dao/                # one class per table, all the SQL lives here
        │   │   │   ├── AccountDAO.java
        │   │   │   ├── CustomerDAO.java
        │   │   │   ├── EmployeeDAO.java
        │   │   │   ├── LoanApplicationDAO.java
        │   │   │   ├── LoanDAO.java
        │   │   │   ├── LoanPaymentDAO.java
        │   │   │   ├── TransactionDAO.java
        │   │   │   └── TransferDAO.java
        │   │   └── model/              # plain Java objects matching each table
        │   │       ├── Account.java
        │   │       ├── Customer.java
        │   │       ├── Employee.java
        │   │       ├── Loan.java
        │   │       ├── LoanApplication.java
        │   │       ├── LoanPayment.java
        │   │       ├── Transaction.java
        │   │       └── Transfer.java
        │   ├── java/com/connector/
        │   │   └── connector.java      # legacy: standalone DB connection test, not used by the app
        │   └── resources/public/       # front end, served at localhost:8080
        │       ├── app.css             # shared styles for every page
        │       ├── login.html          # customer / employee log in and sign up
        │       ├── home.html           # customer dashboard
        │       ├── accounts.html       # open an account
        │       ├── transactions.html   # deposit / withdraw
        │       ├── transfer.html       # transfer between accounts
        │       ├── loans.html          # request loans, view loans
        │       ├── payments.html       # pay off loans
        │       ├── settings.html       # edit / delete customer profile
        │       ├── employee.html       # employee portal: profile, loan review queue
        │       ├── index.html          # legacy prototype page (/ now redirects to login.html)
        │       └── style.css           # legacy: only used by index.html
        └── test/java/com/pfb/          # JUnit tests, run against the real database
            ├── DbTestBase.java         # shared setup: creates test rows and cleans them up
            ├── AccountDAOTest.java
            ├── CustomerDAOTest.java
            ├── EmployeeDAOTest.java
            ├── LoanApplicationDAOTest.java
            ├── LoanDAOTest.java
            ├── LoanPaymentDAOTest.java
            ├── TransactionDAOTest.java
            ├── TransferDAOTest.java
            └── AppTest.java
```

# How to initialize database
- ensure Docker is up and running
- Run following commands

```
docker compose -d up mysql
```

# How to Run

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

- Customers **request** a loan on the Loans page (account, type, amount). This inserts a row into `LoanApplication`; no money moves yet. A customer can cancel a pending request (deletes the row).
- Employees review requests in the **employee portal** (Log in with "Employee log in"). Only employees whose `position` is `LOAN_OFFICER` or `MANAGER` see the queue; others see their profile only. The server enforces this (the approve/reject endpoints return 403 if not allowed).
- **Approve** (with an interest rate, default 5%) runs one transaction: deletes the request, moves the funds and inserts the `Loan` row. **Reject** deletes the request.
- `LoanApplication` only ever holds pending requests, so it needs no status or approver column (and no NULLs). The approving employee is stored in `Loan.processor_id` (FK -> `Employee.employee_id`).
- Loan funds are moved from the bank's master account (`MASTER_ACCOUNT_ID` in `.env`) into the borrower's account in one transaction (The master account represents all the money that the bank has available). Loan payments go back into the master account as they are paid.

## Notes on the DB setup

- The database is run via a docker container with a phpmyadmin `pma.andrewdover.com` webui for an extra view of what is going on. 
- The compose is run on an oracle server and is made public via a traefik ingress controller routing traffic from a cloudflare domain `db.andrewdover.com`
- The purpose of this is so that all group members can work on the project and view the same data and how our changes react to it.

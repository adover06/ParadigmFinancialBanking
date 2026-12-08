package com.pfb;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Map;

import com.pfb.dao.AccountDAO;
import com.pfb.dao.CustomerDAO;
import com.pfb.dao.EmployeeDAO;
import com.pfb.dao.LoanApplicationDAO;
import com.pfb.dao.LoanDAO;
import com.pfb.dao.LoanPaymentDAO;
import com.pfb.dao.TransactionDAO;
import com.pfb.dao.TransferDAO;
import com.pfb.db.Db;
import com.pfb.model.Account;
import com.pfb.model.Customer;
import com.pfb.model.Employee;
import com.pfb.model.Loan;
import com.pfb.model.LoanApplication;
import com.pfb.model.LoanPayment;
import com.pfb.model.Transaction;
import com.pfb.model.Transfer;

import io.github.cdimascio.dotenv.Dotenv;
import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;

public class App {
    public static void main(String[] args) {
        Javalin app = Javalin.create(config -> config.staticFiles.add("/public", Location.CLASSPATH));
        CustomerDAO customers = new CustomerDAO();
        AccountDAO accounts = new AccountDAO();
        TransferDAO transfers = new TransferDAO();
        TransactionDAO transactions = new TransactionDAO();
        LoanDAO loans = new LoanDAO();
        LoanPaymentDAO payments = new LoanPaymentDAO();
        EmployeeDAO employees = new EmployeeDAO();
        LoanApplicationDAO applications = new LoanApplicationDAO();
        int master = Integer.parseInt(Dotenv.load().get("MASTER_ACCOUNT_ID"));

        app.get("/api/health", ctx -> {
            try (Connection con = Db.getConnection()) {
                ctx.json(Map.of("db", "ok"));
            }
        });
        
        app.get("/", ctx -> {
            ctx.redirect("/login.html");
        });

        app.get("/api/customers/{id}", ctx -> {
            Customer c = customers.findCustomerById(Integer.parseInt(ctx.pathParam("id")));
            if (c == null) {
                ctx.status(404);
            } else {
                ctx.json(c);
            }
        });

        app.post("/api/customers", ctx -> {
            int id = customers.addCustomer(new Customer(
                0,
                ctx.formParam("name"),
                ctx.formParam("address"),
                ctx.formParam("email"),
                LocalDate.parse(ctx.formParam("dob")),
                ctx.formParam("phone")));
            ctx.status(201).json(Map.of("id", id));
        });
        
        app.post("/api/customers/update/{id}", ctx -> {
            
            int id = Integer.parseInt((ctx.pathParam("id")));
            Customer updatedCustomer = new Customer(
                id,
                ctx.formParam("name"),
                ctx.formParam("address"),
                ctx.formParam("email"),
                LocalDate.parse(ctx.formParam("dob")),
                ctx.formParam("phone"));
                boolean success = customers.updateCustomer(updatedCustomer);
                if (!success){
                    ctx.status(400).json(Map.of("error", "Customer update failed"));
                    return;
                }
                ctx.status(200).json(Map.of("id", id));
            });
        
        app.post("/api/customers/delete/{id}", ctx->{
            int id = Integer.parseInt((ctx.pathParam("id")));
            boolean success = customers.deleteCustomer(id);
            ctx.status(success ? 200 : 400);
        });
            
        app.get("/api/employees/{id}", ctx -> {
            Employee e = employees.findEmployeeById(Integer.parseInt(ctx.pathParam("id")));
            if (e == null) {
                ctx.status(404);
            } else {
                ctx.json(e);
            }
        });

        // Employee sign-up. Hire date is the day the account is created.
        app.post("/api/employees", ctx -> {
            String position = ctx.formParam("position");
            if (position == null || !java.util.List.of("MANAGER", "LOAN_OFFICER", "TELLER").contains(position)) {
                ctx.status(400).json(Map.of("error", "Position must be MANAGER, LOAN_OFFICER or TELLER"));
                return;
            }
            try {
                int id = employees.addEmployee(new Employee(
                    0,
                    ctx.formParam("name"),
                    ctx.formParam("email"),
                    ctx.formParam("phone"),
                    position,
                    LocalDate.now()));
                ctx.status(201).json(Map.of("id", id));
            } catch (SQLException e) {
                // most likely the UNIQUE email constraint, or a missing field
                ctx.status(400).json(Map.of("error", "Could not create employee (is that email already in use?)"));
            }
        });

        app.post("/api/employees/delete/{id}", ctx -> {
            boolean success = employees.deleteEmployee(Integer.parseInt(ctx.pathParam("id")));
            ctx.status(success ? 200 : 404);
        });

        app.get("/api/customers/{id}/accounts", ctx -> {
            ctx.json(accounts.findAccountsByCustomerId(Integer.parseInt(ctx.pathParam("id"))));
        });

        app.get("/api/customers/{id}/summary", ctx -> {
            ctx.json(customers.findSummary(Integer.parseInt(ctx.pathParam("id"))));
        });

        app.get("/api/customers/{id}/loans", ctx -> {
            ctx.json(loans.findLoansByCustomerId(Integer.parseInt(ctx.pathParam("id"))));
        });

        app.get("/api/accounts/{id}", ctx -> {
            Account a = accounts.findAccountById(Integer.parseInt(ctx.pathParam("id")));
            if (a == null) {
                ctx.status(404);
            } else {
                ctx.json(a);
            }
        });

        app.post("/api/accounts", ctx -> {
            int id = accounts.addAccount(new Account(
                0,
                Integer.parseInt(ctx.formParam("customerId")),
                ctx.formParam("type"),
                0));
            ctx.status(201).json(Map.of("id", id));
        });

        app.get("/api/transfers/{id}", ctx -> {
            Transfer t = transfers.findTransferById(Integer.parseInt(ctx.pathParam("id")));
            if (t == null) {
                ctx.status(404);
            } else {
                ctx.json(t);
            }
        });

        app.post("/api/transfers", ctx -> {
            int id = transfers.makeTransfer(new Transfer(
                Double.parseDouble(ctx.formParam("amount")),
                LocalDate.now(),
                0,
                Integer.parseInt(ctx.formParam("from")),
                Integer.parseInt(ctx.formParam("to"))));
            ctx.status(201).json(Map.of("id", id));
        });

        app.get("/api/transactions/{id}", ctx -> {
            Transaction t = transactions.findTransactionById(Integer.parseInt(ctx.pathParam("id")));
            if (t == null) {
                ctx.status(404);
            } else {
                ctx.json(t);
            }
        });

        app.post("/api/transactions", ctx -> {
            int id = transactions.makeTransaction(new Transaction(
                0,
                Double.parseDouble(ctx.formParam("amount")),
                Integer.parseInt(ctx.formParam("accountId")),
                LocalDate.now()));
            ctx.status(201).json(Map.of("id", id));
        });

        app.get("/api/loans/{id}", ctx -> {
            Loan l = loans.findLoanById(Integer.parseInt(ctx.pathParam("id")));
            if (l == null) {
                ctx.status(404);
            } else {
                ctx.json(l);
            }
        });

        // ----- Loan applications -----
        // Customers request loans; loan officers / managers approve or reject them.
        // Approving moves the funds out of the bank's master account.

        app.post("/api/applications", ctx -> {
            int customerId;
            int accountId;
            double amount;
            String type = ctx.formParam("type");
            try {
                customerId = Integer.parseInt(ctx.formParam("customerId"));
                accountId = Integer.parseInt(ctx.formParam("accountId"));
                amount = Double.parseDouble(ctx.formParam("amount"));
            } catch (NumberFormatException | NullPointerException e) {
                ctx.status(400).json(Map.of("error", "customerId, accountId and amount are required numbers"));
                return;
            }
            if (type == null || type.isBlank() || amount <= 0) {
                ctx.status(400).json(Map.of("error", "Loan type is required and amount must be positive"));
                return;
            }
            Account account = accounts.findAccountById(accountId);
            if (account == null || account.getCustomerId() != customerId) {
                ctx.status(404).json(Map.of("error", "Account not found"));
                return;
            }
            if (accountId == master) {
                ctx.status(400).json(Map.of("error", "The master account cannot request a loan"));
                return;
            }
            int id = applications.addApplication(new LoanApplication(0, accountId, type.trim().toUpperCase(), amount, LocalDate.now()));
            ctx.status(201).json(Map.of("id", id));
        });

        app.get("/api/customers/{id}/applications", ctx -> {
            ctx.json(applications.findApplicationsByCustomerId(Integer.parseInt(ctx.pathParam("id"))));
        });

        // A customer withdraws their own pending request
        app.post("/api/applications/{id}/cancel", ctx -> {
            LoanApplication application = applications.findApplicationById(Integer.parseInt(ctx.pathParam("id")));
            Account account = application == null ? null : accounts.findAccountById(application.getAccountId());
            if (account == null || !String.valueOf(account.getCustomerId()).equals(ctx.formParam("customerId"))) {
                ctx.status(404).json(Map.of("error", "Loan request not found"));
                return;
            }
            applications.deleteApplication(application.getApplicationId());
            ctx.status(200).json(Map.of("id", application.getApplicationId()));
        });

        // The review queue. Only loan officers and managers may see it.
        app.get("/api/employees/{id}/applications", ctx -> {
            if (!employees.canApproveLoans(Integer.parseInt(ctx.pathParam("id")))) {
                ctx.status(403).json(Map.of("error", "Only loan officers and managers can review loans"));
                return;
            }
            ctx.json(applications.findAllApplications());
        });

        app.post("/api/applications/{id}/approve", ctx -> {
            int applicationId;
            int employeeId;
            double interestRate;
            try {
                applicationId = Integer.parseInt(ctx.pathParam("id"));
                employeeId = Integer.parseInt(ctx.formParam("employeeId"));
                String rate = ctx.formParam("interestRate");
                interestRate = (rate == null || rate.isBlank()) ? 5.0 : Double.parseDouble(rate);
            } catch (NumberFormatException | NullPointerException e) {
                ctx.status(400).json(Map.of("error", "employeeId is required and interest rate must be a number"));
                return;
            }
            if (!employees.canApproveLoans(employeeId)) {
                ctx.status(403).json(Map.of("error", "Only loan officers and managers can approve loans"));
                return;
            }
            if (interestRate < 0) {
                ctx.status(400).json(Map.of("error", "Interest rate cannot be negative"));
                return;
            }
            try {
                int loanId = applications.approveApplication(applicationId, employeeId, interestRate, master);
                ctx.status(201).json(Map.of("id", loanId));
            } catch (SQLException e) {
                // e.g. request already handled, or the master account lacks funds (rolled back)
                ctx.status(400).json(Map.of("error", "Loan could not be approved: " + e.getMessage()));
            }
        });

        app.post("/api/applications/{id}/reject", ctx -> {
            int employeeId;
            try {
                employeeId = Integer.parseInt(ctx.formParam("employeeId"));
            } catch (NumberFormatException e) {
                ctx.status(400).json(Map.of("error", "employeeId is required"));
                return;
            }
            if (!employees.canApproveLoans(employeeId)) {
                ctx.status(403).json(Map.of("error", "Only loan officers and managers can reject loans"));
                return;
            }
            int id = Integer.parseInt(ctx.pathParam("id"));
            if (!applications.deleteApplication(id)) {
                ctx.status(404).json(Map.of("error", "Loan request not found"));
                return;
            }
            ctx.status(200).json(Map.of("id", id));
        });

        app.get("/api/employees/{id}/loans", ctx -> {
            ctx.json(loans.findLoansByProcessorId(Integer.parseInt(ctx.pathParam("id"))));
        });

        app.get("/api/payments/{id}", ctx -> {
            LoanPayment p = payments.findLoanPaymentById(Integer.parseInt(ctx.pathParam("id")));
            if (p == null) {
                ctx.status(404);
            } else {
                ctx.json(p);
            }
        });

        app.post("/api/payments", ctx -> {
            LoanPayment payment;
            int accountId;
            try {
                payment = new LoanPayment(
                    0,
                    Integer.parseInt(ctx.formParam("loanId")),
                    LocalDate.now(),
                    Double.parseDouble(ctx.formParam("amount")));
                accountId = Integer.parseInt(ctx.formParam("accountId"));
            } catch (NumberFormatException | NullPointerException e) {
                ctx.status(400).json(Map.of("error", "loanId, accountId and amount are required numbers"));
                return;
            }
            try {
                int id = payments.makePayment(payment, accountId, master);
                ctx.status(201).json(Map.of("id", id));
            } catch (SQLException e) {
                // the balance >= 0 CHECK on Account fails when the paying account is short (rolled back)
                String message = e.getMessage() != null && e.getMessage().toLowerCase().contains("check constraint")
                    ? "Not enough money in the paying account"
                    : e.getMessage();
                ctx.status(400).json(Map.of("error", message));
            }
        });

        app.start(8080);
    }
}

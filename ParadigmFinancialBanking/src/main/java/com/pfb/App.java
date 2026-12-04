package com.pfb;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.Map;

import com.pfb.dao.AccountDAO;
import com.pfb.dao.CustomerDAO;
import com.pfb.dao.EmployeeDAO;
import com.pfb.dao.LoanDAO;
import com.pfb.dao.LoanPaymentDAO;
import com.pfb.dao.TransactionDAO;
import com.pfb.dao.TransferDAO;
import com.pfb.db.Db;
import com.pfb.model.Account;
import com.pfb.model.Customer;
import com.pfb.model.Employee;
import com.pfb.model.Loan;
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

        app.get("/api/customers/{id}/accounts", ctx -> {
            ctx.json(accounts.findAccountsByCustomerId(Integer.parseInt(ctx.pathParam("id"))));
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

        app.post("/api/loans", ctx -> {
            int id = loans.takeLoan(new Loan(
                0,
                5.0,
                ctx.formParam("type"),
                Integer.parseInt(ctx.formParam("accountId")),
                LocalDate.now(),
                Double.parseDouble(ctx.formParam("amount"))), master);
            ctx.status(201).json(Map.of("id", id));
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
            int id = payments.makePayment(new LoanPayment(
                0,
                Integer.parseInt(ctx.formParam("loanId")),
                LocalDate.now(),
                Double.parseDouble(ctx.formParam("amount"))),
                Integer.parseInt(ctx.formParam("accountId")), master);
            ctx.status(201).json(Map.of("id", id));
        });

        app.start(8080);
    }
}

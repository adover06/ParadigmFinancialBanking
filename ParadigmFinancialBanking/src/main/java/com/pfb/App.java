package com.pfb;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.Map;

import com.pfb.dao.AccountDAO;
import com.pfb.dao.CustomerDAO;
import com.pfb.dao.LoanDAO;
import com.pfb.dao.LoanPaymentDAO;
import com.pfb.dao.TransactionDAO;
import com.pfb.dao.TransferDAO;
import com.pfb.db.Db;
import com.pfb.model.Account;
import com.pfb.model.Customer;
import com.pfb.model.Loan;
import com.pfb.model.LoanPayment;
import com.pfb.model.Transaction;
import com.pfb.model.Transfer;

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

        app.get("/api/health", ctx -> {
            try (Connection con = Db.getConnection()) {
                ctx.json(Map.of("db", "ok"));
            }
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
            customers.addCustomer(new Customer(
                Integer.parseInt(ctx.formParam("id")),
                ctx.formParam("name"),
                ctx.formParam("address"),
                ctx.formParam("email"),
                LocalDate.parse(ctx.formParam("dob")),
                ctx.formParam("phone")));
            ctx.status(201);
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
            accounts.addAccount(new Account(
                Integer.parseInt(ctx.formParam("id")),
                Integer.parseInt(ctx.formParam("customerId")),
                ctx.formParam("type"),
                Double.parseDouble(ctx.formParam("balance"))));
            ctx.status(201);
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
            transfers.makeTransfer(new Transfer(
                Double.parseDouble(ctx.formParam("amount")),
                LocalDate.now(),
                Integer.parseInt(ctx.formParam("id")),
                Integer.parseInt(ctx.formParam("from")),
                Integer.parseInt(ctx.formParam("to"))));
            ctx.status(201);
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
            transactions.makeTransaction(new Transaction(
                Integer.parseInt(ctx.formParam("id")),
                Double.parseDouble(ctx.formParam("amount")),
                Integer.parseInt(ctx.formParam("accountId")),
                LocalDate.now()));
            ctx.status(201);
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
            loans.addLoan(new Loan(
                Integer.parseInt(ctx.formParam("id")),
                Double.parseDouble(ctx.formParam("rate")),
                ctx.formParam("type"),
                Integer.parseInt(ctx.formParam("accountId")),
                LocalDate.now(),
                Double.parseDouble(ctx.formParam("amount"))));
            ctx.status(201);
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
            payments.addLoanPayment(new LoanPayment(
                Integer.parseInt(ctx.formParam("id")),
                Integer.parseInt(ctx.formParam("loanId")),
                LocalDate.now(),
                Double.parseDouble(ctx.formParam("amount"))));
            ctx.status(201);
        });

        app.start(8080);
    }
}

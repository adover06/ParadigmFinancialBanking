package com.pfb.dao;

import com.pfb.model.Loan;
import com.pfb.model.LoanPayment;
import com.pfb.db.Db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class LoanPaymentDAO {
    
    // Returns the auto-generated payment_id
    public int addLoanPayment(LoanPayment loanPayment) throws SQLException {
        String sql = """
            INSERT INTO LoanPayment (loan_id, payment_date, amount)
            VALUES (?, ?, ?)
            """;

        try (
            Connection connection = Db.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ) {
            statement.setInt(1, loanPayment.getLoanId());
            statement.setDate(2, java.sql.Date.valueOf(loanPayment.getPaymentDate()));
            statement.setDouble(3, loanPayment.getAmount());

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                int id = keys.getInt(1);
                loanPayment.setPaymentId(id);
                return id;
            }
        }
    }

    /**
     * Pays towards a loan in one transaction: checks the payment is not more than the
     * remaining balance, moves the money from the customer's account to the master
     * account and records the LoanPayment. Any failure rolls everything back.
     */
    public int makePayment(LoanPayment loanPayment, int fromAccountId, int masterAccountId) throws SQLException {
        try (Connection connection = Db.getConnection()) {
            connection.setAutoCommit(false);

            try (
                // FOR UPDATE locks the loan so two payments at once can't both pass the balance check
                PreparedStatement select = connection.prepareStatement(
                    "SELECT " + LoanDAO.LOAN_COLUMNS + " FROM Loan WHERE loan_id = ? FOR UPDATE");
                PreparedStatement debit = connection.prepareStatement("UPDATE Account SET balance = balance - ? WHERE account_id = ?");
                PreparedStatement credit = connection.prepareStatement("UPDATE Account SET balance = balance + ? WHERE account_id = ?");
                PreparedStatement insert = connection.prepareStatement("INSERT INTO LoanPayment (loan_id, payment_date, amount) VALUES (?, ?, ?)", Statement.RETURN_GENERATED_KEYS);
            ) {
                if (loanPayment.getAmount() <= 0) {
                    throw new SQLException("Payment amount must be positive");
                }

                select.setInt(1, loanPayment.getLoanId());
                Loan loan;
                try (ResultSet result = select.executeQuery()) {
                    if (!result.next()) {
                        throw new SQLException("Loan not found");
                    }
                    loan = LoanDAO.mapLoan(result);
                }
                if (loan.isPaidOff()) {
                    throw new SQLException("This loan is already paid off");
                }
                // half a cent of slack so paying the exact displayed balance always works
                if (loanPayment.getAmount() > loan.getRemainingBalance() + 0.005) {
                    throw new SQLException(String.format(
                        "Payment is more than the remaining balance of $%.2f", loan.getRemainingBalance()));
                }

                debit.setDouble(1, loanPayment.getAmount());
                debit.setInt(2, fromAccountId);
                if (debit.executeUpdate() == 0) {
                    throw new SQLException("Account not found");
                }

                credit.setDouble(1, loanPayment.getAmount());
                credit.setInt(2, masterAccountId);
                if (credit.executeUpdate() == 0) {
                    throw new SQLException("Master account not found");
                }

                insert.setInt(1, loanPayment.getLoanId());
                insert.setDate(2, java.sql.Date.valueOf(loanPayment.getPaymentDate()));
                insert.setDouble(3, loanPayment.getAmount());
                insert.executeUpdate();

                int id;
                try (ResultSet keys = insert.getGeneratedKeys()) {
                    keys.next();
                    id = keys.getInt(1);
                }

                connection.commit();
                loanPayment.setPaymentId(id);
                return id;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    public LoanPayment findLoanPaymentById(int paymentId) {
        String sql = """
            SELECT payment_id, loan_id, payment_date, amount
            FROM LoanPayment
            WHERE payment_id = ?
            """;

        try (
            Connection connection = Db.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
        ) {
            statement.setInt(1, paymentId);

            ResultSet result = statement.executeQuery();

            if (result.next()) {
                return new LoanPayment(
                    result.getInt("payment_id"),
                    result.getInt("loan_id"),
                    result.getDate("payment_date").toLocalDate(),
                    result.getDouble("amount")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}

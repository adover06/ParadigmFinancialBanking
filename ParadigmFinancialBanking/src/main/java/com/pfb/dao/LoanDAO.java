package com.pfb.dao;

import com.pfb.model.Loan;
import com.pfb.db.Db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;


public class LoanDAO {
    // Returns the auto-generated loan_id
    public int addLoan(Loan loan) throws SQLException {
        String sql = """
            INSERT INTO Loan (interest_rate, loan_type, account_id, start_date, amount)
            VALUES (?, ?, ?, ?, ?)
            """;

         try (
            Connection connection = Db.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
         ) {
            statement.setDouble(1, loan.getInterestRate());
            statement.setString(2, loan.getLoanType());
            statement.setInt(3, loan.getAccountId());
            statement.setDate(4, java.sql.Date.valueOf(loan.getStartDate()));
            statement.setDouble(5, loan.getAmount());

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                int id = keys.getInt(1);
                loan.setLoanId(id);
                return id;
            }
         }
    }

    public int takeLoan(Loan loan, int masterAccountId) throws SQLException {
        try (Connection connection = Db.getConnection()) {
            connection.setAutoCommit(false);

            try (
                PreparedStatement debit = connection.prepareStatement("UPDATE Account SET balance = balance - ? WHERE account_id = ?");
                PreparedStatement credit = connection.prepareStatement("UPDATE Account SET balance = balance + ? WHERE account_id = ?");
                PreparedStatement insert = connection.prepareStatement("INSERT INTO Loan (interest_rate, loan_type, account_id, start_date, amount) VALUES (?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS);
            ) {
                debit.setDouble(1, loan.getAmount());
                debit.setInt(2, masterAccountId);
                debit.executeUpdate();

                credit.setDouble(1, loan.getAmount());
                credit.setInt(2, loan.getAccountId());
                if (credit.executeUpdate() == 0) {
                    throw new SQLException("Account not found");
                }

                insert.setDouble(1, loan.getInterestRate());
                insert.setString(2, loan.getLoanType());
                insert.setInt(3, loan.getAccountId());
                insert.setDate(4, java.sql.Date.valueOf(loan.getStartDate()));
                insert.setDouble(5, loan.getAmount());
                insert.executeUpdate();

                int id;
                try (ResultSet keys = insert.getGeneratedKeys()) {
                    keys.next();
                    id = keys.getInt(1);
                }

                connection.commit();
                loan.setLoanId(id);
                return id;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    public Loan findLoanById(int loanId) {
        String sql = """
            SELECT loan_id, interest_rate, loan_type, account_id, start_date, amount
            FROM Loan
            WHERE loan_id = ?
            """;

        try (
            Connection connection = Db.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
        ) {
            statement.setInt(1, loanId);

            ResultSet result = statement.executeQuery();

            if (result.next()) {
                return new Loan(
                    result.getInt("loan_id"),
                    result.getDouble("interest_rate"),
                    result.getString("loan_type"),
                    result.getInt("account_id"),
                    result.getDate("start_date").toLocalDate(),
                    result.getDouble("amount")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Loan> findLoansByCustomerId(int customerId) throws SQLException {
        String sql = """
            SELECT loan_id, interest_rate, loan_type, Loan.account_id, start_date, amount
            FROM Loan, Account
            WHERE Loan.account_id = Account.account_id
            AND Account.customer_id = ?
            """;

        List<Loan> list = new ArrayList<>();

        try (
            Connection connection = Db.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
        ) {
            statement.setInt(1, customerId);
            ResultSet result = statement.executeQuery();

            while (result.next()) {
                list.add(new Loan(
                    result.getInt("loan_id"),
                    result.getDouble("interest_rate"),
                    result.getString("loan_type"),
                    result.getInt("account_id"),
                    result.getDate("start_date").toLocalDate(),
                    result.getDouble("amount")
                ));
            }
        }
        return list;
    }
}

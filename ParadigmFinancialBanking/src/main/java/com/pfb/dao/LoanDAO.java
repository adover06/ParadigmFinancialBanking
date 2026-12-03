package com.pfb.dao;

import com.pfb.model.Loan;
import com.pfb.db.Db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;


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
}

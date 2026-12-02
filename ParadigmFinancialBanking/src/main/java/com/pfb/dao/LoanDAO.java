package com.pfb.dao;

import com.pfb.model.Loan;
import com.pfb.db.Db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;


public class LoanDAO {
    public void addLoan(Loan loan) {
        String sql = """
            INSERT INTO Loan (loan_id, interest_rate, loan_type, account_id, start_date, amount)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
        
         try (
            Connection connection = Db.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
         ) {
            statement.setInt(1, loan.getLoanId());
            statement.setDouble(2, loan.getInterestRate());
            statement.setString(3, loan.getLoanType());
            statement.setInt(4, loan.getAccountId());
            statement.setDate(5, java.sql.Date.valueOf(loan.getStartDate()));
            statement.setDouble(6, loan.getAmount());

            statement.executeUpdate();

         } catch (SQLException e) {
            e.printStackTrace();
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

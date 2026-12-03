package com.pfb.dao;

import com.pfb.model.Transaction;
import com.pfb.db.Db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class TransactionDAO {
    // Returns the auto-generated transaction_id
    public int addTransaction(Transaction transaction) throws SQLException {
        String sql = """
            INSERT INTO Transaction (amount, account_id, transaction_date)
            VALUES (?, ?, ?)
            """;

        try (
            Connection connection = Db.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ) {
            statement.setDouble(1, transaction.getAmount());
            statement.setInt(2, transaction.getAccountId());
            statement.setDate(3, java.sql.Date.valueOf(transaction.getTransactionDate()));

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                int id = keys.getInt(1);
                transaction.setTransactionId(id);
                return id;
            }
        }
    }

    // Returns the auto-generated transaction_id
    public int makeTransaction(Transaction transaction) throws SQLException {
        try (Connection connection = Db.getConnection()) {
            connection.setAutoCommit(false);

            try (
                PreparedStatement update = connection.prepareStatement("UPDATE Account SET balance = balance + ? WHERE account_id = ?");
                PreparedStatement insert = connection.prepareStatement("INSERT INTO Transaction (amount, account_id, transaction_date) VALUES (?, ?, ?)", Statement.RETURN_GENERATED_KEYS);
            ) {
                update.setDouble(1, transaction.getAmount());
                update.setInt(2, transaction.getAccountId());
                update.executeUpdate();

                insert.setDouble(1, transaction.getAmount());
                insert.setInt(2, transaction.getAccountId());
                insert.setDate(3, java.sql.Date.valueOf(transaction.getTransactionDate()));
                insert.executeUpdate();

                int id;
                try (ResultSet keys = insert.getGeneratedKeys()) {
                    keys.next();
                    id = keys.getInt(1);
                }

                connection.commit();
                transaction.setTransactionId(id);
                return id;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    public Transaction findTransactionById(int transactionId) {
        String sql = """
            SELECT transaction_id, amount, account_id, transaction_date
            FROM Transaction
            WHERE transaction_id = ?
            """;
        
        try (
            Connection connection = Db.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
        ) {
            statement.setInt(1, transactionId);

            ResultSet result = statement.executeQuery();

            if (result.next()) {
                return new Transaction(
                    result.getInt("transaction_id"),
                    result.getDouble("amount"),
                    result.getInt("account_id"),
                    result.getDate("transaction_date").toLocalDate()
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}

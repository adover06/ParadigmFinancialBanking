package com.pfb.dao;

import com.pfb.model.Transfer;
import com.pfb.db.Db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class TransferDAO {
    // Returns the auto-generated transfer_id
    public int addTransfer(Transfer transfer) throws SQLException {
        String sql = """
            INSERT INTO Transfer (sender_id, receiver_id, amount, transfer_date)
            VALUES (?, ?, ?, ?)
            """;
        try (
            Connection connection = Db.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

        ) {
            statement.setInt(1, transfer.getSenderId());
            statement.setInt(2, transfer.getReceiverId());
            statement.setDouble(3, transfer.getAmount());
            statement.setDate(4, java.sql.Date.valueOf(transfer.getTransferDate()));

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                int id = keys.getInt(1);
                transfer.setTransferId(id);
                return id;
            }
        }
    }

    // Returns the auto-generated transfer_id
    public int makeTransfer(Transfer transfer) throws SQLException {
        try (Connection connection = Db.getConnection()) {
            connection.setAutoCommit(false);

            try (
                PreparedStatement debit = connection.prepareStatement("UPDATE Account SET balance = balance - ? WHERE account_id = ?");
                PreparedStatement credit = connection.prepareStatement("UPDATE Account SET balance = balance + ? WHERE account_id = ?");
                PreparedStatement insert = connection.prepareStatement("INSERT INTO Transfer (sender_id, receiver_id, amount, transfer_date) VALUES (?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS);
            ) {
                debit.setDouble(1, transfer.getAmount());
                debit.setInt(2, transfer.getSenderId());
                debit.executeUpdate();

                credit.setDouble(1, transfer.getAmount());
                credit.setInt(2, transfer.getReceiverId());
                credit.executeUpdate();

                insert.setInt(1, transfer.getSenderId());
                insert.setInt(2, transfer.getReceiverId());
                insert.setDouble(3, transfer.getAmount());
                insert.setDate(4, java.sql.Date.valueOf(transfer.getTransferDate()));
                insert.executeUpdate();

                int id;
                try (ResultSet keys = insert.getGeneratedKeys()) {
                    keys.next();
                    id = keys.getInt(1);
                }

                connection.commit();
                transfer.setTransferId(id);
                return id;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    public Transfer findTransferById(int transferId) {
        String sql = """
            SELECT transfer_id, sender_id, receiver_id, amount, transfer_date
            FROM Transfer
            WHERE transfer_id = ?
            """;
        try (
            Connection connection = Db.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
        ) {
            statement.setInt(1, transferId);
            ResultSet result = statement.executeQuery();
            if (result.next()) {
                return new Transfer(
                    result.getDouble("amount"),
                    result.getDate("transfer_date").toLocalDate(),
                    result.getInt("transfer_id"),
                    result.getInt("sender_id"),
                    result.getInt("receiver_id")
                );
            
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}

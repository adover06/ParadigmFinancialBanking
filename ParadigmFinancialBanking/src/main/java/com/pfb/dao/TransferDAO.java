package com.pfb.dao;

import com.pfb.model.Transfer;
import com.pfb.db.Db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TransferDAO {
    public void addTransfer(Transfer transfer) {
        String sql = """
            INSERT INTO Transfer (transfer_id, sender_id, receiver_id, amount, transfer_date)
            VALUES (?, ?, ?, ?, ?)
            """;
        try (
            Connection connection = Db.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            
        ) {
            statement.setInt(1, transfer.getTransferId());
            statement.setInt(2, transfer.getSenderId());
            statement.setInt(3, transfer.getReceiverId());
            statement.setDouble(4, transfer.getAmount());
            statement.setDate(5, java.sql.Date.valueOf(transfer.getTransferDate()));

            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void makeTransfer(Transfer transfer) throws SQLException {
        try (Connection connection = Db.getConnection()) {
            connection.setAutoCommit(false);

            try (
                PreparedStatement debit = connection.prepareStatement("UPDATE Account SET balance = balance - ? WHERE account_id = ?");
                PreparedStatement credit = connection.prepareStatement("UPDATE Account SET balance = balance + ? WHERE account_id = ?");
                PreparedStatement insert = connection.prepareStatement("INSERT INTO Transfer (transfer_id, sender_id, receiver_id, amount, transfer_date) VALUES (?, ?, ?, ?, ?)");
            ) {
                debit.setDouble(1, transfer.getAmount());
                debit.setInt(2, transfer.getSenderId());
                debit.executeUpdate();

                credit.setDouble(1, transfer.getAmount());
                credit.setInt(2, transfer.getReceiverId());
                credit.executeUpdate();

                insert.setInt(1, transfer.getTransferId());
                insert.setInt(2, transfer.getSenderId());
                insert.setInt(3, transfer.getReceiverId());
                insert.setDouble(4, transfer.getAmount());
                insert.setDate(5, java.sql.Date.valueOf(transfer.getTransferDate()));
                insert.executeUpdate();

                connection.commit();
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

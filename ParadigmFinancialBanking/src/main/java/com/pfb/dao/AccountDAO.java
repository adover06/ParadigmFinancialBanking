package com.pfb.dao;


import com.pfb.model.Account;
import com.pfb.db.Db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {
    
    //CREATE

    // Returns the auto-generated account_id
    public int addAccount(Account account) throws SQLException {
        String sql = """
            INSERT INTO Account
            (customer_id, account_type, balance)
            VALUES (?, ?, ?)
        """;

        try (
            Connection connection = Db.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ) {
            statement.setInt(1, account.getCustomerId());
            statement.setString(2, account.getAccountType());
            statement.setDouble(3, account.getBalance());

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                int id = keys.getInt(1);
                account.setAccountId(id);
                return id;
            }
        }
    }

    public Account findAccountById(int accountId) {
        String sql = """
            SELECT account_id, customer_id, account_type, balance
            FROM Account
            WHERE account_id = ?
            """;

        try (
            Connection connection = Db.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
        ) {
            statement.setInt(1, accountId);
            ResultSet result = statement.executeQuery();

            if(result.next()) {
                return new Account(
                    result.getInt("account_id"),
                    result.getInt("customer_id"),
                    result.getString("account_type"),
                    result.getDouble("balance")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Account> findAccountsByCustomerId(int customerId) throws SQLException {
        String sql = """
            SELECT account_id, customer_id, account_type, balance
            FROM Account
            WHERE customer_id = ?
            """;

        List<Account> list = new ArrayList<>();

        try (
            Connection connection = Db.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
        ) {
            statement.setInt(1, customerId);
            ResultSet result = statement.executeQuery();

            while (result.next()) {
                list.add(new Account(
                    result.getInt("account_id"),
                    result.getInt("customer_id"),
                    result.getString("account_type"),
                    result.getDouble("balance")
                ));
            }
        }
        return list;
    }
}

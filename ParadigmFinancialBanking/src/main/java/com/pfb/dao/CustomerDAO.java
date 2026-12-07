package com.pfb.dao;

import com.pfb.model.Customer;
import com.pfb.db.Db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Map;

public class CustomerDAO {
    
    // Returns the auto-generated customer_id
    public int addCustomer(Customer customer) throws SQLException {
        String sql = """
            INSERT INTO Customer (name, address, email, phone_number, DOB)
            VALUES (?, ?, ?, ?, ?)
        """;

        try (
            Connection connection = Db.getConnection();

            PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ) {
            statement.setString(1, customer.getName());
            statement.setString(2, customer.getAddress());
            statement.setString(3, customer.getEmail());
            statement.setString(4, customer.getPhoneNumber());

            statement.setDate(5, java.sql.Date.valueOf(customer.getDob()));

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                int id = keys.getInt(1);
                customer.setCustomerId(id);
                return id;
            }
        }
    }

    public Customer findCustomerById(int customerId) {
        String sql = """
            SELECT customer_id, name, address, email, phone_number, DOB
            FROM Customer
            WHERE customer_id = ?
        """;

        try (
            Connection connection = Db.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);

        ) {
            statement.setInt(1, customerId);

            ResultSet result = statement.executeQuery();

            if (result.next()) {
                return new Customer(
                    result.getInt("customer_id"),
                    result.getString("name"),
                    result.getString("address"),
                    result.getString("email"),
                    result.getDate("DOB").toLocalDate(),
                    result.getString("phone_number")

                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }
    public boolean updateCustomer(Customer customer)throws SQLException{
        String sql = """
            UPDATE Customer 
            SET name = ?,
            address = ?,
            email = ?,
            phone_number = ?,
            DOB = ?
            WHERE customer_id = ?;
            """;
        try (
            Connection connection = Db.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);

        ) {
            statement.setString(1, customer.getName());
            statement.setString(2, customer.getAddress());
            statement.setString(3, customer.getEmail());
            statement.setString(4, customer.getPhoneNumber());
            statement.setDate(5, java.sql.Date.valueOf(customer.getDob()));
            statement.setInt(6, customer.getCustomerId());
            if (statement.executeUpdate() != 0){
                return true;
            }
            
        }catch (SQLException e) {
            e.printStackTrace();
        }
        
        return false;
    }
    public boolean deleteCustomer(int id) throws SQLException{
        String sql = """
            DELETE FROM Customer
            WHERE customer_id = ?;
        """;
        try (
            Connection connection = Db.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);

        ) {
            statement.setInt(1, id);
            if (statement.executeUpdate() != 0){
                return true;
            } 
        }catch (SQLException e) {
            e.printStackTrace();
        }
        
        return false;
    }

    public Map<String, Object> findSummary(int customerId) throws SQLException {
        String sql = """
            SELECT num_accounts, total_balance
            FROM CustomerSummary
            WHERE customer_id = ?
        """;
        try (
            Connection connection = Db.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
        ) {
            statement.setInt(1, customerId);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return Map.of("numAccounts", result.getInt("num_accounts"), "totalBalance", result.getDouble("total_balance"));
                }
            }
        }
        return null;
    }
}

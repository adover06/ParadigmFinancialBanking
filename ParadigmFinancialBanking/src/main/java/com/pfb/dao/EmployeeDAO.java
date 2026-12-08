package com.pfb.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.pfb.db.Db;
import com.pfb.model.Employee;

public class EmployeeDAO {

    public int addEmployee(Employee employee) throws SQLException {
        String sql = """
            INSERT INTO Employee (name, email, phone_number, position, hire_date)
            VALUES (?, ?, ?, ?, ?)
        """;

        try (
            Connection connection = Db.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ) {
            statement.setString(1, employee.getName());
            statement.setString(2, employee.getEmail());
            statement.setString(3, employee.getPhoneNumber());
            statement.setString(4, employee.getPosition());
            statement.setDate(5, java.sql.Date.valueOf(employee.getHireDate()));

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                int id = keys.getInt(1);
                employee.setEmployeeId(id);
                return id;
            }
        }
    }

    // Loans this employee approved are kept; Loan.processor_id becomes NULL (ON DELETE SET NULL).
    public boolean deleteEmployee(int employeeId) throws SQLException {
        String sql = """
            DELETE FROM Employee
            WHERE employee_id = ?
        """;

        try (
            Connection connection = Db.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
        ) {
            statement.setInt(1, employeeId);
            return statement.executeUpdate() != 0;
        }
    }

    public Employee findEmployeeById(int employeeId) throws SQLException {
        String sql = """
            SELECT employee_id, name, email, phone_number, position, hire_date
            FROM Employee
            WHERE employee_id = ?
        """;

        try (
            Connection connection = Db.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
        ) {
            statement.setInt(1, employeeId);

            ResultSet result = statement.executeQuery();

            if (result.next()) {
                return new Employee(
                    result.getInt("employee_id"),
                    result.getString("name"),
                    result.getString("email"),
                    result.getString("phone_number"),
                    result.getString("position"),
                    result.getDate("hire_date").toLocalDate()
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Only employees in LOAN OFFICER or MANAGER positions may grant loans.
    public boolean canApproveLoans(int employeeId) throws SQLException {
        String sql = """
            SELECT employee_id
            FROM Employee
            WHERE employee_id = ?
            AND position IN ('LOAN_OFFICER', 'MANAGER')
            """;

        try (
            Connection connection = Db.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
        ) {
            statement.setInt(1, employeeId);

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }
}

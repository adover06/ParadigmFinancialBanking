package com.pfb.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.pfb.db.Db;
import com.pfb.model.Employee;

public class EmployeeDAO {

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

package com.pfb.dao;

import com.pfb.model.Employee;
import com.pfb.db.Db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class EmployeeDAO {

    public Employee findEmployeeById(int employeeId) {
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
}

package com.example.gestionstock.dao;

import com.example.gestionstock.model.Employee;
import com.example.gestionstock.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {

    public List<Employee> findAll() {
        List<Employee> list = new ArrayList<>();
        String sql = "SELECT id, name, email, position, user_id FROM employees";

        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(mapResultSetToEmployee(rs));
            }
        } catch (Exception e) {
            System.err.println("Error fetching employees: " + e.getMessage());
        }
        return list;
    }

    public boolean insert(Employee employee) {
        String sql = "INSERT INTO employees (name, email, position, user_id) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement preparedStmt = conn.prepareStatement(sql)) {

            preparedStmt.setString(1, employee.getName());
            preparedStmt.setString(2, employee.getEmail());
            preparedStmt.setString(3, employee.getPosition());

            if (employee.getUserId() > 0) {
                preparedStmt.setInt(4, employee.getUserId());
            } else {
                preparedStmt.setNull(4, Types.INTEGER);
            }

            return preparedStmt.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("Insert failed: " + e.getMessage());
            return false;
        }
    }

    public boolean update(Employee employee) {
        String sql = "UPDATE employees SET name = ?, email = ?, position = ?, user_id = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement preparedStmt = conn.prepareStatement(sql)) {

            preparedStmt.setString(1, employee.getName());
            preparedStmt.setString(2, employee.getEmail());
            preparedStmt.setString(3, employee.getPosition());

            if (employee.getUserId() > 0) {
                preparedStmt.setInt(4, employee.getUserId());
            } else {
                preparedStmt.setNull(4, Types.INTEGER);
            }

            preparedStmt.setInt(5, employee.getId());
            return preparedStmt.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("Update failed: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM employees WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement preparedStmt = conn.prepareStatement(sql)) {

            preparedStmt.setInt(1, id);
            return preparedStmt.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("Delete failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Helper to map result set to employee object.
     * Fixes "Duplicated code fragment" warning.
     */
    private Employee mapResultSetToEmployee(ResultSet rs) throws SQLException {
        Employee e = new Employee();
        e.setId(rs.getInt("id"));
        e.setName(rs.getString("name"));
        e.setEmail(rs.getString("email"));
        e.setPosition(rs.getString("position"));
        e.setUserId(rs.getInt("user_id"));
        return e;
    }
}
package com.example.gestionstock.services;

import com.example.gestionstock.dao.EmployeeDAO;
import com.example.gestionstock.model.Employee;

import java.util.List;
import java.util.regex.Pattern;

public class EmployeeService {

    private final EmployeeDAO employeeDAO;
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public EmployeeService() {
        this.employeeDAO = new EmployeeDAO();
    }

    /**
     * Get all employees
     * @return List of all employees
     */
    public List<Employee> getAllEmployees() {
        return employeeDAO.findAll();
    }

    /**
     * Add a new employee with validation
     * @param employee the employee to add
     * @return true if added successfully, false otherwise
     */
    public boolean addEmployee(Employee employee) {
        if (!validateEmployee(employee)) {
            return false;
        }
        return employeeDAO.insert(employee);
    }

    /**
     * Update an existing employee with validation
     * @param employee the employee to update
     * @return true if updated successfully, false otherwise
     */
    public boolean updateEmployee(Employee employee) {
        if (employee.getId() <= 0) {
            System.err.println("Invalid employee ID for update");
            return false;
        }
        if (!validateEmployee(employee)) {
            return false;
        }
        return employeeDAO.update(employee);
    }

    /**
     * Delete an employee by ID
     * @param id the employee ID
     * @return true if deleted successfully, false otherwise
     */
    public boolean deleteEmployee(int id) {
        if (id <= 0) {
            System.err.println("Invalid employee ID for deletion");
            return false;
        }
        return employeeDAO.delete(id);
    }

    /**
     * Search employees by name
     * @param searchTerm the search term
     * @return List of employees matching the search term
     */
    public List<Employee> searchEmployeesByName(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return getAllEmployees();
        }

        List<Employee> allEmployees = getAllEmployees();
        String lowerSearch = searchTerm.toLowerCase().trim();

        return allEmployees.stream()
                .filter(e -> e.getName().toLowerCase().contains(lowerSearch))
                .toList();
    }

    /**
     * Find employees by position
     * @param position the position to filter by
     * @return List of employees with the specified position
     */
    public List<Employee> findEmployeesByPosition(String position) {
        if (position == null || position.trim().isEmpty()) {
            return getAllEmployees();
        }

        List<Employee> allEmployees = getAllEmployees();
        return allEmployees.stream()
                .filter(e -> position.equalsIgnoreCase(e.getPosition()))
                .toList();
    }

    /**
     * Validate employee data
     * @param employee the employee to validate
     * @return true if valid, false otherwise
     */
    private boolean validateEmployee(Employee employee) {
        if (employee == null) {
            System.err.println("Employee cannot be null");
            return false;
        }

        if (employee.getName() == null || employee.getName().trim().isEmpty()) {
            System.err.println("Employee name is required");
            return false;
        }

        if (employee.getName().trim().length() < 2) {
            System.err.println("Employee name must be at least 2 characters");
            return false;
        }

        if (employee.getEmail() == null || employee.getEmail().trim().isEmpty()) {
            System.err.println("Employee email is required");
            return false;
        }

        if (!isValidEmail(employee.getEmail())) {
            System.err.println("Invalid email format");
            return false;
        }

        if (employee.getPosition() == null || employee.getPosition().trim().isEmpty()) {
            System.err.println("Employee position is required");
            return false;
        }

        return true;
    }

    /**
     * Validate email format
     * @param email the email to validate
     * @return true if valid email format
     */
    private boolean isValidEmail(String email) {
        return EMAIL_PATTERN.matcher(email).matches();
    }

    /**
     * Check if an employee has an associated user account
     * @param employee the employee to check
     * @return true if employee has a user account
     */
    public boolean hasUserAccount(Employee employee) {
        return employee != null && employee.getUserId() > 0;
    }
}
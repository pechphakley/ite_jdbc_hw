package repository;

import config.DbConnection;
import model.Employee;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EmployeeRepository {

    public List<Employee> findAll() {
        List<Employee> emps = new ArrayList<>();

        String sql = "select * from employees";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement preparedStatement = conn.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                Employee singleRecord = new Employee();
                singleRecord.setId(resultSet.getLong("id"));
                singleRecord.setFirstName(resultSet.getString("first_name"));
                singleRecord.setLastName(resultSet.getString("last_name"));
                singleRecord.setSalary(resultSet.getDouble("salary"));
                singleRecord.setHireDate(
                        resultSet.getDate("hire_date").toLocalDate()
                );

                emps.add(singleRecord);
            }

            return emps;

        } catch (SQLException e) {
            System.out.println("Error find all: " + e.getMessage());
        }

        return null;
    }

    public Employee save(Employee employee) {
        String sql = """
                insert into employees (first_name, last_name, salary, hire_date)
                values (?, ?, ?, ?) returning *;
                """;
        Employee singleRecord = new Employee();

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pts = conn.prepareStatement(sql)) {
            pts.setString(1, employee.getFirstName());
            pts.setString(2, employee.getLastName());
            pts.setDouble(3, employee.getSalary());
            pts.setDate(4, Date.valueOf(employee.getHireDate()));

            try (ResultSet rs = pts.executeQuery()) {
                if (rs.next()) {
                    singleRecord.setId(rs.getLong("id"));
                    singleRecord.setFirstName(rs.getString("first_name"));
                    singleRecord.setLastName(rs.getString("last_name"));
                    singleRecord.setSalary(rs.getDouble("salary"));
                    singleRecord.setHireDate(
                            rs.getDate("hire_date").toLocalDate()
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Error insert data: " + e.getMessage());
        }

        return singleRecord;
    }

    // New method: Update employee by ID
    public Optional<Employee> updateById(Long id, Employee employee) {
        String sql = """
                UPDATE employees 
                SET first_name = ?, 
                    last_name = ?, 
                    salary = ?, 
                    hire_date = ?,
                    updated_at = CURRENT_TIMESTAMP
                WHERE id = ? 
                RETURNING *;
                """;

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pts = conn.prepareStatement(sql)) {

            pts.setString(1, employee.getFirstName());
            pts.setString(2, employee.getLastName());
            pts.setDouble(3, employee.getSalary());
            pts.setDate(4, Date.valueOf(employee.getHireDate()));
            pts.setLong(5, id);

            try (ResultSet rs = pts.executeQuery()) {
                if (rs.next()) {
                    Employee updatedEmployee = new Employee();
                    updatedEmployee.setId(rs.getLong("id"));
                    updatedEmployee.setFirstName(rs.getString("first_name"));
                    updatedEmployee.setLastName(rs.getString("last_name"));
                    updatedEmployee.setSalary(rs.getDouble("salary"));
                    updatedEmployee.setHireDate(rs.getDate("hire_date").toLocalDate());
                    return Optional.of(updatedEmployee);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error updating employee: " + e.getMessage());
        }

        return Optional.empty();
    }

    // New method: Delete employee by ID
    public boolean deleteById(Long id) {
        String sql = "DELETE FROM employees WHERE id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pts = conn.prepareStatement(sql)) {

            pts.setLong(1, id);
            int affectedRows = pts.executeUpdate();

            return affectedRows > 0;

        } catch (SQLException e) {
            System.out.println("Error deleting employee: " + e.getMessage());
        }

        return false;
    }

    // Optional: Helper method to check if employee exists
    public boolean existsById(Long id) {
        String sql = "SELECT COUNT(*) FROM employees WHERE id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pts = conn.prepareStatement(sql)) {

            pts.setLong(1, id);

            try (ResultSet rs = pts.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            System.out.println("Error checking employee existence: " + e.getMessage());
        }

        return false;
    }
}
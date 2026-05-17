package service;

import dto.EmployeeCreateRequest;
import dto.EmployeeResponse;
import exceptions.EmployeeException;

import java.util.List;

public interface EmployeeService {

    // CRUD
    EmployeeResponse createEmployee(EmployeeCreateRequest request) throws EmployeeException;
    List<EmployeeResponse> getAllEmployees() throws EmployeeException;
    EmployeeResponse getEmployeeById(Long id) throws EmployeeException;

    // New methods
    EmployeeResponse updateEmployeeById(Long id, EmployeeCreateRequest request) throws EmployeeException;
    void deleteEmployeeById(Long id) throws EmployeeException;
}
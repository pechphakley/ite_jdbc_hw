package service.impl;

import dto.EmployeeCreateRequest;
import dto.EmployeeResponse;
import exceptions.EmployeeException;
import mapper.EmployeeMapper;
import model.Employee;
import repository.EmployeeRepository;
import service.EmployeeService;

import java.util.List;

public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository repository;
    private final EmployeeMapper mapper;

    public EmployeeServiceImpl(EmployeeRepository repository, EmployeeMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public EmployeeResponse createEmployee(EmployeeCreateRequest request) throws EmployeeException {
        Employee employee = mapper.fromEmployeeCreateRequest(request);
        Employee emp = repository.save(employee);

        if (emp.getId() == null) {
            throw new EmployeeException("Failed to create employee");
        }

        return mapper.toEmployeeResponse(emp);
    }

    @Override
    public List<EmployeeResponse> getAllEmployees() throws EmployeeException {
        List<Employee> employees = repository.findAll();

        if (employees == null || employees.isEmpty()) {
            throw new EmployeeException("No data yet.");
        }

        return employees.stream()
                .map(mapper::toEmployeeResponse)
                .toList();
    }

    @Override
    public EmployeeResponse getEmployeeById(Long id) throws EmployeeException {
        return repository.findAll().stream()
                .filter(emp -> emp.getId().equals(id))
                .map(mapper::toEmployeeResponse)
                .findFirst()
                .orElseThrow(
                        () -> new EmployeeException("Employee Not Found with ID: " + id)
                );
    }

    // New method: Update employee by ID
    @Override
    public EmployeeResponse updateEmployeeById(Long id, EmployeeCreateRequest request) throws EmployeeException {
        // Check if employee exists
        if (!repository.existsById(id)) {
            throw new EmployeeException("Employee not found with ID: " + id);
        }

        // Convert request to Employee object
        Employee employee = mapper.fromEmployeeCreateRequest(request);

        // Perform update
        Employee updatedEmployee = repository.updateById(id, employee)
                .orElseThrow(() -> new EmployeeException("Failed to update employee with ID: " + id));

        return mapper.toEmployeeResponse(updatedEmployee);
    }

    // New method: Delete employee by ID
    @Override
    public void deleteEmployeeById(Long id) throws EmployeeException {
        // Check if employee exists
        if (!repository.existsById(id)) {
            throw new EmployeeException("Employee not found with ID: " + id);
        }

        // Perform delete
        boolean deleted = repository.deleteById(id);

        if (!deleted) {
            throw new EmployeeException("Failed to delete employee with ID: " + id);
        }
    }
}
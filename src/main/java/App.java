package config; // or your main package

import dto.EmployeeCreateRequest;
import dto.EmployeeResponse;
import exceptions.EmployeeException;
import mapper.EmployeeMapper;
import repository.EmployeeRepository;
import service.EmployeeService;
import service.impl.EmployeeServiceImpl;
import view.EmployeeView;

import java.util.List;

public class App {
    public static void main(String[] args) {
        // Initialize dependencies
        EmployeeRepository repository = new EmployeeRepository();
        EmployeeMapper mapper = new EmployeeMapper(); // You'll need to create this mapper
        EmployeeService employeeService = new EmployeeServiceImpl(repository, mapper);
        EmployeeView view = new EmployeeView();

        boolean running = true;

        while (running) {
            try {
                int option = view.showMenuAndGetOption();

                switch (option) {
                    case 1:
                        // Create Employee
                        EmployeeCreateRequest createRequest = view.createEmployee();
                        EmployeeResponse createdEmployee = employeeService.createEmployee(createRequest);
                        view.displayEmployeeResponse(createdEmployee, "Employee Created Successfully");
                        break;

                    case 2:
                        // Update Employee
                        Long updateId = view.inputId();
                        EmployeeCreateRequest updateRequest = view.updateEmployee();
                        EmployeeResponse updatedEmployee = employeeService.updateEmployeeById(updateId, updateRequest);
                        view.displayEmployeeResponse(updatedEmployee, "Employee Updated Successfully");
                        view.showUpdateSuccess(updateId);
                        break;

                    case 3:
                        // Get All Employees
                        List<EmployeeResponse> employees = employeeService.getAllEmployees();
                        view.displayTableEmployee(employees);
                        break;

                    case 4:
                        // Get Employee By ID
                        Long getId = view.inputId();
                        EmployeeResponse employee = employeeService.getEmployeeById(getId);
                        view.displayEmployeeResponse(employee, "Employee Found");
                        break;

                    case 5:
                        // Delete Employee
                        Long deleteId = view.inputIdForDelete();
                        employeeService.deleteEmployeeById(deleteId);
                        view.showDeleteSuccess(deleteId);
                        break;

                    case 0:
                        // Exit
                        System.out.println("Goodbye!");
                        running = false;
                        break;

                    default:
                        System.out.println("Invalid option. Please choose 0-5");
                }
            } catch (EmployeeException e) {
                view.showErrorMessage(e.getMessage());
            } catch (NumberFormatException e) {
                view.showErrorMessage("Please enter a valid number");
            } catch (Exception e) {
                view.showErrorMessage("An unexpected error occurred: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
}
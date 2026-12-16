package com.corporate.service;

import com.corporate.exception.InvalidDomainDataException;
import com.corporate.exception.ResourceNotFoundException;
import com.corporate.model.Department;
import com.corporate.model.Employee;
import com.corporate.repository.DepartmentRepository;
import com.corporate.repository.EmployeeRepository;
import com.corporate.service.PortalDtos.DepartmentResponse;
import com.corporate.service.PortalDtos.EmployeeRequest;
import com.corporate.service.PortalDtos.EmployeeResponse;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Demonstrates: Service layer managing Department-Employee composition. */
@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    public DepartmentService(DepartmentRepository departmentRepository, EmployeeRepository employeeRepository) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> listAll() {
        return this.departmentRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public DepartmentResponse getById(Long id) {
        return toResponse(findDepartmentOrThrow(id));
    }

    @Transactional
    public EmployeeResponse addEmployee(Long departmentId, EmployeeRequest request) {
        if (this.employeeRepository.findByEmployeeCodeIgnoreCase(request.employeeCode().trim()).isPresent()) {
            throw new InvalidDomainDataException("Employee code already exists: " + request.employeeCode());
        }
        Department department = findDepartmentOrThrow(departmentId);
        Employee employee = new Employee(
                request.employeeCode(), request.fullName(), request.jobTitle(), request.email());
        department.addEmployee(employee);
        this.departmentRepository.save(department);
        return toEmployeeResponse(employee);
    }

    private Department findDepartmentOrThrow(Long id) {
        return this.departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + id));
    }

    private DepartmentResponse toResponse(Department department) {
        List<EmployeeResponse> employees = department.getEmployees().stream()
                .map(this::toEmployeeResponse)
                .toList();
        return new DepartmentResponse(
                department.getId(),
                department.getCode(),
                department.getName(),
                department.getLocation(),
                employees);
    }

    private EmployeeResponse toEmployeeResponse(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getEmployeeCode(),
                employee.getFullName(),
                employee.getJobTitle(),
                employee.getEmail());
    }
}

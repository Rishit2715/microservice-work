package com.tss.employee_service.service;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import com.tss.employee_service.dto.DepartmentDto;
import com.tss.employee_service.dto.EmployeeApiResponseDto;
import com.tss.employee_service.dto.EmployeeRequestDto;
import com.tss.employee_service.dto.EmployeeResponseDto;
import com.tss.employee_service.dto.UpdateEmployeeDepartmentDto;
import com.tss.employee_service.entity.Employee;
import com.tss.employee_service.repository.EmployeeRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmployeeService {

	@Autowired
	private EmployeeRepository employeeRepository;
	
//	@Autowired
//	private RestTemplate restTemplate;
	
	@Autowired
	private WebClient webClient;
	
	@Autowired
	private ModelMapper modelMapper;
	private final DepartmentApiClient deptApiClient;
	
	private static final String DEPARTMENT_SERVICE_URL = "http://localhost:8081/api/deptservice/departments/";

	public List<EmployeeResponseDto> getAllEmployees() {
		return employeeRepository.findAll().stream()
				.map(this::convertToResponseDto)
				.collect(Collectors.toList());
	}

	public EmployeeResponseDto getEmployeeById(Long id) {
		Employee employee = employeeRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));
		return convertToResponseDto(employee);
	}
	
	public EmployeeApiResponseDto getEmployeeWithDepartment(Long id) {
		Employee employee = employeeRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));
		
		EmployeeResponseDto employeeResponseDto = modelMapper.map(employee, EmployeeResponseDto.class);
		
//		DepartmentDto departmentDto = null;
//		if (employee.getDepartmentId() != null) {
//			try {
//			departmentDto = restTemplate.getForObject(
//						DEPARTMENT_SERVICE_URL + employee.getDepartmentId(), 
//						DepartmentDto.class
//				);
//				
//				departmentDto = webClient
//						.get()
//						.uri("http://localhost:8081/api/deptservice/departments/"+employee.getDepartmentId())
//						.retrieve().bodyToMono(DepartmentDto.class)
//						.block();
//			} catch (Exception e) {
//				System.err.println("Error fetching department: " + e.getMessage());
//			}
//		}
		
		DepartmentDto departmentDto = deptApiClient.getDepartment(employee.getDepartmentId());
//		
		EmployeeApiResponseDto apiResponse = new EmployeeApiResponseDto();
		apiResponse.setEmployee(employeeResponseDto);
		apiResponse.setDepartment(departmentDto);
		
		return apiResponse;
	}

	public EmployeeResponseDto createEmployee(EmployeeRequestDto requestDto) {
		Employee employee = convertRequestToEntity(requestDto);
		Employee savedEmployee = employeeRepository.save(employee);
		return convertToResponseDto(savedEmployee);
	}


	private EmployeeResponseDto convertToResponseDto(Employee employee) {
		return new EmployeeResponseDto(
				employee.getEmployeeId(),
				employee.getName(),
				employee.getSalary(),
				employee.getDepartmentId()
		);
	}

	private Employee convertRequestToEntity(EmployeeRequestDto requestDto) {
		return new Employee(
				null, 
				requestDto.getName(),
				requestDto.getSalary(),
				requestDto.getDepartmentId()
		);
	}

	public EmployeeApiResponseDto updateEmployeeDepartment(Long employeeId, UpdateEmployeeDepartmentDto updateDto) {
		Employee employee = employeeRepository.findById(employeeId)
				.orElseThrow(() -> new RuntimeException("Employee not found with id: " + employeeId));
		
		employee.setDepartmentId(updateDto.getDepartmentId());
		Employee updatedEmployee = employeeRepository.save(employee);
		
		EmployeeResponseDto employeeResponseDto = convertToResponseDto(updatedEmployee);
		
		// Fetch department details
		DepartmentDto departmentDto = null;
		if (updatedEmployee.getDepartmentId() != null) {
			try {
				departmentDto = webClient
						.get()
						.uri("http://localhost:8081/api/deptservice/departments/" + updatedEmployee.getDepartmentId())
						.retrieve()
						.bodyToMono(DepartmentDto.class)
						.block();
			} catch (Exception e) {
				System.err.println("Error fetching department: " + e.getMessage());
			}
		}
		
		EmployeeApiResponseDto apiResponse = new EmployeeApiResponseDto();
		apiResponse.setEmployee(employeeResponseDto);
		apiResponse.setDepartment(departmentDto);
		
		return apiResponse;
	}
}

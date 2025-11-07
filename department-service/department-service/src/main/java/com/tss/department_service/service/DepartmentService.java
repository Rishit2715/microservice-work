package com.tss.department_service.service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.tss.department_service.dto.DepartmentRequestDto;
import com.tss.department_service.dto.DepartmentResponseDto;
import com.tss.department_service.dto.DepartmentWiseEmployeeDTO;
import com.tss.department_service.dto.EmployeeApiResponseDto;
import com.tss.department_service.dto.EmployeeDto;
import com.tss.department_service.dto.UpdateEmployeeDepartmentDto;
import com.tss.department_service.entity.Department;
import com.tss.department_service.repository.DepartmentRepository;

@Service
public class DepartmentService {

	@Autowired
	private DepartmentRepository departmentRepository;

	@Autowired
	private WebClient webClient;

	public List<DepartmentResponseDto> getAllDepartments() {
		return departmentRepository.findAll().stream()
				.map(this::convertToResponseDto)
				.collect(Collectors.toList());
	}

	public DepartmentResponseDto getDepartmentById(Long id) {
		Department department = departmentRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Department not found with id: " + id));
		return convertToResponseDto(department);
	}

	public DepartmentResponseDto createDepartment(DepartmentRequestDto requestDto) {
		Department department = convertRequestToEntity(requestDto);
		Department savedDepartment = departmentRepository.save(department);
		return convertToResponseDto(savedDepartment);
	}



	private DepartmentResponseDto convertToResponseDto(Department department) {
		return new DepartmentResponseDto(
				department.getDepartmentId(),
				department.getDepartmentName()
		);
	}

	private Department convertRequestToEntity(DepartmentRequestDto requestDto) {
		return new Department(
				null, 
				requestDto.getDepartmentName()
		);
	}

	public DepartmentWiseEmployeeDTO getEmployeesByDepartment(Long departmentId) {
		Department department = departmentRepository.findById(departmentId)
				.orElseThrow(() -> new RuntimeException("Department not found with id: " + departmentId));

		EmployeeDto[] allEmployees = webClient.get()
				.uri("/api/empservice/employees")
				.retrieve()
				.bodyToMono(EmployeeDto[].class)
				.block();

		List<EmployeeDto> departmentEmployees = Arrays.stream(allEmployees)
				.filter(emp -> emp.getDepartmentId() != null && emp.getDepartmentId().equals(departmentId))
				.collect(Collectors.toList());

		return new DepartmentWiseEmployeeDTO(
				department.getDepartmentId(),
				department.getDepartmentName(),
				departmentEmployees
		);
	}

	public EmployeeApiResponseDto updateEmployeeDepartment(Long employeeId, UpdateEmployeeDepartmentDto updateDto) {
		Department department = departmentRepository.findById(updateDto.getDepartmentId())
				.orElseThrow(() -> new RuntimeException("Department not found with id: " + updateDto.getDepartmentId()));

		EmployeeApiResponseDto updatedEmployee = webClient.put()
				.uri("/api/empservice/employees/" + employeeId + "/department")
				.bodyValue(updateDto)
				.retrieve()
				.bodyToMono(EmployeeApiResponseDto.class)
				.block();

		return updatedEmployee;
	}
}

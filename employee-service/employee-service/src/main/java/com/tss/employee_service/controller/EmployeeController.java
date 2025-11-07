package com.tss.employee_service.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tss.employee_service.dto.EmployeeApiResponseDto;
import com.tss.employee_service.dto.EmployeeRequestDto;
import com.tss.employee_service.dto.EmployeeResponseDto;
import com.tss.employee_service.dto.UpdateEmployeeDepartmentDto;
import com.tss.employee_service.service.EmployeeService;

@RestController
@RequestMapping("api/empservice")
public class EmployeeController {

	@Autowired
	private EmployeeService employeeService;

	@GetMapping("/employees")
	public ResponseEntity<List<EmployeeResponseDto>> getAllEmployees() {
		List<EmployeeResponseDto> employees = employeeService.getAllEmployees();
		return new ResponseEntity<>(employees, HttpStatus.OK);
	}

	@GetMapping("/employees/{emp_id}")
	public ResponseEntity<EmployeeApiResponseDto> getEmployeeById(@PathVariable("emp_id") Long empId) {
		EmployeeApiResponseDto employeeWithDepartment = employeeService.getEmployeeWithDepartment(empId);
		return new ResponseEntity<>(employeeWithDepartment, HttpStatus.OK);
	}

	@PostMapping("/employees")
	public ResponseEntity<EmployeeResponseDto> createEmployee(@RequestBody EmployeeRequestDto requestDto) {
		EmployeeResponseDto createdEmployee = employeeService.createEmployee(requestDto);
		return new ResponseEntity<>(createdEmployee, HttpStatus.CREATED);
	}

	@PutMapping("/employees/{emp_id}/department")
	public ResponseEntity<EmployeeApiResponseDto> updateEmployeeDepartment(
			@PathVariable("emp_id") Long empId,
			@RequestBody UpdateEmployeeDepartmentDto updateDto) {
		EmployeeApiResponseDto updatedEmployee = employeeService.updateEmployeeDepartment(empId, updateDto);
		return new ResponseEntity<>(updatedEmployee, HttpStatus.OK);
	}
}

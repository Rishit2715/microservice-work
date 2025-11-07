package com.tss.department_service.controller;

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

import com.tss.department_service.dto.DepartmentRequestDto;
import com.tss.department_service.dto.DepartmentResponseDto;
import com.tss.department_service.dto.DepartmentWiseEmployeeDTO;
import com.tss.department_service.dto.EmployeeApiResponseDto;
import com.tss.department_service.dto.UpdateEmployeeDepartmentDto;
import com.tss.department_service.service.DepartmentService;

@RestController
@RequestMapping("api/deptservice")
public class DepartmentController {

	@Autowired
	private DepartmentService departmentService;

	@GetMapping("/departments")
	public ResponseEntity<List<DepartmentResponseDto>> getAllDepartments() {
		List<DepartmentResponseDto> departments = departmentService.getAllDepartments();
		return new ResponseEntity<>(departments, HttpStatus.OK);
	}

	@GetMapping("/departments/{dept_id}")
	public ResponseEntity<DepartmentResponseDto> getDepartmentById(@PathVariable("dept_id") Long deptId) {
		DepartmentResponseDto department = departmentService.getDepartmentById(deptId);
		return new ResponseEntity<>(department, HttpStatus.OK);
	}

	@PostMapping("/departments")
	public ResponseEntity<DepartmentResponseDto> createDepartment(@RequestBody DepartmentRequestDto requestDto) {
		DepartmentResponseDto createdDepartment = departmentService.createDepartment(requestDto);
		return new ResponseEntity<>(createdDepartment, HttpStatus.CREATED);
	}

	@GetMapping("/departments/{dept_id}/employees")
	public ResponseEntity<DepartmentWiseEmployeeDTO> getEmployeesByDepartment(@PathVariable("dept_id") Long deptId) {
		DepartmentWiseEmployeeDTO departmentWithEmployees = departmentService.getEmployeesByDepartment(deptId);
		return new ResponseEntity<>(departmentWithEmployees, HttpStatus.OK);
	}

	@PutMapping("/employees/{emp_id}/department")
	public ResponseEntity<EmployeeApiResponseDto> updateEmployeeDepartment(
			@PathVariable("emp_id") Long empId,
			@RequestBody UpdateEmployeeDepartmentDto updateDto) {
		EmployeeApiResponseDto updatedEmployee = departmentService.updateEmployeeDepartment(empId, updateDto);
		return new ResponseEntity<>(updatedEmployee, HttpStatus.OK);
	}
}

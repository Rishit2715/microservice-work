package com.tss.employee_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class EmployeeApiResponseDto {

	private EmployeeResponseDto employee;
	private DepartmentDto department;	

}

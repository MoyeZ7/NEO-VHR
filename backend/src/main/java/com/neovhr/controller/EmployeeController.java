package com.neovhr.controller;

import com.neovhr.common.ApiResponse;
import com.neovhr.common.PageResult;
import com.neovhr.domain.Employee;
import com.neovhr.dto.EmployeeDtos.EmployeeQuery;
import com.neovhr.dto.EmployeeDtos.EmployeeView;
import com.neovhr.service.EmployeeService;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/hr/employees")
public class EmployeeController {
  private final EmployeeService employeeService;

  public EmployeeController(EmployeeService employeeService) {
    this.employeeService = employeeService;
  }

  @GetMapping
  @PreAuthorize("@ss.hasPermi('hr:employee:list')")
  public ApiResponse<PageResult<EmployeeView>> page(
      @RequestParam(required = false) String keyword,
      @RequestParam(required = false) Long deptId,
      @RequestParam(required = false) Long positionId,
      @RequestParam(required = false) String employmentStatus,
      @RequestParam(required = false, defaultValue = "1") Integer page,
      @RequestParam(required = false, defaultValue = "10") Integer size) {
    return ApiResponse.ok(employeeService.page(new EmployeeQuery(keyword, deptId, positionId, employmentStatus, page, size)));
  }

  @PostMapping
  @PreAuthorize("@ss.hasPermi('hr:employee:add')")
  public ApiResponse<Employee> create(@RequestBody Employee employee) {
    employee.setEmployeeId(null);
    return ApiResponse.ok(employeeService.save(employee));
  }

  @PutMapping("/{employeeId}")
  @PreAuthorize("@ss.hasPermi('hr:employee:edit')")
  public ApiResponse<Employee> update(@PathVariable Long employeeId, @RequestBody Employee employee) {
    employee.setEmployeeId(employeeId);
    return ApiResponse.ok(employeeService.save(employee));
  }

  @DeleteMapping("/{employeeId}")
  @PreAuthorize("@ss.hasPermi('hr:employee:remove')")
  public ApiResponse<Void> delete(@PathVariable Long employeeId) {
    employeeService.delete(employeeId);
    return ApiResponse.ok();
  }

  @PostMapping("/import")
  @PreAuthorize("@ss.hasPermi('hr:employee:import')")
  public ApiResponse<Integer> importEmployees(@RequestParam("file") MultipartFile file) throws IOException {
    return ApiResponse.ok(employeeService.importEmployees(file));
  }

  @GetMapping("/export")
  @PreAuthorize("@ss.hasPermi('hr:employee:export')")
  public void exportEmployees(
      @RequestParam(required = false) String keyword,
      @RequestParam(required = false) Long deptId,
      @RequestParam(required = false) Long positionId,
      @RequestParam(required = false) String employmentStatus,
      HttpServletResponse response) throws IOException {
    employeeService.exportEmployees(new EmployeeQuery(keyword, deptId, positionId, employmentStatus, 1, 5000), response);
  }
}

package com.neovhr.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class EmployeeDtos {
  private EmployeeDtos() {}

  public record EmployeeQuery(
      String keyword,
      Long deptId,
      Long positionId,
      String employmentStatus,
      Integer page,
      Integer size
  ) {}

  public record EmployeeView(
      Long employeeId,
      String employeeNo,
      String name,
      String gender,
      String phone,
      String email,
      LocalDate hireDate,
      String employmentStatus,
      BigDecimal baseSalary,
      Long deptId,
      String deptName,
      Long positionId,
      String positionName
  ) {}
}

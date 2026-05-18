package com.neovhr.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import java.time.LocalDate;
import lombok.Data;

@Data
public class EmployeeExcelRow {
  @ExcelProperty("工号")
  private String employeeNo;
  @ExcelProperty("姓名")
  private String name;
  @ExcelProperty("性别")
  private String gender;
  @ExcelProperty("手机号")
  private String phone;
  @ExcelProperty("邮箱")
  private String email;
  @ExcelProperty("入职日期")
  private LocalDate hireDate;
  @ExcelProperty("状态")
  private String employmentStatus;
  @ExcelProperty("部门ID")
  private Long deptId;
  @ExcelProperty("职位ID")
  private Long positionId;
}

package com.neovhr.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("hr_employee")
public class Employee extends BaseEntity {
  @TableId
  private Long employeeId;
  private Long userId;
  private Long deptId;
  private Long positionId;
  private String employeeNo;
  private String name;
  private String gender;
  private String phone;
  private String email;
  private LocalDate hireDate;
  private String employmentStatus;
  private BigDecimal baseSalary;
}

package com.neovhr.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("salary_record")
public class SalaryRecord extends BaseEntity {
  @TableId
  private Long recordId;
  private Long employeeId;
  private Integer periodYear;
  private Integer periodMonth;
  private BigDecimal baseSalary;
  private BigDecimal allowance;
  private BigDecimal bonus;
  private BigDecimal deduction;
  private BigDecimal socialSecurity;
  private BigDecimal tax;
  private BigDecimal netSalary;
  private Integer status;
}

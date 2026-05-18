package com.neovhr.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("salary_emp_suit")
public class SalaryEmpSuit {
  @TableId
  private Long employeeId;
  private Long suitId;
  private LocalDateTime createTime;
  private LocalDateTime updateTime;
}

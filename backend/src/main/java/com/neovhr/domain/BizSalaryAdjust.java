package com.neovhr.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_salary_adjust")
public class BizSalaryAdjust extends BaseEntity {
  @TableId
  private Long adjustId;
  private Long employeeId;
  private BigDecimal oldSalary;
  private BigDecimal newSalary;
  private String reason;
  private String approvalStatus;
}

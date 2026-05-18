package com.neovhr.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("salary_suit")
public class SalarySuit extends BaseEntity {
  @TableId
  private Long suitId;
  private String suitName;
  private BigDecimal transportAllowance;
  private BigDecimal foodAllowance;
  private BigDecimal medicalBase;
  private BigDecimal medicalRatio;
  private BigDecimal pensionBase;
  private BigDecimal pensionRatio;
}

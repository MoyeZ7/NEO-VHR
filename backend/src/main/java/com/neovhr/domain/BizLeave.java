package com.neovhr.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_leave")
public class BizLeave extends BaseEntity {
  @TableId
  private Long leaveId;
  private Long userId;
  private LocalDate startDate;
  private LocalDate endDate;
  private String reason;
  private String approvalStatus;
  private String processInstanceId;
}

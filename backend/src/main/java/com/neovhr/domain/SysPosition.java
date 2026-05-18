package com.neovhr.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_position")
public class SysPosition extends BaseEntity {
  @TableId
  private Long positionId;
  private String positionCode;
  private String positionName;
  private Integer sort;
  private Integer status;
}

package com.neovhr.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dept")
public class SysDept extends BaseEntity {
  @TableId
  private Long deptId;
  private Long parentId;
  private String ancestors;
  private String deptName;
  private Integer sort;
  private String leader;
  private Integer status;
}

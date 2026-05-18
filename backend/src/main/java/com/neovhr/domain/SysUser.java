package com.neovhr.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUser extends BaseEntity {
  @TableId
  private Long userId;
  private Long deptId;
  private String username;
  private String password;
  private String nickname;
  private String email;
  private String phone;
  private Integer status;
}

package com.neovhr.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_menu")
public class SysMenu extends BaseEntity {
  @TableId
  private Long menuId;
  private Long parentId;
  private String menuName;
  private String menuType;
  private String path;
  private String component;
  private String icon;
  private String perms;
  private Integer sort;
  private Integer visible;
}

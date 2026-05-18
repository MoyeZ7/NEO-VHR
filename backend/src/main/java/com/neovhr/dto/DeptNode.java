package com.neovhr.dto;

import java.util.ArrayList;
import java.util.List;

public record DeptNode(Long deptId, Long parentId, String ancestors, String deptName, Integer sort, String leader, Integer status,
                       List<DeptNode> children) {
  public DeptNode withChildren(List<DeptNode> nextChildren) {
    return new DeptNode(deptId, parentId, ancestors, deptName, sort, leader, status, nextChildren);
  }

  public static DeptNode leaf(Long deptId, Long parentId, String ancestors, String deptName, Integer sort, String leader, Integer status) {
    return new DeptNode(deptId, parentId, ancestors, deptName, sort, leader, status, new ArrayList<>());
  }
}

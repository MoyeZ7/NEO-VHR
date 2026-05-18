package com.neovhr.controller;

import com.neovhr.common.ApiResponse;
import com.neovhr.domain.SysDept;
import com.neovhr.dto.DeptNode;
import com.neovhr.service.DeptService;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/system/depts")
public class DeptController {
  private final DeptService deptService;

  public DeptController(DeptService deptService) {
    this.deptService = deptService;
  }

  @GetMapping("/tree")
  @PreAuthorize("@ss.hasPermi('sys:dept:list')")
  public ApiResponse<List<DeptNode>> tree() {
    return ApiResponse.ok(deptService.tree());
  }

  @PostMapping
  @PreAuthorize("@ss.hasPermi('sys:dept:add')")
  public ApiResponse<SysDept> create(@RequestBody SysDept dept) {
    dept.setDeptId(null);
    return ApiResponse.ok(deptService.save(dept));
  }

  @PutMapping("/{deptId}")
  @PreAuthorize("@ss.hasPermi('sys:dept:edit')")
  public ApiResponse<SysDept> update(@PathVariable Long deptId, @RequestBody SysDept dept) {
    dept.setDeptId(deptId);
    return ApiResponse.ok(deptService.save(dept));
  }

  @DeleteMapping("/{deptId}")
  @PreAuthorize("@ss.hasPermi('sys:dept:remove')")
  public ApiResponse<Void> delete(@PathVariable Long deptId) {
    deptService.cascadeDelete(deptId);
    return ApiResponse.ok();
  }
}

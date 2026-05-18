package com.neovhr.controller;

import com.neovhr.common.ApiResponse;
import com.neovhr.domain.SalaryEmpSuit;
import com.neovhr.service.SalaryEmpSuitService;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/salary/emp-suits")
public class SalaryEmpSuitController {
  private final SalaryEmpSuitService empSuitService;

  public SalaryEmpSuitController(SalaryEmpSuitService empSuitService) {
    this.empSuitService = empSuitService;
  }

  @GetMapping
  @PreAuthorize("@ss.hasPermi('salary:empAccount:list')")
  public ApiResponse<List<SalaryEmpSuit>> list() {
    return ApiResponse.ok(empSuitService.list());
  }

  @PostMapping
  @PreAuthorize("@ss.hasPermi('salary:empAccount:list')")
  public ApiResponse<SalaryEmpSuit> save(@RequestBody SalaryEmpSuit empSuit) {
    return ApiResponse.ok(empSuitService.save(empSuit));
  }
}

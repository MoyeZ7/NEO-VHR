package com.neovhr.controller;

import com.neovhr.common.ApiResponse;
import com.neovhr.domain.BizSalaryAdjust;
import com.neovhr.service.SalaryAdjustService;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/hr/salary-adjust")
public class SalaryAdjustController {
  private final SalaryAdjustService adjustService;

  public SalaryAdjustController(SalaryAdjustService adjustService) {
    this.adjustService = adjustService;
  }

  @GetMapping
  @PreAuthorize("@ss.hasPermi('hr:salary:list')")
  public ApiResponse<List<BizSalaryAdjust>> list() {
    return ApiResponse.ok(adjustService.list());
  }

  @PostMapping
  @PreAuthorize("@ss.hasPermi('hr:salary:list')")
  public ApiResponse<BizSalaryAdjust> submit(@RequestBody BizSalaryAdjust adjust) {
    return ApiResponse.ok(adjustService.submit(adjust));
  }

  @PostMapping("/{adjustId}/approve")
  @PreAuthorize("@ss.hasPermi('hr:salary:list')")
  public ApiResponse<Void> approve(@PathVariable Long adjustId, @RequestParam boolean approved) {
    adjustService.approve(adjustId, approved);
    return ApiResponse.ok();
  }
}

package com.neovhr.controller;

import com.neovhr.common.ApiResponse;
import com.neovhr.domain.SalaryRecord;
import com.neovhr.service.SalaryRecordService;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/salary/records")
public class SalaryRecordController {
  private final SalaryRecordService recordService;

  public SalaryRecordController(SalaryRecordService recordService) {
    this.recordService = recordService;
  }

  @GetMapping
  @PreAuthorize("@ss.hasPermi('salary:table:list') or @ss.hasPermi('salary:query:list') or @ss.hasPermi('salary:monthend:list')")
  public ApiResponse<List<SalaryRecord>> list(@RequestParam Integer year, @RequestParam Integer month) {
    return ApiResponse.ok(recordService.listByPeriod(year, month));
  }

  @PostMapping("/generate")
  @PreAuthorize("@ss.hasPermi('salary:monthend:list')")
  public ApiResponse<Void> generate(@RequestParam Integer year, @RequestParam Integer month) {
    recordService.generateMonthEnd(year, month);
    return ApiResponse.ok();
  }

  @PostMapping("/status")
  @PreAuthorize("@ss.hasPermi('salary:table:list')")
  public ApiResponse<Void> updateStatus(
      @RequestParam Integer year, 
      @RequestParam Integer month, 
      @RequestParam Integer oldStatus, 
      @RequestParam Integer newStatus) {
    recordService.updateStatus(year, month, oldStatus, newStatus);
    return ApiResponse.ok();
  }

  @PutMapping("/{recordId}")
  @PreAuthorize("@ss.hasPermi('salary:table:list')")
  public ApiResponse<SalaryRecord> updateDraft(@PathVariable Long recordId, @RequestBody SalaryRecord record) {
    return ApiResponse.ok(recordService.updateDraft(recordId, record));
  }
}

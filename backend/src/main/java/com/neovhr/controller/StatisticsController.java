package com.neovhr.controller;

import com.neovhr.common.ApiResponse;
import com.neovhr.service.StatisticsService;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {
  
  private final StatisticsService statsService;

  public StatisticsController(StatisticsService statsService) {
    this.statsService = statsService;
  }

  @GetMapping("/general")
  @PreAuthorize("@ss.hasPermi('stat:general:list')")
  public ApiResponse<Map<String, Object>> general() {
    return ApiResponse.ok(statsService.getGeneralStats());
  }

  @GetMapping("/points")
  @PreAuthorize("@ss.hasPermi('stat:points:list')")
  public ApiResponse<Map<String, Object>> points() {
    return ApiResponse.ok(statsService.getPointsStats());
  }

  @GetMapping("/hr")
  @PreAuthorize("@ss.hasPermi('stat:hr:list')")
  public ApiResponse<Map<String, Object>> hr() {
    return ApiResponse.ok(statsService.getHrStats());
  }

  @GetMapping("/records")
  @PreAuthorize("@ss.hasPermi('stat:record:list')")
  public ApiResponse<Map<String, Object>> records() {
    return ApiResponse.ok(statsService.getRecordStats());
  }
}

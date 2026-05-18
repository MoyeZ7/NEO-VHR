package com.neovhr.controller;

import com.neovhr.common.ApiResponse;
import com.neovhr.domain.SalarySuit;
import com.neovhr.service.SalarySuitService;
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
@RequestMapping("/api/salary/suits")
public class SalarySuitController {
  private final SalarySuitService suitService;

  public SalarySuitController(SalarySuitService suitService) {
    this.suitService = suitService;
  }

  @GetMapping
  @PreAuthorize("@ss.hasPermi('salary:account:list')")
  public ApiResponse<List<SalarySuit>> list() {
    return ApiResponse.ok(suitService.list());
  }

  @PostMapping
  @PreAuthorize("@ss.hasPermi('salary:account:list')")
  public ApiResponse<SalarySuit> create(@RequestBody SalarySuit suit) {
    suit.setSuitId(null);
    return ApiResponse.ok(suitService.save(suit));
  }

  @PutMapping("/{suitId}")
  @PreAuthorize("@ss.hasPermi('salary:account:list')")
  public ApiResponse<SalarySuit> update(@PathVariable Long suitId, @RequestBody SalarySuit suit) {
    suit.setSuitId(suitId);
    return ApiResponse.ok(suitService.save(suit));
  }

  @DeleteMapping("/{suitId}")
  @PreAuthorize("@ss.hasPermi('salary:account:list')")
  public ApiResponse<Void> delete(@PathVariable Long suitId) {
    suitService.delete(suitId);
    return ApiResponse.ok();
  }
}

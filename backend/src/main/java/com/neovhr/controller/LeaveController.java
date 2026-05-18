package com.neovhr.controller;

import com.neovhr.common.ApiResponse;
import com.neovhr.domain.BizLeave;
import com.neovhr.dto.LeaveDtos.LeaveRequest;
import com.neovhr.dto.LeaveDtos.LeaveTaskDto;
import com.neovhr.service.LeaveService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/workflow/leaves")
public class LeaveController {
  private final LeaveService leaveService;

  public LeaveController(LeaveService leaveService) {
    this.leaveService = leaveService;
  }

  @GetMapping("/mine")
  @PreAuthorize("@ss.hasPermi('workflow:leave:list')")
  public ApiResponse<List<BizLeave>> mine() {
    return ApiResponse.ok(leaveService.mine());
  }

  @PostMapping
  @PreAuthorize("@ss.hasPermi('workflow:leave:submit')")
  public ApiResponse<BizLeave> submit(@Valid @RequestBody LeaveRequest request) {
    return ApiResponse.ok(leaveService.submit(request));
  }

  @GetMapping("/tasks")
  @PreAuthorize("@ss.hasPermi('workflow:leave:list')")
  public ApiResponse<List<LeaveTaskDto>> tasks() {
    return ApiResponse.ok(leaveService.getTasks());
  }

  @PostMapping("/tasks/{taskId}/approve")
  @PreAuthorize("@ss.hasPermi('workflow:leave:list')")
  public ApiResponse<Void> approveTask(
      @PathVariable String taskId, 
      @RequestParam boolean approved,
      @RequestParam(required = false) String comment) {
    leaveService.approveTask(taskId, approved, comment);
    return ApiResponse.ok();
  }

  @GetMapping("/history/{processInstanceId}")
  @PreAuthorize("@ss.hasPermi('workflow:leave:list')")
  public ApiResponse<List<Map<String, Object>>> history(@PathVariable String processInstanceId) {
    return ApiResponse.ok(leaveService.getTaskComments(processInstanceId));
  }
}

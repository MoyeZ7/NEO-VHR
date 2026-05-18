package com.neovhr.dto;

import com.neovhr.domain.BizLeave;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class LeaveDtos {
  private LeaveDtos() {}

  public record LeaveRequest(@NotNull LocalDate startDate, @NotNull LocalDate endDate, @NotBlank String reason) {}
  
  public record LeaveTaskDto(String taskId, String taskName, LocalDateTime createTime, BizLeave leave) {}
}

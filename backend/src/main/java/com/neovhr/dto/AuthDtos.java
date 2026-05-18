package com.neovhr.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

public final class AuthDtos {
  private AuthDtos() {}

  public record LoginRequest(@NotBlank String username, @NotBlank String password) {}

  public record LoginResponse(String token, LoginUser user, List<MenuNode> menus) {}

  public record LoginUser(Long userId, Long deptId, String username, String nickname, List<String> roles, List<String> permissions) {}
}

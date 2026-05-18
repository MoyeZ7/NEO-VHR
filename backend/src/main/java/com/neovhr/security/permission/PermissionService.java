package com.neovhr.security.permission;

import com.neovhr.security.LoginUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component("ss")
public class PermissionService {
  public boolean hasPermi(String permission) {
    if (!StringUtils.hasText(permission)) {
      return false;
    }
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null || !(authentication.getPrincipal() instanceof LoginUserDetails user)) {
      return false;
    }
    return user.getPermissions().contains("*:*:*") || user.getPermissions().contains(permission);
  }

  public boolean hasRole(String roleKey) {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null || !(authentication.getPrincipal() instanceof LoginUserDetails user)) {
      return false;
    }
    return user.getRoles().contains("admin") || user.getRoles().contains(roleKey);
  }
}

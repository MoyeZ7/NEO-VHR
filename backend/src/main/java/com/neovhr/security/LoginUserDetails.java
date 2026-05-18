package com.neovhr.security;

import com.neovhr.domain.SysUser;
import java.util.Collection;
import java.util.List;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

@Getter
public class LoginUserDetails implements UserDetails {
  private final SysUser user;
  private final List<String> roles;
  private final List<String> permissions;
  private final Integer dataScope;

  public LoginUserDetails(SysUser user, List<String> roles, List<String> permissions, Integer dataScope) {
    this.user = user;
    this.roles = roles;
    this.permissions = permissions;
    this.dataScope = dataScope == null ? 3 : dataScope;
  }

  public Long getUserId() {
    return user.getUserId();
  }

  public Long getDeptId() {
    return user.getDeptId();
  }

  public String getNickname() {
    return user.getNickname();
  }

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    return permissions.stream().map(SimpleGrantedAuthority::new).toList();
  }

  @Override
  public String getPassword() {
    return user.getPassword();
  }

  @Override
  public String getUsername() {
    return user.getUsername();
  }

  @Override
  public boolean isAccountNonExpired() {
    return true;
  }

  @Override
  public boolean isAccountNonLocked() {
    return user.getStatus() == null || user.getStatus() == 1;
  }

  @Override
  public boolean isCredentialsNonExpired() {
    return true;
  }

  @Override
  public boolean isEnabled() {
    return user.getStatus() == null || user.getStatus() == 1;
  }
}

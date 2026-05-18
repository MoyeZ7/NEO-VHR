package com.neovhr.service;

import com.neovhr.dto.AuthDtos.LoginRequest;
import com.neovhr.dto.AuthDtos.LoginResponse;
import com.neovhr.dto.AuthDtos.LoginUser;
import com.neovhr.dto.MenuNode;
import com.neovhr.security.JwtService;
import com.neovhr.security.LoginUserDetails;
import com.neovhr.security.SecurityUtils;
import java.util.List;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
  private final AuthenticationManager authenticationManager;
  private final JwtService jwtService;
  private final MenuService menuService;

  public AuthService(AuthenticationManager authenticationManager, JwtService jwtService, MenuService menuService) {
    this.authenticationManager = authenticationManager;
    this.jwtService = jwtService;
    this.menuService = menuService;
  }

  public LoginResponse login(LoginRequest request) {
    var authentication = authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(request.username(), request.password()));
    LoginUserDetails principal = (LoginUserDetails) authentication.getPrincipal();
    return toResponse(principal, jwtService.createToken(principal));
  }

  public LoginResponse me() {
    return toResponse(SecurityUtils.currentUser(), null);
  }

  private LoginResponse toResponse(LoginUserDetails principal, String token) {
    List<MenuNode> menus = menuService.userMenuTree(principal.getUserId());
    LoginUser user = new LoginUser(principal.getUserId(), principal.getDeptId(), principal.getUsername(),
        principal.getNickname(), principal.getRoles(), principal.getPermissions());
    return new LoginResponse(token, user, menus);
  }
}

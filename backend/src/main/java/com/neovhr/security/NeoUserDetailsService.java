package com.neovhr.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.neovhr.domain.SysUser;
import com.neovhr.mapper.SysUserMapper;
import java.util.List;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class NeoUserDetailsService implements UserDetailsService {
  private final SysUserMapper userMapper;

  public NeoUserDetailsService(SysUserMapper userMapper) {
    this.userMapper = userMapper;
  }

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username));
    if (user == null) {
      throw new UsernameNotFoundException("用户不存在");
    }
    List<String> roles = userMapper.selectRoleKeysByUserId(user.getUserId());
    List<String> permissions = userMapper.selectPermsByUserId(user.getUserId());
    Integer dataScope = userMapper.selectMaxDataScopeByUserId(user.getUserId());
    return new LoginUserDetails(user, roles, permissions, dataScope);
  }
}

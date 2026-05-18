package com.neovhr.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.neovhr.domain.SysRole;
import com.neovhr.domain.SysUser;
import com.neovhr.mapper.SysRoleMapper;
import com.neovhr.mapper.SysUserMapper;
import org.flowable.idm.api.Group;
import org.flowable.idm.api.IdmIdentityService;
import org.flowable.idm.api.User;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Service;

@Service
public class FlowableIdentitySyncService implements ApplicationRunner {
  private final SysUserMapper userMapper;
  private final SysRoleMapper roleMapper;
  private final ObjectProvider<IdmIdentityService> identityServiceProvider;

  public FlowableIdentitySyncService(SysUserMapper userMapper, SysRoleMapper roleMapper,
      ObjectProvider<IdmIdentityService> identityServiceProvider) {
    this.userMapper = userMapper;
    this.roleMapper = roleMapper;
    this.identityServiceProvider = identityServiceProvider;
  }

  @Override
  public void run(ApplicationArguments args) {
    IdmIdentityService identityService = identityServiceProvider.getIfAvailable();
    if (identityService == null) {
      return;
    }
    roleMapper.selectList(new LambdaQueryWrapper<SysRole>().eq(SysRole::getStatus, 1)).forEach(role -> syncRole(identityService, role));
    userMapper.selectList(new LambdaQueryWrapper<SysUser>().eq(SysUser::getStatus, 1)).forEach(user -> syncUser(identityService, user));
  }

  public void syncUser(IdmIdentityService identityService, SysUser sysUser) {
    String id = String.valueOf(sysUser.getUserId());
    User user = identityService.createUserQuery().userId(id).singleResult();
    if (user == null) {
      user = identityService.newUser(id);
    }
    user.setDisplayName(sysUser.getNickname());
    user.setEmail(sysUser.getEmail());
    identityService.saveUser(user);
  }

  public void syncRole(IdmIdentityService identityService, SysRole sysRole) {
    String id = sysRole.getRoleKey();
    Group group = identityService.createGroupQuery().groupId(id).singleResult();
    if (group == null) {
      group = identityService.newGroup(id);
    }
    group.setName(sysRole.getRoleName());
    group.setType("security-role");
    identityService.saveGroup(group);
  }
}

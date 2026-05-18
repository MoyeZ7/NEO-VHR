package com.neovhr.security.permission;

import com.neovhr.security.LoginUserDetails;
import com.neovhr.security.SecurityUtils;
import com.neovhr.mapper.SysUserMapper;
import java.util.stream.Collectors;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class DataPermissionAspect {
  private final SysUserMapper userMapper;

  public DataPermissionAspect(SysUserMapper userMapper) {
    this.userMapper = userMapper;
  }

  @Around("@annotation(dataPermission)")
  public Object around(ProceedingJoinPoint point, DataPermission dataPermission) throws Throwable {
    LoginUserDetails user = SecurityUtils.currentUser();
    DataPermissionContext.set(buildSql(dataPermission, user));
    try {
      return point.proceed();
    } finally {
      DataPermissionContext.clear();
    }
  }

  private String buildSql(DataPermission annotation, LoginUserDetails user) {
    String dept = annotation.deptAlias();
    String owner = annotation.userAlias();
    Integer scope = user.getDataScope();
    if (user.getRoles().contains("admin") || scope == 1) {
      return "";
    }
    if (scope == 2) {
      return " AND (" + dept + ".dept_id = " + user.getDeptId()
          + " OR " + dept + ".ancestors LIKE '%," + user.getDeptId() + ",%')";
    }
    if (scope == 4) {
      return " AND " + owner + ".user_id = " + user.getUserId();
    }
    if (scope == 5) {
      String deptIds = userMapper.selectDataScopeDeptIdsByUserId(user.getUserId()).stream()
          .map(String::valueOf)
          .collect(Collectors.joining(","));
      return deptIds.isBlank() ? " AND 1 = 0" : " AND " + dept + ".dept_id IN (" + deptIds + ")";
    }
    return " AND " + dept + ".dept_id = " + user.getDeptId();
  }
}

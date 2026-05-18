package com.neovhr.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.neovhr.domain.SysUser;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface SysUserMapper extends BaseMapper<SysUser> {
  List<String> selectRoleKeysByUserId(@Param("userId") Long userId);
  List<String> selectPermsByUserId(@Param("userId") Long userId);
  Integer selectMaxDataScopeByUserId(@Param("userId") Long userId);
  List<Long> selectDataScopeDeptIdsByUserId(@Param("userId") Long userId);
}

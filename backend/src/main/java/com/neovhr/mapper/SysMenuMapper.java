package com.neovhr.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.neovhr.domain.SysMenu;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface SysMenuMapper extends BaseMapper<SysMenu> {
  List<SysMenu> selectMenusByUserId(@Param("userId") Long userId);
}

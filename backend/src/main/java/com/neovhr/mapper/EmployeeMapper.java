package com.neovhr.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.neovhr.domain.Employee;
import com.neovhr.dto.EmployeeDtos.EmployeeQuery;
import com.neovhr.dto.EmployeeDtos.EmployeeView;
import org.apache.ibatis.annotations.Param;

public interface EmployeeMapper extends BaseMapper<Employee> {
  IPage<EmployeeView> selectEmployeePage(IPage<EmployeeView> page, @Param("query") EmployeeQuery query,
      @Param("dataScopeSql") String dataScopeSql);
}

package com.neovhr.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.neovhr.domain.SalaryEmpSuit;
import com.neovhr.mapper.SalaryEmpSuitMapper;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SalaryEmpSuitService {
  private final SalaryEmpSuitMapper empSuitMapper;

  public SalaryEmpSuitService(SalaryEmpSuitMapper empSuitMapper) {
    this.empSuitMapper = empSuitMapper;
  }

  public List<SalaryEmpSuit> list() {
    return empSuitMapper.selectList(new LambdaQueryWrapper<>());
  }

  public SalaryEmpSuit save(SalaryEmpSuit empSuit) {
    SalaryEmpSuit existing = empSuitMapper.selectById(empSuit.getEmployeeId());
    empSuit.setUpdateTime(LocalDateTime.now());
    if (existing == null) {
      empSuit.setCreateTime(LocalDateTime.now());
      empSuitMapper.insert(empSuit);
    } else {
      empSuitMapper.updateById(empSuit);
    }
    return empSuit;
  }
}

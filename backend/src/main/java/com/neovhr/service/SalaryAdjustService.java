package com.neovhr.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.neovhr.domain.BizSalaryAdjust;
import com.neovhr.domain.Employee;
import com.neovhr.mapper.BizSalaryAdjustMapper;
import com.neovhr.mapper.EmployeeMapper;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SalaryAdjustService {
  private final BizSalaryAdjustMapper adjustMapper;
  private final EmployeeMapper employeeMapper;

  public SalaryAdjustService(BizSalaryAdjustMapper adjustMapper, EmployeeMapper employeeMapper) {
    this.adjustMapper = adjustMapper;
    this.employeeMapper = employeeMapper;
  }

  public List<BizSalaryAdjust> list() {
    return adjustMapper.selectList(new LambdaQueryWrapper<BizSalaryAdjust>().orderByDesc(BizSalaryAdjust::getCreateTime));
  }

  @Transactional
  public BizSalaryAdjust submit(BizSalaryAdjust adjust) {
    Employee emp = employeeMapper.selectById(adjust.getEmployeeId());
    if (emp != null) {
      adjust.setOldSalary(emp.getBaseSalary());
    }
    adjust.setApprovalStatus("SUBMITTED");
    adjustMapper.insert(adjust);
    return adjust;
  }

  @Transactional
  public void approve(Long adjustId, boolean approved) {
    BizSalaryAdjust adjust = adjustMapper.selectById(adjustId);
    if (adjust != null && "SUBMITTED".equals(adjust.getApprovalStatus())) {
      adjust.setApprovalStatus(approved ? "APPROVED" : "REJECTED");
      adjustMapper.updateById(adjust);
      
      if (approved) {
        Employee emp = employeeMapper.selectById(adjust.getEmployeeId());
        if (emp != null) {
          emp.setBaseSalary(adjust.getNewSalary());
          employeeMapper.updateById(emp);
        }
      }
    }
  }
}

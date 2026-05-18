package com.neovhr.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.neovhr.common.BusinessException;
import com.neovhr.domain.Employee;
import com.neovhr.domain.SalaryEmpSuit;
import com.neovhr.domain.SalaryRecord;
import com.neovhr.domain.SalarySuit;
import com.neovhr.mapper.EmployeeMapper;
import com.neovhr.mapper.SalaryEmpSuitMapper;
import com.neovhr.mapper.SalaryRecordMapper;
import com.neovhr.mapper.SalarySuitMapper;
import com.neovhr.security.SecurityUtils;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SalaryRecordService {
  private final SalaryRecordMapper recordMapper;
  private final EmployeeMapper employeeMapper;
  private final SalaryEmpSuitMapper empSuitMapper;
  private final SalarySuitMapper suitMapper;

  public SalaryRecordService(SalaryRecordMapper recordMapper, EmployeeMapper employeeMapper, SalaryEmpSuitMapper empSuitMapper, SalarySuitMapper suitMapper) {
    this.recordMapper = recordMapper;
    this.employeeMapper = employeeMapper;
    this.empSuitMapper = empSuitMapper;
    this.suitMapper = suitMapper;
  }

  public List<SalaryRecord> listByPeriod(Integer year, Integer month) {
    LambdaQueryWrapper<SalaryRecord> query = new LambdaQueryWrapper<>();
    if (year != null) query.eq(SalaryRecord::getPeriodYear, year);
    if (month != null) query.eq(SalaryRecord::getPeriodMonth, month);

    // 如果不是管理员/HR (不具备 salary:table:list 权限)，则只能看自己的且状态为2的记录
    if (!SecurityUtils.currentUser().getPermissions().contains("salary:table:list") && !SecurityUtils.currentUser().getRoles().contains("admin")) {
      Long userId = SecurityUtils.currentUser().getUserId();
      // 获取员工ID
      Employee emp = employeeMapper.selectOne(new LambdaQueryWrapper<Employee>().eq(Employee::getUserId, userId));
      if (emp == null) {
        return List.of();
      }
      query.eq(SalaryRecord::getEmployeeId, emp.getEmployeeId());
      query.eq(SalaryRecord::getStatus, 2);
    }

    return recordMapper.selectList(query.orderByDesc(SalaryRecord::getRecordId));
  }

  @Transactional
  public void generateMonthEnd(Integer year, Integer month) {
    // 检查是否已经生成过当月的
    Long count = recordMapper.selectCount(new LambdaQueryWrapper<SalaryRecord>()
        .eq(SalaryRecord::getPeriodYear, year)
        .eq(SalaryRecord::getPeriodMonth, month));
    if (count > 0) {
      throw new BusinessException(400, year + "年" + month + "月的工资单已存在，请勿重复生成");
    }

    List<Employee> employees = employeeMapper.selectList(new LambdaQueryWrapper<Employee>().eq(Employee::getEmploymentStatus, "ACTIVE"));
    for (Employee emp : employees) {
      SalaryEmpSuit empSuit = empSuitMapper.selectById(emp.getEmployeeId());
      if (empSuit == null) continue; // 没有绑定账套的不计算

      SalarySuit suit = suitMapper.selectById(empSuit.getSuitId());
      if (suit == null) continue;

      BigDecimal base = emp.getBaseSalary() != null ? emp.getBaseSalary() : BigDecimal.ZERO;
      BigDecimal allowance = suit.getTransportAllowance().add(suit.getFoodAllowance());
      
      // 五险一金计算
      BigDecimal medical = suit.getMedicalBase().multiply(suit.getMedicalRatio());
      BigDecimal pension = suit.getPensionBase().multiply(suit.getPensionRatio());
      BigDecimal socialSecurity = medical.add(pension);

      // 假设无缺勤和奖金 (待后续扩展考勤和绩效模块)
      BigDecimal bonus = BigDecimal.ZERO;
      BigDecimal deduction = BigDecimal.ZERO;

      // 计税工资
      BigDecimal taxable = base.add(allowance).add(bonus).subtract(deduction).subtract(socialSecurity);
      // 简单个税模拟: 超过5000部分按10%算
      BigDecimal tax = BigDecimal.ZERO;
      if (taxable.compareTo(new BigDecimal("5000")) > 0) {
        tax = taxable.subtract(new BigDecimal("5000")).multiply(new BigDecimal("0.10")).setScale(2, RoundingMode.HALF_UP);
      }

      BigDecimal net = taxable.subtract(tax);

      SalaryRecord record = new SalaryRecord();
      record.setEmployeeId(emp.getEmployeeId());
      record.setPeriodYear(year);
      record.setPeriodMonth(month);
      record.setBaseSalary(base);
      record.setAllowance(allowance);
      record.setBonus(bonus);
      record.setDeduction(deduction);
      record.setSocialSecurity(socialSecurity);
      record.setTax(tax);
      record.setNetSalary(net);
      record.setStatus(0); // 0-草稿
      recordMapper.insert(record);
    }
  }

  @Transactional
  public void updateStatus(Integer year, Integer month, Integer oldStatus, Integer newStatus) {
    List<SalaryRecord> records = recordMapper.selectList(new LambdaQueryWrapper<SalaryRecord>()
        .eq(SalaryRecord::getPeriodYear, year)
        .eq(SalaryRecord::getPeriodMonth, month)
        .eq(SalaryRecord::getStatus, oldStatus));
    for (SalaryRecord record : records) {
      record.setStatus(newStatus);
      recordMapper.updateById(record);
    }
  }

  @Transactional
  public SalaryRecord updateDraft(Long recordId, SalaryRecord updateInfo) {
    SalaryRecord record = recordMapper.selectById(recordId);
    if (record == null || record.getStatus() != 0) {
      throw new BusinessException(400, "仅允许修改状态为草稿的工资单");
    }
    // 允许修改 bonus 和 deduction
    if (updateInfo.getBonus() != null) record.setBonus(updateInfo.getBonus());
    if (updateInfo.getDeduction() != null) record.setDeduction(updateInfo.getDeduction());
    
    // 重新计算 Net
    BigDecimal taxable = record.getBaseSalary().add(record.getAllowance()).add(record.getBonus())
        .subtract(record.getDeduction()).subtract(record.getSocialSecurity());
    BigDecimal tax = BigDecimal.ZERO;
    if (taxable.compareTo(new BigDecimal("5000")) > 0) {
      tax = taxable.subtract(new BigDecimal("5000")).multiply(new BigDecimal("0.10")).setScale(2, RoundingMode.HALF_UP);
    }
    record.setTax(tax);
    record.setNetSalary(taxable.subtract(tax));
    
    recordMapper.updateById(record);
    return record;
  }
}

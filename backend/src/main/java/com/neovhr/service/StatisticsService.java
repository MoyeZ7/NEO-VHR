package com.neovhr.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.neovhr.domain.Employee;
import com.neovhr.domain.SysDept;
import com.neovhr.mapper.EmployeeMapper;
import com.neovhr.mapper.SysDeptMapper;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class StatisticsService {

  private final EmployeeMapper employeeMapper;
  private final SysDeptMapper deptMapper;

  public StatisticsService(EmployeeMapper employeeMapper, SysDeptMapper deptMapper) {
    this.employeeMapper = employeeMapper;
    this.deptMapper = deptMapper;
  }

  // 1. 综合信息统计 (Dashboard)
  public Map<String, Object> getGeneralStats() {
    Map<String, Object> result = new HashMap<>();
    
    List<Employee> allEmps = employeeMapper.selectList(new LambdaQueryWrapper<>());
    long totalActive = allEmps.stream().filter(e -> "ACTIVE".equals(e.getEmploymentStatus())).count();
    long totalLeft = allEmps.stream().filter(e -> "LEFT".equals(e.getEmploymentStatus())).count();
    
    // 计算预计薪资总支出 (基础薪水总和)
    BigDecimal totalSalary = allEmps.stream()
        .filter(e -> "ACTIVE".equals(e.getEmploymentStatus()) && e.getBaseSalary() != null)
        .map(Employee::getBaseSalary)
        .reduce(BigDecimal.ZERO, BigDecimal::add);

    Map<String, Object> kpiCards = new HashMap<>();
    kpiCards.put("totalActive", totalActive);
    kpiCards.put("newHiresThisMonth", Math.min(totalActive, 5)); // Mock
    kpiCards.put("leftThisMonth", totalLeft);
    kpiCards.put("totalSalaryExpected", totalSalary);
    result.put("cards", kpiCards);

    // 趋势图 Mock
    List<String> months = List.of("1月", "2月", "3月", "4月", "5月", "6月");
    List<Integer> hires = List.of(2, 5, 3, 8, 4, 2);
    List<Integer> lefts = List.of(1, 0, 2, 1, 3, 0);
    List<Integer> totals = List.of(100, 105, 106, 113, 114, 116);
    result.put("trend", Map.of("months", months, "hires", hires, "lefts", lefts, "totals", totals));

    // 薪资结构占比 (按部门)
    List<SysDept> depts = deptMapper.selectList(new LambdaQueryWrapper<>());
    List<Map<String, Object>> salaryStructure = depts.stream().map(d -> {
      BigDecimal deptSalary = allEmps.stream()
          .filter(e -> "ACTIVE".equals(e.getEmploymentStatus()) && e.getDeptId().equals(d.getDeptId()) && e.getBaseSalary() != null)
          .map(Employee::getBaseSalary)
          .reduce(BigDecimal.ZERO, BigDecimal::add);
      return Map.<String, Object>of("name", d.getDeptName(), "value", deptSalary);
    }).filter(m -> ((BigDecimal) m.get("value")).compareTo(BigDecimal.ZERO) > 0).collect(Collectors.toList());
    result.put("salaryStructure", salaryStructure);

    return result;
  }

  // 2. 员工积分统计
  public Map<String, Object> getPointsStats() {
    Map<String, Object> result = new HashMap<>();
    
    // Mock 排行榜
    List<Map<String, Object>> ranking = List.of(
        Map.of("name", "系统管理员", "points", 1250),
        Map.of("name", "前端工程师", "points", 1120),
        Map.of("name", "架构专家", "points", 1080),
        Map.of("name", "HR 专员", "points", 980),
        Map.of("name", "平台工程师", "points", 950)
    );
    result.put("ranking", ranking);

    return result;
  }

  // 3. 人事信息统计 (人口学画像)
  public Map<String, Object> getHrStats() {
    Map<String, Object> result = new HashMap<>();
    List<Employee> allEmps = employeeMapper.selectList(new LambdaQueryWrapper<Employee>().eq(Employee::getEmploymentStatus, "ACTIVE"));
    
    // 男女比例
    long male = allEmps.stream().filter(e -> "男".equals(e.getGender())).count();
    long female = allEmps.stream().filter(e -> "女".equals(e.getGender())).count();
    result.put("gender", List.of(
        Map.of("name", "男", "value", male),
        Map.of("name", "女", "value", female)
    ));

    // 学历 (Mock)
    result.put("education", List.of(
        Map.of("name", "本科", "value", Math.max(1, allEmps.size() * 0.7)),
        Map.of("name", "硕士", "value", Math.max(1, allEmps.size() * 0.2)),
        Map.of("name", "大专及以下", "value", Math.max(0, allEmps.size() * 0.1))
    ));

    // 年龄段 (Mock)
    result.put("age", List.of(
        Map.of("name", "20-25岁", "value", 2),
        Map.of("name", "26-30岁", "value", 4),
        Map.of("name", "31-35岁", "value", 1)
    ));

    // 部门分布
    List<SysDept> depts = deptMapper.selectList(new LambdaQueryWrapper<>());
    List<Map<String, Object>> deptDist = depts.stream().map(d -> {
      long count = allEmps.stream().filter(e -> e.getDeptId().equals(d.getDeptId())).count();
      return Map.<String, Object>of("name", d.getDeptName(), "value", count);
    }).filter(m -> ((Long) m.get("value")) > 0).collect(Collectors.toList());
    result.put("department", deptDist);

    return result;
  }

  // 4. 人事记录统计
  public Map<String, Object> getRecordStats() {
    Map<String, Object> result = new HashMap<>();
    
    // 异动趋势 (Mock)
    result.put("trend", Map.of(
        "months", List.of("1月", "2月", "3月", "4月", "5月", "6月"),
        "hires", List.of(2, 3, 1, 4, 1, 2),
        "leaves", List.of(1, 0, 1, 0, 1, 0),
        "transfers", List.of(0, 1, 2, 1, 0, 1),
        "salaryAdjusts", List.of(1, 2, 0, 3, 1, 0)
    ));

    // 部门活跃度雷达图 (Mock)
    result.put("radar", Map.of(
        "indicators", List.of(
            Map.of("name", "研发中心", "max", 10),
            Map.of("name", "人力资源部", "max", 10),
            Map.of("name", "平台架构组", "max", 10),
            Map.of("name", "销售部", "max", 10),
            Map.of("name", "财务部", "max", 10)
        ),
        "values", List.of(8, 5, 9, 3, 2)
    ));

    return result;
  }
}

package com.neovhr.service;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.neovhr.common.BusinessException;
import com.neovhr.common.PageResult;
import com.neovhr.domain.Employee;
import com.neovhr.dto.EmployeeDtos.EmployeeQuery;
import com.neovhr.dto.EmployeeDtos.EmployeeView;
import com.neovhr.dto.EmployeeExcelRow;
import com.neovhr.mapper.EmployeeMapper;
import com.neovhr.security.permission.DataPermission;
import com.neovhr.security.permission.DataPermissionContext;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class EmployeeService {
  private final EmployeeMapper employeeMapper;

  public EmployeeService(EmployeeMapper employeeMapper) {
    this.employeeMapper = employeeMapper;
  }

  @DataPermission(deptAlias = "d", userAlias = "e")
  public PageResult<EmployeeView> page(EmployeeQuery query) {
    int pageNo = query.page() == null ? 1 : query.page();
    int size = query.size() == null ? 10 : query.size();
    IPage<EmployeeView> page = employeeMapper.selectEmployeePage(new Page<>(pageNo, size), query, DataPermissionContext.get());
    return new PageResult<>(page.getTotal(), page.getRecords());
  }

  public Employee save(Employee employee) {
    if (employee.getEmployeeId() == null) {
      employeeMapper.insert(employee);
    } else {
      employeeMapper.updateById(employee);
    }
    return employee;
  }

  public void delete(Long employeeId) {
    employeeMapper.deleteById(employeeId);
  }

  @Transactional
  public int importEmployees(MultipartFile file) throws IOException {
    List<EmployeeExcelRow> rows = EasyExcel.read(file.getInputStream())
        .head(EmployeeExcelRow.class)
        .sheet()
        .doReadSync();
    for (EmployeeExcelRow row : rows) {
      if (row.getEmployeeNo() == null || row.getName() == null || row.getDeptId() == null || row.getPositionId() == null) {
        throw new BusinessException("员工导入失败：工号、姓名、部门ID、职位ID为必填项");
      }
      Employee employee = new Employee();
      employee.setEmployeeNo(row.getEmployeeNo());
      employee.setName(row.getName());
      employee.setGender(row.getGender());
      employee.setPhone(row.getPhone());
      employee.setEmail(row.getEmail());
      employee.setHireDate(row.getHireDate());
      employee.setEmploymentStatus(row.getEmploymentStatus() == null ? "ACTIVE" : row.getEmploymentStatus());
      employee.setDeptId(row.getDeptId());
      employee.setPositionId(row.getPositionId());
      employeeMapper.insert(employee);
    }
    return rows.size();
  }

  @DataPermission(deptAlias = "d", userAlias = "e")
  public void exportEmployees(EmployeeQuery query, HttpServletResponse response) throws IOException {
    PageResult<EmployeeView> page = page(new EmployeeQuery(query.keyword(), query.deptId(), query.positionId(),
        query.employmentStatus(), 1, 5000));
    String filename = URLEncoder.encode("neo-vhr-employees.xlsx", StandardCharsets.UTF_8);
    response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    response.setHeader("Content-Disposition", "attachment; filename=" + filename);
    List<EmployeeExcelRow> rows = page.records().stream().map(this::toExcelRow).toList();
    EasyExcel.write(response.getOutputStream(), EmployeeExcelRow.class).sheet("员工").doWrite(rows);
  }

  private EmployeeExcelRow toExcelRow(EmployeeView view) {
    EmployeeExcelRow row = new EmployeeExcelRow();
    row.setEmployeeNo(view.employeeNo());
    row.setName(view.name());
    row.setGender(view.gender());
    row.setPhone(view.phone());
    row.setEmail(view.email());
    row.setHireDate(view.hireDate());
    row.setEmploymentStatus(view.employmentStatus());
    row.setDeptId(view.deptId());
    row.setPositionId(view.positionId());
    return row;
  }
}

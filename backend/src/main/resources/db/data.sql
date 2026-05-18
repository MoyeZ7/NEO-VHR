INSERT INTO sys_dept (dept_id, parent_id, ancestors, dept_name, sort, leader, status, create_time, update_time, deleted) VALUES
(1, 0, '0', 'Neo VHR 集团', 1, 'Ada', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(2, 1, '0,1,', '研发中心', 1, 'Linus', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(3, 1, '0,1,', '人力资源部', 2, 'Grace', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(4, 2, '0,1,2,', '平台架构组', 1, 'Ken', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

INSERT INTO sys_position (position_id, position_code, position_name, sort, status, create_time, update_time, deleted) VALUES
(1, 'ARCHITECT', '架构师', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(2, 'HRBP', 'HRBP', 2, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(3, 'ENGINEER', '软件工程师', 3, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

INSERT INTO sys_user (user_id, dept_id, username, password, nickname, email, phone, status, create_time, update_time, deleted) VALUES
(1, 1, 'admin', '$2y$05$dUulrLyXKwdIECJ/2vaIdOw6uAPzbz7h72DRQXr6zDGFq2FW03tB2', '系统管理员', 'admin@neo-vhr.local', '13800000000', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(2, 3, 'hr', '$2y$05$dUulrLyXKwdIECJ/2vaIdOw6uAPzbz7h72DRQXr6zDGFq2FW03tB2', 'HR 专员', 'hr@neo-vhr.local', '13800000001', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

INSERT INTO sys_role (role_id, role_name, role_key, data_scope, status, create_time, update_time, deleted) VALUES
(1, '超级管理员', 'admin', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(2, '人事专员', 'hr', 2, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1), (2, 2);

INSERT INTO sys_menu (menu_id, parent_id, menu_name, menu_type, path, component, icon, perms, sort, visible, create_time, update_time, deleted) VALUES
(1, 0, '工作台', 'M', '/dashboard', 'DashboardView', 'LayoutDashboard', NULL, 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(2, 0, '系统管理', 'M', '/system', 'RouteView', 'Settings', NULL, 5, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(3, 2, '组织架构', 'C', '/system/depts', 'DeptView', 'Network', 'sys:dept:list', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(4, 2, '职位管理', 'C', '/system/positions', 'PositionView', 'Badge', 'sys:position:list', 2, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),

(5, 0, '人事管理', 'M', '/hr', 'RouteView', 'Users', NULL, 2, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(6, 5, '员工资料', 'C', '/hr/employees', 'EmployeeView', 'UserRoundSearch', 'hr:employee:list', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(63, 5, '员工调薪', 'C', '/hr/salary-adjust', 'SalaryAdjustView', 'TrendingUp', 'hr:salary:list', 2, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(64, 5, '员工调动', 'C', '/hr/transfers', 'TransferView', 'Briefcase', 'hr:transfer:list', 3, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),

(7, 0, '流程中心', 'M', '/workflow', 'RouteView', 'GitBranch', NULL, 6, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(8, 7, '请假申请', 'C', '/workflow/leaves', 'LeaveView', 'CalendarCheck', 'workflow:leave:list', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),

(9, 0, '薪资管理', 'M', '/salary', 'RouteView', 'Banknote', NULL, 3, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(91, 9, '工资账套管理', 'C', '/salary/accounts', 'SalaryAccountView', 'Wallet', 'salary:account:list', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(92, 9, '员工账套设置', 'C', '/salary/employee-accounts', 'EmpAccountView', 'Users', 'salary:empAccount:list', 2, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(93, 9, '工资表管理', 'C', '/salary/tables', 'SalaryTableView', 'Table', 'salary:table:list', 3, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(94, 9, '月末处理', 'C', '/salary/month-end', 'MonthEndView', 'CalendarDays', 'salary:monthend:list', 4, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(95, 9, '工资表查询', 'C', '/salary/query', 'SalaryQueryView', 'Search', 'salary:query:list', 5, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),

(10, 0, '统计管理', 'M', '/statistics', 'RouteView', 'BarChart3', NULL, 4, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(101, 10, '综合信息统计', 'C', '/statistics/general', 'StatGeneralView', 'PieChart', 'stat:general:list', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(102, 10, '员工积分统计', 'C', '/statistics/points', 'StatPointsView', 'Target', 'stat:points:list', 2, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(103, 10, '人事信息统计', 'C', '/statistics/hr', 'StatHrView', 'LineChart', 'stat:hr:list', 3, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(104, 10, '人事记录统计', 'C', '/statistics/records', 'StatRecordView', 'Activity', 'stat:record:list', 4, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),

(21, 3, '部门新增', 'F', '', '', '', 'sys:dept:add', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(22, 3, '部门编辑', 'F', '', '', '', 'sys:dept:edit', 2, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(23, 3, '部门删除', 'F', '', '', '', 'sys:dept:remove', 3, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(31, 4, '职位新增', 'F', '', '', '', 'sys:position:add', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(32, 4, '职位编辑', 'F', '', '', '', 'sys:position:edit', 2, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(33, 4, '职位删除', 'F', '', '', '', 'sys:position:remove', 3, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(41, 6, '员工新增', 'F', '', '', '', 'hr:employee:add', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(42, 6, '员工编辑', 'F', '', '', '', 'hr:employee:edit', 2, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(43, 6, '员工删除', 'F', '', '', '', 'hr:employee:remove', 3, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(44, 6, '员工导入', 'F', '', '', '', 'hr:employee:import', 4, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(45, 6, '员工导出', 'F', '', '', '', 'hr:employee:export', 5, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(51, 8, '提交请假', 'F', '', '', '', 'workflow:leave:submit', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, menu_id FROM sys_menu;

INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(2, 1), (2, 5), (2, 6), (2, 7), (2, 8), (2, 41), (2, 42), (2, 44), (2, 45), (2, 51);

INSERT INTO sys_role_dept (role_id, dept_id) VALUES (2, 2), (2, 3), (2, 4);

INSERT INTO hr_employee (employee_id, user_id, dept_id, position_id, employee_no, name, gender, phone, email, hire_date, employment_status, base_salary, create_time, update_time, deleted) VALUES
(1, 1, 1, 1, 'NEO0001', '系统管理员', '男', '13800000000', 'admin@neo-vhr.local', DATE '2024-01-01', 'ACTIVE', 35000.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(2, 2, 3, 2, 'NEO0002', 'HR 专员', '女', '13800000001', 'hr@neo-vhr.local', DATE '2024-02-15', 'ACTIVE', 12000.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(3, NULL, 4, 3, 'NEO0003', '平台工程师', '男', '13800000002', 'engineer@neo-vhr.local', DATE '2025-03-20', 'ACTIVE', 28000.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(4, NULL, 2, 1, 'NEO0004', '架构专家', '男', '13800000003', 'arch@neo-vhr.local', DATE '2025-04-10', 'ACTIVE', 45000.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(5, NULL, 3, 2, 'NEO0005', '招聘专员', '女', '13800000004', 'recruiter@neo-vhr.local', DATE '2025-05-01', 'ACTIVE', 11500.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(6, NULL, 4, 3, 'NEO0006', '测试工程师', '女', '13800000005', 'qa@neo-vhr.local', DATE '2025-06-15', 'ACTIVE', 18000.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(7, NULL, 4, 3, 'NEO0007', '前端工程师', '男', '13800000006', 'fe@neo-vhr.local', DATE '2025-07-01', 'ACTIVE', 25000.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

INSERT INTO salary_suit (suit_id, suit_name, transport_allowance, food_allowance, medical_base, medical_ratio, pension_base, pension_ratio, create_time, update_time, deleted) VALUES
(1, '标准账套A(全额五险一金)', 500.00, 800.00, 10000.00, 0.0200, 10000.00, 0.0800, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
(2, '基础账套B(最低社保基数)', 300.00, 500.00, 5000.00, 0.0200, 5000.00, 0.0800, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

INSERT INTO salary_emp_suit (employee_id, suit_id, create_time, update_time) VALUES
(1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

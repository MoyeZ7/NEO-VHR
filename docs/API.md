# API 摘要

所有业务接口除 `/api/auth/login` 外均需要请求头：

```http
Authorization: Bearer <token>
```

## 认证

- `POST /api/auth/login`：登录，返回 token、用户、菜单树。
- `GET /api/auth/me`：恢复当前登录态。

## 系统管理

- `GET /api/system/depts/tree`：部门树。
- `POST /api/system/depts`：新增部门。
- `PUT /api/system/depts/{deptId}`：更新部门。
- `DELETE /api/system/depts/{deptId}`：级联删除部门。
- `GET /api/system/positions`：职位列表。
- `POST /api/system/positions`：新增职位。
- `PUT /api/system/positions/{positionId}`：更新职位。
- `DELETE /api/system/positions/{positionId}`：删除职位。

## 人事管理

- `GET /api/hr/employees`：员工分页，支持 `keyword`、`deptId`、`positionId`、`employmentStatus`、`page`、`size`。
- `POST /api/hr/employees`：新增员工。
- `PUT /api/hr/employees/{employeeId}`：更新员工。
- `DELETE /api/hr/employees/{employeeId}`：删除员工。
- `POST /api/hr/employees/import`：Excel 导入。
- `GET /api/hr/employees/export`：按条件导出 Excel。

## 流程中心

- `GET /api/workflow/leaves/mine`：我的请假单。
- `POST /api/workflow/leaves`：提交请假并启动 `neo_leave` 流程。

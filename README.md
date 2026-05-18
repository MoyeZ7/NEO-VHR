# Neo VHR

Neo VHR 是一个基于 `Spring Boot 3 + Spring Security + JWT + MyBatis-Plus + Flowable` 和 `Vue 3 + TypeScript + Vite` 的企业微人事系统骨架。

## 目录

- `backend/`：后端服务，默认使用 H2 内存库，包含 RBAC、组织、职位、员工、请假流程示例。
- `frontend/`：前端应用，登录后根据后端菜单动态注册路由并渲染侧边栏。
- `docs/`：补充说明。
- `Neo_VHR_Architecture_Prompt.txt` / `DESIGN.md`：原始架构与视觉规范。

## 默认账号

- `admin / admin123`：超级管理员，全部数据权限。
- `hr / admin123`：人事专员，本部门及子部门数据权限。

## 本地启动

后端需要 Maven：

```bash
cd backend
mvn spring-boot:run
```

前端：

```bash
cd frontend
npm install
npm run dev
```

前端默认访问 `http://localhost:5173`，并将 `/api` 代理到 `http://localhost:8080`。

## 已实现范围

- JWT 无状态认证、`JwtAuthenticationFilter`、`@EnableMethodSecurity`。
- `@PreAuthorize("@ss.hasPermi('...')")` 权限表达式。
- RBAC 表：用户、角色、菜单、部门、职位及关联表。
- 部门树查询与级联删除，职位 CRUD。
- 员工高级查询、分页、部门/职位联查、EasyExcel 导入导出。
- `data_scope` 数据权限字段、`@DataPermission` AOP 与分页兼容 SQL 过滤。
- Flowable 请假流程示例，使用请假单 ID 作为 BusinessKey，并提供结束监听器回写业务状态。
- Vue 3 登录、Axios Token 拦截、401 登出、动态路由、业务管理页面。

DROP TABLE IF EXISTS sys_user_role;
DROP TABLE IF EXISTS sys_role_menu;
DROP TABLE IF EXISTS sys_role_dept;
DROP TABLE IF EXISTS biz_leave;
DROP TABLE IF EXISTS hr_employee;
DROP TABLE IF EXISTS sys_position;
DROP TABLE IF EXISTS sys_dept;
DROP TABLE IF EXISTS sys_menu;
DROP TABLE IF EXISTS sys_role;
DROP TABLE IF EXISTS sys_user;

CREATE TABLE sys_user (
  user_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  dept_id BIGINT,
  username VARCHAR(64) NOT NULL UNIQUE,
  password VARCHAR(128) NOT NULL,
  nickname VARCHAR(64) NOT NULL,
  email VARCHAR(128),
  phone VARCHAR(32),
  status TINYINT DEFAULT 1,
  create_time TIMESTAMP,
  update_time TIMESTAMP,
  deleted TINYINT DEFAULT 0
);

CREATE TABLE sys_role (
  role_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  role_name VARCHAR(64) NOT NULL,
  role_key VARCHAR(64) NOT NULL UNIQUE,
  data_scope TINYINT DEFAULT 3,
  status TINYINT DEFAULT 1,
  create_time TIMESTAMP,
  update_time TIMESTAMP,
  deleted TINYINT DEFAULT 0
);

CREATE TABLE sys_menu (
  menu_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  parent_id BIGINT NOT NULL DEFAULT 0,
  menu_name VARCHAR(64) NOT NULL,
  menu_type VARCHAR(8) NOT NULL,
  path VARCHAR(128),
  component VARCHAR(128),
  icon VARCHAR(64),
  perms VARCHAR(128),
  sort INT DEFAULT 0,
  visible TINYINT DEFAULT 1,
  create_time TIMESTAMP,
  update_time TIMESTAMP,
  deleted TINYINT DEFAULT 0
);

CREATE TABLE sys_dept (
  dept_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  parent_id BIGINT NOT NULL DEFAULT 0,
  ancestors VARCHAR(512) NOT NULL DEFAULT '0',
  dept_name VARCHAR(64) NOT NULL,
  sort INT DEFAULT 0,
  leader VARCHAR(64),
  status TINYINT DEFAULT 1,
  create_time TIMESTAMP,
  update_time TIMESTAMP,
  deleted TINYINT DEFAULT 0
);

CREATE TABLE sys_position (
  position_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  position_code VARCHAR(64) NOT NULL UNIQUE,
  position_name VARCHAR(64) NOT NULL,
  sort INT DEFAULT 0,
  status TINYINT DEFAULT 1,
  create_time TIMESTAMP,
  update_time TIMESTAMP,
  deleted TINYINT DEFAULT 0
);

CREATE TABLE sys_user_role (
  user_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  PRIMARY KEY (user_id, role_id)
);

CREATE TABLE sys_role_menu (
  role_id BIGINT NOT NULL,
  menu_id BIGINT NOT NULL,
  PRIMARY KEY (role_id, menu_id)
);

CREATE TABLE sys_role_dept (
  role_id BIGINT NOT NULL,
  dept_id BIGINT NOT NULL,
  PRIMARY KEY (role_id, dept_id)
);

CREATE TABLE hr_employee (
  employee_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT,
  dept_id BIGINT NOT NULL,
  position_id BIGINT NOT NULL,
  employee_no VARCHAR(64) NOT NULL UNIQUE,
  name VARCHAR(64) NOT NULL,
  gender VARCHAR(16),
  phone VARCHAR(32),
  email VARCHAR(128),
  hire_date DATE,
  employment_status VARCHAR(32) DEFAULT 'ACTIVE',
  base_salary DECIMAL(10, 2) DEFAULT 0.00,
  create_time TIMESTAMP,
  update_time TIMESTAMP,
  deleted TINYINT DEFAULT 0
);

CREATE TABLE biz_leave (
  leave_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  start_date DATE NOT NULL,
  end_date DATE NOT NULL,
  reason VARCHAR(512) NOT NULL,
  approval_status VARCHAR(32) NOT NULL,
  process_instance_id VARCHAR(128),
  create_time TIMESTAMP,
  update_time TIMESTAMP,
  deleted TINYINT DEFAULT 0
);

CREATE TABLE biz_salary_adjust (
  adjust_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  employee_id BIGINT NOT NULL,
  old_salary DECIMAL(10, 2) NOT NULL,
  new_salary DECIMAL(10, 2) NOT NULL,
  reason VARCHAR(512) NOT NULL,
  approval_status VARCHAR(32) DEFAULT 'SUBMITTED',
  create_time TIMESTAMP,
  update_time TIMESTAMP,
  deleted TINYINT DEFAULT 0
);

CREATE TABLE salary_suit (
  suit_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  suit_name VARCHAR(64) NOT NULL,
  transport_allowance DECIMAL(10, 2) DEFAULT 0.00,
  food_allowance DECIMAL(10, 2) DEFAULT 0.00,
  medical_base DECIMAL(10, 2) DEFAULT 0.00,
  medical_ratio DECIMAL(5, 4) DEFAULT 0.00,
  pension_base DECIMAL(10, 2) DEFAULT 0.00,
  pension_ratio DECIMAL(5, 4) DEFAULT 0.00,
  create_time TIMESTAMP,
  update_time TIMESTAMP,
  deleted TINYINT DEFAULT 0
);

CREATE TABLE salary_emp_suit (
  employee_id BIGINT PRIMARY KEY,
  suit_id BIGINT NOT NULL,
  create_time TIMESTAMP,
  update_time TIMESTAMP
);

CREATE TABLE salary_record (
  record_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  employee_id BIGINT NOT NULL,
  period_year INT NOT NULL,
  period_month INT NOT NULL,
  base_salary DECIMAL(10, 2) NOT NULL,
  allowance DECIMAL(10, 2) NOT NULL,
  bonus DECIMAL(10, 2) DEFAULT 0.00,
  deduction DECIMAL(10, 2) DEFAULT 0.00,
  social_security DECIMAL(10, 2) NOT NULL,
  tax DECIMAL(10, 2) NOT NULL,
  net_salary DECIMAL(10, 2) NOT NULL,
  status INT DEFAULT 0,
  create_time TIMESTAMP,
  update_time TIMESTAMP,
  deleted TINYINT DEFAULT 0
);

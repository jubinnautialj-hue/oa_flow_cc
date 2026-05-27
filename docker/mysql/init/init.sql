-- Create database
CREATE DATABASE IF NOT EXISTS oa_flow DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE oa_flow;
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- Department table
CREATE TABLE sys_dept (
    id BIGINT NOT NULL PRIMARY KEY,
    dept_name VARCHAR(50) NOT NULL COMMENT '部门名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父部门ID',
    order_num INT DEFAULT 0 COMMENT '排序',
    leader VARCHAR(50) DEFAULT NULL COMMENT '负责人',
    phone VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    email VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    status INT DEFAULT 0 COMMENT '状态(0正常 1停用)',
    deleted INT DEFAULT 0 COMMENT '删除标志',
    create_by VARCHAR(64) DEFAULT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(64) DEFAULT NULL,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='部门表';

-- User table
CREATE TABLE sys_user (
    id BIGINT NOT NULL PRIMARY KEY,
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(200) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    email VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    phone VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    avatar VARCHAR(200) DEFAULT NULL COMMENT '头像',
    sex INT DEFAULT 0 COMMENT '性别(0男 1女 2未知)',
    status INT DEFAULT 0 COMMENT '状态(0正常 1停用)',
    dept_id BIGINT DEFAULT NULL COMMENT '部门ID',
    deleted INT DEFAULT 0 COMMENT '删除标志',
    create_by VARCHAR(64) DEFAULT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(64) DEFAULT NULL,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB COMMENT='用户表';

-- Role table
CREATE TABLE sys_role (
    id BIGINT NOT NULL PRIMARY KEY,
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_key VARCHAR(100) NOT NULL COMMENT '角色标识',
    role_sort INT DEFAULT 0 COMMENT '排序',
    status INT DEFAULT 0 COMMENT '状态(0正常 1停用)',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    deleted INT DEFAULT 0 COMMENT '删除标志',
    create_by VARCHAR(64) DEFAULT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(64) DEFAULT NULL,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='角色表';

-- Menu table
CREATE TABLE sys_menu (
    id BIGINT NOT NULL PRIMARY KEY,
    menu_name VARCHAR(50) NOT NULL COMMENT '菜单名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID',
    order_num INT DEFAULT 0 COMMENT '排序',
    path VARCHAR(200) DEFAULT NULL COMMENT '路由地址',
    component VARCHAR(200) DEFAULT NULL COMMENT '组件路径',
    perms VARCHAR(200) DEFAULT NULL COMMENT '权限标识',
    menu_type INT DEFAULT 0 COMMENT '菜单类型(0目录 1菜单 2按钮)',
    visible INT DEFAULT 0 COMMENT '是否隐藏(0显示 1隐藏)',
    status INT DEFAULT 0 COMMENT '状态(0正常 1停用)',
    icon VARCHAR(100) DEFAULT NULL COMMENT '图标',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    deleted INT DEFAULT 0 COMMENT '删除标志',
    create_by VARCHAR(64) DEFAULT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(64) DEFAULT NULL,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='菜单表';

-- Post (Position) table
CREATE TABLE sys_post (
    id BIGINT NOT NULL PRIMARY KEY,
    post_code VARCHAR(50) NOT NULL COMMENT '岗位编码',
    post_name VARCHAR(50) NOT NULL COMMENT '岗位名称',
    post_sort INT DEFAULT 0 COMMENT '排序',
    status INT DEFAULT 0 COMMENT '状态(0正常 1停用)',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    deleted INT DEFAULT 0 COMMENT '删除标志',
    create_by VARCHAR(64) DEFAULT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(64) DEFAULT NULL,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='岗位表';

-- User-Role relation
CREATE TABLE sys_user_role (
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY (user_id, role_id)
) ENGINE=InnoDB COMMENT='用户角色关联表';

-- Role-Menu relation
CREATE TABLE sys_role_menu (
    role_id BIGINT NOT NULL COMMENT '角色ID',
    menu_id BIGINT NOT NULL COMMENT '菜单ID',
    PRIMARY KEY (role_id, menu_id)
) ENGINE=InnoDB COMMENT='角色菜单关联表';

-- User-Post relation
CREATE TABLE sys_user_post (
    user_id BIGINT NOT NULL COMMENT '用户ID',
    post_id BIGINT NOT NULL COMMENT '岗位ID',
    PRIMARY KEY (user_id, post_id)
) ENGINE=InnoDB COMMENT='用户岗位关联表';

-- Workflow Design table
CREATE TABLE wf_design (
    id BIGINT NOT NULL PRIMARY KEY,
    name VARCHAR(200) NOT NULL COMMENT '流程名称',
    category_id VARCHAR(64) DEFAULT NULL COMMENT '分类ID',
    icon VARCHAR(200) DEFAULT NULL COMMENT '图标',
    description VARCHAR(500) DEFAULT NULL COMMENT '描述',
    xml_content LONGTEXT COMMENT 'BPMN XML内容',
    version INT DEFAULT 1 COMMENT '版本号',
    status INT DEFAULT 0 COMMENT '状态(0未部署 1已部署)',
    deployment_id VARCHAR(64) DEFAULT NULL COMMENT '部署ID',
    process_definition_id VARCHAR(64) DEFAULT NULL COMMENT '流程定义ID',
    deleted INT DEFAULT 0 COMMENT '删除标志',
    create_by VARCHAR(64) DEFAULT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(64) DEFAULT NULL,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='流程设计表';

-- Workflow Category table
CREATE TABLE wf_category (
    id BIGINT NOT NULL PRIMARY KEY,
    category_name VARCHAR(100) NOT NULL COMMENT '分类名称',
    category_code VARCHAR(100) DEFAULT NULL COMMENT '分类编码',
    order_num INT DEFAULT 0 COMMENT '排序',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    deleted INT DEFAULT 0 COMMENT '删除标志',
    create_by VARCHAR(64) DEFAULT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(64) DEFAULT NULL,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='流程分类表';

-- Workflow Deploy Permission table
CREATE TABLE wf_deploy_permission (
    id BIGINT NOT NULL PRIMARY KEY,
    design_id BIGINT NOT NULL COMMENT '流程设计ID',
    role_id BIGINT DEFAULT NULL COMMENT '角色ID',
    user_id BIGINT DEFAULT NULL COMMENT '用户ID',
    dept_id BIGINT DEFAULT NULL COMMENT '部门ID',
    INDEX idx_design_id (design_id)
) ENGINE=InnoDB COMMENT='流程部署权限表';

-- ==================== Seed Data ====================

-- Departments
INSERT INTO sys_dept (id, dept_name, parent_id, order_num, leader, status) VALUES
(1, 'OA科技', 0, 1, '管理员', 0),
(2, '技术部', 1, 1, '张三', 0),
(3, '市场部', 1, 2, '李四', 0),
(4, '财务部', 1, 3, '王五', 0),
(5, '人事部', 1, 4, '赵六', 0);

-- Roles
INSERT INTO sys_role (id, role_name, role_key, role_sort, status) VALUES
(1, '超级管理员', 'admin', 1, 0),
(2, '普通用户', 'common', 2, 0),
(3, '部门经理', 'manager', 3, 0);

-- Users (password is BCrypt hash of "admin123")
INSERT INTO sys_user (id, username, password, nickname, email, phone, sex, status, dept_id) VALUES
(1, 'admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '超级管理员', 'admin@oaflow.com', '13800000001', 0, 0, 1),
(2, 'zhangsan', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '张三', 'zhangsan@oaflow.com', '13800000002', 0, 0, 2),
(3, 'lisi', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '李四', 'lisi@oaflow.com', '13800000003', 1, 0, 3);

-- User-Role relations
INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1),
(2, 2),
(2, 3),
(3, 2);

-- Posts
INSERT INTO sys_post (id, post_code, post_name, post_sort, status) VALUES
(1, 'ceo', '董事长', 1, 0),
(2, 'manager', '项目经理', 2, 0),
(3, 'developer', '开发工程师', 3, 0),
(4, 'hr', '人事专员', 4, 0);

-- User-Post relations
INSERT INTO sys_user_post (user_id, post_id) VALUES
(1, 1),
(2, 3),
(3, 2);

-- Menus
INSERT INTO sys_menu (id, menu_name, parent_id, order_num, path, component, perms, menu_type, visible, status, icon) VALUES
-- Top level directories
(1, '系统管理', 0, 1, 'system', NULL, NULL, 0, 0, 0, 'Setting'),
(2, '流程管理', 0, 2, 'workflow', NULL, NULL, 0, 0, 0, 'Operation'),

-- System management menus
(100, '用户管理', 1, 1, 'user', 'system/user/index', 'system:user:list', 1, 0, 0, 'User'),
(101, '角色管理', 1, 2, 'role', 'system/role/index', 'system:role:list', 1, 0, 0, 'UserFilled'),
(102, '菜单管理', 1, 3, 'menu', 'system/menu/index', 'system:menu:list', 1, 0, 0, 'Menu'),
(103, '部门管理', 1, 4, 'dept', 'system/dept/index', 'system:dept:list', 1, 0, 0, 'OfficeBuilding'),
(104, '岗位管理', 1, 5, 'post', 'system/post/index', 'system:post:list', 1, 0, 0, 'Briefcase'),

-- Workflow management menus
(200, '流程设计', 2, 1, 'design', 'workflow/design/index', 'workflow:design:list', 1, 0, 0, 'EditPen'),
(201, '流程分类', 2, 2, 'category', 'workflow/category/index', 'workflow:category:list', 1, 0, 0, 'Folder'),
(202, '我的任务', 2, 3, 'task', 'workflow/task/index', 'workflow:task:list', 1, 0, 0, 'Document'),

-- User management buttons
(1001, '用户新增', 100, 1, '', NULL, 'system:user:add', 2, 0, 0, NULL),
(1002, '用户修改', 100, 2, '', NULL, 'system:user:edit', 2, 0, 0, NULL),
(1003, '用户删除', 100, 3, '', NULL, 'system:user:remove', 2, 0, 0, NULL),
(1004, '重置密码', 100, 4, '', NULL, 'system:user:resetPwd', 2, 0, 0, NULL),

-- Role management buttons
(1011, '角色新增', 101, 1, '', NULL, 'system:role:add', 2, 0, 0, NULL),
(1012, '角色修改', 101, 2, '', NULL, 'system:role:edit', 2, 0, 0, NULL),
(1013, '角色删除', 101, 3, '', NULL, 'system:role:remove', 2, 0, 0, NULL),

-- Menu management buttons
(1021, '菜单新增', 102, 1, '', NULL, 'system:menu:add', 2, 0, 0, NULL),
(1022, '菜单修改', 102, 2, '', NULL, 'system:menu:edit', 2, 0, 0, NULL),
(1023, '菜单删除', 102, 3, '', NULL, 'system:menu:remove', 2, 0, 0, NULL),

-- Dept management buttons
(1031, '部门新增', 103, 1, '', NULL, 'system:dept:add', 2, 0, 0, NULL),
(1032, '部门修改', 103, 2, '', NULL, 'system:dept:edit', 2, 0, 0, NULL),
(1033, '部门删除', 103, 3, '', NULL, 'system:dept:remove', 2, 0, 0, NULL),

-- Post management buttons
(1041, '岗位新增', 104, 1, '', NULL, 'system:post:add', 2, 0, 0, NULL),
(1042, '岗位修改', 104, 2, '', NULL, 'system:post:edit', 2, 0, 0, NULL),
(1043, '岗位删除', 104, 3, '', NULL, 'system:post:remove', 2, 0, 0, NULL),

-- Workflow design buttons
(2001, '流程新增', 200, 1, '', NULL, 'workflow:design:add', 2, 0, 0, NULL),
(2002, '流程修改', 200, 2, '', NULL, 'workflow:design:edit', 2, 0, 0, NULL),
(2003, '流程删除', 200, 3, '', NULL, 'workflow:design:remove', 2, 0, 0, NULL),
(2004, '流程部署', 200, 4, '', NULL, 'workflow:design:deploy', 2, 0, 0, NULL),
(2005, '流程权限', 200, 5, '', NULL, 'workflow:design:permission', 2, 0, 0, NULL);

-- Role-Menu relations (admin has all menus)
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(1, 1), (1, 2), (1, 100), (1, 101), (1, 102), (1, 103), (1, 104),
(1, 200), (1, 201), (1, 202),
(1, 1001), (1, 1002), (1, 1003), (1, 1004),
(1, 1011), (1, 1012), (1, 1013),
(1, 1021), (1, 1022), (1, 1023),
(1, 1031), (1, 1032), (1, 1033),
(1, 1041), (1, 1042), (1, 1043),
(1, 2001), (1, 2002), (1, 2003), (1, 2004), (1, 2005),
(2, 2), (2, 202),
(3, 2), (3, 200), (3, 201), (3, 202), (3, 2001), (3, 2002), (3, 2003), (3, 2004);

-- Workflow categories
INSERT INTO wf_category (id, category_name, category_code, order_num) VALUES
(1, '请假审批', 'leave', 1),
(2, '报销审批', 'expense', 2),
(3, '采购审批', 'purchase', 3),
(4, '合同审批', 'contract', 4);

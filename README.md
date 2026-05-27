# OA Flow - 流程管理审批系统

基于 Spring Cloud Alibaba + MyBatis-Plus + Flowable + Vue 3 的流程管理审批系统。

## 技术栈

### 后端
- Spring Boot 3.2.4
- Spring Cloud 2023.0.1
- Spring Cloud Alibaba 2023.0.1.0
- MyBatis-Plus 3.5.6
- Flowable 7.0.1
- MySQL 8.0
- Redis 7
- Nacos 2.3.1

### 前端
- Vue 3.4
- Vite 5
- Element Plus 2.7
- Pinia
- bpmn-js 17 (流程设计器)
- Vue Router 4

## 项目结构

```
oa-flow/
├── oa-common/          # 公共模块
├── oa-gateway/         # 网关服务 (8080)
├── oa-auth/            # 认证服务 (9100)
├── oa-system/          # 系统管理服务 (9200)
├── oa-workflow/        # 流程管理服务 (9300)
├── oa-ui/              # 前端项目 (80/3000)
└── docker/             # Docker配置
```

## 快速启动

### Docker Compose 一键启动

```bash
docker-compose up -d --build
```

启动完成后访问: http://localhost

### 本地开发

#### 前置条件
- JDK 17+
- Maven 3.9+
- Node.js 18+
- MySQL 8.0
- Redis 7
- Nacos 2.x

#### 后端启动
```bash
# 编译
mvn clean package -DskipTests

# 按顺序启动
java -jar oa-gateway/target/oa-gateway-1.0.0.jar
java -jar oa-auth/target/oa-auth-1.0.0.jar
java -jar oa-system/target/oa-system-1.0.0.jar
java -jar oa-workflow/target/oa-workflow-1.0.0.jar
```

#### 前端启动
```bash
cd oa-ui
npm install
npm run dev
```

访问: http://localhost:3000

## 默认账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | admin123 | 超级管理员 |
| zhangsan | admin123 | 普通用户/部门经理 |
| lisi | admin123 | 普通用户 |

## 功能模块

### 系统管理 (RBAC)
- 用户管理: CRUD、分配角色/岗位、重置密码、状态切换
- 角色管理: CRUD、分配菜单权限
- 菜单管理: 目录/菜单/按钮三级管理
- 部门管理: 树形结构部门
- 岗位管理: 岗位CRUD

### 流程管理
- 流程设计: 基于bpmn-js画布设计器、节点配置、流程配置
- 流程部署: 一键部署到Flowable引擎
- 流程模拟: 动画展示流程流转过程
- XML管理: 导入/查看/编辑BPMN XML
- 流程分类: 分类管理
- 权限控制: 按角色配置流程使用权限
- 我的任务: 待办任务审批

## 服务端口

| 服务 | 端口 |
|------|------|
| Gateway | 8080 |
| Auth | 9100 |
| System | 9200 |
| Workflow | 9300 |
| Nacos | 8848 |
| MySQL | 3306 |
| Redis | 6379 |
| UI | 80 |

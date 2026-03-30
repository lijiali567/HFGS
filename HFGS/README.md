# 个人健康饮食计划系统

基于 Spring Boot + Vue + MySQL 的健康饮食管理系统。

## 功能模块

- **用户模块**：注册、登录、健康信息管理（身高、体重、年龄、性别、运动量）、BMI 自动计算
- **食物管理**：管理员可增删改查食物信息（名称、热量、蛋白质、脂肪、碳水）
- **饮食计划**：根据 BMI 自动生成减脂/增肌/维持方案，支持自定义修改与保存
- **营养分析**：每日摄入统计，热量趋势图、三大营养素比例图
- **管理员**：用户管理、食物数据维护

## 技术栈

- 后端：Spring Boot 4、Spring Security、JWT、Spring Data JPA
- 前端：Vue 3、Vite、Element Plus、ECharts、Pinia
- 数据库：MySQL 8

## 快速开始

### 1. 数据库

创建数据库并执行初始化脚本：

```bash
mysql -u root -p < sql/init.sql
```

或手动创建数据库 `hfgs`，修改 `application.properties` 中的数据库连接信息。

### 2. 后端

```bash
cd d:\java\HFGS
mvn spring-boot:run
```

后端默认运行在 http://localhost:8080

### 3. 前端

```bash
cd d:\java\HFGS\frontend
npm install
npm run dev
```

前端默认运行在 http://localhost:5173，已配置代理转发 `/api` 到后端。

### 4. 默认账号

- 管理员：`admin` / `admin123`
- 普通用户需自行注册

## 配置说明

- `application.properties`：数据库连接、JWT 密钥等
- `frontend/vite.config.ts`：开发代理配置

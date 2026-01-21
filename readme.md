# 📚 Library Management System (OpenGauss Version)

这是一个基于 **Spring Boot 3** 和 **OpenGauss** 数据库构建的最小化图书管理系统 (MVP)。

本项目严格遵循 5 张表的 ER 模型设计，实现了用户登录、图书借阅、归还的核心业务逻辑。

本项目采用前后端不分离的架构设计，开箱即用。

## 🛠 技术栈

* **开发语言**: Java 17
* **核心框架**: Spring Boot 3.2.5
* **ORM 框架**: MyBatis-Plus 3.5.7
* **数据库**: OpenGauss 3.1.0 (Docker 部署)
* **数据库驱动**: opengauss-jdbc 3.0.0
* **构建工具**: Maven

## 🗄️ 数据库设计

系统包含以下 5 张核心表：

| 表名 | 实体类 | 描述 | 关键字段 |
| :--- | :--- | :--- | :--- |
| `category` | `Category` | 图书分类 | `category_id` (PK), `name` |
| `book` | `Book` | 图书编目信息 | `book_id` (PK), `isbn`, `category_id` (FK) |
| `book_copy` | `BookCopy` | 馆藏实体副本 | `copy_id` (PK), `book_id` (FK), `status` (available/borrowed) |
| `app_user` | `AppUser` | 用户信息 | `user_id` (PK), `username`, `is_admin` |
| `loan` | `Loan` | 借阅记录流水 | `loan_id` (PK), `user_id`, `copy_id`, `status` (ongoing/returned) |

## 🚀 快速开始
仅适用于MAC环境，其他环境请自行探索
### 1. 启动数据库 (Docker)并初始化数据
参考opengauss-start.md文件
### 2. 修改配置文件
打开 src/main/resources/application.yml，确保配置如下：

```spring:
datasource:
    driver-class-name: org.opengauss.Driver
    url: jdbc:opengauss://localhost:5432/library_db?currentSchema=public&useSSL=false
    username: gaussdb
    password: Library@123
```
### 3. 运行项目
使用idea运行`LibraryManagementSystemApplication.java`

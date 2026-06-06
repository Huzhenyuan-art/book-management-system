# 图书管理系统 (Book Management System)

一个基于现代化技术栈开发的简易图书管理系统，采用前后端分离架构，支持完整的图书 CRUD、用户权限控制、图书借阅与归还等功能。

## 🛠 技术栈
- **前端**: Vue 3 + Vite + Element Plus + Axios + Vue Router + Pinia
- **后端**: Java 8 + Spring Boot 2.7 + MyBatis-Plus + Spring Security + JWT
- **数据库**: MySQL 8.0.12
- **部署**: Docker + Docker Compose

## 🚀 启动指南 (How to Run)
1. 确保已安装并启动 Docker 和 Docker Desktop。
2. 在项目根目录下执行：
   ```bash
   docker compose up --build
   ```
3. 等待容器启动完成（首次启动需下载镜像并编译，可能需要几分钟）。

## 🔗 服务地址 (Services)
- **前端页面**: http://localhost:33471
- **后端接口**: http://localhost:13471
- **数据库**: localhost:3471 (user: root / pass: root)

## 🧪 测试账号
- **管理员**: `admin` / `admin`
- **普通用户**: `user` / `admin`

## ✅ 核心功能验证 (Verification)
1. **登录**: 使用 `admin` 账号登录。
2. **图书管理**: 在“图书管理”页面，点击“新增图书”，填写表单并提交。
3. **借阅图书**: 在“图书管理”页面，定位到一本图书，点击“借阅”并确认。
4. **归还图书**: 在“借阅管理”页面，找到未归还的记录，点击“归还”。
5. **用户管理**: 切换到“用户管理”页面（仅限管理员），查看或编辑用户信息。

## ⚠️ 注意事项
- 所有表单提交均包含校验，非法输入将通过 UI 提示。
- 删除操作配有二次确认弹窗。
- 前后端联调已通过 Docker 网络（使用服务名）实现。

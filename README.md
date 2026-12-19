# 校园失物招领与认领审核管理系统

**Campus Lost and Found & Claim Review Management System**

Spring Boot 3 + MyBatis-Plus + MySQL 后端，Vue 3 + Element Plus 管理前端，Uniapp 移动端。
同一选题、同一后端：PC 端用于《软件工程综合实践》，移动端用于《软件开发项目实训》。

核心流程：发布招领启事 → 失主提交认领申请（填凭证）→ 管理员审核（可向申请人追问补充材料）→ 消息通知 → 线下归还 → 启事归档。

## 目录结构
```
backend/    Spring Boot 后端（端口 8080）
frontend/   Vue 3 + Element Plus + Vite 管理前端（端口 5173）
mobile/     Uniapp（Vue3）移动端（HBuilderX 打开）
数据库脚本：backend/src/main/resources/sql/{schema.sql,data.sql}
```

## 环境要求
- JDK 17+、Maven 3.8+、MySQL 8+
- Node.js 18+（前端）、HBuilderX（移动端）

## 配置说明（敏感信息已脱敏）
数据库密码与 JWT 密钥不在配置文件中明文存储，通过环境变量读取（有默认值，本地可直接跑）。
真实部署时设置环境变量：

```bash
export DB_URL="jdbc:mysql://localhost:3306/campus_lostfound?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai"
export DB_USERNAME=root
export DB_PASSWORD=你的数据库密码
export JWT_SECRET=一个足够长的随机字符串
```

Windows PowerShell 用 `$env:DB_PASSWORD="..."` 设置。

## 启动步骤
1. 建库：MySQL 执行 `backend/src/main/resources/sql/schema.sql` 和 `data.sql`
2. 启动后端：`cd backend && mvn spring-boot:run`，访问 `http://localhost:8080`
3. 启动前端：`cd frontend && npm install && npm run dev`，访问 `http://localhost:5173`
4. 移动端：HBuilderX 打开 `mobile`，运行到浏览器(H5)/手机/模拟器（页面入口为 `pages/login/login`）
   - H5：`utils/request.js` 自动使用当前页面主机名访问 8080 端口
   - 真机 USB 调试（推荐）：手机开启 USB 调试并连接电脑后，先执行 `adb reverse tcp:8080 tcp:8080`，App 端默认通过 `127.0.0.1:8080` 访问电脑后端
   - 同一 Wi-Fi 调试：把 `mobile/utils/request.js` 里 APP-PLUS 的 `BASE_URL` 改为电脑局域网 IP（如 `http://192.168.1.10:8080`），并放行防火墙 8080 端口

## 测试账号（教学演示用，非真实凭据）
- 管理员：admin / 123456
- 普通用户：student / 123456
- 密码在 `data.sql` 中以 BCrypt 哈希存储（不可逆）；部署真实环境时请删除这些演示账号。

## 接口数量
后端共 25 个 RESTful 接口，详见 `接口对接说明.md`。

# 起点 · 大学生创业平台

一个面向高校学生、导师和管理员的三端创业项目协作平台。项目按需求文档实现前后端分离架构，同时提供单 Jar 部署方式：前端构建产物会合并进 Spring Boot，启动一个服务即可访问完整系统。

## 在线地址

- 固定公网入口（前端 + 后端 API）：https://wine1133.github.io/campus-launch-platform/
- 当前直连地址：由 `.runtime/public-url.txt` 自动维护
- GitHub 仓库：https://github.com/wine1133/campus-launch-platform
- GitHub Pages 前端入口：https://wine1133.github.io/campus-launch-platform/

> 公网预览依赖当前电脑保持开机、网络可用。GitHub Pages 是固定入口，`scripts/watch-public.ps1` 会在隧道断开时自动重连，并把新的 API 地址写回 GitHub Pages。

## 为什么不是普通后台模板

前端按 `frontend-design` skill 做了独立视觉设计，主题是“校园创业发射台”：

- 暖白纸张底色、深海军蓝、电光蓝与珊瑚橙
- 项目轨道图作为首页核心记忆点
- 衬线中文标题 + 高可读正文
- 公开站采用杂志式项目叙事，后台保持高密度但清楚的工作台布局
- 完整响应式、键盘焦点、减少动态效果偏好支持

## 功能范围

### 学生

- 注册、登录、个人资料、修改密码
- 首页轮播、分类项目、热门项目、赛事与公告
- 项目搜索、筛选、详情、收藏、报名
- 创业问答发布、回复、查看讨论
- 任务列表、任务详情、成果摘要与文件提交
- 我的报名、我的收藏、我的问答

### 导师

- 导师认证材料提交与审核状态
- 创建、编辑、删除自己的创业项目
- 查看并审核项目报名
- 发布、编辑、结束和删除任务
- 查看并审核学生成果
- 导师工作台数据概览

### 管理员

- 用户、学生、导师、管理员账号管理
- 创业类别、项目、赛事、公告、宣传、轮播图管理
- 报名、收藏、任务、成果、问答、回复、认证、成员管理
- 项目与报名审核
- ECharts 数据统计：项目分类、报名状态、项目新增趋势
- 公告发布与平台内容维护

## 技术栈

- 后端：Spring Boot 3.3.5、MyBatis 3、Hutool、JWT、BCrypt
- 前端：Vue 3、Vite、Element Plus、Vue Router、Axios、Pinia、ECharts
- 数据库：MySQL 8（兼容 MySQL 5.7 的大部分语法）
- 构建：Maven 3.8+、JDK 17、Node.js 18+

## 数据库

初始化脚本：`database/schema.sql`

共 15 张表：

1. `sys_user`：学生、导师、管理员统一账号
2. `category`：创业类别
3. `project`：创业项目
4. `project_member`：项目成员
5. `competition`：大赛与活动
6. `registration`：项目/赛事报名
7. `favorite`：项目收藏
8. `task`：导师任务
9. `task_submission`：任务成果
10. `question`：创业问答
11. `answer`：问答回复
12. `announcement`：通知公告
13. `promotion`：创业宣传
14. `banner`：首页轮播
15. `certification`：导师认证

初始化脚本会重建 `campus_startup` 数据库并写入演示数据。执行前请确认没有需要保留的同名数据库。

```powershell
Get-Content -Raw -Encoding UTF8 database\schema.sql | mysql --host=127.0.0.1 --port=3306 --user=root --password=root --default-character-set=utf8mb4
```

默认数据库连接配置在 `backend/src/main/resources/application.yml`：

```yaml
username: root
password: root
```

生产环境请改用环境变量或外部配置，并替换 JWT 密钥。

## 本地启动

### 1. 启动数据库

启动本机 MySQL，并执行上面的初始化命令。

### 2. 构建并启动后端

```powershell
cd backend
mvn -DskipTests package
& 'D:\java\jdk-17\bin\java.exe' -jar target\campus-launch-1.0.0.jar
```

如果你的 `JAVA_HOME` 已正确指向 JDK 17，也可以直接：

```powershell
mvn spring-boot:run
```

### 3. 开发前端

```powershell
cd frontend
npm install
npm run dev
```

访问 `http://localhost:5173`。Vite 会把 `/api` 和 `/uploads` 代理到 `http://localhost:8080`。

### 4. 单服务生产构建

```powershell
cd frontend
npm run build
Copy-Item -Path 'dist\*' -Destination '..\backend\src\main\resources\static' -Recurse -Force
cd ..\backend
mvn -DskipTests package
java -jar target\campus-launch-1.0.0.jar
```

访问 `http://localhost:8080`。

## 演示账号

所有演示账号密码均为 `123456`。

| 角色 | 用户名 | 姓名 |
| --- | --- | --- |
| 学生 | `student1` | 许知夏 |
| 学生 | `student2` | 江屿 |
| 导师 | `teacher1` | 陈思源 |
| 导师 | `teacher2` | 林若岚 |
| 管理员 | `admin` | 周明远 |

## 公网预览

后台守护模式：

```powershell
pwsh -NoProfile -ExecutionPolicy Bypass -File .\scripts\watch-public.ps1
```

守护脚本会：

1. 检查 8080 端口并启动 Spring Boot Jar
2. 等待 `/api/health` 返回正常
3. 后台启动 localhost.run SSH 隧道
4. 把当前公网地址写入 `.runtime/public-url.txt`
5. 隧道断开时自动重连
6. 隧道地址变化时自动更新并推送 GitHub Pages 的 `config.js`

停止预览：

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\stop-public.ps1
```

注意：免费隧道不是生产 SLA。电脑关机、休眠或断网时后端无法访问；恢复后会由守护进程自动重连。若需要真正 24×7 的稳定服务，应使用正式云服务器、带账号的 Cloudflare Named Tunnel，或部署到 Railway/Render/Fly.io 等平台。

## 主要接口

- `POST /api/auth/login`：登录
- `POST /api/auth/register`：学生注册
- `GET /api/auth/me`：当前用户
- `PUT /api/auth/profile`：更新资料
- `PUT /api/auth/password`：修改密码
- `GET /api/public/home`：首页聚合数据
- `GET /api/public/projects`：项目搜索
- `GET /api/public/projects/{id}`：项目详情
- `GET /api/public/competitions`：赛事列表
- `GET /api/public/questions`：问答列表
- `GET /api/public/announcements`：公告列表
- `GET /api/public/promotions`：创业故事列表
- `GET /api/student/dashboard`：学生工作台
- `GET /api/teacher/dashboard`：导师工作台
- `GET /api/admin/dashboard`：管理员工作台
- `POST /api/upload`：认证用户文件上传

## 目录结构

```text
.
├─ backend/                 Spring Boot 后端
│  ├─ src/main/java/        Controller、Mapper、鉴权、公共组件
│  ├─ src/main/resources/   配置与前端生产产物
│  └─ data/uploads/         上传文件目录
├─ frontend/                Vue 3 前端
│  └─ src/
│     ├─ api/               Axios 封装
│     ├─ components/        公共组件
│     ├─ layouts/           公开站与工作台布局
│     ├─ router/            路由与角色守卫
│     ├─ stores/            登录状态
│     ├─ styles/            设计令牌与全局样式
│     └─ views/             页面
├─ database/schema.sql      数据库结构 + 演示数据
├─ scripts/                 本地/公网启动脚本
└─ README.md
```

## 安全说明

这是一个可运行的课程/展示项目，公网预览前至少应完成以下事项：

- 修改默认管理员密码
- 替换 `app.jwt.secret`
- 不要把真实数据库密码提交到公开仓库
- 为上传文件增加病毒扫描、对象存储与访问控制
- 将 CORS 从通配符限制为具体域名
- 为登录增加限流、验证码和审计日志
- 对富文本内容做服务端 HTML 白名单清洗

## License

仅用于学习、课程展示与项目原型。第三方图片来自 Unsplash，演示头像来自 DiceBear。

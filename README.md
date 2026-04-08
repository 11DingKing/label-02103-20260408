# 后台管理系统 Admin Pro

基于 Vue 3 + Ant Design Vue + Spring Boot 3 的企业级全栈后台管理系统。

![Vue](https://img.shields.io/badge/Vue-3.4-brightgreen)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-green)
![Ant Design Vue](https://img.shields.io/badge/Ant%20Design%20Vue-4.x-blue)
![License](https://img.shields.io/badge/License-MIT-yellow)

## 🚀 快速开始

### 方式一：Docker 一键启动（推荐）

确保已安装 [Docker](https://www.docker.com/) 和 Docker Compose。

```bash
# 克隆项目后，在项目根目录执行
docker-compose up --build -d

# 查看容器状态
docker-compose ps

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down
```

启动成功后访问：
- 🌐 **前端地址**: http://localhost:8081
- 🔧 **后端API**: http://localhost:8080

### 方式二：本地开发环境

**环境要求：**
- Node.js 18+
- Java 17+
- Maven 3.8+

**后端启动：**
```bash
cd backend
mvn spring-boot:run
```

**前端启动：**
```bash
cd frontend-admin
npm install
npm run dev
```

---

## 🔐 测试账号

| 角色 | 用户名 | 密码 | 说明 |
|------|--------|------|------|
| 管理员 | admin | admin123 | 拥有所有权限 |
---

## ✨ 功能特性

### 用户管理
- 用户列表展示（分页、搜索）
- 添加用户（用户名、密码必填，邮箱/手机号选填并校验格式）
- 编辑用户（密码可选，留空不修改）
- 删除用户（admin 账号不可删除）
- 角色管理（管理员/普通用户）
- 状态管理（正常/禁用）

### 商品管理
- 商品列表展示（分页、搜索、分类筛选）
- 添加商品（名称、价格、库存必填）
- 编辑商品（价格、库存可选）
- 删除商品
- 图片上传（支持 JPG/PNG，最大 10MB）
- 商品状态（在售/下架）
- 库存状态显示（高/中/低）

### 分类管理
- 分类列表展示（分页、搜索）
- 添加分类（名称必填，支持描述和排序）
- 编辑分类
- 删除分类（有商品使用时禁止删除）
- 分类状态（启用/禁用）
- 商品管理自动关联分类数据

### 仪表盘
- 统计卡片（用户数、商品数、分类数、库存总值）
- 数字动画效果
- 最近用户/热门商品列表
- 空状态 UI 展示

### 系统功能
- JWT Token 认证（密钥通过环境变量配置）
- BCrypt 密码加密
- CORS 安全策略（可配置允许的域名）
- 内存缓存优化（减少文件 IO）
- 响应式布局
- 现代化 UI 设计

---

## 📋 质检测试指南

### 一、功能测试清单

#### 1. 登录认证测试
- [ ] 使用正确账号密码登录 → 应成功跳转到仪表盘
- [ ] 使用错误密码登录 → 应提示"用户名或密码错误"
- [ ] 使用禁用账号(wangwu)登录 → 应提示"账号已被禁用"
- [ ] 空用户名/密码提交 → 应有表单验证提示
- [ ] 点击退出登录 → 应返回登录页

#### 2. 仪表盘测试
- [ ] 查看统计数据 → 用户数、商品数、分类数、库存总值应正确显示
- [ ] 数字动画效果 → 统计数字应有从0递增的动画
- [ ] 最近用户/商品列表 → 应显示最新5条数据
- [ ] 空状态显示 → 无数据时应显示空状态 UI
- [ ] 点击"查看全部" → 应跳转到对应管理页面

#### 3. 用户管理测试
- [ ] 查看用户列表 → 应显示所有用户（初始6个）
- [ ] 搜索用户 → 输入"zhang"应筛选出zhangsan
- [ ] 添加用户 → 用户名、密码必填（显示红色*号）
- [ ] 添加用户 → 邮箱/手机号选填，填写时校验格式
- [ ] 编辑用户 → 密码可选（不显示*号），留空不修改
- [ ] 删除用户 → 删除普通用户，应成功
- [ ] 删除管理员 → 尝试删除admin，应被禁止

#### 4. 商品管理测试
- [ ] 查看商品列表 → 初始为空
- [ ] 搜索商品 → 按名称搜索
- [ ] 分类筛选 → 选择分类筛选商品（需先添加分类）
- [ ] 添加商品 → 名称、价格、库存必填（显示红色*号）
- [ ] 编辑商品 → 价格、库存可选（不显示*号）
- [ ] 图片上传 → 支持 JPG/PNG，最大 10MB
- [ ] 图片预览 → 上传后显示预览，hover 显示更换按钮
- [ ] 删除商品 → 删除商品，应成功

#### 5. 分类管理测试
- [ ] 查看分类列表 → 初始为空
- [ ] 搜索分类 → 按名称搜索
- [ ] 添加分类 → 名称必填
- [ ] 编辑分类 → 修改名称、描述、排序、状态
- [ ] 删除分类 → 无商品使用时可删除
- [ ] 删除分类 → 有商品使用时应提示无法删除

#### 6. 分页功能测试
- [ ] 切换每页条数 → 10/20/50/100条
- [ ] 翻页功能 → 上一页、下一页、跳转指定页
- [ ] 总数显示 → 应显示"共 X 条记录"

### 二、界面交互测试

- [ ] 页面切换动画 → 应有平滑过渡效果
- [ ] 表格悬停效果 → 行悬停应有高亮
- [ ] 按钮悬停效果 → 应有颜色/阴影变化
- [ ] 弹窗动画 → 打开/关闭应有动画
- [ ] 消息提示 → 操作成功/失败应有Toast提示
- [ ] 响应式布局 → 缩小浏览器窗口应自适应

### 三、数据验证测试

- [ ] 刷新页面 → 数据应保持不变（持久化）
- [ ] 重启Docker → 数据应保持不变
- [ ] 并发操作 → 多标签页同时操作应正常

---

## 🧪 运行自动化测试

### 后端测试

```bash
cd backend

# 运行所有测试
mvn test

# 运行指定测试类
mvn test -Dtest=UserServiceTest
mvn test -Dtest=ProductServiceTest
mvn test -Dtest=AuthServiceTest

# 运行集成测试
mvn test -Dtest=*IntegrationTest

# 生成测试报告
mvn test surefire-report:report
```

### 前端测试

```bash
cd frontend-admin

# 安装依赖
npm install

# 运行所有测试
npm test

# 监听模式
npm run test:watch

# 生成覆盖率报告
npm run test:coverage
```

---

## 📊 初始化数据说明

### 用户数据 (6条)
| 用户名 | 角色 | 状态 | 邮箱 |
|--------|------|------|------|
| admin | 管理员 | 正常 | admin@company.com |
| zhangsan | 用户 | 正常 | zhangsan@company.com |
| lisi | 用户 | 正常 | lisi@company.com |
| wangwu | 用户 | 禁用 | wangwu@company.com |
| zhaoliu | 管理员 | 正常 | zhaoliu@company.com |
| sunqi | 用户 | 正常 | sunqi@company.com |

### 分类数据
初始为空，可通过分类管理页面添加。

### 商品数据
初始为空，可通过商品管理页面添加（需先添加分类）。

---

## 🏗️ 项目结构

```
├── backend/                    # 后端 Spring Boot 项目
│   ├── src/main/java/com/admin/
│   │   ├── controller/        # REST 控制器
│   │   ├── service/           # 业务逻辑层
│   │   ├── repository/        # 数据访问层
│   │   ├── entity/            # 实体类
│   │   ├── dto/               # 数据传输对象
│   │   ├── config/            # 配置类
│   │   ├── exception/         # 异常处理
│   │   ├── interceptor/       # 拦截器
│   │   ├── aspect/            # AOP切面(日志)
│   │   └── util/              # 工具类
│   ├── src/main/resources/
│   │   ├── data/              # JSON 数据文件
│   │   └── application.yml    # 配置文件
│   ├── src/test/              # 测试代码
│   ├── Dockerfile
│   └── pom.xml
│
├── frontend-admin/            # 前端 Vue 3 项目
│   ├── src/
│   │   ├── api/              # API 接口封装
│   │   ├── components/       # 公共组件
│   │   ├── views/            # 页面组件
│   │   ├── stores/           # Pinia 状态管理
│   │   ├── router/           # 路由配置
│   │   └── styles/           # 全局样式
│   ├── Dockerfile
│   └── package.json
│
├── docs/                      # 项目文档
├── docker-compose.yml         # Docker 编排配置
└── README.md
```

---

## 🔌 API 接口文档

### 认证接口
| 方法 | 路径 | 描述 |
|------|------|------|
| POST | /api/auth/login | 用户登录 |
| POST | /api/auth/logout | 用户登出 |
| GET | /api/auth/info | 获取当前用户信息 |

### 用户管理
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/users | 获取用户列表(支持分页、搜索) |
| GET | /api/users/{id} | 获取用户详情 |
| POST | /api/users | 创建用户 |
| PUT | /api/users/{id} | 更新用户 |
| DELETE | /api/users/{id} | 删除用户 |

### 商品管理
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/products | 获取商品列表(支持分页、搜索、分类筛选) |
| GET | /api/products/{id} | 获取商品详情 |
| POST | /api/products | 创建商品 |
| PUT | /api/products/{id} | 更新商品 |
| DELETE | /api/products/{id} | 删除商品 |

### 分类管理
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/categories | 获取分类列表(支持分页、搜索) |
| GET | /api/categories/active | 获取启用的分类列表 |
| GET | /api/categories/{id} | 获取分类详情 |
| POST | /api/categories | 创建分类 |
| PUT | /api/categories/{id} | 更新分类 |
| DELETE | /api/categories/{id} | 删除分类 |

### 文件上传
| 方法 | 路径 | 描述 |
|------|------|------|
| POST | /api/files/upload | 上传图片文件 |
| GET | /api/files/{filename} | 获取上传的文件 |

### 健康检查
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/health | 服务健康检查 |

---

## ⚙️ 环境变量配置

| 变量名 | 描述 | 默认值 |
|--------|------|--------|
| JWT_SECRET | JWT 签名密钥 | change-this-secret-in-production |
| JWT_EXPIRATION | JWT 过期时间(毫秒) | 86400000 |
| CORS_ALLOWED_ORIGINS | 允许的跨域来源 | http://localhost:5173,http://localhost:8081 |
| APP_DATA_PATH | 数据文件存储路径 | ./data |
| APP_UPLOAD_PATH | 上传文件存储路径 | ./uploads |

---

## 🛠️ 技术栈

**前端：**
- Vue 3.4 + Composition API
- Vite 5 构建工具
- Ant Design Vue 4.x UI组件库
- Pinia 状态管理
- Vue Router 4 路由
- Axios HTTP客户端
- SCSS 样式预处理

**后端：**
- Java 17
- Spring Boot 3.2
- JWT 认证
- BCrypt 密码加密
- JSON 文件存储（带内存缓存和读写锁保护）
- AOP 日志切面

**安全特性：**
- BCrypt 密码哈希存储
- ReentrantReadWriteLock 并发控制
- 原子性读写操作（防止并发数据竞争）
- UserResponseDTO 数据隔离（API 不暴露密码字段）
- 自定义异常处理机制
- JWT Token 认证（密钥通过环境变量配置）
- CORS 安全策略（可配置允许的域名）
- 内存缓存优化（带文件修改时间校验）

**测试：**
- JUnit 5 + Mockito (后端)
- Vitest + Vue Test Utils (前端)

**部署：**
- Docker + Docker Compose
- Nginx 反向代理

---

## ❓ 常见问题

### Q: Docker 启动失败？
```bash
# 清理旧容器和镜像
docker-compose down -v
docker system prune -f

# 重新构建
docker-compose up --build -d
```

### Q: 端口被占用？
修改 `docker-compose.yml` 中的端口映射：
```yaml
ports:
  - "8082:8080"  # 后端改为8082
  - "8083:80"    # 前端改为8083
```

### Q: 数据如何重置？
```bash
# 停止服务并删除数据卷
docker-compose down -v

# 重新启动（会使用初始数据）
docker-compose up --build -d
```

### Q: 如何查看后端日志？
```bash
docker-compose logs -f backend
```

### Q: 商品分类下拉框为空？
需要先在"分类管理"页面添加分类，然后商品管理的分类下拉框才会显示数据。

---

## 📄 License

MIT License

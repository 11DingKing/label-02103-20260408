# 后台管理系统 - 项目设计文档

## 1. 系统架构

```mermaid
flowchart TD
    subgraph Frontend["前端 (Vue 3 + Ant Design Vue)"]
        A[用户界面] --> B[Pinia Store]
        B --> C[Axios API]
    end
    
    subgraph Backend["后端 (Spring Boot 3)"]
        D[Controller] --> E[Service]
        E --> F[Repository]
        F --> G[JSON File Storage]
    end
    
    C -->|HTTP REST| D
    
    subgraph Features["功能模块"]
        H[用户管理]
        I[商品管理]
        J[登录认证]
    end
```

## 2. 数据模型 (ER 图)

```mermaid
erDiagram
    USER {
        string id PK "用户ID"
        string username "用户名"
        string password "密码"
        string email "邮箱"
        string phone "手机号"
        string role "角色"
        string status "状态"
        datetime createdAt "创建时间"
        datetime updatedAt "更新时间"
    }
    
    PRODUCT {
        string id PK "商品ID"
        string name "商品名称"
        string description "商品描述"
        decimal price "价格"
        int stock "库存"
        string category "分类"
        string status "状态"
        string imageUrl "图片URL"
        datetime createdAt "创建时间"
        datetime updatedAt "更新时间"
    }
```

## 3. 接口清单

### 3.1 认证模块 (AuthController)
| 方法 | 路径 | 描述 |
|------|------|------|
| POST | /api/auth/login | 用户登录 |
| POST | /api/auth/logout | 用户登出 |
| GET | /api/auth/info | 获取当前用户信息 |

### 3.2 用户管理 (UserController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/users | 获取用户列表 |
| GET | /api/users/{id} | 获取用户详情 |
| POST | /api/users | 创建用户 |
| PUT | /api/users/{id} | 更新用户 |
| DELETE | /api/users/{id} | 删除用户 |

### 3.3 商品管理 (ProductController)
| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/products | 获取商品列表 |
| GET | /api/products/{id} | 获取商品详情 |
| POST | /api/products | 创建商品 |
| PUT | /api/products/{id} | 更新商品 |
| DELETE | /api/products/{id} | 删除商品 |

## 4. UI/UX 规范

### 4.1 色彩系统
- 主色调: `#1890ff` (Ant Design 默认蓝)
- 成功色: `#52c41a`
- 警告色: `#faad14`
- 错误色: `#ff4d4f`
- 背景色: `#f0f2f5`
- 卡片背景: `#ffffff`

### 4.2 字体规范
- 主字体: `-apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto`
- 标题字号: 20px / 16px / 14px
- 正文字号: 14px
- 辅助文字: 12px

### 4.3 间距规范
- 页面边距: 24px
- 卡片间距: 16px
- 元素间距: 8px / 16px / 24px

### 4.4 圆角规范
- 卡片圆角: 8px
- 按钮圆角: 6px
- 输入框圆角: 6px

## 5. 项目结构

```
├── backend/                    # 后端项目
│   ├── src/main/java/
│   │   └── com/admin/
│   │       ├── config/        # 配置类
│   │       ├── controller/    # 控制器
│   │       ├── service/       # 服务层
│   │       ├── repository/    # 数据访问层
│   │       ├── entity/        # 实体类
│   │       ├── dto/           # 数据传输对象
│   │       ├── exception/     # 异常处理
│   │       └── util/          # 工具类
│   └── src/main/resources/
│       ├── data/              # JSON 数据文件
│       └── application.yml
│
├── frontend-admin/            # 前端管理后台
│   ├── src/
│   │   ├── api/              # API 接口
│   │   ├── stores/           # Pinia 状态管理
│   │   ├── views/            # 页面组件
│   │   ├── components/       # 公共组件
│   │   ├── router/           # 路由配置
│   │   └── styles/           # 样式文件
│   └── package.json
│
├── docker-compose.yml
├── .gitignore
└── README.md
```

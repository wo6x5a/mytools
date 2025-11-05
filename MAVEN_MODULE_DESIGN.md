# Maven多模块重构设计

## 模块结构设计

```
tools-platform/
├── pom.xml (父POM)
├── tools-common/                    # 公共模块
│   ├── pom.xml
│   └── src/main/java/
│       └── com/toolplatform/common/
│           ├── config/             # 通用配置
│           ├── exception/          # 异常处理
│           ├── util/              # 工具类
│           ├── dto/               # 数据传输对象
│           └── enums/             # 枚举类
├── tools-core/                     # 核心模块
│   ├── pom.xml
│   └── src/main/java/
│       └── com/toolplatform/core/
│           ├── entity/            # 实体类
│           ├── repository/        # 数据访问层
│           ├── service/           # 核心业务服务
│           └── manager/           # 工具管理
├── tools-image/                    # 图片处理模块
│   ├── pom.xml
│   └── src/main/java/
│       └── com/toolplatform/image/
│           ├── controller/        # 图片处理控制器
│           ├── service/           # 图片处理服务
│           ├── dto/              # 图片相关DTO
│           └── util/             # 图片处理工具类
├── tools-text/                     # 文本处理模块
│   ├── pom.xml
│   └── src/main/java/
│       └── com/toolplatform/text/
│           ├── controller/        # 文本处理控制器
│           ├── service/           # 文本处理服务
│           ├── dto/              # 文本相关DTO
│           └── util/             # 文本处理工具类
├── tools-file/                     # 文件处理模块
│   ├── pom.xml
│   └── src/main/java/
│       └── com/toolplatform/file/
│           ├── controller/        # 文件处理控制器
│           ├── service/           # 文件处理服务
│           ├── dto/              # 文件相关DTO
│           └── util/             # 文件处理工具类
├── tools-dev/                      # 开发工具模块
│   ├── pom.xml
│   └── src/main/java/
│       └── com/toolplatform/dev/
│           ├── controller/        # 开发工具控制器
│           ├── service/           # 开发工具服务
│           ├── dto/              # 开发工具DTO
│           └── util/             # 开发工具类
├── tools-web/                      # Web层模块
│   ├── pom.xml
│   └── src/main/java/
│       └── com/toolplatform/web/
│           ├── controller/        # 通用控制器
│           ├── config/           # Web配置
│           └── interceptor/      # 拦截器
└── tools-app/                      # 应用启动模块
    ├── pom.xml
    ├── src/main/java/
    │   └── com/toolplatform/
    │       └── ToolPlatformApplication.java
    └── src/main/resources/
        ├── application.properties
        ├── static/               # 静态资源
        └── templates/            # 模板文件
```

## 模块职责说明

### 1. tools-common (公共模块)
- **职责**: 提供所有模块共用的基础功能
- **包含**: 
  - 通用工具类
  - 异常处理
  - 数据传输对象基类
  - 枚举定义
  - 通用配置

### 2. tools-core (核心模块)
- **职责**: 核心业务逻辑和数据访问
- **包含**:
  - 实体类定义
  - 数据访问层
  - 核心业务服务
  - 工具管理服务

### 3. tools-image (图片处理模块)
- **职责**: 所有图片相关的处理功能
- **包含**:
  - 图片水印
  - 图片格式转换
  - 图片压缩
  - 图片裁剪

### 4. tools-text (文本处理模块)
- **职责**: 所有文本相关的处理功能
- **包含**:
  - 文本格式化
  - 文本加密解密
  - JSON格式化

### 5. tools-file (文件处理模块)
- **职责**: 所有文件相关的处理功能
- **包含**:
  - PDF合并
  - 文件压缩解压

### 6. tools-dev (开发工具模块)
- **职责**: 开发相关的工具功能
- **包含**:
  - Base64编解码
  - URL编解码
  - 代码格式化

### 7. tools-web (Web层模块)
- **职责**: Web层通用功能
- **包含**:
  - 通用控制器
  - Web配置
  - 拦截器
  - 异常处理器

### 8. tools-app (应用启动模块)
- **职责**: 应用程序入口和资源管理
- **包含**:
  - 主启动类
  - 配置文件
  - 静态资源
  - 模板文件

## 依赖关系

```
tools-app
├── tools-web
├── tools-image
├── tools-text
├── tools-file
├── tools-dev
└── tools-core
    └── tools-common

tools-web
└── tools-common

tools-image
├── tools-core
└── tools-common

tools-text
├── tools-core
└── tools-common

tools-file
├── tools-core
└── tools-common

tools-dev
├── tools-core
└── tools-common
```

## 包命名规范

- 基础包名: `com.toolplatform`
- 模块包名: `com.toolplatform.{module}`
- 层级包名: `com.toolplatform.{module}.{layer}`

## 重构步骤

1. 创建父POM和各模块的POM文件
2. 创建新的包结构
3. 迁移现有代码到对应模块
4. 更新依赖关系
5. 调整配置文件
6. 测试模块间的依赖关系

## 优势

1. **模块化**: 功能模块清晰分离，便于维护
2. **可扩展**: 新增功能时只需添加对应模块
3. **可重用**: 各模块可独立使用或组合使用
4. **团队协作**: 不同团队可负责不同模块
5. **部署灵活**: 可选择性部署需要的模块
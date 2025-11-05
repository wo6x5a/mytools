# 图片水印工具

这是一个基于Spring Boot和Bootstrap的图片水印应用程序，允许用户上传图片并添加自定义水印。

## 功能特点

- 图片上传功能（支持JPG、PNG、GIF格式）
- 自定义水印文字内容
- 水印字体样式、大小、颜色、透明度设置
- 水印位置选择（左上角、右上角、居中、左下角、右下角）
- 实时预览水印效果
- 下载处理后的图片

## 技术栈

- 后端：Java 11、Spring Boot 2.7.14、Maven
- 前端：HTML5、CSS3、JavaScript、Bootstrap 5
- 图片处理：Java ImageIO、Thumbnailator

## 系统要求

- Java 11 或更高版本
- Maven 3.6 或更高版本

## 快速开始

1. 克隆或下载项目到本地
2. 在项目根目录运行以下命令：

```bash
mvn clean install
mvn spring-boot:run
```

3. 打开浏览器访问：`http://localhost:8080`

## 使用说明

1. 点击"浏览文件"按钮或拖拽图片到上传区域
2. 在右侧面板设置水印参数：
   - 输入水印文字
   - 选择字体样式
   - 调整字体大小
   - 选择字体颜色
   - 设置透明度
   - 选择水印位置
3. 点击"应用水印"按钮
4. 预览效果后，点击"下载"按钮保存处理后的图片

## 项目结构

```
src/
├── main/
│   ├── java/com/example/imagewatermark/
│   │   ├── config/          # 配置类
│   │   ├── controller/      # 控制器
│   │   ├── dto/             # 数据传输对象
│   │   ├── exception/       # 异常处理
│   │   ├── service/         # 服务层
│   │   └── util/            # 工具类
│   └── resources/
│       ├── static/          # 静态资源
│       │   ├── css/         # CSS样式
│       │   ├── js/          # JavaScript文件
│       │   └── images/      # 图片资源
│       ├── templates/       # Thymeleaf模板
│       └── application.properties  # 应用配置
└── test/                    # 测试代码
```

## 配置说明

应用程序配置文件位于 `src/main/resources/application.properties`，包含以下配置项：

- `server.port`: 服务器端口（默认8080）
- `spring.servlet.multipart.max-file-size`: 最大上传文件大小
- `spring.servlet.multipart.max-request-size`: 最大请求大小
- `app.upload.dir`: 上传文件存储目录
- `app.watermark.default-*`: 默认水印设置

## 安全特性

- 文件类型验证（仅允许图片格式）
- 文件大小限制（最大10MB）
- 异常处理机制
- 输入验证

## 许可证

本项目采用MIT许可证。
# IntelliJ IDEA 格式化配置

## 1. 导入代码风格

文件 → Settings → Editor → Code Style

### Java

导入阿里巴巴 Java 开发手册代码风格：
- 下载 `intellij-java-coding-style.xml`
- File → Import Settings → 选择文件

### 保存时格式化

Settings → Tools → Actions on Save:
- [x] Reformat code
- [x] Optimize imports

## 2. 配置 Checkstyle

1. 安装插件：Checkstyle-IDEA
2. 下载 checkstyle 配置文件
3. Settings → Tools → Checkstyle:
   - 添加配置文件
   - 设置检查等级为 Warning

## 3. 配置 Spotless

在 `pom.xml` 中已配置 Spotless 插件：

```bash
mvn spotless:check  # 检查
mvn spotless:apply  # 自动修复
```

IDEA 集成：
1. 安装插件：Spotless Formatter
2. Settings → Tools → Spotless:
   - [x] Enable spotless
   - 配置 gradle/maven 集成

## 4. 配置保存操作

Settings → Actions on Save:
- [x] Reformat code
- [x] Optimize imports
- [x] Run spotless on save

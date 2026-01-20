# 免费JDK安装指南

## 🆓 **完全免费！无需付费！**

所有推荐的JDK都是**完全免费**的，可以用于个人和商业用途。

---

## ⭐ **推荐方案：Eclipse Temurin JDK 17**

### **为什么选择它？**
- ✅ **完全免费**（个人+商业）
- ✅ **长期支持**（LTS版本）
- ✅ **稳定可靠**
- ✅ **Eclipse基金会维护**
- ✅ **兼容性好**

---

## 📥 **安装步骤（超简单）**

### **方法1：自动安装（推荐）**

1. **访问下载页面**：
   ```
   https://adoptium.net/
   ```

2. **选择配置**：
   - **Version**: 17 (LTS)
   - **Operating System**: Windows
   - **Architecture**: x64
   - **Package Type**: JDK

3. **下载安装包**：
   - 点击大大的下载按钮
   - 文件名类似：`OpenJDK17U-jdk_x64_windows_hotspot_17.0.x.msi`

4. **运行安装程序**：
   - 双击下载的.msi文件
   - **重要**：安装时勾选以下选项：
     - ☑ **Set JAVA_HOME variable**
     - ☑ **Add to PATH**
     - ☑ **Associate .jar files**
   - 点击"Next"完成安装

5. **验证安装**：
   - 打开**新的**命令行窗口（重要！）
   - 运行：
     ```bash
     java -version
     ```
   - 应该显示：
     ```
     openjdk version "17.0.x"
     OpenJDK Runtime Environment Temurin-17.0.x
     ```

---

### **方法2：手动配置环境变量**

如果安装时忘记勾选自动配置，手动设置：

1. **找到Java安装路径**：
   - 默认路径：`C:\Program Files\Eclipse Adoptium\jdk-17.x.x-hotspot`

2. **设置JAVA_HOME**：
   - 右键"此电脑" → "属性"
   - 点击"高级系统设置"
   - 点击"环境变量"
   - 在"系统变量"中点击"新建"：
     - 变量名：`JAVA_HOME`
     - 变量值：`C:\Program Files\Eclipse Adoptium\jdk-17.x.x-hotspot`

3. **添加到PATH**：
   - 在"系统变量"中找到"Path"
   - 点击"编辑"
   - 点击"新建"
   - 添加：`%JAVA_HOME%\bin`
   - 点击"确定"保存

4. **重启命令行**：
   - 关闭所有命令行窗口
   - 重新打开
   - 运行：`java -version`

---

## 🔄 **其他免费选项**

### **Microsoft Build of OpenJDK**
- 下载：https://www.microsoft.com/openjdk
- 微软官方支持
- 适合Windows用户

### **Amazon Corretto**
- 下载：https://aws.amazon.com/corretto/
- 亚马逊维护
- 长期支持

### **Oracle OpenJDK（不推荐）**
- 下载：https://jdk.java.net/
- 免费但无长期支持
- 每6个月需要更新

---

## ✅ **安装后测试**

1. **打开新的命令行**（重要！）

2. **检查Java版本**：
   ```bash
   java -version
   ```

3. **检查编译器**：
   ```bash
   javac -version
   ```

4. **检查JAVA_HOME**：
   ```bash
   echo %JAVA_HOME%
   ```

5. **测试编译项目**：
   ```bash
   cd D:\draft\WaterLevelReader
   .\检查编译环境.bat
   ```

---

## ❓ **常见问题**

### **Q: 需要付费吗？**
A: **不需要！** Eclipse Temurin、Microsoft OpenJDK、Amazon Corretto都是完全免费的。

### **Q: 商业使用需要付费吗？**
A: **不需要！** 这些JDK可以免费用于商业项目。

### **Q: JDK 8还是JDK 17？**
A: **推荐JDK 17**，它是长期支持版本，更稳定。JDK 8也可以，但较旧。

### **Q: 安装后还是提示找不到Java？**
A: 
1. 确保关闭并重新打开命令行
2. 检查环境变量是否正确设置
3. 重启电脑

### **Q: 可以同时安装多个JDK吗？**
A: 可以，但JAVA_HOME只能指向一个。建议只安装一个避免混淆。

---

## 🎯 **快速总结**

1. **访问** https://adoptium.net/
2. **下载** JDK 17 for Windows x64
3. **安装时勾选** "Set JAVA_HOME" 和 "Add to PATH"
4. **重启命令行**
5. **运行** `java -version` 验证
6. **编译项目** `.\检查编译环境.bat`

**完全免费，5分钟搞定！** 🚀
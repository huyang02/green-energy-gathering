# HTTP 400 错误修复指南

## 问题描述

前端请求后端 API 时收到 HTTP 400 Bad Request 错误，后端返回 Tomcat 的 HTML 错误页面而不是 JSON 响应。

## 错误信息

```
GET http://localhost:3000/jshERP-boot/depotHead/list?search=%7B%22number%22:%22...
响应状态: 400
响应数据: <!doctype html><html lang="en"><head><title>HTTP Status 400 – Bad Request</title>...
```

## 根本原因

1. **Tomcat 默认限制**
   - Tomcat 对 URL 长度、参数数量和特殊字符有严格限制
   - GET 请求的 `search` 参数包含长 JSON 字符串，被 URL 编码后超出限制
   - 默认不允许 URL 中包含某些特殊字符（如 `{`, `}`, `[`, `]` 等）

2. **请求在到达 Spring Boot 控制器之前就被 Tomcat 拒绝**
   - 返回的是 Tomcat 默认的 HTML 400 页面
   - 没有触发 Spring Boot 的异常处理机制

## 解决方案

### ✅ 已修复

#### 1. 后端配置修改

**文件**: `jshERP-boot/src/main/resources/application.properties`

添加了以下 Tomcat 配置：

```properties
#Tomcat配置 - 解决URL太长和特殊字符问题
server.tomcat.max-http-form-post-size=10MB
server.tomcat.max-parameter-count=20000
server.tomcat.relaxed-query-chars=|,{,},[,],^
server.tomcat.uri-encoding=UTF-8
#允许请求头更大
server.max-http-header-size=65536
```

**配置说明**:
- `max-http-form-post-size=10MB` - 允许更大的 POST 请求体
- `max-parameter-count=20000` - 允许更多的请求参数
- `relaxed-query-chars=|,{,},[,],^` - 允许 URL 中包含这些特殊字符
- `uri-encoding=UTF-8` - 使用 UTF-8 编码 URL
- `max-http-header-size=65536` - 增加 HTTP 请求头大小限制（64KB）

#### 2. 前端错误处理增强

**文件**: `jshERP-web/src/views/bill/mixins/BillListMixin.js:456-468`

添加了完整的 `.catch()` 错误处理：

```javascript
.catch((error) => {
  this.loading = false
  console.error('加载数据失败:', error)
  console.error('请求URL:', this.url.list)
  console.error('请求参数:', params)
  if (error.response) {
    console.error('响应状态:', error.response.status)
    console.error('响应数据:', error.response.data)
    this.$message.error(`加载数据失败: ${error.response.data.message || error.response.statusText}`)
  } else {
    this.$message.error('网络请求失败，请检查后端服务是否正常运行')
  }
})
```

## 如何应用修复

### 步骤 1: 重启后端服务

**重要**: 修改 `application.properties` 后，必须重启后端服务才能生效。

```bash
# 停止当前后端服务 (Ctrl+C 或在 IDEA 中停止)

# 重新启动后端
cd D:\学习资料\本创\jsh\JSH_ERP\jshERP-boot
mvnw spring-boot:run

# 或在 IDEA/Eclipse 中重新运行主类
```

### 步骤 2: 清除浏览器缓存并刷新

```
1. 打开浏览器开发者工具 (F12)
2. 右键点击刷新按钮，选择"清空缓存并硬性重新加载"
3. 或使用快捷键: Ctrl + Shift + R (Windows) / Cmd + Shift + R (Mac)
```

### 步骤 3: 查看控制台

打开开发者工具的 Console 和 Network 标签页，查看：
- 是否还有 400 错误
- 如果还有错误，现在会显示详细的错误信息和参数

## 常见问题排查

### 如果还是 400 错误

1. **确认后端已重启**
   ```bash
   # 检查端口是否被新进程占用
   netstat -ano | findstr :9999
   ```

2. **查看后端控制台日志**
   - 启动时应该没有报错
   - 收到请求时会打印日志

3. **检查数据库连接**
   - 确保 MySQL 服务正在运行
   - 检查 `application.properties` 中的数据库配置
   - 用户名: root
   - 密码: 16157829
   - 数据库: jsh_erp

4. **检查 Redis 连接**
   - 确保 Redis 服务正在运行
   - 默认端口: 6379
   - 密码: redis

### 如果是其他错误

根据浏览器控制台的详细错误信息：

- **500 错误**: 后端代码异常，查看后端日志
- **401 错误**: 登录过期，重新登录
- **403 错误**: 权限不足
- **404 错误**: 接口地址不存在

## 配置详解

### Tomcat 配置参数说明

| 参数 | 默认值 | 修改后 | 说明 |
|------|--------|--------|------|
| max-http-form-post-size | 2MB | 10MB | POST 请求体最大大小 |
| max-parameter-count | 10000 | 20000 | 请求参数最大数量 |
| relaxed-query-chars | 无 | \|,{,},[,],^ | 允许的特殊字符 |
| uri-encoding | ISO-8859-1 | UTF-8 | URL 编码方式 |
| max-http-header-size | 8KB | 64KB | 请求头最大大小 |

### 为什么需要这些配置

前端的 `getQueryParams()` 方法会将查询条件序列化为 JSON 字符串：

```javascript
searchObj.search = JSON.stringify(this.queryParam);
```

例如：
```json
{
  "number": "1",
  "materialParam": "",
  "type": "其它",
  "subType": "出库",
  "beginTime": "2024-08-13",
  "endTime": "2024-11-13"
}
```

这个 JSON 字符串作为 GET 参数时会被 URL 编码，包含 `{`, `}`, `:`, `,` 等特殊字符，URL 长度也会增加。

## 预防措施

1. **定期清理浏览器缓存**
2. **监控后端日志**，及时发现问题
3. **使用 POST 替代 GET**（可选）
   - 如果查询参数经常很长，考虑将列表查询改为 POST 请求
   - POST 请求体没有长度限制（除了我们配置的 10MB）

## 修复日期

2024-11-13

## 修改的文件列表

1. `jshERP-boot/src/main/resources/application.properties`
2. `jshERP-web/src/views/bill/mixins/BillListMixin.js`

## 相关文档

- [Apache Tomcat 配置文档](https://tomcat.apache.org/tomcat-9.0-doc/config/http.html)
- [Spring Boot Tomcat 配置](https://docs.spring.io/spring-boot/docs/current/reference/html/application-properties.html#application-properties.server)

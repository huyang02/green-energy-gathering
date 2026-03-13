# 绿聚能ERP 开发文档

## 项目概述

绿聚能ERP是一款专业的企业资源计划管理系统，基于开源ERP系统二次开发，专注于进销存+财务功能。

### 技术栈

#### 后端技术
- **核心框架**: SpringBoot 2.0.0
- **持久层框架**: Mybatis 1.3.2
- **日志管理**: SLF4J 1.7
- **数据库**: Mysql 8.0.24
- **缓存**: Redis 6.2.1
- **项目管理**: Maven 3.3.9

#### 前端技术
- **前端框架**: Vue 2.7.16
- **UI框架**: Ant-Design-Vue 1.5.2
- **模板框架**: Jeecg-Boot 2.2.0
- **Node版本**: Node 20.17.0

### 系统功能模块

1. **零售管理** - 零售出库、零售退货
2. **采购管理** - 采购订单、采购入库、采购退货
3. **销售管理** - 销售订单、销售出库、销售退货
4. **仓库管理** - 调拨、组装、拆卸、其他入库/出库
5. **财务管理** - 收款、付款、预收、预付、转账、资金调拨
6. **报表查询** - 进销存报表、财务报表、统计报表
7. **商品管理** - 商品信息、商品类别、多单位、序列号
8. **基本资料** - 供应商、客户、仓库、账户、收支项目
9. **系统管理** - 用户、角色、机构、权限、日志

---

## 环境搭建指南

### 开发环境要求

建议开发者使用以下环境，可以避免版本带来的问题：
- **IDE**: IntelliJ IDEA 2025.1.4.1
- **DB**: Mysql 8.0.24
- **JDK**: JDK 1.8
- **Node**: Node 20.17.0
- **Maven**: Maven 3.3.9
- **Redis**: 6.2.1
- **Nginx**: 1.12.2

### 前端安装步骤

#### 1. 安装Node.js
建议安装 node-v20.17.0-x64 版本
- 教程参考: https://blog.csdn.net/Coin_Collecter/article/details/136484312

#### 2. 安装yarn
```bash
npm install -g yarn
```

#### 3. 配置镜像源（提高下载速度）
```bash
yarn config set registry https://registry.npmmirror.com
```

#### 4. 安装依赖
进入前端项目目录：
```bash
cd jshERP-web
yarn install
```

#### 5. 启动开发服务器
```bash
yarn serve
```

访问: http://localhost:8080

#### 6. 编译生产版本
```bash
yarn build
```

### 后端安装步骤

#### 1. 导入数据库
```sql
-- 创建数据库
CREATE DATABASE jsh_erp CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

-- 导入SQL文件
mysql -u root -p jsh_erp < jshERP-boot/docs/jsh_erp.sql
```

#### 2. 修改数据库配置
编辑 `jshERP-boot/src/main/resources/application.properties`:
```properties
# 数据库连接
spring.datasource.url=jdbc:mysql://127.0.0.1:3306/jsh_erp?useUnicode=true&characterEncoding=utf8&useCursorFetch=true&defaultFetchSize=500&allowMultiQueries=true&rewriteBatchedStatements=true&useSSL=false
spring.datasource.username=root
spring.datasource.password=你的密码
```

#### 3. 配置Redis
```properties
# Redis配置
spring.redis.host=127.0.0.1
spring.redis.port=6379
spring.redis.password=redis
```

#### 4. 启动后端服务
- 在IDEA中运行 `ErpApplication.java` 主类
- 或使用命令: `mvn spring-boot:run`

访问: http://localhost:9999/jshERP-boot

---

## 系统配置

### 默认账号

| 类型 | 账号 | 密码 | 说明 |
|------|------|------|------|
| 租户账号 | jsh | 123456 | 默认租户 |
| 超级管理员 | admin | 123456 | 系统管理员 |

### 文件上传配置

```properties
# 文件上传方式 1-本机 2-oss
file.uploadType=1

# 文件上传根目录
file.path=D:/jshERP/upload

# 文件上传临时路径
server.tomcat.basedir=D:/jshERP/tmp/tomcat

# 文件上传限制(byte)
spring.servlet.multipart.max-file-size=10485760
spring.servlet.multipart.max-request-size=10485760
```

### 租户配置

```properties
# 租户对应的角色id
manage.roleId=10

# 租户允许创建的用户数
tenant.userNumLimit=1000000

# 租户允许试用的天数
tenant.tryDayLimit=3000
```

---

## 有用的资源链接

### 学习资源

#### 视频教程
- B站教程: https://space.bilibili.com/540003552/channel/series

#### 文档资源
- 原项目用户手册: https://www.gyjerp.com/doc/archive/user-manual.html
- 原项目接口文档: https://www.gyjerp.com/doc/archive/apidoc.html
- 原项目部署教程: https://www.gyjerp.com/doc/archive/deploy.html

#### 工具下载
- 开发环境打包下载（百度网盘）:
  - 链接: https://pan.baidu.com/s/1jlild9uyGdQ7H2yaMx76zw
  - 提取码: 814g

- 打包后文件下载（微云）:
  - 链接: https://share.weiyun.com/NDJNLhry
  - 密码: vd3aig

### 技术文档

- Vue.js官方文档: https://cn.vuejs.org/v2/guide
- Ant Design Vue: https://vuecomponent.github.io/ant-design-vue/docs/vue/introduce-cn
- Spring Boot官方文档: https://spring.io/projects/spring-boot

---

## 目录结构

### 前端项目结构
```
jshERP-web/
├── public/                 # 静态资源
│   ├── index.html         # HTML模板
│   └── static/            # 静态文件
├── src/
│   ├── api/               # API接口
│   ├── assets/            # 资源文件
│   ├── components/        # 公共组件
│   ├── layouts/           # 布局组件
│   ├── mixins/            # 混入
│   ├── router/            # 路由配置
│   ├── store/             # Vuex状态管理
│   ├── utils/             # 工具类
│   └── views/             # 页面组件
│       ├── bill/          # 单据管理
│       ├── dashboard/     # 仪表盘
│       ├── financial/     # 财务管理
│       ├── material/      # 商品管理
│       ├── report/        # 报表查询
│       └── system/        # 系统管理
├── package.json           # 项目配置
└── vue.config.js          # Vue配置
```

### 后端项目结构
```
jshERP-boot/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/jsh/erp/
│       │       ├── controller/      # 控制器
│       │       ├── service/         # 业务逻辑
│       │       ├── datasource/      # 数据访问层
│       │       │   ├── entities/    # 实体类
│       │       │   ├── mappers/     # Mapper接口
│       │       │   └── vo/          # 视图对象
│       │       ├── config/          # 配置类
│       │       ├── filter/          # 过滤器
│       │       ├── utils/           # 工具类
│       │       └── ErpApplication.java  # 启动类
│       └── resources/
│           ├── application.properties  # 配置文件
│           ├── logback-spring.xml     # 日志配置
│           └── mapper_xml/            # MyBatis映射文件
└── docs/
    └── jsh_erp.sql          # 数据库初始化脚本
```

---

## 开发指南

### 前端开发

#### 添加新页面
1. 在 `src/views/` 对应模块下创建Vue组件
2. 在 `src/router/` 中添加路由配置
3. 在系统管理的菜单管理中添加菜单项

#### 调用API
```javascript
import { getAction, postAction, putAction, deleteAction } from '@/api/manage'

// GET请求
getAction('/material/list', params).then(res => {
  console.log(res)
})

// POST请求
postAction('/material/add', params).then(res => {
  console.log(res)
})
```

### 后端开发

#### 添加新接口
1. 在 `controller` 包中创建控制器类
2. 使用 `@RestController` 和 `@RequestMapping` 注解
3. 注入Service层进行业务处理

```java
@RestController
@RequestMapping(value = "/xxx")
public class XxxController {

    @Resource
    private XxxService xxxService;

    @GetMapping(value = "/list")
    public TableDataInfo getList(@RequestParam Map<String, String> params) {
        // 业务逻辑
    }
}
```

---

## 部署说明

### 服务器环境要求
- **操作系统**: Windows、Linux等
- **数据库**: Mysql 8.0.24
- **JAVA平台**: JRE1.8
- **Redis库**: redis 6.2.1
- **Nginx代理**: nginx 1.12.2

### 部署步骤

#### 1. 前端部署
```bash
# 编译前端项目
cd jshERP-web
yarn build

# 将 dist 目录下的文件部署到 nginx
```

#### 2. 后端部署
```bash
# 打包后端项目
cd jshERP-boot
mvn clean package

# 运行jar包
java -jar target/jshERP-boot.jar
```

#### 3. Nginx配置示例
```nginx
server {
    listen 80;
    server_name your-domain.com;

    location / {
        root /path/to/dist;
        index index.html;
        try_files $uri $uri/ /index.html;
    }

    location /jshERP-boot/ {
        proxy_pass http://localhost:9999/jshERP-boot/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

---

## 系统特色

1. **完全开源** - 遵守Apache-2.0协议，企业可以商用
2. **多语言支持** - 支持全球73种语言，可在"界面设置"中切换
3. **多租户架构** - 支持SaaS模式，一套系统服务多个租户
4. **权限管理** - 细粒度的权限控制，支持角色和权限分离
5. **扩展性强** - 插件化设计，支持功能扩展
6. **移动端支持** - 响应式设计，支持移动设备访问

---

## 常见问题

### Q: 前端启动后页面空白？
A: 检查后端服务是否正常启动，查看浏览器控制台是否有报错，确认API接口地址是否正确。

### Q: 商品类别查询不出信息？
A: 检查数据库 `jsh_material_category` 表是否有数据，检查用户权限配置，查看后端日志是否有异常。

### Q: 登录后立即退出？
A: 检查Redis服务是否启动，检查session超时配置，检查数据库连接是否正常。

---

## 版本信息

- **当前版本**: v3.5.0
- **基于**: 原华夏ERP（jshERP）
- **修改内容**:
  - 删除所有广告信息
  - 修改项目名称为绿聚能ERP
  - 移除百度统计代码
  - 整合开发资源

---

## 开源协议

本项目遵守 Apache-2.0 协议，允许企业商用。

---

## 技术支持

如有问题，请查看：
- 项目文档（本文件）
- 原项目文档链接
- 代码注释
- 系统日志

**注意**: 本系统已删除所有商业广告和推广信息，专注于核心功能使用。

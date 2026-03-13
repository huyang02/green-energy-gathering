# 绿聚能ERP

> 专业的企业资源计划管理系统

## 项目简介

绿聚能ERP是一款功能完善的开源ERP系统，专注于进销存+财务+生产功能，为中小企业提供信息化管理解决方案。

## 主要功能

### 核心模块
- **零售管理** - 零售收银、零售退货
- **采购管理** - 采购订单、采购入库、采购退货、采购申请
- **销售管理** - 销售订单、销售出库、销售退货
- **仓库管理** - 调拨出库、组装单、拆卸单、其他入库/出库
- **财务管理** - 收款单、付款单、预收单、预付单、转账单、资金调拨
- **报表查询** - 丰富的统计报表和数据分析
- **商品管理** - 商品信息、商品类别、多单位、序列号管理
- **基本资料** - 供应商、客户、仓库、账户、收支项目管理
- **系统管理** - 用户、角色、权限、机构、日志管理

## 技术架构

### 后端技术
- SpringBoot 2.0.0
- Mybatis 1.3.2
- SLF4J 1.7
- MySQL 8.0.24
- Redis 6.2.1

### 前端技术
- Vue 2.7.16
- Ant-Design-Vue 1.5.2
- Jeecg-Boot 2.2.0
- Node 20.17.0

## 快速开始

### 环境要求
- JDK 1.8
- Node.js 20.17.0
- MySQL 8.0.24
- Redis 6.2.1
- Maven 3.3.9

### 前端启动

```bash
cd jshERP-web

# 安装依赖
yarn install

# 启动开发服务器
yarn serve

# 编译生产版本
yarn build
```

### 后端启动

```bash
# 1. 导入数据库
mysql -u root -p jsh_erp < jshERP-boot/docs/jsh_erp.sql

# 2. 修改配置文件
# 编辑 jshERP-boot/src/main/resources/application.properties
# 配置数据库连接和Redis连接

# 3. 启动后端服务
# 在IDEA中运行 ErpApplication.java
# 或使用命令: mvn spring-boot:run
```

### 默认账号

- **租户账号**: jsh / 123456
- **管理员**: admin / 123456

## 系统特色

- ✅ **100%开源** - 遵守Apache-2.0协议，可免费商用
- ✅ **多语言支持** - 支持73种语言
- ✅ **多租户架构** - 支持SaaS模式
- ✅ **功能完善** - 涵盖ERP核心功能
- ✅ **易于定制** - 清晰的代码结构，方便二次开发

## 项目结构

```
JSH_ERP/
├── jshERP-boot/           # 后端项目
│   ├── src/main/java/
│   ├── src/main/resources/
│   └── docs/
├── jshERP-web/            # 前端项目
│   ├── public/
│   ├── src/
│   └── package.json
├── 绿聚能ERP-开发文档.md   # 详细开发文档
└── README.md
```

## 文档说明

详细的开发、部署和使用文档，请查看：

📖 **[绿聚能ERP-开发文档.md](./绿聚能ERP-开发文档.md)**

该文档包含：
- 详细的环境搭建指南
- 前后端开发教程
- API接口说明
- 部署指南
- 常见问题解答
- 有用的学习资源链接

## 有用的资源

### 学习资源
- **Node.js安装教程**: https://blog.csdn.net/Coin_Collecter/article/details/136484312
- **开发环境打包下载**: https://pan.baidu.com/s/1jlild9uyGdQ7H2yaMx76zw (提取码: 814g)
- **打包后文件下载**: https://share.weiyun.com/NDJNLhry (密码: vd3aig)

### 技术文档
- Vue.js文档: https://cn.vuejs.org/v2/guide
- Ant Design Vue: https://vuecomponent.github.io/ant-design-vue/docs/vue/introduce-cn
- Spring Boot文档: https://spring.io/projects/spring-boot

## 开发环境

建议使用以下开发环境：
- IDE: IntelliJ IDEA 2025.1.4.1
- DB: Mysql 8.0.24
- JDK: JDK 1.8
- Node: Node 20.17.0
- Maven: Maven 3.3.9
- Redis: 6.2.1

## 系统截图

详细的系统截图，请查看开发文档。

## 开源协议

本项目遵守 Apache-2.0 协议。

## 更新日志

### v3.5.0 (绿聚能版)
- 删除所有商业广告信息
- 修改项目名称为绿聚能ERP
- 移除百度统计代码
- 整合开发资源到独立文档
- 优化用户体验

---

**注意**: 本系统专注于核心功能使用，已删除所有推广和广告内容。

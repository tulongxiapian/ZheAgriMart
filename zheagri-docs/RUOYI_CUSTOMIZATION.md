# 若依定制说明

项目保留 RuoYi-Cloud 的核心包名、服务名和 Maven 坐标，避免破坏网关、认证、系统服务、Feign、Nacos 配置和权限框架之间的关系。

## 已完成

- 根 Maven 项目信息改为 ZheAgriMart。
- 若依系统初始化 SQL 调整为浙江特色农产品平台语义。
- Nacos 配置按远程中间件和业务路由补充。
- 后台标题和首页改为“浙里优农后台管理系统”。
- 后台保留 Nacos、Sentinel、RabbitMQ 等控制台入口。
- 若依系统表软删除规则按 del_flag=0 正常、del_flag=1 删除整理。
- 业务侧新增独立 Spring Boot 微服务，并统一使用 MyBatis-Plus 访问关系型数据库。

## 暂不改动

- com.ruoyi 包名。
- ruoyi-auth、ruoyi-gateway、ruoyi-system 等核心服务名。
- 若依原始 SQL 文件。

如果后续需要彻底更名，需要单独做一次全链路迁移。

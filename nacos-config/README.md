# ZheAgriMart Nacos 配置

本目录保存各服务上传到 Nacos 的配置文件。DEFAULT_GROUP 目录下的文件名就是 Nacos Data ID，Group 使用 DEFAULT_GROUP。

## 中间件地址

| 服务 | 地址 | 用途 |
| --- | --- | --- |
| Nacos | http://127.0.0.1:8848/nacos | 注册中心与配置中心 |
| MySQL | 127.0.0.1:3306 | 系统库和业务库 |
| Redis | 127.0.0.1:6379 | 缓存、验证码、登录状态 |
| Sentinel | http://127.0.0.1:8080 | 熔断限流控制台 |
| RabbitMQ | http://127.0.0.1:15672 | 消息控制台 |
| MinIO | http://127.0.0.1:9001 | 对象存储控制台 |

账号、密码、AccessKey 等敏感信息以部署环境和 Nacos 实际配置为准，不在 README 中展开。

## 导入说明

- yml 文件按文件名作为 Data ID 上传。
- sentinel-ruoyi-gateway.json 上传时 Data ID 使用 sentinel-ruoyi-gateway，类型选择 json。
- 也可以执行 sql/ry_config_zheagri_remote_20260706.sql，将配置写入 Nacos 配置库。

## 网关业务前缀

网关统一使用 /agri 作为浙江农产品业务前缀，例如：

- /agri/product/ping
- /agri/order/ping
- /agri/mobile-admin-bff/ping

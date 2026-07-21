# Startup

## Required Services

| Service | Purpose |
| --- | --- |
| JDK 17+ | Java runtime |
| Maven 3.9+ | Backend build |
| MySQL | System and business databases |
| Redis | Login, captcha, permissions and cache |
| Nacos | Service registry and config center |
| Sentinel | Gateway and service circuit breaking |
| RabbitMQ | Async business messages |
| MinIO | Product images, certificates and report objects |

## Backend Startup Order

1. Initialize system SQL and business SQL from the sql directory.
2. Start MySQL, Redis, Nacos, RabbitMQ, Sentinel and MinIO.
3. Import configs from nacos-config/DEFAULT_GROUP into Nacos.
4. Start ruoyi-gateway, ruoyi-auth and ruoyi-system.
5. Start required services under zheagri-business.
6. Start the frontend app under zheagri-front.

## Console Links

| Console | Default URL |
| --- | --- |
| Nacos | http://127.0.0.1:8848/nacos |
| Sentinel | http://127.0.0.1:8080 |
| RabbitMQ | http://127.0.0.1:15672 |
| MinIO | http://127.0.0.1:9001 |

Credentials should follow the deployment environment and are not repeated here.

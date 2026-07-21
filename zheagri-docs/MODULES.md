# Modules

The project now keeps only necessary RuoYi-Cloud foundation modules plus ZheAgriMart business services and custom frontends.
Removed RuoYi extras: monitor, gen, job, file, seata, sensitive and legacy ruoyi-ui.

## Foundation

| Module | Responsibility |
| --- | --- |
| ruoyi-gateway | Unified gateway, routing, auth checks, rate limiting, CORS and Knife4j aggregation |
| ruoyi-auth | Login, logout, captcha and token issuing |
| ruoyi-common | Core, security, Redis, log, Swagger, datasource and datascope helpers |
| ruoyi-api | Shared Feign APIs and DTOs for system users and logs |
| ruoyi-modules/ruoyi-system | Users, roles, menus, departments, dictionaries, parameters, posts and logs |

## Business Services

| Module | Responsibility |
| --- | --- |
| zheagri-product-service | Products, categories, images, farmer publishing and listing status |
| zheagri-supplier-service | Farmers, sellers, suppliers, bases and qualification review |
| zheagri-stock-service | Stock, batches, warnings and inventory adjustments |
| zheagri-order-service | Orders, order details, status transitions and order messages |
| zheagri-logistics-service | Shipping, logistics tracks, cold-chain records and exceptions |
| zheagri-trace-service | Trace batches, trace nodes, reports and QR trace codes |
| zheagri-marketing-service | Coupons, campaigns, discounts, group buying and presales |
| zheagri-settlement-service | Bills, settlement, withdrawals and finance review |
| zheagri-statistics-service | Sales, orders, stock and operation dashboard statistics |
| zheagri-admin-bff | Admin aggregation APIs, console links and operation records |
| zheagri-mobile-admin-bff | Mobile admin aggregation APIs and todo tasks |

## Frontends

| Module | Responsibility |
| --- | --- |
| zheagri-front/zheagri-admin-web | Admin web app |
| zheagri-front/zheagri-mobile-admin-web | Mobile admin web app |
| zheagri-front/zheagri-shop-web | Public sales web app |

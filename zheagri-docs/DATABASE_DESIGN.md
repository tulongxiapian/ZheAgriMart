# 数据库设计说明

业务 SQL 按微服务拆分，每个模块对应独立数据库。跨模块只保存业务 ID，不建立物理外键，避免服务间强耦合。

## 通用字段

| 字段 | 说明 |
| --- | --- |
| create_time | 数据创建时间 |
| update_time | 数据最后更新时间 |
| is_deleted | 软删除状态，0 正常，1 删除 |

## 脚本清单

| 文件 | 数据库/作用 | 对应模块 |
| --- | --- | --- |
| 01_zheagri_account.sql | 账号与权限业务库 | 平台账号、角色、权限 |
| 02_zheagri_supplier.sql | zheagri_supplier | zheagri-supplier-service |
| 03_zheagri_product.sql | zheagri_product | zheagri-product-service |
| 04_zheagri_stock.sql | zheagri_stock | zheagri-stock-service |
| 05_zheagri_order.sql | zheagri_order | zheagri-order-service |
| 06_zheagri_logistics.sql | zheagri_logistics | zheagri-logistics-service |
| 07_zheagri_trace.sql | zheagri_trace | zheagri-trace-service |
| 08_zheagri_marketing.sql | zheagri_marketing | zheagri-marketing-service |
| 09_zheagri_settlement.sql | zheagri_settlement | zheagri-settlement-service |
| 10_zheagri_statistics.sql | zheagri_statistics | zheagri-statistics-service |
| 11_zheagri_file.sql | zheagri_file | 文件资源与对象存储记录 |
| 12_zheagri_backend_patch.sql | 后端补充结构 | 后台和业务联调补充 |
| 13_zheagri_trace_logistics_startup_fix.sql | 启动修复数据 | 溯源与物流服务 |
| 14_zheagri_admin_usage_log.sql | zheagri_admin_usage_log | admin-bff 使用记录 AOP |

若依系统权限仍使用 sys_user、sys_role、sys_menu、sys_user_role、sys_role_menu 等系统表。

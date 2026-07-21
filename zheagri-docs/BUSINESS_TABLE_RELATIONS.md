# Business Table Relations

This document maps every business SQL table to the backend service and API that maintains or reads it.

Coverage summary:

- SQL tables scanned: 42
- Tables with entity-based MyBatis-Plus CRUD or aggregate backend logic: 41
- Tables with XML/AOP backend logic: 1
- Unused declared tables after this pass: 0

| Database | Table | Service | Backend Coverage | API Base Path |
| --- | --- | --- | --- | --- |
| zheagri_account | za_account | zheagri-admin-bff | Existing account/user aggregate logic | /admin-bff/users |
| zheagri_account | za_role | zheagri-admin-bff | Added MyBatis-Plus CRUD | /admin-bff/business-roles |
| zheagri_account | za_permission | zheagri-admin-bff | Added MyBatis-Plus CRUD | /admin-bff/business-permissions |
| zheagri_account | za_account_role | zheagri-admin-bff | Added MyBatis-Plus CRUD | /admin-bff/account-roles |
| zheagri_account | za_role_permission | zheagri-admin-bff | Added MyBatis-Plus CRUD | /admin-bff/role-permissions |
| zheagri_account | za_user_profile | zheagri-admin-bff | Added MyBatis-Plus CRUD | /admin-bff/user-profiles |
| zheagri_account | za_user_address | zheagri-admin-bff | Added MyBatis-Plus CRUD | /admin-bff/user-addresses |
| zheagri_account | za_admin_usage_log | zheagri-admin-bff | Existing AOP write plus XML dynamic query | /admin-bff/usage-records |
| zheagri_supplier | za_seller | zheagri-supplier-service | Existing seller aggregate logic | /supplier |
| zheagri_supplier | za_seller_certification | zheagri-supplier-service | Added MyBatis-Plus CRUD | /supplier/certifications |
| zheagri_supplier | za_farm_base | zheagri-supplier-service | Added MyBatis-Plus CRUD | /supplier/farm-bases |
| zheagri_product | za_product_category | zheagri-product-service | Added MyBatis-Plus CRUD; also used by product aggregate logic | /product/categories |
| zheagri_product | za_product | zheagri-product-service | Existing product aggregate logic | /product |
| zheagri_product | za_product_sku | zheagri-product-service | Added MyBatis-Plus CRUD; also used by product aggregate logic | /product/skus |
| zheagri_product | za_product_image | zheagri-product-service | Added MyBatis-Plus CRUD; supports local/MinIO image metadata | /product/images |
| zheagri_product | za_product_certification | zheagri-product-service | Added MyBatis-Plus CRUD | /product/certifications |
| zheagri_file | za_file_resource | zheagri-product-service | Added MyBatis-Plus CRUD for business file metadata | /product/file-resources |
| zheagri_stock | za_inventory | zheagri-stock-service | Existing stock aggregate logic | /stock |
| zheagri_stock | za_inventory_log | zheagri-stock-service | Added MyBatis-Plus CRUD | /stock/inventory-logs |
| zheagri_order | za_cart_item | zheagri-order-service | Added MyBatis-Plus CRUD | /order/cart-items |
| zheagri_order | za_order | zheagri-order-service | Existing order aggregate logic | /order |
| zheagri_order | za_order_item | zheagri-order-service | Added MyBatis-Plus CRUD; order detail table | /order/items |
| zheagri_order | za_payment | zheagri-order-service | Added MyBatis-Plus CRUD | /order/payments |
| zheagri_order | za_refund | zheagri-order-service | Added MyBatis-Plus CRUD | /order/refunds |
| zheagri_order | za_after_sale | zheagri-order-service | Added MyBatis-Plus CRUD | /order/after-sales |
| zheagri_order | za_review | zheagri-order-service | Added MyBatis-Plus CRUD | /order/reviews |
| zheagri_order | za_order_event | zheagri-order-service | Added MyBatis-Plus CRUD | /order/events |
| zheagri_logistics | za_logistics | zheagri-logistics-service | Existing logistics aggregate logic | /logistics |
| zheagri_logistics | za_logistics_track | zheagri-logistics-service | Added MyBatis-Plus CRUD | /logistics/tracks |
| zheagri_trace | za_trace_batch | zheagri-trace-service | Existing trace aggregate logic | /trace |
| zheagri_trace | za_trace_node | zheagri-trace-service | Added MyBatis-Plus CRUD | /trace/nodes |
| zheagri_marketing | za_coupon | zheagri-marketing-service | Existing marketing aggregate logic | /marketing |
| zheagri_marketing | za_coupon_receive | zheagri-marketing-service | Added MyBatis-Plus CRUD | /marketing/coupon-receives |
| zheagri_marketing | za_banner | zheagri-marketing-service | Added MyBatis-Plus CRUD | /marketing/banners |
| zheagri_marketing | za_live_room | zheagri-marketing-service | Added MyBatis-Plus CRUD | /marketing/live-rooms |
| zheagri_marketing | za_live_product | zheagri-marketing-service | Added MyBatis-Plus CRUD | /marketing/live-products |
| zheagri_settlement | za_settlement_bill | zheagri-settlement-service | Existing settlement aggregate logic | /settlement |
| zheagri_settlement | za_withdraw_apply | zheagri-settlement-service | Added MyBatis-Plus CRUD | /settlement/withdraw-applies |
| zheagri_settlement | za_seller_account_flow | zheagri-settlement-service | Added MyBatis-Plus CRUD | /settlement/account-flows |
| zheagri_statistics | za_daily_sales_stat | zheagri-statistics-service | Existing statistics aggregate logic | /statistics |
| zheagri_statistics | za_product_sales_rank | zheagri-statistics-service | Added MyBatis-Plus CRUD | /statistics/product-sales-ranks |
| zheagri_statistics | za_seller_sales_stat | zheagri-statistics-service | Added MyBatis-Plus CRUD | /statistics/seller-sales-stats |

Implementation notes:

- Newly covered related tables use domain, mapper, service/serviceinterface, service/serviceimply, controller and resources/mapper XML.
- Main aggregate controllers were kept because existing frontends depend on their assembled response shape.
- za_admin_usage_log remains XML/AOP based because it is written by an aspect and queried with dynamic filters.

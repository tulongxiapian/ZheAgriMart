# ZheAgriMart 业务微服务

zheagri-business 是业务父模块，只负责聚合依赖和统一构建，不作为 Spring Boot 应用启动。除父模块外，每个子目录都是独立 Spring Boot 微服务。

## 服务清单

| 服务 | 端口 | 健康检查 | 服务介绍 |
| --- | ---: | --- | --- |
| zheagri-product-service | 9301 | /product/ping | 管理农产品分类、商品资料、农户发布、商品图片地址、上下架和商品查询 |
| zheagri-order-service | 9302 | /order/ping | 管理订单主表、订单明细、状态流转，并通过 RabbitMQ 发布订单事件 |
| zheagri-stock-service | 9303 | /stock/ping | 管理库存、批次、库存预警和库存调整，为订单履约提供库存依据 |
| zheagri-trace-service | 9304 | /trace/ping | 管理溯源批次、溯源节点、检测与加工信息，支持一物一码查询 |
| zheagri-supplier-service | 9305 | /supplier/ping | 管理农户、卖家、合作社、供应商、基地和资质审核资料 |
| zheagri-marketing-service | 9306 | /marketing/ping | 管理优惠券、活动、满减、团购、预售和节令营销内容 |
| zheagri-logistics-service | 9307 | /logistics/ping | 管理发货单、物流轨迹、冷链节点和配送异常 |
| zheagri-settlement-service | 9308 | /settlement/ping | 管理商家账单、结算申请、提现和财务审核 |
| zheagri-statistics-service | 9309 | /statistics/ping | 汇总销售额、订单量、库存预警、热销商品和经营趋势 |
| zheagri-admin-bff | 9310 | /admin-bff/ping | 聚合后台管理所需数据，提供看板、用户、角色、控制台入口和使用记录查询 |
| zheagri-mobile-admin-bff | 9311 | /mobile-admin-bff/ping | 聚合移动管理端首页、待办、订单、商品、库存、溯源、供应商和结算接口 |

## 代码结构约定

| 包 | 内容 |
| --- | --- |
| controller | 对外 HTTP 接口，负责参数入口和返回格式 |
| service/serviceinterface | 业务服务接口 |
| service/serviceimply | 业务服务实现 |
| mapper | MyBatis-Plus 查询接口 |
| resources/mapper | 动态 SQL XML |
| domain | 通用查询返回对象或领域对象 |
| support | 通用查询、ID、参数辅助类 |

## 构建

请在项目根目录执行 Maven 构建，因为业务服务依赖本地若依公共模块：

```bash
mvn -DskipTests compile
```

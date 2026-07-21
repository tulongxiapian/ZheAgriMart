SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS zheagri_statistics
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;

USE zheagri_statistics;

-- 统计数据库
-- 所有表使用 is_deleted 作为软删除字段：0正常，1删除。

DROP TABLE IF EXISTS za_daily_sales_stat;
CREATE TABLE za_daily_sales_stat (
  stat_id                BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '统计主键',
  stat_date              DATE               NOT NULL                                         COMMENT '统计日期',
  order_count            INT                NOT NULL DEFAULT 0                               COMMENT '订单数量',
  pay_order_count        INT                NOT NULL DEFAULT 0                               COMMENT '支付订单数量',
  sales_amount           DECIMAL(12,2)      NOT NULL DEFAULT 0.00                            COMMENT '销售金额',
  refund_amount          DECIMAL(12,2)      NOT NULL DEFAULT 0.00                            COMMENT '退款金额',
  buyer_count            INT                NOT NULL DEFAULT 0                               COMMENT '下单用户数',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (stat_id),
  KEY idx_daily_sales_date (stat_date),
  KEY idx_daily_sales_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='每日销售统计表';

INSERT INTO za_daily_sales_stat (stat_id, stat_date, order_count, pay_order_count, sales_amount, refund_amount, buyer_count, create_time, update_time, is_deleted) VALUES
  (1, '2026-07-06', 1, 1, 316, 0, 1, NOW(), NOW(), 0);

DROP TABLE IF EXISTS za_product_sales_rank;
CREATE TABLE za_product_sales_rank (
  rank_id                BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '排行主键',
  stat_date              DATE               NOT NULL                                         COMMENT '统计日期',
  product_id             BIGINT UNSIGNED    NOT NULL                                         COMMENT '商品ID',
  product_name           VARCHAR(150)       NOT NULL DEFAULT ''                              COMMENT '商品名称',
  sale_qty               INT                NOT NULL DEFAULT 0                               COMMENT '销售数量',
  sales_amount           DECIMAL(12,2)      NOT NULL DEFAULT 0.00                            COMMENT '销售金额',
  rank_no                INT                NOT NULL DEFAULT 0                               COMMENT '排行名次',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (rank_id),
  KEY idx_product_rank_date (stat_date),
  KEY idx_product_rank_product (product_id),
  KEY idx_product_rank_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品销量排行表';

INSERT INTO za_product_sales_rank (rank_id, stat_date, product_id, product_name, sale_qty, sales_amount, rank_no, create_time, update_time, is_deleted) VALUES
  (1, '2026-07-06', 1, '明前特级龙井茶', 2, 316, 1, NOW(), NOW(), 0);

DROP TABLE IF EXISTS za_seller_sales_stat;
CREATE TABLE za_seller_sales_stat (
  stat_id                BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '统计主键',
  stat_date              DATE               NOT NULL                                         COMMENT '统计日期',
  seller_id              BIGINT UNSIGNED    NOT NULL                                         COMMENT '卖家ID',
  shop_name              VARCHAR(100)       NOT NULL DEFAULT ''                              COMMENT '店铺名称',
  order_count            INT                NOT NULL DEFAULT 0                               COMMENT '订单数量',
  sales_amount           DECIMAL(12,2)      NOT NULL DEFAULT 0.00                            COMMENT '销售金额',
  settlement_amount      DECIMAL(12,2)      NOT NULL DEFAULT 0.00                            COMMENT '预计结算金额',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (stat_id),
  KEY idx_seller_stat_date (stat_date),
  KEY idx_seller_stat_seller (seller_id),
  KEY idx_seller_stat_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='卖家销售统计表';

INSERT INTO za_seller_sales_stat (stat_id, stat_date, seller_id, shop_name, order_count, sales_amount, settlement_amount, create_time, update_time, is_deleted) VALUES
  (1, '2026-07-06', 1, '西湖龙井茶园', 1, 316, 300.2, NOW(), NOW(), 0);

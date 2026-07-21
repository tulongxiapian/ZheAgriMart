SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS zheagri_stock
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;

USE zheagri_stock;

-- 库存数据库
-- 所有表使用 is_deleted 作为软删除字段：0正常，1删除。

DROP TABLE IF EXISTS za_inventory;
CREATE TABLE za_inventory (
  inventory_id           BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '库存主键',
  product_id             BIGINT UNSIGNED    NOT NULL                                         COMMENT '商品ID',
  sku_id                 BIGINT UNSIGNED    NOT NULL                                         COMMENT '规格ID',
  seller_id              BIGINT UNSIGNED    NOT NULL                                         COMMENT '卖家ID',
  batch_no               VARCHAR(64)        NOT NULL DEFAULT ''                              COMMENT '库存批次号',
  stock_qty              INT                NOT NULL DEFAULT 0                               COMMENT '可售库存',
  locked_qty             INT                NOT NULL DEFAULT 0                               COMMENT '锁定库存',
  warning_qty            INT                NOT NULL DEFAULT 0                               COMMENT '预警库存',
  warehouse_name         VARCHAR(100)       NOT NULL DEFAULT ''                              COMMENT '仓库名称',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (inventory_id),
  KEY idx_inventory_sku (sku_id),
  KEY idx_inventory_seller (seller_id),
  KEY idx_inventory_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存表';

INSERT INTO za_inventory (inventory_id, product_id, sku_id, seller_id, batch_no, stock_qty, locked_qty, warning_qty, warehouse_name, create_time, update_time, is_deleted) VALUES
  (1, 1, 1, 1, 'BATCH-LJ-20260320', 200, 5, 20, '杭州西湖前置仓', NOW(), NOW(), 0);

DROP TABLE IF EXISTS za_inventory_log;
CREATE TABLE za_inventory_log (
  log_id                 BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '流水主键',
  inventory_id           BIGINT UNSIGNED    NOT NULL                                         COMMENT '库存ID',
  sku_id                 BIGINT UNSIGNED    NOT NULL                                         COMMENT '规格ID',
  change_type            CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '变动类型：0入库，1出库，2锁定，3释放，4调整',
  change_qty             INT                NOT NULL DEFAULT 0                               COMMENT '变动数量',
  before_qty             INT                NOT NULL DEFAULT 0                               COMMENT '变动前可售库存',
  after_qty              INT                NOT NULL DEFAULT 0                               COMMENT '变动后可售库存',
  business_no            VARCHAR(64)        NOT NULL DEFAULT ''                              COMMENT '关联业务单号',
  remark                 VARCHAR(500)       DEFAULT NULL                                     COMMENT '备注',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (log_id),
  KEY idx_inventory_log_inventory (inventory_id),
  KEY idx_inventory_log_business (business_no),
  KEY idx_inventory_log_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存流水表';

INSERT INTO za_inventory_log (log_id, inventory_id, sku_id, change_type, change_qty, before_qty, after_qty, business_no, remark, create_time, update_time, is_deleted) VALUES
  (1, 1, 1, '0', 200, 0, 200, 'IN-20260706001', '测试入库', NOW(), NOW(), 0);

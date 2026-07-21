SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS zheagri_logistics
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;

USE zheagri_logistics;

CREATE TABLE IF NOT EXISTS za_logistics (
  logistics_id           BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT COMMENT '物流主键',
  order_id               BIGINT UNSIGNED    NOT NULL COMMENT '订单ID',
  order_no               VARCHAR(64)        NOT NULL DEFAULT '' COMMENT '订单编号',
  company_code           VARCHAR(50)        NOT NULL DEFAULT '' COMMENT '物流公司编码',
  company_name           VARCHAR(100)       NOT NULL DEFAULT '' COMMENT '物流公司名称',
  tracking_no            VARCHAR(100)       NOT NULL DEFAULT '' COMMENT '物流单号',
  cold_chain             CHAR(1)            NOT NULL DEFAULT '0' COMMENT '冷链配送状态：0否，1是',
  status                 CHAR(1)            NOT NULL DEFAULT '0' COMMENT '物流状态：0待发货，1运输中，2已签收',
  remark                 VARCHAR(500)       DEFAULT NULL COMMENT '备注',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0 COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (logistics_id),
  KEY idx_logistics_order (order_id),
  KEY idx_logistics_tracking (tracking_no),
  KEY idx_logistics_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物流发货表';

CREATE TABLE IF NOT EXISTS za_logistics_track (
  track_id               BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT COMMENT '物流轨迹主键',
  logistics_id           BIGINT UNSIGNED    NOT NULL COMMENT '物流ID',
  tracking_no            VARCHAR(100)       NOT NULL DEFAULT '' COMMENT '物流单号',
  track_status           VARCHAR(50)        NOT NULL DEFAULT '' COMMENT '轨迹状态',
  track_content          VARCHAR(500)       NOT NULL DEFAULT '' COMMENT '轨迹内容',
  track_time             DATETIME           DEFAULT NULL COMMENT '轨迹发生时间',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0 COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (track_id),
  KEY idx_logistics_track_logistics (logistics_id),
  KEY idx_logistics_track_no (tracking_no),
  KEY idx_logistics_track_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物流轨迹表';

INSERT IGNORE INTO za_logistics (logistics_id, order_id, order_no, company_code, company_name, tracking_no, cold_chain, status, remark, create_time, update_time, is_deleted) VALUES
  (1, 1, 'ZA202607060001', 'SF', '顺丰速运', 'SF202607060001', '0', '1', '测试发货单', NOW(), NOW(), 0);

INSERT IGNORE INTO za_logistics_track (track_id, logistics_id, tracking_no, track_status, track_content, track_time, create_time, update_time, is_deleted) VALUES
  (1, 1, 'SF202607060001', '已揽收', '杭州西湖前置仓已揽收', NOW(), NOW(), NOW(), 0);

CREATE DATABASE IF NOT EXISTS zheagri_trace
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;

USE zheagri_trace;

CREATE TABLE IF NOT EXISTS za_trace_batch (
  trace_batch_id         BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT COMMENT '溯源批次主键',
  batch_no               VARCHAR(64)        NOT NULL DEFAULT '' COMMENT '生产批次号',
  seller_id              BIGINT UNSIGNED    NOT NULL COMMENT '卖家ID',
  base_id                BIGINT UNSIGNED    DEFAULT NULL COMMENT '基地ID',
  product_id             BIGINT UNSIGNED    NOT NULL COMMENT '商品ID',
  sku_id                 BIGINT UNSIGNED    DEFAULT NULL COMMENT '规格ID',
  production_date        DATE               DEFAULT NULL COMMENT '生产日期',
  expire_date            DATE               DEFAULT NULL COMMENT '保质期至',
  trace_code             VARCHAR(100)       NOT NULL DEFAULT '' COMMENT '溯源码',
  status                 CHAR(1)            NOT NULL DEFAULT '0' COMMENT '溯源状态：0正常，1停用',
  remark                 VARCHAR(500)       DEFAULT NULL COMMENT '备注',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0 COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (trace_batch_id),
  KEY idx_trace_batch_no (batch_no),
  KEY idx_trace_batch_product (product_id),
  KEY idx_trace_batch_code (trace_code),
  KEY idx_trace_batch_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='溯源批次表';

CREATE TABLE IF NOT EXISTS za_trace_node (
  trace_node_id          BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT COMMENT '溯源节点主键',
  trace_batch_id         BIGINT UNSIGNED    NOT NULL COMMENT '溯源批次ID',
  node_type              CHAR(1)            NOT NULL DEFAULT '0' COMMENT '节点类型：0种植，1采摘，2检测，3加工，4包装，5运输',
  node_title             VARCHAR(100)       NOT NULL DEFAULT '' COMMENT '节点标题',
  node_content           VARCHAR(1000)      NOT NULL DEFAULT '' COMMENT '节点内容',
  operator_name          VARCHAR(64)        NOT NULL DEFAULT '' COMMENT '操作人',
  image_urls             VARCHAR(1000)      NOT NULL DEFAULT '' COMMENT '节点图片地址',
  occur_time             DATETIME           DEFAULT NULL COMMENT '发生时间',
  sort                   INT                NOT NULL DEFAULT 0 COMMENT '展示顺序',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0 COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (trace_node_id),
  KEY idx_trace_node_batch (trace_batch_id),
  KEY idx_trace_node_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='溯源节点表';

INSERT IGNORE INTO za_trace_batch (trace_batch_id, batch_no, seller_id, base_id, product_id, sku_id, production_date, expire_date, trace_code, status, remark, create_time, update_time, is_deleted) VALUES
  (1, 'BATCH-LJ-20260320', 1, 1, 1, 1, '2026-03-20', '2028-03-20', 'TRACE-LJ-20260320-001', '0', '明前茶测试批次', NOW(), NOW(), 0);

INSERT IGNORE INTO za_trace_node (trace_node_id, trace_batch_id, node_type, node_title, node_content, operator_name, image_urls, occur_time, sort, create_time, update_time, is_deleted) VALUES
  (1, 1, '1', '明前采摘', '茶园人工采摘一芽一叶鲜叶。', '李师傅', '/images/trace/pick.jpg', NOW(), 1, NOW(), NOW(), 0);

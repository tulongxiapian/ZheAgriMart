SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS zheagri_logistics
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;

USE zheagri_logistics;

-- 物流数据库
-- 所有表使用 is_deleted 作为软删除字段：0正常，1删除。

DROP TABLE IF EXISTS za_logistics;
CREATE TABLE za_logistics (
  logistics_id           BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '物流主键',
  order_id               BIGINT UNSIGNED    NOT NULL                                         COMMENT '订单ID',
  order_no               VARCHAR(64)        NOT NULL DEFAULT ''                              COMMENT '订单编号',
  company_code           VARCHAR(50)        NOT NULL DEFAULT ''                              COMMENT '物流公司编码',
  company_name           VARCHAR(100)       NOT NULL DEFAULT ''                              COMMENT '物流公司名称',
  tracking_no            VARCHAR(100)       NOT NULL DEFAULT ''                              COMMENT '物流单号',
  cold_chain             CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '冷链配送：0否，1是',
  status                 CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '物流状态：0待发货，1运输中，2已签收',
  remark                 VARCHAR(500)       DEFAULT NULL                                     COMMENT '备注',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (logistics_id),
  KEY idx_logistics_order (order_id),
  KEY idx_logistics_tracking (tracking_no),
  KEY idx_logistics_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物流发货表';

INSERT INTO za_logistics (logistics_id, order_id, order_no, company_code, company_name, tracking_no, cold_chain, status, remark, create_time, update_time, is_deleted) VALUES
  (1, 1, 'ZA202607060001', 'SF', '顺丰速运', 'SF202607060001', '0', '1', '测试发货单', NOW(), NOW(), 0);

DROP TABLE IF EXISTS za_logistics_track;
CREATE TABLE za_logistics_track (
  track_id               BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '轨迹主键',
  logistics_id           BIGINT UNSIGNED    NOT NULL                                         COMMENT '物流ID',
  tracking_no            VARCHAR(100)       NOT NULL DEFAULT ''                              COMMENT '物流单号',
  track_status           VARCHAR(50)        NOT NULL DEFAULT ''                              COMMENT '轨迹状态',
  track_content          VARCHAR(500)       NOT NULL DEFAULT ''                              COMMENT '轨迹内容',
  track_time             DATETIME           DEFAULT NULL                                     COMMENT '轨迹发生时间',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (track_id),
  KEY idx_logistics_track_logistics (logistics_id),
  KEY idx_logistics_track_no (tracking_no),
  KEY idx_logistics_track_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物流轨迹表';

INSERT INTO za_logistics_track (track_id, logistics_id, tracking_no, track_status, track_content, track_time, create_time, update_time, is_deleted) VALUES
  (1, 1, 'SF202607060001', '已揽收', '杭州西湖前置仓已揽收', NOW(), NOW(), NOW(), 0);

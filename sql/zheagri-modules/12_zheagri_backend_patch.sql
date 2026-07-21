SET NAMES utf8mb4;

-- 后端持久化补充脚本
-- 适用于已按 01-11 初始化完成后的增量补充。

USE zheagri_product;

INSERT INTO za_product_category (category_id, parent_id, category_name, icon_url, sort, status, create_time, update_time, is_deleted) VALUES
  (10, 0, '鲜果', '/icons/fruit.png', 10, '0', NOW(), NOW(), 0),
  (11, 0, '坚果', '/icons/nut.png', 11, '0', NOW(), NOW(), 0),
  (12, 0, '粮油', '/icons/rice.png', 12, '0', NOW(), NOW(), 0),
  (13, 0, '蔬菜', '/icons/vegetable.png', 13, '0', NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE
  category_name = VALUES(category_name),
  icon_url = VALUES(icon_url),
  sort = VALUES(sort),
  update_time = NOW(),
  is_deleted = 0;

USE zheagri_order;

DROP TABLE IF EXISTS za_order_event;
CREATE TABLE za_order_event (
  event_id               BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '事件主键',
  event_type             VARCHAR(64)        NOT NULL DEFAULT ''                              COMMENT '事件类型',
  biz_no                 VARCHAR(64)        NOT NULL DEFAULT ''                              COMMENT '业务编号',
  payload                TEXT               NULL                                             COMMENT '消息内容',
  send_status            CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '发送状态：0待发送，1已发送，2发送失败',
  retry_count            INT                NOT NULL DEFAULT 0                               COMMENT '重试次数',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (event_id),
  KEY idx_order_event_biz_no (biz_no),
  KEY idx_order_event_status (send_status),
  KEY idx_order_event_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单消息事件表';

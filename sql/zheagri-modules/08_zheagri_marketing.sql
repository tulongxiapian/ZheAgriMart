SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS zheagri_marketing
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;

USE zheagri_marketing;

-- 营销内容数据库
-- 所有表使用 is_deleted 作为软删除字段：0正常，1删除。

DROP TABLE IF EXISTS za_coupon;
CREATE TABLE za_coupon (
  coupon_id              BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '优惠券主键',
  coupon_name            VARCHAR(100)       NOT NULL DEFAULT ''                              COMMENT '优惠券名称',
  seller_id              BIGINT UNSIGNED    DEFAULT NULL                                     COMMENT '适用卖家ID',
  coupon_type            CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '优惠类型：0满减，1折扣',
  face_value             DECIMAL(10,2)      NOT NULL DEFAULT 0.00                            COMMENT '优惠面额',
  min_amount             DECIMAL(10,2)      NOT NULL DEFAULT 0.00                            COMMENT '使用门槛金额',
  total_qty              INT                NOT NULL DEFAULT 0                               COMMENT '发放总量',
  received_qty           INT                NOT NULL DEFAULT 0                               COMMENT '已领取数量',
  used_qty               INT                NOT NULL DEFAULT 0                               COMMENT '已使用数量',
  start_time             DATETIME           DEFAULT NULL                                     COMMENT '生效时间',
  end_time               DATETIME           DEFAULT NULL                                     COMMENT '失效时间',
  status                 CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '优惠券状态：0正常，1停用',
  remark                 VARCHAR(500)       DEFAULT NULL                                     COMMENT '备注',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (coupon_id),
  KEY idx_coupon_seller (seller_id),
  KEY idx_coupon_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券表';

INSERT INTO za_coupon (coupon_id, coupon_name, seller_id, coupon_type, face_value, min_amount, total_qty, received_qty, used_qty, start_time, end_time, status, remark, create_time, update_time, is_deleted) VALUES
  (1, '龙井茶满200减20', 1, '0', 20, 200, 1000, 1, 1, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), '0', '测试优惠券', NOW(), NOW(), 0);

DROP TABLE IF EXISTS za_coupon_receive;
CREATE TABLE za_coupon_receive (
  receive_id             BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '领取主键',
  coupon_id              BIGINT UNSIGNED    NOT NULL                                         COMMENT '优惠券ID',
  account_id             BIGINT UNSIGNED    NOT NULL                                         COMMENT '买家账号ID',
  order_id               BIGINT UNSIGNED    DEFAULT NULL                                     COMMENT '使用订单ID',
  status                 CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '使用状态：0未用，1已用，2过期',
  receive_time           DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '领取时间',
  use_time               DATETIME           DEFAULT NULL                                     COMMENT '使用时间',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (receive_id),
  KEY idx_coupon_receive_coupon (coupon_id),
  KEY idx_coupon_receive_account (account_id),
  KEY idx_coupon_receive_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券领取表';

INSERT INTO za_coupon_receive (receive_id, coupon_id, account_id, order_id, status, receive_time, use_time, create_time, update_time, is_deleted) VALUES
  (1, 1, 2, 1, '1', NOW(), NOW(), NOW(), NOW(), 0);

DROP TABLE IF EXISTS za_banner;
CREATE TABLE za_banner (
  banner_id              BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '横幅主键',
  title                  VARCHAR(100)       NOT NULL DEFAULT ''                              COMMENT '横幅标题',
  image_url              VARCHAR(255)       NOT NULL DEFAULT ''                              COMMENT '横幅图片地址',
  link_url               VARCHAR(255)       NOT NULL DEFAULT ''                              COMMENT '跳转地址',
  position               VARCHAR(50)        NOT NULL DEFAULT 'home'                          COMMENT '展示位置',
  sort                   INT                NOT NULL DEFAULT 0                               COMMENT '显示顺序',
  status                 CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '展示状态：0展示，1隐藏',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (banner_id),
  KEY idx_banner_position (position),
  KEY idx_banner_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='首页横幅表';

INSERT INTO za_banner (banner_id, title, image_url, link_url, position, sort, status, create_time, update_time, is_deleted) VALUES
  (1, '浙江时令好物', '/images/banner/home-season.jpg', '/activity/season', 'home', 1, '0', NOW(), NOW(), 0);

DROP TABLE IF EXISTS za_live_room;
CREATE TABLE za_live_room (
  live_room_id           BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '直播间主键',
  seller_id              BIGINT UNSIGNED    NOT NULL                                         COMMENT '卖家ID',
  room_title             VARCHAR(150)       NOT NULL DEFAULT ''                              COMMENT '直播标题',
  cover_url              VARCHAR(255)       NOT NULL DEFAULT ''                              COMMENT '直播封面地址',
  live_url               VARCHAR(255)       NOT NULL DEFAULT ''                              COMMENT '直播播放地址',
  start_time             DATETIME           DEFAULT NULL                                     COMMENT '开播时间',
  end_time               DATETIME           DEFAULT NULL                                     COMMENT '结束时间',
  status                 CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '直播状态：0未开始，1直播中，2已结束',
  remark                 VARCHAR(500)       DEFAULT NULL                                     COMMENT '备注',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (live_room_id),
  KEY idx_live_room_seller (seller_id),
  KEY idx_live_room_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='助农直播间表';

INSERT INTO za_live_room (live_room_id, seller_id, room_title, cover_url, live_url, start_time, end_time, status, remark, create_time, update_time, is_deleted) VALUES
  (1, 1, '龙井茶园实景直播', '/images/live/longjing-live.jpg', 'https://live.example.com/longjing', NOW(), NULL, '1', '测试直播间', NOW(), NOW(), 0);

DROP TABLE IF EXISTS za_live_product;
CREATE TABLE za_live_product (
  id                     BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '关联主键',
  live_room_id           BIGINT UNSIGNED    NOT NULL                                         COMMENT '直播间ID',
  product_id             BIGINT UNSIGNED    NOT NULL                                         COMMENT '商品ID',
  sort                   INT                NOT NULL DEFAULT 0                               COMMENT '讲解顺序',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (id),
  KEY idx_live_product_room (live_room_id),
  KEY idx_live_product_product (product_id),
  KEY idx_live_product_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='直播商品关联表';

INSERT INTO za_live_product (id, live_room_id, product_id, sort, create_time, update_time, is_deleted) VALUES
  (1, 1, 1, 1, NOW(), NOW(), 0);

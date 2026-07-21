SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS zheagri_order
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;

USE zheagri_order;

-- 订单数据库
-- 所有表使用 is_deleted 作为软删除字段：0正常，1删除。

DROP TABLE IF EXISTS za_cart_item;
CREATE TABLE za_cart_item (
  cart_item_id           BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '购物车明细主键',
  account_id             BIGINT UNSIGNED    NOT NULL                                         COMMENT '买家账号ID',
  seller_id              BIGINT UNSIGNED    NOT NULL                                         COMMENT '卖家ID',
  product_id             BIGINT UNSIGNED    NOT NULL                                         COMMENT '商品ID',
  sku_id                 BIGINT UNSIGNED    NOT NULL                                         COMMENT '规格ID',
  quantity               INT                NOT NULL DEFAULT 1                               COMMENT '购买数量',
  selected               CHAR(1)            NOT NULL DEFAULT '1'                             COMMENT '选中状态：0未选中，1已选中',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (cart_item_id),
  KEY idx_cart_account (account_id),
  KEY idx_cart_sku (sku_id),
  KEY idx_cart_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车明细表';

INSERT INTO za_cart_item (cart_item_id, account_id, seller_id, product_id, sku_id, quantity, selected, create_time, update_time, is_deleted) VALUES
  (1, 2, 1, 1, 1, 2, '1', NOW(), NOW(), 0);

DROP TABLE IF EXISTS za_order;
CREATE TABLE za_order (
  order_id               BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '订单主键',
  order_no               VARCHAR(64)        NOT NULL DEFAULT ''                              COMMENT '订单编号',
  account_id             BIGINT UNSIGNED    NOT NULL                                         COMMENT '买家账号ID',
  seller_id              BIGINT UNSIGNED    NOT NULL                                         COMMENT '卖家ID',
  order_status           CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '订单状态：0待支付，1待发货，2已发货，3已完成，4已关闭',
  pay_status             CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '支付状态：0未支付，1已支付，2已退款',
  logistics_status       CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '物流状态：0待发货，1已发货，2已签收',
  total_amount           DECIMAL(10,2)      NOT NULL DEFAULT 0.00                            COMMENT '商品总金额',
  discount_amount        DECIMAL(10,2)      NOT NULL DEFAULT 0.00                            COMMENT '优惠金额',
  freight_amount         DECIMAL(10,2)      NOT NULL DEFAULT 0.00                            COMMENT '运费金额',
  pay_amount             DECIMAL(10,2)      NOT NULL DEFAULT 0.00                            COMMENT '实付金额',
  receiver_name          VARCHAR(64)        NOT NULL DEFAULT ''                              COMMENT '收货人姓名',
  receiver_phone         VARCHAR(20)        NOT NULL DEFAULT ''                              COMMENT '收货人手机号',
  receiver_address       VARCHAR(500)       NOT NULL DEFAULT ''                              COMMENT '收货地址',
  pay_time               DATETIME           DEFAULT NULL                                     COMMENT '支付时间',
  ship_time              DATETIME           DEFAULT NULL                                     COMMENT '发货时间',
  finish_time            DATETIME           DEFAULT NULL                                     COMMENT '完成时间',
  remark                 VARCHAR(500)       DEFAULT NULL                                     COMMENT '买家留言',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (order_id),
  KEY idx_order_no (order_no),
  KEY idx_order_account (account_id),
  KEY idx_order_seller (seller_id),
  KEY idx_order_status (order_status),
  KEY idx_order_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单主表';

INSERT INTO za_order (order_id, order_no, account_id, seller_id, order_status, pay_status, logistics_status, total_amount, discount_amount, freight_amount, pay_amount, receiver_name, receiver_phone, receiver_address, pay_time, ship_time, finish_time, remark, create_time, update_time, is_deleted) VALUES
  (1, 'ZA202607060001', 2, 1, '1', '1', '0', 336, 20, 0, 316, '陈小明', '13800000002', '浙江省杭州市西湖区文三路100号', NOW(), NULL, NULL, '请尽快发货', NOW(), NOW(), 0);

DROP TABLE IF EXISTS za_order_item;
CREATE TABLE za_order_item (
  order_item_id          BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '订单明细主键',
  order_id               BIGINT UNSIGNED    NOT NULL                                         COMMENT '订单ID',
  order_no               VARCHAR(64)        NOT NULL DEFAULT ''                              COMMENT '订单编号',
  product_id             BIGINT UNSIGNED    NOT NULL                                         COMMENT '商品ID',
  sku_id                 BIGINT UNSIGNED    NOT NULL                                         COMMENT '规格ID',
  product_name           VARCHAR(150)       NOT NULL DEFAULT ''                              COMMENT '下单时商品名称',
  sku_name               VARCHAR(100)       NOT NULL DEFAULT ''                              COMMENT '下单时规格名称',
  product_image          VARCHAR(255)       NOT NULL DEFAULT ''                              COMMENT '下单时商品图片',
  price                  DECIMAL(10,2)      NOT NULL DEFAULT 0.00                            COMMENT '下单单价',
  quantity               INT                NOT NULL DEFAULT 1                               COMMENT '购买数量',
  total_amount           DECIMAL(10,2)      NOT NULL DEFAULT 0.00                            COMMENT '明细总金额',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (order_item_id),
  KEY idx_order_item_order (order_id),
  KEY idx_order_item_sku (sku_id),
  KEY idx_order_item_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单商品明细表';

INSERT INTO za_order_item (order_item_id, order_id, order_no, product_id, sku_id, product_name, sku_name, product_image, price, quantity, total_amount, create_time, update_time, is_deleted) VALUES
  (1, 1, 'ZA202607060001', 1, 1, '明前特级龙井茶', '100g礼盒装', '/images/product/longjing.jpg', 168, 2, 336, NOW(), NOW(), 0);

DROP TABLE IF EXISTS za_payment;
CREATE TABLE za_payment (
  payment_id             BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '支付主键',
  payment_no             VARCHAR(64)        NOT NULL DEFAULT ''                              COMMENT '支付流水号',
  order_id               BIGINT UNSIGNED    NOT NULL                                         COMMENT '订单ID',
  order_no               VARCHAR(64)        NOT NULL DEFAULT ''                              COMMENT '订单编号',
  pay_channel            CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '支付渠道：0微信，1支付宝，2余额',
  pay_amount             DECIMAL(10,2)      NOT NULL DEFAULT 0.00                            COMMENT '支付金额',
  pay_status             CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '支付结果：0待支付，1成功，2失败，3关闭',
  transaction_no         VARCHAR(100)       NOT NULL DEFAULT ''                              COMMENT '第三方交易号',
  pay_time               DATETIME           DEFAULT NULL                                     COMMENT '支付完成时间',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (payment_id),
  KEY idx_payment_no (payment_no),
  KEY idx_payment_order (order_id),
  KEY idx_payment_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付记录表';

INSERT INTO za_payment (payment_id, payment_no, order_id, order_no, pay_channel, pay_amount, pay_status, transaction_no, pay_time, create_time, update_time, is_deleted) VALUES
  (1, 'PAY202607060001', 1, 'ZA202607060001', '0', 316, '1', 'WXTEST202607060001', NOW(), NOW(), NOW(), 0);

DROP TABLE IF EXISTS za_refund;
CREATE TABLE za_refund (
  refund_id              BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '退款主键',
  refund_no              VARCHAR(64)        NOT NULL DEFAULT ''                              COMMENT '退款编号',
  order_id               BIGINT UNSIGNED    NOT NULL                                         COMMENT '订单ID',
  order_no               VARCHAR(64)        NOT NULL DEFAULT ''                              COMMENT '订单编号',
  account_id             BIGINT UNSIGNED    NOT NULL                                         COMMENT '买家账号ID',
  refund_amount          DECIMAL(10,2)      NOT NULL DEFAULT 0.00                            COMMENT '退款金额',
  refund_reason          VARCHAR(255)       NOT NULL DEFAULT ''                              COMMENT '退款原因',
  refund_status          CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '退款状态：0待审，1同意，2拒绝，3已退款',
  remark                 VARCHAR(500)       DEFAULT NULL                                     COMMENT '备注',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (refund_id),
  KEY idx_refund_no (refund_no),
  KEY idx_refund_order (order_id),
  KEY idx_refund_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='退款记录表';

INSERT INTO za_refund (refund_id, refund_no, order_id, order_no, account_id, refund_amount, refund_reason, refund_status, remark, create_time, update_time, is_deleted) VALUES
  (1, 'RF202607060001', 1, 'ZA202607060001', 2, 0, '测试退款记录', '0', '仅用于流程测试', NOW(), NOW(), 0);

DROP TABLE IF EXISTS za_after_sale;
CREATE TABLE za_after_sale (
  after_sale_id          BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '售后主键',
  after_sale_no          VARCHAR(64)        NOT NULL DEFAULT ''                              COMMENT '售后编号',
  order_id               BIGINT UNSIGNED    NOT NULL                                         COMMENT '订单ID',
  order_item_id          BIGINT UNSIGNED    DEFAULT NULL                                     COMMENT '订单明细ID',
  account_id             BIGINT UNSIGNED    NOT NULL                                         COMMENT '买家账号ID',
  seller_id              BIGINT UNSIGNED    NOT NULL                                         COMMENT '卖家ID',
  after_sale_type        CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '售后类型：0退款，1退货退款，2换货',
  reason                 VARCHAR(255)       NOT NULL DEFAULT ''                              COMMENT '申请原因',
  status                 CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '处理状态：0待处理，1处理中，2同意，3拒绝，4完成',
  remark                 VARCHAR(500)       DEFAULT NULL                                     COMMENT '备注',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (after_sale_id),
  KEY idx_after_sale_no (after_sale_no),
  KEY idx_after_sale_order (order_id),
  KEY idx_after_sale_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='售后申请表';

INSERT INTO za_after_sale (after_sale_id, after_sale_no, order_id, order_item_id, account_id, seller_id, after_sale_type, reason, status, remark, create_time, update_time, is_deleted) VALUES
  (1, 'AS202607060001', 1, 1, 2, 1, '0', '测试售后申请', '0', '用于后台待处理测试', NOW(), NOW(), 0);

DROP TABLE IF EXISTS za_review;
CREATE TABLE za_review (
  review_id              BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '评价主键',
  order_id               BIGINT UNSIGNED    NOT NULL                                         COMMENT '订单ID',
  order_item_id          BIGINT UNSIGNED    NOT NULL                                         COMMENT '订单明细ID',
  account_id             BIGINT UNSIGNED    NOT NULL                                         COMMENT '买家账号ID',
  product_id             BIGINT UNSIGNED    NOT NULL                                         COMMENT '商品ID',
  seller_id              BIGINT UNSIGNED    NOT NULL                                         COMMENT '卖家ID',
  score                  TINYINT            NOT NULL DEFAULT 5                               COMMENT '评价分数',
  content                VARCHAR(1000)      NOT NULL DEFAULT ''                              COMMENT '评价内容',
  image_urls             VARCHAR(1000)      NOT NULL DEFAULT ''                              COMMENT '评价图片地址',
  status                 CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '展示状态：0展示，1隐藏',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (review_id),
  KEY idx_review_product (product_id),
  KEY idx_review_seller (seller_id),
  KEY idx_review_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品评价表';

INSERT INTO za_review (review_id, order_id, order_item_id, account_id, product_id, seller_id, score, content, image_urls, status, create_time, update_time, is_deleted) VALUES
  (1, 1, 1, 2, 1, 1, 5, '茶香很清新，包装也很适合送礼。', '/images/review/longjing-review.jpg', '0', NOW(), NOW(), 0);

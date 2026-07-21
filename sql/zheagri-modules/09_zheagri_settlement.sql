SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS zheagri_settlement
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;

USE zheagri_settlement;

-- 结算数据库
-- 所有表使用 is_deleted 作为软删除字段：0正常，1删除。

DROP TABLE IF EXISTS za_settlement_bill;
CREATE TABLE za_settlement_bill (
  bill_id                BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '账单主键',
  bill_no                VARCHAR(64)        NOT NULL DEFAULT ''                              COMMENT '账单编号',
  seller_id              BIGINT UNSIGNED    NOT NULL                                         COMMENT '卖家ID',
  settlement_period      VARCHAR(20)        NOT NULL DEFAULT ''                              COMMENT '结算周期',
  order_amount           DECIMAL(10,2)      NOT NULL DEFAULT 0.00                            COMMENT '订单总额',
  refund_amount          DECIMAL(10,2)      NOT NULL DEFAULT 0.00                            COMMENT '退款总额',
  commission_amount      DECIMAL(10,2)      NOT NULL DEFAULT 0.00                            COMMENT '平台佣金',
  settlement_amount      DECIMAL(10,2)      NOT NULL DEFAULT 0.00                            COMMENT '应结算金额',
  bill_status            CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '账单状态：0待结算，1已结算，2异常',
  remark                 VARCHAR(500)       DEFAULT NULL                                     COMMENT '备注',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (bill_id),
  KEY idx_settlement_bill_no (bill_no),
  KEY idx_settlement_bill_seller (seller_id),
  KEY idx_settlement_bill_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='卖家结算账单表';

INSERT INTO za_settlement_bill (bill_id, bill_no, seller_id, settlement_period, order_amount, refund_amount, commission_amount, settlement_amount, bill_status, remark, create_time, update_time, is_deleted) VALUES
  (1, 'ST202607060001', 1, '2026-07', 316, 0, 15.8, 300.2, '0', '测试结算账单', NOW(), NOW(), 0);

DROP TABLE IF EXISTS za_withdraw_apply;
CREATE TABLE za_withdraw_apply (
  withdraw_id            BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '提现主键',
  withdraw_no            VARCHAR(64)        NOT NULL DEFAULT ''                              COMMENT '提现编号',
  seller_id              BIGINT UNSIGNED    NOT NULL                                         COMMENT '卖家ID',
  withdraw_amount        DECIMAL(10,2)      NOT NULL DEFAULT 0.00                            COMMENT '提现金额',
  bank_name              VARCHAR(100)       NOT NULL DEFAULT ''                              COMMENT '收款银行',
  bank_account           VARCHAR(100)       NOT NULL DEFAULT ''                              COMMENT '收款账号',
  account_name           VARCHAR(100)       NOT NULL DEFAULT ''                              COMMENT '收款户名',
  audit_status           CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '审核状态：0待审，1通过，2拒绝',
  audit_remark           VARCHAR(500)       DEFAULT NULL                                     COMMENT '审核说明',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (withdraw_id),
  KEY idx_withdraw_no (withdraw_no),
  KEY idx_withdraw_seller (seller_id),
  KEY idx_withdraw_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='卖家提现申请表';

INSERT INTO za_withdraw_apply (withdraw_id, withdraw_no, seller_id, withdraw_amount, bank_name, bank_account, account_name, audit_status, audit_remark, create_time, update_time, is_deleted) VALUES
  (1, 'WD202607060001', 1, 300.2, '浙江农商银行', '6222000000000001', '李师傅', '0', '测试提现申请', NOW(), NOW(), 0);

DROP TABLE IF EXISTS za_seller_account_flow;
CREATE TABLE za_seller_account_flow (
  flow_id                BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '流水主键',
  seller_id              BIGINT UNSIGNED    NOT NULL                                         COMMENT '卖家ID',
  flow_no                VARCHAR(64)        NOT NULL DEFAULT ''                              COMMENT '资金流水号',
  business_no            VARCHAR(64)        NOT NULL DEFAULT ''                              COMMENT '关联业务单号',
  flow_type              CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '流水类型：0收入，1支出，2冻结，3解冻',
  amount                 DECIMAL(10,2)      NOT NULL DEFAULT 0.00                            COMMENT '发生金额',
  balance_after          DECIMAL(10,2)      NOT NULL DEFAULT 0.00                            COMMENT '发生后余额',
  remark                 VARCHAR(500)       DEFAULT NULL                                     COMMENT '备注',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (flow_id),
  KEY idx_seller_flow_seller (seller_id),
  KEY idx_seller_flow_no (flow_no),
  KEY idx_seller_flow_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='卖家资金流水表';

INSERT INTO za_seller_account_flow (flow_id, seller_id, flow_no, business_no, flow_type, amount, balance_after, remark, create_time, update_time, is_deleted) VALUES
  (1, 1, 'FL202607060001', 'ZA202607060001', '0', 300.2, 300.2, '订单结算收入测试', NOW(), NOW(), 0);

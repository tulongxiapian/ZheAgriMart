SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS zheagri_supplier
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;

USE zheagri_supplier;

-- 卖家与产地数据库
-- 所有表使用 is_deleted 作为软删除字段：0正常，1删除。

DROP TABLE IF EXISTS za_seller;
CREATE TABLE za_seller (
  seller_id              BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '卖家主键',
  account_id             BIGINT UNSIGNED    NOT NULL                                         COMMENT '卖家账号ID',
  shop_name              VARCHAR(100)       NOT NULL DEFAULT ''                              COMMENT '店铺名称',
  seller_type            CHAR(1)            NOT NULL DEFAULT '1'                             COMMENT '主体类型：0农户，1合作社，2企业',
  contact_name           VARCHAR(64)        NOT NULL DEFAULT ''                              COMMENT '联系人姓名',
  contact_phone          VARCHAR(20)        NOT NULL DEFAULT ''                              COMMENT '联系人手机号',
  province               VARCHAR(50)        NOT NULL DEFAULT '浙江省'                           COMMENT '所在省份',
  city                   VARCHAR(50)        NOT NULL DEFAULT ''                              COMMENT '所在城市',
  district               VARCHAR(50)        NOT NULL DEFAULT ''                              COMMENT '所在区县',
  detail_address         VARCHAR(255)       NOT NULL DEFAULT ''                              COMMENT '详细地址',
  audit_status           CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '审核状态：0待审，1通过，2拒绝',
  status                 CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '经营状态：0正常，1停用',
  remark                 VARCHAR(500)       DEFAULT NULL                                     COMMENT '备注',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (seller_id),
  KEY idx_seller_account (account_id),
  KEY idx_seller_audit_status (audit_status),
  KEY idx_seller_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='卖家主体表';

INSERT INTO za_seller (seller_id, account_id, shop_name, seller_type, contact_name, contact_phone, province, city, district, detail_address, audit_status, status, remark, create_time, update_time, is_deleted) VALUES
  (1, 3, '西湖龙井茶园', '0', '李师傅', '13800000003', '浙江省', '杭州市', '西湖区', '龙坞茶镇 1 号', '1', '0', '测试卖家', NOW(), NOW(), 0);

DROP TABLE IF EXISTS za_seller_certification;
CREATE TABLE za_seller_certification (
  cert_id                BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '资质主键',
  seller_id              BIGINT UNSIGNED    NOT NULL                                         COMMENT '卖家ID',
  cert_type              VARCHAR(50)        NOT NULL DEFAULT ''                              COMMENT '资质类别',
  cert_name              VARCHAR(100)       NOT NULL DEFAULT ''                              COMMENT '资质名称',
  cert_no                VARCHAR(100)       NOT NULL DEFAULT ''                              COMMENT '资质编号',
  file_url               VARCHAR(255)       NOT NULL DEFAULT ''                              COMMENT '资质文件地址',
  audit_status           CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '审核状态：0待审，1通过，2拒绝',
  audit_remark           VARCHAR(500)       DEFAULT NULL                                     COMMENT '审核说明',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (cert_id),
  KEY idx_seller_cert_seller (seller_id),
  KEY idx_seller_cert_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='卖家资质表';

INSERT INTO za_seller_certification (cert_id, seller_id, cert_type, cert_name, cert_no, file_url, audit_status, audit_remark, create_time, update_time, is_deleted) VALUES
  (1, 1, 'food_license', '食品经营许可证', 'ZJSP20260706001', '/files/cert/food-license-demo.jpg', '1', '测试资质通过', NOW(), NOW(), 0);

DROP TABLE IF EXISTS za_farm_base;
CREATE TABLE za_farm_base (
  base_id                BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '基地主键',
  seller_id              BIGINT UNSIGNED    NOT NULL                                         COMMENT '卖家ID',
  base_name              VARCHAR(100)       NOT NULL DEFAULT ''                              COMMENT '基地名称',
  province               VARCHAR(50)        NOT NULL DEFAULT '浙江省'                           COMMENT '基地省份',
  city                   VARCHAR(50)        NOT NULL DEFAULT ''                              COMMENT '基地城市',
  district               VARCHAR(50)        NOT NULL DEFAULT ''                              COMMENT '基地区县',
  detail_address         VARCHAR(255)       NOT NULL DEFAULT ''                              COMMENT '基地详细地址',
  longitude              DECIMAL(10,6)      DEFAULT NULL                                     COMMENT '经度',
  latitude               DECIMAL(10,6)      DEFAULT NULL                                     COMMENT '纬度',
  main_products          VARCHAR(255)       NOT NULL DEFAULT ''                              COMMENT '主营农产品',
  base_area              DECIMAL(10,2)      DEFAULT NULL                                     COMMENT '基地面积',
  status                 CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '基地状态：0正常，1停用',
  remark                 VARCHAR(500)       DEFAULT NULL                                     COMMENT '备注',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (base_id),
  KEY idx_farm_base_seller (seller_id),
  KEY idx_farm_base_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='农产品基地表';

INSERT INTO za_farm_base (base_id, seller_id, base_name, province, city, district, detail_address, longitude, latitude, main_products, base_area, status, remark, create_time, update_time, is_deleted) VALUES
  (1, 1, '龙坞龙井茶基地', '浙江省', '杭州市', '西湖区', '龙坞茶镇茶园区', 120.075321, 30.209876, '龙井茶,安吉白茶', 120.5, '0', '测试基地', NOW(), NOW(), 0);

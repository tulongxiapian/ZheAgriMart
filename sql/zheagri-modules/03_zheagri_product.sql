SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS zheagri_product
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;

USE zheagri_product;

-- 商品数据库
-- 所有表使用 is_deleted 作为软删除字段：0正常，1删除。

DROP TABLE IF EXISTS za_product_category;
CREATE TABLE za_product_category (
  category_id            BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '分类主键',
  parent_id              BIGINT UNSIGNED    NOT NULL DEFAULT 0                               COMMENT '上级分类ID',
  category_name          VARCHAR(100)       NOT NULL DEFAULT ''                              COMMENT '分类名称',
  icon_url               VARCHAR(255)       NOT NULL DEFAULT ''                              COMMENT '分类图标地址',
  sort                   INT                NOT NULL DEFAULT 0                               COMMENT '显示顺序',
  status                 CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '分类状态：0正常，1停用',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (category_id),
  KEY idx_product_category_parent (parent_id),
  KEY idx_product_category_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

INSERT INTO za_product_category (category_id, parent_id, category_name, icon_url, sort, status, create_time, update_time, is_deleted) VALUES
  (1, 0, '茶叶', '/icons/tea.png', 1, '0', NOW(), NOW(), 0),
  (2, 0, '水产', '/icons/seafood.png', 2, '0', NOW(), NOW(), 0);

DROP TABLE IF EXISTS za_product;
CREATE TABLE za_product (
  product_id             BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '商品主键',
  seller_id              BIGINT UNSIGNED    NOT NULL                                         COMMENT '卖家ID',
  category_id            BIGINT UNSIGNED    NOT NULL                                         COMMENT '分类ID',
  product_name           VARCHAR(150)       NOT NULL DEFAULT ''                              COMMENT '商品名称',
  subtitle               VARCHAR(255)       NOT NULL DEFAULT ''                              COMMENT '商品卖点',
  main_image             VARCHAR(255)       NOT NULL DEFAULT ''                              COMMENT '商品主图地址',
  origin_province        VARCHAR(50)        NOT NULL DEFAULT '浙江省'                           COMMENT '产地省份',
  origin_city            VARCHAR(50)        NOT NULL DEFAULT ''                              COMMENT '产地城市',
  origin_district        VARCHAR(50)        NOT NULL DEFAULT ''                              COMMENT '产地区县',
  origin_detail          VARCHAR(255)       NOT NULL DEFAULT ''                              COMMENT '产地详细说明',
  unit                   VARCHAR(20)        NOT NULL DEFAULT '件'                             COMMENT '销售单位',
  min_price              DECIMAL(10,2)      NOT NULL DEFAULT 0.00                            COMMENT '最低销售价',
  max_price              DECIMAL(10,2)      NOT NULL DEFAULT 0.00                            COMMENT '最高销售价',
  sale_count             INT                NOT NULL DEFAULT 0                               COMMENT '累计销量',
  trace_enabled          CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '溯源开关：0关闭，1开启',
  audit_status           CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '审核状态：0待审，1通过，2拒绝',
  status                 CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '商品状态：0草稿，1上架，2下架',
  remark                 VARCHAR(500)       DEFAULT NULL                                     COMMENT '备注',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (product_id),
  KEY idx_product_seller (seller_id),
  KEY idx_product_category (category_id),
  KEY idx_product_status (status),
  KEY idx_product_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品主表';

INSERT INTO za_product (product_id, seller_id, category_id, product_name, subtitle, main_image, origin_province, origin_city, origin_district, origin_detail, unit, min_price, max_price, sale_count, trace_enabled, audit_status, status, remark, create_time, update_time, is_deleted) VALUES
  (1, 1, 1, '明前特级龙井茶', '西湖产区，豆香鲜爽', '/images/product/longjing.jpg', '浙江省', '杭州市', '西湖区', '西湖龙坞核心茶园', '盒', 168, 268, 36, '1', '1', '1', '测试商品', NOW(), NOW(), 0);

DROP TABLE IF EXISTS za_product_sku;
CREATE TABLE za_product_sku (
  sku_id                 BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '规格主键',
  product_id             BIGINT UNSIGNED    NOT NULL                                         COMMENT '商品ID',
  sku_name               VARCHAR(100)       NOT NULL DEFAULT ''                              COMMENT '规格名称',
  sku_code               VARCHAR(64)        NOT NULL DEFAULT ''                              COMMENT '规格编码',
  spec_json              VARCHAR(1000)      NOT NULL DEFAULT ''                              COMMENT '规格属性',
  image_url              VARCHAR(255)       NOT NULL DEFAULT ''                              COMMENT '规格图片地址',
  price                  DECIMAL(10,2)      NOT NULL DEFAULT 0.00                            COMMENT '销售价格',
  market_price           DECIMAL(10,2)      NOT NULL DEFAULT 0.00                            COMMENT '划线价格',
  weight                 DECIMAL(10,3)      DEFAULT NULL                                     COMMENT '商品重量',
  status                 CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '规格状态：0正常，1停用',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (sku_id),
  KEY idx_product_sku_product (product_id),
  KEY idx_product_sku_code (sku_code),
  KEY idx_product_sku_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品规格表';

INSERT INTO za_product_sku (sku_id, product_id, sku_name, sku_code, spec_json, image_url, price, market_price, weight, status, create_time, update_time, is_deleted) VALUES
  (1, 1, '100g礼盒装', 'LJ-100G-GIFT', '{"重量":"100g","包装":"礼盒"}', '/images/product/longjing-sku.jpg', 168, 198, 0.2, '0', NOW(), NOW(), 0);

DROP TABLE IF EXISTS za_product_image;
CREATE TABLE za_product_image (
  image_id               BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '图片主键',
  product_id             BIGINT UNSIGNED    NOT NULL                                         COMMENT '商品ID',
  image_url              VARCHAR(255)       NOT NULL DEFAULT ''                              COMMENT '图片地址',
  image_type             CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '图片用途：0主图，1详情图',
  sort                   INT                NOT NULL DEFAULT 0                               COMMENT '显示顺序',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (image_id),
  KEY idx_product_image_product (product_id),
  KEY idx_product_image_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品图片表';

INSERT INTO za_product_image (image_id, product_id, image_url, image_type, sort, create_time, update_time, is_deleted) VALUES
  (1, 1, '/images/product/longjing-detail-1.jpg', '1', 1, NOW(), NOW(), 0);

DROP TABLE IF EXISTS za_product_certification;
CREATE TABLE za_product_certification (
  cert_id                BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '认证主键',
  product_id             BIGINT UNSIGNED    NOT NULL                                         COMMENT '商品ID',
  cert_name              VARCHAR(100)       NOT NULL DEFAULT ''                              COMMENT '认证名称',
  cert_no                VARCHAR(100)       NOT NULL DEFAULT ''                              COMMENT '认证编号',
  file_url               VARCHAR(255)       NOT NULL DEFAULT ''                              COMMENT '认证文件地址',
  issue_org              VARCHAR(100)       NOT NULL DEFAULT ''                              COMMENT '签发机构',
  issue_date             DATE               DEFAULT NULL                                     COMMENT '签发日期',
  expire_date            DATE               DEFAULT NULL                                     COMMENT '有效期至',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (cert_id),
  KEY idx_product_cert_product (product_id),
  KEY idx_product_cert_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品认证表';

INSERT INTO za_product_certification (cert_id, product_id, cert_name, cert_no, file_url, issue_org, issue_date, expire_date, create_time, update_time, is_deleted) VALUES
  (1, 1, '绿色食品认证', 'GF-ZJ-2026-001', '/files/product/green-cert.pdf', '浙江省农产品质量中心', '2026-03-01', '2029-03-01', NOW(), NOW(), 0);

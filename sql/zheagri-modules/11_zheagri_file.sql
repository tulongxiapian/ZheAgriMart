SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS zheagri_file
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;

USE zheagri_file;

-- 文件资源数据库
-- 所有表使用 is_deleted 作为软删除字段：0正常，1删除。

DROP TABLE IF EXISTS za_file_resource;
CREATE TABLE za_file_resource (
  file_id                BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '文件主键',
  business_type          VARCHAR(50)        NOT NULL DEFAULT ''                              COMMENT '业务场景',
  business_id            BIGINT UNSIGNED    DEFAULT NULL                                     COMMENT '业务数据ID',
  file_name              VARCHAR(255)       NOT NULL DEFAULT ''                              COMMENT '文件名称',
  file_url               VARCHAR(255)       NOT NULL DEFAULT ''                              COMMENT '文件访问地址',
  file_type              VARCHAR(50)        NOT NULL DEFAULT ''                              COMMENT '文件后缀或媒体类型',
  file_size              BIGINT             NOT NULL DEFAULT 0                               COMMENT '文件大小',
  uploader_id            BIGINT UNSIGNED    DEFAULT NULL                                     COMMENT '上传人账号ID',
  remark                 VARCHAR(500)       DEFAULT NULL                                     COMMENT '备注',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (file_id),
  KEY idx_file_business (business_type, business_id),
  KEY idx_file_uploader (uploader_id),
  KEY idx_file_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='业务文件资源表';

INSERT INTO za_file_resource (file_id, business_type, business_id, file_name, file_url, file_type, file_size, uploader_id, remark, create_time, update_time, is_deleted) VALUES
  (1, 'product', 1, 'longjing.jpg', '/images/product/longjing.jpg', 'jpg', 204800, 3, '测试商品图片', NOW(), NOW(), 0);

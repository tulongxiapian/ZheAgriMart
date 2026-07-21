SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS zheagri_account
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;

USE zheagri_account;

-- 账号权限数据库
-- 所有表使用 is_deleted 作为软删除字段：0正常，1删除。

DROP TABLE IF EXISTS za_account;
CREATE TABLE za_account (
  account_id             BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '账号主键',
  username               VARCHAR(64)        NOT NULL DEFAULT ''                              COMMENT '登录账号',
  password               VARCHAR(128)       NOT NULL DEFAULT ''                              COMMENT '登录密码密文',
  phone                  VARCHAR(20)        NOT NULL DEFAULT ''                              COMMENT '手机号',
  email                  VARCHAR(100)       NOT NULL DEFAULT ''                              COMMENT '邮箱',
  nickname               VARCHAR(64)        NOT NULL DEFAULT ''                              COMMENT '昵称',
  avatar                 VARCHAR(255)       NOT NULL DEFAULT ''                              COMMENT '头像地址',
  account_type           CHAR(1)            NOT NULL DEFAULT '1'                             COMMENT '账号身份：0管理员，1用户，2卖家',
  status                 CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '账号状态：0正常，1停用',
  sys_user_id            BIGINT             DEFAULT NULL                                     COMMENT '关联若依系统用户ID',
  last_login_ip          VARCHAR(128)       NOT NULL DEFAULT ''                              COMMENT '最后登录IP',
  last_login_time        DATETIME           DEFAULT NULL                                     COMMENT '最后登录时间',
  remark                 VARCHAR(500)       DEFAULT NULL                                     COMMENT '备注',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (account_id),
  KEY idx_account_username (username),
  KEY idx_account_phone (phone),
  KEY idx_account_type (account_type),
  KEY idx_account_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='平台账号表';

INSERT INTO za_account (account_id, username, password, phone, email, nickname, avatar, account_type, status, sys_user_id, last_login_ip, last_login_time, remark, create_time, update_time, is_deleted) VALUES
  (1, 'platform_admin', '$2a$10$demoAdminPassword', '13800000001', 'admin@zheagri.test', '平台管理员', '', '0', '0', 1, '127.0.0.1', NOW(), '测试管理员', NOW(), NOW(), 0),
  (2, 'buyer_chen', '$2a$10$demoBuyerPassword', '13800000002', 'buyer@zheagri.test', '陈先生', '', '1', '0', NULL, '127.0.0.1', NOW(), '测试买家', NOW(), NOW(), 0),
  (3, 'seller_longjing', '$2a$10$demoSellerPassword', '13800000003', 'seller@zheagri.test', '西湖茶农', '', '2', '0', NULL, '127.0.0.1', NOW(), '测试卖家', NOW(), NOW(), 0);

DROP TABLE IF EXISTS za_role;
CREATE TABLE za_role (
  role_id                BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '角色主键',
  role_code              VARCHAR(64)        NOT NULL DEFAULT ''                              COMMENT '角色编码',
  role_name              VARCHAR(64)        NOT NULL DEFAULT ''                              COMMENT '角色名称',
  role_type              CHAR(1)            NOT NULL DEFAULT '1'                             COMMENT '角色归属：0管理员，1用户，2卖家',
  sort                   INT                NOT NULL DEFAULT 0                               COMMENT '显示顺序',
  status                 CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '角色状态：0正常，1停用',
  remark                 VARCHAR(500)       DEFAULT NULL                                     COMMENT '备注',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (role_id),
  KEY idx_role_code (role_code),
  KEY idx_role_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='业务角色表';

INSERT INTO za_role (role_id, role_code, role_name, role_type, sort, status, remark, create_time, update_time, is_deleted) VALUES
  (1, 'ADMIN', '平台管理员', '0', 1, '0', '平台后台管理角色', NOW(), NOW(), 0),
  (2, 'USER', '普通用户', '1', 2, '0', '消费者角色', NOW(), NOW(), 0),
  (3, 'SELLER', '卖家', '2', 3, '0', '农户或合作社角色', NOW(), NOW(), 0);

DROP TABLE IF EXISTS za_permission;
CREATE TABLE za_permission (
  permission_id          BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '权限主键',
  parent_id              BIGINT UNSIGNED    NOT NULL DEFAULT 0                               COMMENT '上级权限ID',
  permission_code        VARCHAR(100)       NOT NULL DEFAULT ''                              COMMENT '权限编码',
  permission_name        VARCHAR(100)       NOT NULL DEFAULT ''                              COMMENT '权限名称',
  resource_type          CHAR(1)            NOT NULL DEFAULT '1'                             COMMENT '资源归属：0菜单，1接口，2按钮',
  resource_path          VARCHAR(255)       NOT NULL DEFAULT ''                              COMMENT '资源路径',
  request_method         VARCHAR(20)        NOT NULL DEFAULT ''                              COMMENT '请求方式',
  sort                   INT                NOT NULL DEFAULT 0                               COMMENT '显示顺序',
  status                 CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '权限状态：0正常，1停用',
  remark                 VARCHAR(500)       DEFAULT NULL                                     COMMENT '备注',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (permission_id),
  KEY idx_permission_code (permission_code),
  KEY idx_permission_parent (parent_id),
  KEY idx_permission_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='业务权限表';

INSERT INTO za_permission (permission_id, parent_id, permission_code, permission_name, resource_type, resource_path, request_method, sort, status, remark, create_time, update_time, is_deleted) VALUES
  (1, 0, 'product:view', '商品查看', '1', '/product/**', 'GET', 1, '0', '浏览商品', NOW(), NOW(), 0),
  (2, 0, 'order:create', '创建订单', '1', '/order/**', 'POST', 2, '0', '提交订单', NOW(), NOW(), 0),
  (3, 0, 'seller:manage', '卖家管理', '1', '/seller/**', '', 3, '0', '卖家端操作', NOW(), NOW(), 0),
  (4, 0, 'admin:manage', '后台管理', '1', '/admin/**', '', 4, '0', '平台后台操作', NOW(), NOW(), 0);

DROP TABLE IF EXISTS za_account_role;
CREATE TABLE za_account_role (
  id                     BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '关联主键',
  account_id             BIGINT UNSIGNED    NOT NULL                                         COMMENT '账号ID',
  role_id                BIGINT UNSIGNED    NOT NULL                                         COMMENT '角色ID',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (id),
  KEY idx_account_role_account (account_id),
  KEY idx_account_role_role (role_id),
  KEY idx_account_role_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='账号角色关联表';

INSERT INTO za_account_role (id, account_id, role_id, create_time, update_time, is_deleted) VALUES
  (1, 1, 1, NOW(), NOW(), 0),
  (2, 2, 2, NOW(), NOW(), 0),
  (3, 3, 3, NOW(), NOW(), 0);

DROP TABLE IF EXISTS za_role_permission;
CREATE TABLE za_role_permission (
  id                     BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '关联主键',
  role_id                BIGINT UNSIGNED    NOT NULL                                         COMMENT '角色ID',
  permission_id          BIGINT UNSIGNED    NOT NULL                                         COMMENT '权限ID',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (id),
  KEY idx_role_permission_role (role_id),
  KEY idx_role_permission_permission (permission_id),
  KEY idx_role_permission_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

INSERT INTO za_role_permission (id, role_id, permission_id, create_time, update_time, is_deleted) VALUES
  (1, 1, 1, NOW(), NOW(), 0),
  (2, 1, 2, NOW(), NOW(), 0),
  (3, 1, 3, NOW(), NOW(), 0),
  (4, 1, 4, NOW(), NOW(), 0),
  (5, 2, 1, NOW(), NOW(), 0),
  (6, 2, 2, NOW(), NOW(), 0),
  (7, 3, 1, NOW(), NOW(), 0),
  (8, 3, 3, NOW(), NOW(), 0);

DROP TABLE IF EXISTS za_user_profile;
CREATE TABLE za_user_profile (
  profile_id             BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '资料主键',
  account_id             BIGINT UNSIGNED    NOT NULL                                         COMMENT '账号ID',
  real_name              VARCHAR(64)        NOT NULL DEFAULT ''                              COMMENT '真实姓名',
  gender                 CHAR(1)            NOT NULL DEFAULT '2'                             COMMENT '性别：0男，1女，2未知',
  birthday               DATE               DEFAULT NULL                                     COMMENT '生日',
  province               VARCHAR(50)        NOT NULL DEFAULT ''                              COMMENT '所在省份',
  city                   VARCHAR(50)        NOT NULL DEFAULT ''                              COMMENT '所在城市',
  district               VARCHAR(50)        NOT NULL DEFAULT ''                              COMMENT '所在区县',
  remark                 VARCHAR(500)       DEFAULT NULL                                     COMMENT '备注',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (profile_id),
  KEY idx_user_profile_account (account_id),
  KEY idx_user_profile_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户资料表';

INSERT INTO za_user_profile (profile_id, account_id, real_name, gender, birthday, province, city, district, remark, create_time, update_time, is_deleted) VALUES
  (1, 2, '陈小明', '0', '1992-05-20', '浙江省', '杭州市', '西湖区', '测试消费者资料', NOW(), NOW(), 0);

DROP TABLE IF EXISTS za_user_address;
CREATE TABLE za_user_address (
  address_id             BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT                          COMMENT '地址主键',
  account_id             BIGINT UNSIGNED    NOT NULL                                         COMMENT '账号ID',
  receiver_name          VARCHAR(64)        NOT NULL DEFAULT ''                              COMMENT '收货人姓名',
  receiver_phone         VARCHAR(20)        NOT NULL DEFAULT ''                              COMMENT '收货人手机号',
  province               VARCHAR(50)        NOT NULL DEFAULT ''                              COMMENT '收货省份',
  city                   VARCHAR(50)        NOT NULL DEFAULT ''                              COMMENT '收货城市',
  district               VARCHAR(50)        NOT NULL DEFAULT ''                              COMMENT '收货区县',
  detail_address         VARCHAR(255)       NOT NULL DEFAULT ''                              COMMENT '详细地址',
  postal_code            VARCHAR(20)        NOT NULL DEFAULT ''                              COMMENT '邮政编码',
  is_default             CHAR(1)            NOT NULL DEFAULT '0'                             COMMENT '默认地址：0否，1是',
  create_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP               COMMENT '创建时间',
  update_time            DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted             TINYINT(1)         NOT NULL DEFAULT 0                               COMMENT '软删除状态：0正常，1删除',
  PRIMARY KEY (address_id),
  KEY idx_user_address_account (account_id),
  KEY idx_user_address_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收货地址表';

INSERT INTO za_user_address (address_id, account_id, receiver_name, receiver_phone, province, city, district, detail_address, postal_code, is_default, create_time, update_time, is_deleted) VALUES
  (1, 2, '陈小明', '13800000002', '浙江省', '杭州市', '西湖区', '文三路 100 号', '310000', '1', NOW(), NOW(), 0);

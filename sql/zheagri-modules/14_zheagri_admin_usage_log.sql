CREATE DATABASE IF NOT EXISTS zheagri_account
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE zheagri_account;

CREATE TABLE IF NOT EXISTS za_admin_usage_log (
  usage_id              BIGINT UNSIGNED    NOT NULL AUTO_INCREMENT COMMENT '后台使用记录主键',
  user_name             VARCHAR(64)        NOT NULL DEFAULT ''     COMMENT '后台操作用户',
  request_method        VARCHAR(16)        NOT NULL DEFAULT ''     COMMENT '请求方式',
  request_uri           VARCHAR(500)       NOT NULL DEFAULT ''     COMMENT '请求地址',
  controller_method     VARCHAR(300)       NOT NULL DEFAULT ''     COMMENT '后端控制器方法',
  request_ip            VARCHAR(128)       NOT NULL DEFAULT ''     COMMENT '请求来源IP',
  user_agent            VARCHAR(500)       NOT NULL DEFAULT ''     COMMENT '浏览器或客户端标识',
  request_params        VARCHAR(2000)      NOT NULL DEFAULT ''     COMMENT '请求参数摘要',
  response_summary      VARCHAR(2000)      NOT NULL DEFAULT ''     COMMENT '响应结果摘要',
  status                CHAR(1)            NOT NULL DEFAULT '0'    COMMENT '执行状态：0成功，1失败',
  error_message         VARCHAR(2000)      NOT NULL DEFAULT ''     COMMENT '失败原因',
  cost_time             BIGINT UNSIGNED    NOT NULL DEFAULT 0      COMMENT '接口耗时毫秒',
  create_time           DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time           DATETIME           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  is_deleted            TINYINT            NOT NULL DEFAULT 0      COMMENT '是否删除：0未删除，1已删除',
  PRIMARY KEY (usage_id),
  KEY idx_admin_usage_user (user_name),
  KEY idx_admin_usage_status (status),
  KEY idx_admin_usage_create_time (create_time),
  KEY idx_admin_usage_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='后台管理系统使用记录';

INSERT INTO za_admin_usage_log
(usage_id, user_name, request_method, request_uri, controller_method, request_ip, user_agent, request_params, response_summary, status, error_message, cost_time, create_time, update_time, is_deleted)
VALUES
(1, 'admin', 'GET', '/admin-bff/dashboard', 'com.zheagri.adminbff.controller.AdminConsoleController.dashboard', '127.0.0.1', 'Chrome', '{}', '查询成功', '0', '', 35, NOW(), NOW(), 0),
(2, 'admin', 'GET', '/admin-bff/users/list', 'com.zheagri.adminbff.controller.AdminConsoleController.listUsers', '127.0.0.1', 'Chrome', '{pageNum=1,pageSize=10}', '查询成功', '0', '', 42, NOW(), NOW(), 0),
(3, 'seller_admin', 'PUT', '/admin-bff/users/2', 'com.zheagri.adminbff.controller.AdminConsoleController.updateUser', '127.0.0.1', 'Chrome', '{id=2}', '更新成功', '0', '', 58, NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE update_time = VALUES(update_time);

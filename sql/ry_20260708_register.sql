-- ----------------------------
-- 注册功能数据库迁移脚本
-- 日期: 2026-07-08
-- 作者: Database Engineer
-- ----------------------------

-- ----------------------------
-- 1. 扩展用户表 sys_user 字段
-- ----------------------------
ALTER TABLE sys_user 
  ADD COLUMN email_verify_status CHAR(1) DEFAULT '0' COMMENT '邮箱验证状态（0未验证 1已验证）' AFTER phonenumber,
  ADD COLUMN phonenumber_verify_status CHAR(1) DEFAULT '0' COMMENT '手机验证状态（0未验证 1已验证）' AFTER email_verify_status,
  ADD COLUMN register_type VARCHAR(20) DEFAULT 'default' COMMENT '注册类型（default/email/phone）' AFTER phonenumber_verify_status,
  ADD COLUMN register_ip VARCHAR(128) DEFAULT '' COMMENT '注册IP' AFTER register_type;

-- 回滚: 删除新增字段
-- ALTER TABLE sys_user 
--   DROP COLUMN email_verify_status,
--   DROP COLUMN phonenumber_verify_status,
--   DROP COLUMN register_type,
--   DROP COLUMN register_ip;

-- ----------------------------
-- 2. 创建验证码表 sys_verify_code
-- ----------------------------
DROP TABLE IF EXISTS sys_verify_code;
CREATE TABLE sys_verify_code (
  code_id          BIGINT(20)      NOT NULL AUTO_INCREMENT    COMMENT '验证码ID',
  target           VARCHAR(100)    NOT NULL                   COMMENT '目标：邮箱/手机号',
  type             VARCHAR(20)     NOT NULL                   COMMENT '类型：email/sms',
  code             VARCHAR(10)     NOT NULL                   COMMENT '验证码',
  purpose          VARCHAR(20)     NOT NULL                   COMMENT '用途：register/resetpwd/bind',
  status           CHAR(1)         DEFAULT '0'                 COMMENT '状态（0未使用 1已使用 2已过期）',
  send_ip          VARCHAR(128)    DEFAULT ''                  COMMENT '发送IP',
  verify_ip        VARCHAR(128)    DEFAULT ''                  COMMENT '验证IP',
  verify_count     INT(4)          DEFAULT 0                   COMMENT '验证次数',
  expire_time      DATETIME        NOT NULL                   COMMENT '过期时间',
  create_by        VARCHAR(64)     DEFAULT ''                 COMMENT '创建者',
  create_time      DATETIME        DEFAULT CURRENT_TIMESTAMP  COMMENT '创建时间',
  update_by        VARCHAR(64)     DEFAULT ''                 COMMENT '更新者',
  update_time      DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (code_id),
  INDEX idx_target_type_purpose (target, type, purpose),
  INDEX idx_expire_time (expire_time)
) ENGINE=InnoDB COMMENT='验证码表';

-- 回滚: 删除验证码表
-- DROP TABLE IF EXISTS sys_verify_code;

-- ----------------------------
-- 3. 验证迁移结果
-- ----------------------------
-- SELECT COLUMN_NAME, COLUMN_COMMENT FROM information_schema.COLUMNS 
--   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_user' 
--   AND COLUMN_NAME IN ('email_verify_status', 'phonenumber_verify_status', 'register_type', 'register_ip');

-- SELECT COUNT(*) AS verify_code_count FROM sys_verify_code;

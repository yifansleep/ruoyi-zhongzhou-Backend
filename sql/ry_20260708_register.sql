-- ----------------------------
-- 注册功能数据库变更 - 2026-07-08
-- 支持邮箱/手机号验证码注册
-- ----------------------------

-- ==================== 升级脚本 ====================

-- ----------------------------
-- 1、创建验证码表 sys_verify_code
-- ----------------------------
drop table if exists sys_verify_code;
create table sys_verify_code (
  id               bigint(20)      not null auto_increment    comment '验证码ID',
  target           varchar(100)    not null                   comment '目标：邮箱地址或手机号',
  type             varchar(20)     not null                   comment '类型：email邮件/sms短信',
  code             varchar(10)     not null                   comment '验证码',
  purpose          varchar(20)     not null                   comment '用途：register注册/resetpwd重置密码/bind绑定',
  status           char(1)         default '0'                comment '状态：0未使用 1已使用 2已过期',
  send_ip          varchar(128)    default ''                 comment '发送IP',
  verify_ip        varchar(128)    default ''                 comment '验证IP',
  verify_count     int             default 0                  comment '验证次数',
  expire_time      datetime        not null                   comment '过期时间',
  create_time      datetime        default current_timestamp  comment '创建时间',
  use_time         datetime        default null               comment '使用时间',
  primary key (id),
  index idx_target_type_purpose (target, type, purpose),
  index idx_expire_time (expire_time)
) engine=innodb comment='验证码表';

-- ----------------------------
-- 2、扩展 sys_user 表字段
-- ----------------------------
-- 新增字段：邮箱验证状态
alter table sys_user add column email_verify_status char(1) default '0' comment '邮箱验证状态：0未验证 1已验证' after phonenumber;
-- 新增字段：手机验证状态
alter table sys_user add column phonenumber_verify_status char(1) default '0' comment '手机验证状态：0未验证 1已验证' after email_verify_status;
-- 新增字段：注册类型
alter table sys_user add column register_type varchar(20) default 'default' comment '注册类型：default默认/email邮箱注册/phone手机号注册' after phonenumber_verify_status;
-- 新增字段：注册IP
alter table sys_user add column register_ip varchar(128) default '' comment '注册IP' after register_type;

-- ==================== 回滚脚本 ====================

-- 回滚：删除验证码表
drop table if exists sys_verify_code;

-- 回滚：删除 sys_user 扩展字段（按添加顺序反向删除）
alter table sys_user drop column if exists register_ip;
alter table sys_user drop column if exists register_type;
alter table sys_user drop column if exists phonenumber_verify_status;
alter table sys_user drop column if exists email_verify_status;

-- =========================================================
-- 护理模块数据库设计 - 迁移脚本
-- 版本: 1.0.0
-- 日期: 2026-07-09
-- 说明: 包含护理计划、计划项目关联、护理等级三张表
-- 执行顺序: nursing_plan -> project_plan -> nursing_level
-- =========================================================

-- ----------------------------
-- 1. 护理计划表 - 定义标准化的护理服务方案
-- ----------------------------
drop table if exists nursing_plan;
create table nursing_plan (
  id                bigint(20)      not null auto_increment    comment '编号',
  plan_name         varchar(100)    not null                   comment '计划名称',
  sort_no           int(4)          default 0                  comment '排序号',
  status            tinyint(1)      default 1                  comment '状态（0：禁用，1：启用）',
  remark            varchar(500)    default null               comment '备注',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time       datetime                                   comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                   comment '更新时间',
  primary key (id),
  key idx_nursing_plan_status  (status),
  key idx_nursing_plan_sort    (sort_no)
) engine=innodb auto_increment=100 comment = '护理计划表';

-- ----------------------------
-- 初始化-护理计划表数据
-- ----------------------------
insert into nursing_plan values(1, '一级护理', 1, 1, '一级护理服务方案', 'admin', sysdate(), '', null);
insert into nursing_plan values(2, '二级护理', 2, 1, '二级护理服务方案', 'admin', sysdate(), '', null);
insert into nursing_plan values(3, '三级护理', 3, 1, '三级护理服务方案', 'admin', sysdate(), '', null);

-- ----------------------------
-- 2. 计划项目关联表 - 护理计划与护理项目的关联关系
-- 注意: 此表依赖 nursing_plan 表，需要先创建 nursing_plan
-- ----------------------------
drop table if exists project_plan;
create table project_plan (
  id                bigint(20)      not null auto_increment    comment '编号',
  plan_id           bigint(20)      not null                   comment '计划ID',
  project_id        bigint(20)      not null                   comment '项目ID（外键->nursing_project）',
  execute_time      varchar(20)     default null               comment '计划执行时间（如：15:08:00）',
  execute_cycle     tinyint(1)      default 0                  comment '执行周期（0：天，1：周，2：月）',
  execute_frequency int(4)          default 1                  comment '执行频次',
  remark            varchar(500)    default null               comment '备注',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time       datetime                                   comment '创建时间',
  primary key (id),
  key idx_project_plan_plan_id    (plan_id),
  key idx_project_plan_project_id (project_id),
  key idx_project_plan_cycle      (execute_cycle),
  constraint fk_project_plan_plan foreign key (plan_id) references nursing_plan(id) on delete cascade,
  constraint fk_project_plan_project foreign key (project_id) references nursing_project(id) on delete cascade
) engine=innodb auto_increment=100 comment = '计划项目关联表';

-- ----------------------------
-- 3. 护理等级表 - 收费标准的基础，关联特定的护理计划
-- 注意: 此表依赖 nursing_plan 表，需要先创建 nursing_plan
-- ----------------------------
drop table if exists nursing_level;
create table nursing_level (
  id                bigint(20)      not null auto_increment    comment '编号',
  name              varchar(100)    not null                   comment '等级名称',
  plan_id           bigint(20)      not null                   comment '关联护理计划ID（外键->nursing_plan）',
  fee               decimal(10,2)   default 0.00               comment '收费标准（元）',
  description       varchar(500)    default null               comment '等级描述',
  status            tinyint(1)      default 1                  comment '状态（0：禁用，1：启用）',
  remark            varchar(500)    default null               comment '备注',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time       datetime                                   comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                   comment '更新时间',
  primary key (id),
  key idx_nursing_level_plan_id  (plan_id),
  key idx_nursing_level_status   (status),
  key idx_nursing_level_fee      (fee),
  constraint fk_nursing_level_plan foreign key (plan_id) references nursing_plan(id) on delete restrict
) engine=innodb auto_increment=100 comment = '护理等级表';

-- ----------------------------
-- 初始化-护理等级表数据
-- ----------------------------
insert into nursing_level values(1, '特级护理', 1, 300.00, '提供最优质的护理服务', 1, '特级护理标准', 'admin', sysdate(), '', null);
insert into nursing_level values(2, '一级护理', 1, 200.00, '提供一级护理服务', 1, '一级护理标准', 'admin', sysdate(), '', null);
insert into nursing_level values(3, '二级护理', 2, 150.00, '提供二级护理服务', 1, '二级护理标准', 'admin', sysdate(), '', null);
insert into nursing_level values(4, '三级护理', 3, 100.00, '提供三级护理服务', 1, '三级护理标准', 'admin', sysdate(), '', null);

-- =========================================================
-- 索引说明:
-- 1. nursing_plan: 在 status、sort_no 上建立索引，支持常用查询
-- 2. project_plan: 在 plan_id、project_id、execute_cycle 上建立索引，
--    外键级联删除确保数据一致性
-- 3. nursing_level: 在 plan_id、status、fee 上建立索引，
--    外键 restrict 防止误删护理计划
-- =========================================================

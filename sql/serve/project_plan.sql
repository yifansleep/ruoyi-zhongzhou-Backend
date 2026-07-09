-- ----------------------------
-- 计划项目关联表 - 护理计划与护理项目的关联关系
-- ----------------------------
drop table if exists project_plan;
create table project_plan (
  id                bigint(20)      not null auto_increment    comment '编号',
  plan_id           bigint(20)      not null                   comment '计划ID',
  project_id        bigint(20)      not null                   comment '项目ID',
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

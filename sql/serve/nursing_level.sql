-- ----------------------------
-- 护理等级表 - 护理等级是收费标准的基础，关联特定的护理计划
-- ----------------------------
drop table if exists nursing_level;
create table nursing_level (
  id                bigint(20)      not null auto_increment    comment '编号',
  name              varchar(100)    not null                   comment '等级名称',
  plan_id           bigint(20)      not null                   comment '关联护理计划ID',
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

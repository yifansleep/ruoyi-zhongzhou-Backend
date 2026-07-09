-- ----------------------------
-- 护理计划表 - 护理计划用于定义标准化的护理服务方案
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

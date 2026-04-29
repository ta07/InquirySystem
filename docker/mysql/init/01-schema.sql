-- ==========================================
-- 云山科技 InquirySystem - 数据库表结构（合并重构版）
-- 生成时间：2026-04-28
-- 说明：合并原 01~06.sql 表结构，以 Java Entity 字段为最终基准
-- ==========================================

USE `manus_uat`;

-- 设置 InnoDB 大前缀支持（解决索引长度超限问题）
SET GLOBAL innodb_large_prefix=ON;
SET GLOBAL innodb_file_format=Barracuda;
SET GLOBAL innodb_file_per_table=ON;

-- ==========================================
-- 一、系统管理模块（6张表）
-- ==========================================

-- ------------------------------------------
-- 1. 系统用户表
-- ------------------------------------------
CREATE TABLE IF NOT EXISTS `yc_inquiry_user` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `tenant_id` varchar(12) DEFAULT NULL COMMENT '租户ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(100) DEFAULT NULL COMMENT '密码',
  `real_name` varchar(50) DEFAULT NULL COMMENT '真实姓名',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `avatar` varchar(500) DEFAULT NULL COMMENT '头像',
  `dept_id` bigint(64) DEFAULT NULL COMMENT '所属部门ID',
  `carrier_id` bigint(64) DEFAULT NULL COMMENT '关联承运商ID',
  `portal_uid` varchar(64) DEFAULT NULL COMMENT '门户用户ID',
  `create_user` bigint(64) DEFAULT NULL COMMENT '创建人',
  `create_dept` bigint(64) DEFAULT NULL COMMENT '创建部门',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_user` bigint(64) DEFAULT NULL COMMENT '修改人',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态，1-有效，0-无效',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '是否已删除，1-是，0-否',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_yc_inquiry_user_username` (`username`),
  UNIQUE KEY `uk_yc_inquiry_user_phone` (`phone`),
  UNIQUE KEY `uk_yc_inquiry_user_portal_uid` (`portal_uid`),
  KEY `idx_yc_inquiry_user_tenant_id` (`tenant_id`),
  KEY `idx_yc_inquiry_user_dept_id` (`dept_id`),
  KEY `idx_yc_inquiry_user_carrier_id` (`carrier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='系统用户表';

-- ------------------------------------------
-- 2. 角色表
-- ------------------------------------------
CREATE TABLE IF NOT EXISTS `yc_inquiry_role` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `tenant_id` varchar(12) DEFAULT NULL COMMENT '租户ID',
  `role_name` varchar(50) NOT NULL COMMENT '角色名称',
  `role_code` varchar(50) NOT NULL COMMENT '角色编码',
  `role_desc` varchar(255) DEFAULT NULL COMMENT '角色描述',
  `role_sort` int(11) DEFAULT '0' COMMENT '角色排序',
  `data_scope` tinyint(1) DEFAULT '1' COMMENT '数据权限范围：1-全部数据 2-本部门数据 3-本部门及子部门数据 4-仅本人数据 5-自定义数据',
  `create_user` bigint(64) DEFAULT NULL COMMENT '创建人',
  `create_dept` bigint(64) DEFAULT NULL COMMENT '创建部门',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_user` bigint(64) DEFAULT NULL COMMENT '修改人',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态，1-有效，0-无效',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '是否已删除，1-是，0-否',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_yc_inquiry_role_code` (`role_code`),
  KEY `idx_yc_inquiry_role_tenant_id` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='角色表';

-- ------------------------------------------
-- 3. 菜单/权限表
-- ------------------------------------------
CREATE TABLE IF NOT EXISTS `yc_inquiry_menu` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `tenant_id` varchar(12) DEFAULT NULL COMMENT '租户ID',
  `parent_id` bigint(64) DEFAULT '0' COMMENT '父菜单ID，0为顶级菜单',
  `menu_name` varchar(50) NOT NULL COMMENT '菜单名称',
  `menu_code` varchar(100) DEFAULT NULL COMMENT '菜单编码/权限标识，如 system:user:list',
  `menu_type` tinyint(1) DEFAULT '1' COMMENT '菜单类型：1-目录 2-菜单 3-按钮',
  `icon` varchar(100) DEFAULT NULL COMMENT '菜单图标',
  `path` varchar(200) DEFAULT NULL COMMENT '路由路径',
  `component` varchar(255) DEFAULT NULL COMMENT '组件路径',
  `sort` int(11) DEFAULT '0' COMMENT '显示排序',
  `hidden` tinyint(1) DEFAULT '0' COMMENT '是否隐藏：0-显示 1-隐藏',
  `keep_alive` tinyint(1) DEFAULT '0' COMMENT '是否缓存：0-不缓存 1-缓存',
  `create_user` bigint(64) DEFAULT NULL COMMENT '创建人',
  `create_dept` bigint(64) DEFAULT NULL COMMENT '创建部门',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_user` bigint(64) DEFAULT NULL COMMENT '修改人',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态，1-有效，0-无效',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '是否已删除，1-是，0-否',
  PRIMARY KEY (`id`),
  KEY `idx_yc_inquiry_menu_parent_id` (`parent_id`),
  KEY `idx_yc_inquiry_menu_tenant_id` (`tenant_id`),
  KEY `idx_yc_inquiry_menu_type` (`menu_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='菜单权限表';

-- ------------------------------------------
-- 4. 部门表
-- ------------------------------------------
CREATE TABLE IF NOT EXISTS `yc_inquiry_dept` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `tenant_id` varchar(12) DEFAULT NULL COMMENT '租户ID',
  `parent_id` bigint(64) DEFAULT '0' COMMENT '父部门ID，0为顶级部门',
  `dept_name` varchar(50) NOT NULL COMMENT '部门名称',
  `dept_code` varchar(50) DEFAULT NULL COMMENT '部门编码',
  `sort` int(11) DEFAULT '0' COMMENT '显示排序',
  `create_user` bigint(64) DEFAULT NULL COMMENT '创建人',
  `create_dept` bigint(64) DEFAULT NULL COMMENT '创建部门',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_user` bigint(64) DEFAULT NULL COMMENT '修改人',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态，1-有效，0-无效',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '是否已删除，1-是，0-否',
  PRIMARY KEY (`id`),
  KEY `idx_yc_inquiry_dept_parent_id` (`parent_id`),
  KEY `idx_yc_inquiry_dept_tenant_id` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='部门表';

-- ------------------------------------------
-- 5. 用户角色关联表
-- ------------------------------------------
CREATE TABLE IF NOT EXISTS `yc_inquiry_user_role` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `user_id` bigint(64) NOT NULL COMMENT '用户ID',
  `role_id` bigint(64) NOT NULL COMMENT '角色ID',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_yc_inquiry_user_role` (`user_id`, `role_id`),
  KEY `idx_yc_inquiry_user_role_user_id` (`user_id`),
  KEY `idx_yc_inquiry_user_role_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='用户角色关联表';

-- ------------------------------------------
-- 6. 角色菜单关联表
-- ------------------------------------------
CREATE TABLE IF NOT EXISTS `yc_inquiry_role_menu` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `role_id` bigint(64) NOT NULL COMMENT '角色ID',
  `menu_id` bigint(64) NOT NULL COMMENT '菜单ID',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_yc_inquiry_role_menu` (`role_id`, `menu_id`),
  KEY `idx_yc_inquiry_role_menu_role_id` (`role_id`),
  KEY `idx_yc_inquiry_role_menu_menu_id` (`menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='角色菜单关联表';

-- ==========================================
-- 二、基础数据模块（5张表）
-- ==========================================

-- ------------------------------------------
-- 7. 货品分类表
-- ------------------------------------------
CREATE TABLE IF NOT EXISTS `yc_inquiry_goods_category` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `tenant_id` varchar(12) DEFAULT NULL COMMENT '租户ID',
  `parent_id` bigint(64) DEFAULT '0' COMMENT '父分类ID',
  `category_code` varchar(50) NOT NULL COMMENT '分类编码',
  `category_name` varchar(50) NOT NULL COMMENT '分类名称',
  `sort` int(11) DEFAULT '0' COMMENT '排序',
  `create_user` bigint(64) DEFAULT NULL COMMENT '创建人',
  `create_dept` bigint(64) DEFAULT NULL COMMENT '创建部门',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_user` bigint(64) DEFAULT NULL COMMENT '修改人',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态，1-有效，0-无效',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '是否已删除，1-是，0-否',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_yc_inquiry_goods_category_code` (`category_code`),
  KEY `idx_yc_inquiry_goods_category_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='货品分类表';

-- ------------------------------------------
-- 8. 货品主数据表
-- ------------------------------------------
CREATE TABLE IF NOT EXISTS `yc_inquiry_goods` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `tenant_id` varchar(12) DEFAULT NULL COMMENT '租户ID',
  `goods_code` varchar(50) NOT NULL COMMENT '货品编码',
  `goods_name` varchar(100) NOT NULL COMMENT '货品名称',
  `category_id` bigint(64) NOT NULL COMMENT '分类ID',
  `brand` varchar(50) DEFAULT NULL COMMENT '品牌',
  `spec` varchar(255) DEFAULT NULL COMMENT '规格型号',
  `unit` varchar(20) NOT NULL COMMENT '计量单位',
  `weight` decimal(10,3) DEFAULT NULL COMMENT '单件重量(kg)',
  `volume` decimal(10,4) DEFAULT NULL COMMENT '单件体积(m³)',
  `is_fragile` tinyint(1) DEFAULT '0' COMMENT '是否易碎品 1是 0否',
  `is_liquid` tinyint(1) DEFAULT '0' COMMENT '是否液体 1是 0否',
  `storage_temp` varchar(20) DEFAULT NULL COMMENT '存储温度要求',
  `reference_price` decimal(18,4) DEFAULT NULL COMMENT '参考单价',
  `description` text COMMENT '货品描述',
  `image_url` varchar(500) DEFAULT NULL COMMENT '货品图片',
  `create_user` bigint(64) DEFAULT NULL COMMENT '创建人',
  `create_dept` bigint(64) DEFAULT NULL COMMENT '创建部门',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_user` bigint(64) DEFAULT NULL COMMENT '修改人',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态，1-有效，0-无效',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '是否已删除，1-是，0-否',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_yc_inquiry_goods_code` (`goods_code`),
  KEY `idx_yc_inquiry_goods_category_id` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='货品主数据表';

-- ------------------------------------------
-- 9. 承运商主数据表
-- ------------------------------------------
CREATE TABLE IF NOT EXISTS `yc_inquiry_carrier` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `tenant_id` varchar(12) DEFAULT NULL COMMENT '租户ID',
  `carrier_code` varchar(50) NOT NULL COMMENT '承运商编码',
  `carrier_name` varchar(100) NOT NULL COMMENT '承运商名称',
  `carrier_type` tinyint(1) DEFAULT '1' COMMENT '类型：1专线物流 2快递 3三方平台 4个体司机',
  `credit_code` varchar(50) DEFAULT NULL COMMENT '统一社会信用代码',
  `contact_name` varchar(50) DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(20) DEFAULT NULL COMMENT '联系人电话',
  `address` varchar(255) DEFAULT NULL COMMENT '地址',
  `bank_name` varchar(100) DEFAULT NULL COMMENT '开户行',
  `bank_account` varchar(50) DEFAULT NULL COMMENT '银行账号',
  `qualification_url` varchar(500) DEFAULT NULL COMMENT '资质附件URL',
  `cooperation_status` tinyint(1) DEFAULT '1' COMMENT '合作状态：1潜在 2合作中 3暂停 4黑名单',
  `rating` varchar(10) DEFAULT NULL COMMENT '评级 A/B/C/D',
  `ontime_rate` decimal(5,2) DEFAULT NULL COMMENT '历史准时率(%)',
  `damage_rate` decimal(5,2) DEFAULT NULL COMMENT '历史货损率(%)',
  `create_user` bigint(64) DEFAULT NULL COMMENT '创建人',
  `create_dept` bigint(64) DEFAULT NULL COMMENT '创建部门',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_user` bigint(64) DEFAULT NULL COMMENT '修改人',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态，1-有效，0-无效',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '是否已删除，1-是，0-否',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_yc_inquiry_carrier_code` (`carrier_code`),
  KEY `idx_yc_inquiry_carrier_cooperation_status` (`cooperation_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='承运商主数据表';

-- ------------------------------------------
-- 10. 承运商车辆档案表
-- ------------------------------------------
CREATE TABLE IF NOT EXISTS `yc_inquiry_carrier_vehicle` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `carrier_id` bigint(64) NOT NULL COMMENT '承运商ID',
  `plate_number` varchar(20) NOT NULL COMMENT '车牌号',
  `vehicle_type` varchar(50) NOT NULL COMMENT '车型',
  `load_capacity` decimal(10,3) DEFAULT NULL COMMENT '载重(kg)',
  `volume_capacity` decimal(10,4) DEFAULT NULL COMMENT '容积(m³)',
  `vehicle_status` tinyint(1) DEFAULT '1' COMMENT '车辆状态：1可用 2维修中 3已报废',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_yc_inquiry_carrier_vehicle_plate` (`plate_number`),
  KEY `idx_yc_inquiry_carrier_vehicle_carrier_id` (`carrier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='承运商车辆档案表';

-- ------------------------------------------
-- 11. 承运商线路覆盖表
-- ------------------------------------------
CREATE TABLE IF NOT EXISTS `yc_inquiry_carrier_route` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `carrier_id` bigint(64) NOT NULL COMMENT '承运商ID',
  `origin_province` varchar(50) NOT NULL COMMENT '出发省',
  `origin_city` varchar(50) NOT NULL COMMENT '出发市',
  `origin_district` varchar(50) DEFAULT NULL COMMENT '出发区/县',
  `dest_province` varchar(50) NOT NULL COMMENT '目的省',
  `dest_city` varchar(50) NOT NULL COMMENT '目的市',
  `dest_district` varchar(50) DEFAULT NULL COMMENT '目的区/县',
  `transit_time` int(11) DEFAULT NULL COMMENT '时效(小时)',
  `base_price` decimal(18,4) DEFAULT NULL COMMENT '线路基准价',
  `is_default` tinyint(1) DEFAULT '0' COMMENT '是否默认线路',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_yc_inquiry_carrier_route_carrier_id` (`carrier_id`),
  KEY `idx_yc_inquiry_carrier_route_origin` (`origin_province`, `origin_city`),
  KEY `idx_yc_inquiry_carrier_route_dest` (`dest_province`, `dest_city`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='承运商线路覆盖表';

-- ==========================================
-- 三、询价业务模块（5张表）
-- ==========================================

-- ------------------------------------------
-- 12. 运输询价单主表
-- ------------------------------------------
CREATE TABLE IF NOT EXISTS `yc_inquiry_sheet` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `tenant_id` varchar(12) DEFAULT NULL COMMENT '租户ID',
  `sheet_no` varchar(50) NOT NULL COMMENT '询价单编号',
  `title` varchar(200) NOT NULL COMMENT '询价标题',
  `inquiry_type` tinyint(1) DEFAULT '1' COMMENT '询价方式：1邀请询价 2公开询价 3竞价',
  `origin_province` varchar(50) NOT NULL COMMENT '出发省',
  `origin_city` varchar(50) NOT NULL COMMENT '出发市',
  `origin_address` varchar(255) DEFAULT NULL COMMENT '出发详细地址',
  `dest_province` varchar(50) NOT NULL COMMENT '目的省',
  `dest_city` varchar(50) NOT NULL COMMENT '目的市',
  `dest_address` varchar(255) DEFAULT NULL COMMENT '目的详细地址',
  `pickup_time` datetime DEFAULT NULL COMMENT '期望提货时间',
  `quote_deadline` datetime NOT NULL COMMENT '报价截止时间',
  `delivery_type` tinyint(1) DEFAULT '2' COMMENT '时效等级：1经济 2标准 3特快 4冷链',
  `is_fragile` tinyint(1) DEFAULT '0' COMMENT '是否易碎',
  `need_delivery` tinyint(1) DEFAULT '0' COMMENT '是否送货上门',
  `insured_amount` decimal(18,4) DEFAULT NULL COMMENT '保价金额',
  `total_weight` decimal(10,3) DEFAULT NULL COMMENT '总重量(kg)',
  `total_volume` decimal(10,4) DEFAULT NULL COMMENT '总体积(m³)',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态：1草稿 2待审批 3审批通过 4询价中 5报价截止 6比价中 7已中标 8已驳回 9已流标 10已废标 11已生成订单',
  `remark` text COMMENT '备注',
  `create_user` bigint(64) DEFAULT NULL COMMENT '创建人',
  `create_dept` bigint(64) DEFAULT NULL COMMENT '创建部门',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_user` bigint(64) DEFAULT NULL COMMENT '修改人',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '是否已删除，1-是，0-否',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_yc_inquiry_sheet_no` (`sheet_no`),
  KEY `idx_yc_inquiry_sheet_status` (`status`),
  KEY `idx_yc_inquiry_sheet_create_user` (`create_user`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='运输询价单主表';

-- ------------------------------------------
-- 13. 运输询价单货品明细表
-- ------------------------------------------
CREATE TABLE IF NOT EXISTS `yc_inquiry_sheet_detail` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `sheet_id` bigint(64) NOT NULL COMMENT '询价单ID',
  `goods_id` bigint(64) NOT NULL COMMENT '货品ID',
  `quantity` decimal(18,4) NOT NULL COMMENT '数量',
  `unit` varchar(20) NOT NULL COMMENT '单位',
  `weight` decimal(10,3) DEFAULT NULL COMMENT '行重量(kg)',
  `volume` decimal(10,4) DEFAULT NULL COMMENT '行体积(m³)',
  `remark` varchar(500) DEFAULT NULL COMMENT '行备注',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_yc_inquiry_sheet_detail_sheet_id` (`sheet_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='运输询价单货品明细表';

-- ------------------------------------------
-- 14. 运输询价单邀请承运商关联表
-- ------------------------------------------
CREATE TABLE IF NOT EXISTS `yc_inquiry_sheet_carrier` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `sheet_id` bigint(64) NOT NULL COMMENT '询价单ID',
  `carrier_id` bigint(64) NOT NULL COMMENT '承运商ID',
  `invite_status` tinyint(1) DEFAULT '1' COMMENT '邀请状态：1待确认 2已确认 3已拒绝',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_yc_inquiry_sheet_carrier` (`sheet_id`, `carrier_id`),
  KEY `idx_yc_inquiry_sheet_carrier_carrier_id` (`carrier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='运输询价单邀请承运商关联表';

-- ------------------------------------------
-- 15. 承运商运费报价主表
-- ------------------------------------------
CREATE TABLE IF NOT EXISTS `yc_inquiry_quote` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `tenant_id` varchar(12) DEFAULT NULL COMMENT '租户ID',
  `sheet_id` bigint(64) NOT NULL COMMENT '询价单ID',
  `carrier_id` bigint(64) NOT NULL COMMENT '承运商ID',
  `base_freight` decimal(18,4) DEFAULT NULL COMMENT '基础运费',
  `fuel_surcharge` decimal(18,4) DEFAULT NULL COMMENT '燃油附加费',
  `insurance_fee` decimal(18,4) DEFAULT NULL COMMENT '保价费',
  `delivery_fee` decimal(18,4) DEFAULT NULL COMMENT '送货上门费',
  `temp_control_fee` decimal(18,4) DEFAULT NULL COMMENT '温控附加费',
  `fragile_fee` decimal(18,4) DEFAULT NULL COMMENT '易碎品附加费',
  `remote_fee` decimal(18,4) DEFAULT NULL COMMENT '偏远地区附加费',
  `other_fee` decimal(18,4) DEFAULT NULL COMMENT '其他费用',
  `other_fee_name` varchar(50) DEFAULT NULL COMMENT '其他费用名称',
  `total_amount` decimal(18,4) DEFAULT NULL COMMENT '运费总价',
  `tax_rate` decimal(5,2) DEFAULT NULL COMMENT '税率',
  `transit_time` int(11) DEFAULT NULL COMMENT '承诺时效(小时)',
  `remark` text COMMENT '报价备注',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态：1草稿 2已提交 3已撤回 4已中标',
  `quote_time` datetime DEFAULT NULL COMMENT '报价时间',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_yc_inquiry_quote_sheet_carrier` (`sheet_id`, `carrier_id`),
  KEY `idx_yc_inquiry_quote_carrier_id` (`carrier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='承运商运费报价主表';

-- ------------------------------------------
-- 16. 承运商运费报价明细表
-- ------------------------------------------
CREATE TABLE IF NOT EXISTS `yc_inquiry_quote_detail` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `quote_id` bigint(64) NOT NULL COMMENT '报价主表ID',
  `sheet_detail_id` bigint(64) NOT NULL COMMENT '询价单明细ID',
  `unit_price` decimal(18,4) DEFAULT NULL COMMENT '单价',
  `quantity` decimal(18,4) DEFAULT NULL COMMENT '数量',
  `total_price` decimal(18,4) DEFAULT NULL COMMENT '行总价',
  `remark` varchar(500) DEFAULT NULL COMMENT '行备注',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`),
  KEY `idx_yc_inquiry_quote_detail_quote_id` (`quote_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='承运商运费报价明细表';

-- ==========================================
-- 四、订单业务模块（3张表）
-- ==========================================

-- ------------------------------------------
-- 17. 中标结果表
-- ------------------------------------------
CREATE TABLE IF NOT EXISTS `yc_inquiry_bid_result` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `tenant_id` varchar(12) DEFAULT NULL COMMENT '租户ID',
  `sheet_id` bigint(64) NOT NULL COMMENT '询价单ID',
  `quote_id` bigint(64) NOT NULL COMMENT '中标报价ID',
  `bid_amount` decimal(18,4) NOT NULL COMMENT '中标金额',
  `bid_reason` varchar(500) DEFAULT NULL COMMENT '选标原因',
  `bid_time` datetime DEFAULT NULL COMMENT '中标时间',
  `create_user` bigint(64) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_yc_inquiry_bid_result_sheet_id` (`sheet_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='中标结果表';

-- ------------------------------------------
-- 18. 运输订单主表
-- ------------------------------------------
CREATE TABLE IF NOT EXISTS `yc_inquiry_transport_order` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `tenant_id` varchar(12) DEFAULT NULL COMMENT '租户ID',
  `order_no` varchar(50) NOT NULL COMMENT '订单编号',
  `sheet_id` bigint(64) NOT NULL COMMENT '来源询价单ID',
  `carrier_id` bigint(64) NOT NULL COMMENT '承运商ID',
  `total_amount` decimal(18,4) NOT NULL COMMENT '订单总运费',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态：1待确认 2已确认 3已提货 4运输中 5已签收 6已关闭',
  `pickup_time` datetime DEFAULT NULL COMMENT '实际提货时间',
  `sign_time` datetime DEFAULT NULL COMMENT '签收时间',
  `tracking_no` varchar(100) DEFAULT NULL COMMENT '物流跟踪号',
  `remark` text COMMENT '备注',
  `create_user` bigint(64) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_user` bigint(64) DEFAULT NULL COMMENT '修改人',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '是否已删除，1-是，0-否',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_yc_inquiry_transport_order_no` (`order_no`),
  KEY `idx_yc_inquiry_transport_order_sheet_id` (`sheet_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='运输订单主表';

-- ------------------------------------------
-- 19. 运输订单明细表
-- ------------------------------------------
CREATE TABLE IF NOT EXISTS `yc_inquiry_transport_order_detail` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `order_id` bigint(64) NOT NULL COMMENT '订单ID',
  `goods_id` bigint(64) NOT NULL COMMENT '货品ID',
  `quantity` decimal(18,4) NOT NULL COMMENT '数量',
  `weight` decimal(10,3) DEFAULT NULL COMMENT '重量(kg)',
  `volume` decimal(10,4) DEFAULT NULL COMMENT '体积(m³)',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_yc_inquiry_transport_order_detail_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='运输订单明细表';

-- ==========================================
-- 五、日志模块（1张表）
-- ==========================================

-- ------------------------------------------
-- 20. 系统操作日志表
-- ------------------------------------------
CREATE TABLE IF NOT EXISTS `yc_sys_log` (
  `id` bigint(64) NOT NULL COMMENT '主键',
  `tenant_id` varchar(12) DEFAULT NULL COMMENT '租户ID',
  `log_type` varchar(20) DEFAULT NULL COMMENT '日志类型',
  `title` varchar(255) DEFAULT NULL COMMENT '日志标题',
  `method` varchar(500) DEFAULT NULL COMMENT '请求方法',
  `request_url` varchar(500) DEFAULT NULL COMMENT '请求URL',
  `request_params` text COMMENT '请求参数',
  `response_data` text COMMENT '响应数据',
  `ip` varchar(50) DEFAULT NULL COMMENT 'IP地址',
  `execute_time` bigint(20) DEFAULT NULL COMMENT '执行时长(ms)',
  `create_user` bigint(64) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `status` tinyint(1) DEFAULT '1' COMMENT '状态',
  `is_deleted` tinyint(1) DEFAULT '0' COMMENT '是否已删除',
  PRIMARY KEY (`id`),
  KEY `idx_yc_sys_log_tenant_id` (`tenant_id`),
  KEY `idx_yc_sys_log_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='系统操作日志表';

